# Bài làm Applied AI

Họ tên:
Mã sinh viên:
Lớp:
Repository:
Công cụ AI đã dùng (ví dụ ChatGPT, Gemini, Claude, Copilot):

## 1. Nhật ký dùng AI (Mục 4.4 – tối thiểu 5 dòng, mỗi dòng đủ 4 cột)

| # | Bạn hỏi / giao việc gì cho AI | AI trả lời / sinh ra gì (tóm tắt) | Bạn giữ, sửa hay bỏ – vì sao | Bạn kiểm chứng bằng cách nào (lệnh, test, kết quả) |
|---|---|---|---|---|
| 1 | Đọc mã nguồn HelpDesk, phân tích cấu trúc, luồng xử lý, API, cấu hình LLM, xử lý ngoại lệ và kiểm tra build/test ban đầu | Phân tích kiến trúc, các API hiện có, cấu hình `llm.*`, `GlobalExceptionHandler` và chạy build/test ban đầu (chưa sửa mã nguồn) | (Chờ người làm xác nhận – chưa chỉnh sửa mã nguồn ở bước phân tích) | `.\gradlew.bat test` (`TuKiemTraTest`: 2/2 đạt) và `.\gradlew.bat bootJar` (`BUILD SUCCESSFUL`, tạo `build/libs/helpdesk.jar`) |
| 2 | Thực hiện Mục 4.1 (B1, B2, B3): viết test tái hiện trước, xác định nguyên nhân, sửa tối thiểu và chạy lại toàn bộ test | Tạo `TicketInternTest.java` tái hiện 3 lỗi; sửa `TicketService.java` (dòng 22, 38, 60, 65) cho B1–B3 | (Chờ người làm rà soát và xác nhận giữ/sửa/bỏ đối với `TicketService.java` và `TicketInternTest.java`) | Trước sửa: `.\gradlew.bat test --tests vn.rikkei.helpdesk.TicketInternTest` (3/3 fail). Sau sửa: `.\gradlew.bat test` (`TicketInternTest`: 3/3 đạt, `TuKiemTraTest`: 2/2 đạt) |
| 3 |  |  |  |  |
| 4 |  |  |  |  |
| 5 |  |  |  |  |

## 2. Lỗi đã sửa (Mục 4.1)

| Lỗi | Nguyên nhân (tệp, dòng) | Cách sửa | Test chứng minh |
|---|---|---|---|
| B1 | `src/main/java/vn/rikkei/helpdesk/ticket/TicketService.java`, dòng 38: dùng `Sort.by("createdAt").ascending().and(Sort.by("id").ascending())` nên sắp xếp tăng dần | Đổi sang `Sort.by("createdAt").descending().and(Sort.by("id").descending())`, giữ nguyên lọc và phân trang | `TicketInternTest.b1_danhSachSapXepCreatedAtGiamDanVaTrungThoiGianIdGiamDan` (`.\gradlew.bat test`: 5/5 test đạt) |
| B2 | `src/main/java/vn/rikkei/helpdesk/ticket/TicketService.java`, dòng 22: `CHUYEN` cấu hình `"OPEN", List.of("IN_PROGRESS", "CLOSED")` cho phép `OPEN -> CLOSED` | Sửa dòng 22 thành `"OPEN", List.of("IN_PROGRESS")` và dòng 60 dùng `CHUYEN.getOrDefault(...)`; các chuyển trạng thái sai trả HTTP 409 `INVALID_TRANSITION` | `TicketInternTest.b2_chiChoPhepChuyenTrangThaiHopLe` (`.\gradlew.bat test`: 5/5 test đạt) |
| B3 | `src/main/java/vn/rikkei/helpdesk/ticket/TicketService.java`, dòng 65: kiểm tra `if (moi.equals("CLOSED"))` thay vì `"RESOLVED"` nên không cập nhật `resolvedAt` khi chuyển sang `RESOLVED` | Đổi dòng 65 thành `if (moi.equals("RESOLVED"))` để gán `LocalDateTime.now().withNano(0)`; giữ nguyên dòng 68–70 đặt `resolvedAt = null` khi mở lại sang `IN_PROGRESS` | `TicketInternTest.b3_capNhatVaXoaResolvedAtKhiResolvedVaMoLai` (`.\gradlew.bat test`: 5/5 test đạt) |

## 3. Tính năng AI POST /api/ai/triage (Mục 4.3)

### Prompt hệ thống bạn dùng (dán nguyên văn)

### Bạn xử lý thế nào khi mô hình trả sai định dạng, bịa dữ liệu, hoặc dịch vụ lỗi

### Một lần AI (trợ lý lập trình) gợi ý sai và bạn phát hiện ra
