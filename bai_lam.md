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
| 3 | Thực hiện Mục 4.2.1: xây dựng API `POST /api/tickets/{id}/assign`, kiểm tra email, chuyển trạng thái và xử lý lỗi chuẩn | Tạo `AssignTicketRequest.java`, thêm endpoint `assign` vào `TicketController.java`, thêm `assign(...)` vào `TicketService.java` và viết `TicketAssignTest.java` | (Chờ người làm rà soát và xác nhận giữ/sửa/bỏ đối với `AssignTicketRequest.java`, `TicketController.java`, `TicketService.java`, `TicketAssignTest.java`) | `.\gradlew.bat test` (`TicketAssignTest`: 5/5 đạt, `TicketInternTest`: 3/3 đạt, `TuKiemTraTest`: 2/2 đạt; tổng 10/10 đạt) |
| 4 | Thực hiện Mục 4.2.2: xây dựng API `GET /api/tickets/sla-breaches` theo quy định SLA, lọc `OPEN`/`IN_PROGRESS`, làm tròn xuống và sắp xếp | Tạo `SlaBreachResponse.java`, thêm `findSlaBreaches()` vào `TicketService.java`, thêm endpoint `slaBreaches()` vào `TicketController.java` và viết `TicketSlaBreachTest.java` | (Chờ người làm rà soát và xác nhận giữ/sửa/bỏ đối với `SlaBreachResponse.java`, `TicketService.java`, `TicketController.java`, `TicketSlaBreachTest.java`) | `.\gradlew.bat test` (`TicketSlaBreachTest`: 2/2 đạt, `TicketAssignTest`: 5/5 đạt, `TicketInternTest`: 3/3 đạt, `TuKiemTraTest`: 2/2 đạt; tổng 12/12 đạt) |
| 5 | Thực hiện Mục 4.2.3: xây dựng API `GET /api/tickets/stats` thống kê `total`, `byStatus` (đủ 4 khóa), `byPriority` (đủ 4 khóa) từ DB | Tạo `TicketStatsResponse.java`, thêm `countByStatus()`/`countByPriority()` vào `TicketRepository.java`, thêm `getStats()` vào `TicketService.java`, thêm endpoint `stats()` vào `TicketController.java` và viết `TicketStatsTest.java` | (Chờ người làm rà soát và xác nhận giữ/sửa/bỏ đối với `TicketStatsResponse.java`, `TicketRepository.java`, `TicketService.java`, `TicketController.java`, `TicketStatsTest.java`) | `.\gradlew.bat test` (`TicketStatsTest`: 3/3 đạt, `TicketSlaBreachTest`: 2/2 đạt, `TicketAssignTest`: 5/5 đạt, `TicketInternTest`: 3/3 đạt, `TuKiemTraTest`: 2/2 đạt; tổng 15/15 đạt) |
| 6 | Thực hiện Mục 4.2.4: viết bộ test JUnit 5 (`@SpringBootTest`, `MockMvc`, `@Transactional`) kiểm tra toàn bộ 8 kịch bản đã làm và chạy `test` + `bootJar` | Tạo `HelpDeskFresherTest.java` gồm 8 test kiểm tra phân công, lỗi 400/404/409, SLA breaches, thống kê và B1–B3 | (Chờ người làm rà soát và xác nhận giữ/sửa/bỏ đối với `HelpDeskFresherTest.java`) | `.\gradlew.bat test` (`HelpDeskFresherTest`: 8/8 đạt; tổng 23/23 test đạt) và `.\gradlew.bat bootJar` (`BUILD SUCCESSFUL`) |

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

## 4. Kiểm thử tự động (Mục 4.2.4)

Tệp test tổng hợp: `src/test/java/vn/rikkei/helpdesk/HelpDeskFresherTest.java` (`@SpringBootTest`, `@AutoConfigureMockMvc`, `@Transactional`). `TuKiemTraTest.java` được giữ nguyên không sửa.

| Test trong `HelpDeskFresherTest` | Nội dung kiểm tra | Kết quả thực tế |
|---|---|---|
| `test1_phanCongTicketOpenChuyenInProgressVaLuuChuThuong` | `POST /api/tickets/1/assign` chuyển `OPEN` → `IN_PROGRESS`, lưu `assignee` chữ thường và xác minh lại qua `GET /api/tickets/1` | Đạt (HTTP 200) |
| `test2_phanCongTicketInProgressDoiNhanVien` | `POST /api/tickets/2/assign` giữ nguyên `IN_PROGRESS` và cập nhật nhân viên mới (chữ thường) | Đạt (HTTP 200) |
| `test3_phanCongEmailKhongHopLeTra400ValidationFailed` | Gửi `assignee` rỗng, sai định dạng email hoặc thiếu trường → trả `400 VALIDATION_FAILED` kèm `details[0].field = assignee` | Đạt (HTTP 400) |
| `test4_phanCongTicketKhongTonTaiTra404NotFound` | `POST /api/tickets/9999/assign` với ticket không tồn tại → trả `404 NOT_FOUND` | Đạt (HTTP 404) |
| `test5_phanCongTicketResolvedHoacClosedTra409InvalidState` | Phân công ticket `RESOLVED` và ticket `CLOSED` → trả `409 INVALID_STATE` | Đạt (HTTP 409) |
| `test6_apiSlaBreachesTraDungDuLieuNguongVaThuTu` | `GET /api/tickets/sla-breaches` bỏ qua đúng ngưỡng làm tròn xuống (`4h30m → 4h`), loại `RESOLVED`/`CLOSED`, đủ 7 trường, sắp xếp `(hoursOpen - slaHours)` giảm dần rồi `id` tăng dần | Đạt (HTTP 200) |
| `test7_apiThongKeTraDungTotalVaDuCacKhoa` | `GET /api/tickets/stats` trả đúng `total`, đủ 4 khóa `byStatus` và 4 khóa `byPriority` cả khi có dữ liệu lẫn khi DB rỗng (`0`) | Đạt (HTTP 200) |
| `test8_kiemTraLaiCacLoiB1B2B3` | Kiểm tra lại B1 (sắp xếp `createdAt` giảm dần, trùng thời gian `id` giảm dần, lọc & phân trang), B2 (`409 INVALID_TRANSITION` khi chuyển sai), B3 (`resolvedAt` gán khi `RESOLVED` và về `null` khi `IN_PROGRESS`) | Đạt |

Kết quả chạy lệnh kiểm chứng cuối cùng:
- `.\gradlew.bat test`: **`BUILD SUCCESSFUL`** (19s) — tổng **23/23 test đạt**, `0` lỗi, `0` thất bại, `0` bỏ qua (`HelpDeskFresherTest`: 8/8, `TicketAssignTest`: 5/5, `TicketInternTest`: 3/3, `TicketSlaBreachTest`: 2/2, `TicketStatsTest`: 3/3, `TuKiemTraTest`: 2/2).
- `.\gradlew.bat bootJar`: **`BUILD SUCCESSFUL`** (13s), đóng gói `build/libs/helpdesk.jar`.
