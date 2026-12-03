package vn.rikkei.helpdesk.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import vn.rikkei.helpdesk.common.BusinessException;

/** Client gọi API Chat Completions chuẩn OpenAI bằng java.net.http.HttpClient và Jackson. */
@Component
public class LlmClient {

    private static final Logger log = LoggerFactory.getLogger(LlmClient.class);
    private static final long MAX_RETRY_AFTER_MS = 3000L;
    private static final long DEFAULT_RETRY_AFTER_MS = 500L;

    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final long timeoutSeconds;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public LlmClient(
            @Value("${llm.base-url}") String baseUrl,
            @Value("${llm.api-key:}") String apiKey,
            @Value("${llm.model}") String model,
            @Value("${llm.timeout-seconds:20}") long timeoutSeconds,
            ObjectMapper objectMapper) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model;
        this.timeoutSeconds = Math.max(1, timeoutSeconds);
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(this.timeoutSeconds))
                .build();
    }

    public String getModel() {
        return model;
    }

    public String chat(String systemPrompt, String userMessage) {
        if (apiKey.isEmpty()) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE",
                    "Dịch vụ AI hiện chưa sẵn sàng");
        }

        try {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userMessage))));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/chat/completions"))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (response.statusCode() == 429) {
                long waitMs = resolveRetryAfterMs(response);
                log.warn("Dịch vụ LLM trả về HTTP 429, thử lại sau {}ms", waitMs);
                if (waitMs > 0) {
                    Thread.sleep(waitMs);
                }
                response = httpClient.send(
                        request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            }

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Dịch vụ LLM trả về mã HTTP {}", response.statusCode());
                throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE",
                        "Dịch vụ AI tạm thời không khả dụng");
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            if (!contentNode.isTextual()) {
                return "";
            }
            return contentNode.asText();
        } catch (BusinessException ex) {
            throw ex;
        } catch (JsonProcessingException ex) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "AI_BAD_OUTPUT",
                    "Phản hồi từ dịch vụ AI không đúng định dạng JSON");
        } catch (HttpTimeoutException ex) {
            log.warn("Hết thời gian chờ phản hồi từ dịch vụ LLM sau {}s", timeoutSeconds);
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE",
                    "Dịch vụ AI phản hồi quá thời gian chờ");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE",
                    "Yêu cầu tới dịch vụ AI bị gián đoạn");
        } catch (IOException | IllegalArgumentException ex) {
            log.warn("Lỗi kết nối tới dịch vụ LLM: {}", ex.getClass().getSimpleName());
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE",
                    "Không kết nối được tới dịch vụ AI");
        }
    }

    long resolveRetryAfterMs(HttpResponse<?> response) {
        Optional<String> header = response.headers().firstValue("Retry-After");
        if (header.isEmpty() || header.get().isBlank()) {
            return DEFAULT_RETRY_AFTER_MS;
        }
        String value = header.get().trim();
        try {
            long seconds = Long.parseLong(value);
            if (seconds >= 3L) {
                return MAX_RETRY_AFTER_MS;
            }
            return clampWaitMs(seconds * 1000L);
        } catch (NumberFormatException ignored) {
            try {
                Instant retryAt = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
                long diffMs = Duration.between(Instant.now(), retryAt).toMillis();
                return clampWaitMs(diffMs);
            } catch (DateTimeParseException ex) {
                return DEFAULT_RETRY_AFTER_MS;
            }
        }
    }

    private long clampWaitMs(long waitMs) {
        return Math.min(MAX_RETRY_AFTER_MS, Math.max(0L, waitMs));
    }
}
