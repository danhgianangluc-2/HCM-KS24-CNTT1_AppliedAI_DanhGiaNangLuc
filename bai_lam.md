# Bài làm Applied AI

Họ tên: Nguyễn Đại Phát 
Mã sinh viên: N24DTCN062
Lớp: KS24-CNTT1
Repository: https://github.com/danhgianangluc-2/HCM-KS24-CNTT1_AppliedAI_DanhGiaNangLuc
Công cụ AI đã dùng (ví dụ ChatGPT, Gemini, Claude, Copilot): ChatGPT (theo thông tin người làm cung cấp)

## 1. Nhật ký dùng AI (Mục 4.4 – tối thiểu 5 dòng, mỗi dòng đủ 4 cột)

Ghi chú nguồn: Việc sử dụng ChatGPT dưới đây do người làm cung cấp; không có hội thoại ChatGPT gốc để đối chiếu. Các kết quả kiểm chứng ghi trong bảng là kết quả tôi trực tiếp chạy ở phiên rà soát này, không phải kết quả ChatGPT chạy.

| # | Bạn hỏi / giao việc gì cho AI | AI trả lời / sinh ra gì (tóm tắt) | Bạn giữ, sửa hay bỏ – vì sao | Bạn kiểm chứng bằng cách nào (lệnh, test, kết quả) |
|---|---|---|---|---|
| 1 | Nhờ ChatGPT phân tích nguyên nhân lỗi B1. | Theo thông tin người làm cung cấp, ChatGPT phân tích thứ tự danh sách ticket chưa theo `createdAt` và `id` giảm dần. | Giữ hướng sửa sắp xếp giảm dần ở cả hai trường, đúng yêu cầu Mục 4.1. | Tôi chạy `.\gradlew.bat test --rerun-tasks`, `.\gradlew.bat bootJar --rerun-tasks` và gọi API tìm kiếm; kết quả trực tiếp: test/build thành công, thứ tự mẫu là ID 4, 2, 1, 3. |
| 2 | Nhờ ChatGPT phân tích nguyên nhân lỗi B2. | Theo thông tin người làm cung cấp, ChatGPT xác định cấu hình chuyển trạng thái cho phép `OPEN` đi thẳng đến `CLOSED`. | Giữ cách bỏ riêng chuyển tiếp `OPEN -> CLOSED`, không thay đổi các chuyển tiếp hợp lệ khác. | Tôi gọi API PATCH: `OPEN -> CLOSED` trả HTTP 409 và trạng thái vẫn `OPEN`; `OPEN -> IN_PROGRESS -> RESOLVED` thành công. |
| 3 | Nhờ ChatGPT phân tích nguyên nhân lỗi B3. | Theo thông tin người làm cung cấp, ChatGPT xác định thời điểm `resolvedAt` bị ghi khi chuyển sang `CLOSED` thay vì khi chuyển sang `RESOLVED`. | Giữ cách ghi thời điểm khi `RESOLVED`, xóa khi chuyển lại `IN_PROGRESS`, và không gán lại khi `CLOSED`. | Tôi gọi API: `RESOLVED` tạo `resolvedAt`; `CLOSED` giữ nguyên giá trị; `RESOLVED -> IN_PROGRESS` trả `resolvedAt: null`. |
| 4 | Nhờ ChatGPT hướng dẫn sửa code cho B1, B2, B3. | Theo thông tin người làm cung cấp, hướng sửa là chỉnh sort, danh sách trạng thái được phép và các nhánh cập nhật `resolvedAt` trong `TicketService`. | Người làm đã áp dụng; trong phiên rà soát này tôi đối chiếu các commit và thấy thay đổi khớp đặc tả. | Tôi kiểm tra `git diff` và lịch sử commit; không có diff chưa commit. API kiểm chứng các trường hợp nêu trên trực tiếp thành công. |
| 5 | Nhờ ChatGPT hướng dẫn lệnh kiểm chứng. | Theo thông tin người làm cung cấp, ChatGPT hướng dẫn chạy bộ test và đóng gói Spring Boot, đồng thời kiểm tra API liên quan khi có thể. | Giữ các lệnh Gradle và kiểm tra API; không sửa `TuKiemTraTest.java`. | Tôi trực tiếp chạy `.\gradlew.bat test --rerun-tasks` và `.\gradlew.bat bootJar --rerun-tasks`: cả hai `BUILD SUCCESSFUL`. |

## 2. Lỗi đã sửa (Mục 4.1)

| Lỗi | Nguyên nhân (tệp, dòng) | Cách sửa | Test chứng minh |
|---|---|---|---|
| B1 | `src/main/java/vn/rikkei/helpdesk/ticket/TicketService.java:38` (dòng trong mã ban đầu): sort dùng `createdAt` tăng dần rồi `id` tăng dần. | Dùng `createdAt` giảm dần và `id` giảm dần làm khóa phụ. | API GET danh sách trả mẫu theo thứ tự ID 4, 2, 1, 3; tạo hai ticket cùng giây cho kết quả cùng `createdAt` và ID mới hơn đứng trước (6, 5). |
| B2 | `src/main/java/vn/rikkei/helpdesk/ticket/TicketService.java:22` (dòng trong mã ban đầu): danh sách chuyển tiếp của `OPEN` có cả `IN_PROGRESS` và `CLOSED`. | Bỏ `CLOSED` khỏi các trạng thái đích của `OPEN`; giữ các chuyển tiếp khác. | API PATCH `OPEN -> CLOSED` trả 409 và ticket vẫn `OPEN`; `OPEN -> IN_PROGRESS -> RESOLVED` thành công. |
| B3 | `src/main/java/vn/rikkei/helpdesk/ticket/TicketService.java:65-66` (dòng trong mã ban đầu): `resolvedAt` được đặt lúc chuyển sang `CLOSED`, không phải `RESOLVED`. | Đặt thời điểm khi chuyển sang `RESOLVED`; đặt null khi chuyển sang `IN_PROGRESS`; không cập nhật trường này khi sang `CLOSED`. | API xác nhận `RESOLVED` có thời điểm; chuyển tiếp sang `CLOSED` giữ đúng thời điểm đó; `RESOLVED -> IN_PROGRESS` xóa về null. |

Kết quả kiểm chứng trực tiếp: `.\gradlew.bat test --rerun-tasks` và `.\gradlew.bat bootJar --rerun-tasks` đều thành công. API được kiểm tra trực tiếp trên ứng dụng chạy với H2 trong bộ nhớ; các thao tác dữ liệu thử nghiệm không được lưu vào mã nguồn. `TuKiemTraTest.java` chỉ có hai test GET, không chứa test hồi quy riêng cho B1–B3.

Trong lúc kiểm tra API, thử `CLOSED -> IN_PROGRESS` bị từ chối; đây là kết quả đúng vì `CLOSED` không có chuyển tiếp hợp lệ. Tôi kiểm tra lại thao tác mở lại bằng `RESOLVED -> IN_PROGRESS` và xác nhận `resolvedAt` được xóa. Đây là điều chỉnh tình huống kiểm thử của tôi, không phải một trường hợp ChatGPT gợi ý sai.

## 3. Tính năng AI POST /api/ai/triage (Mục 4.3)

### Prompt hệ thống bạn dùng (dán nguyên văn)

### Bạn xử lý thế nào khi mô hình trả sai định dạng, bịa dữ liệu, hoặc dịch vụ lỗi

### Một lần AI (trợ lý lập trình) gợi ý sai và bạn phát hiện ra
