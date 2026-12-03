# Bài làm Applied AI

Họ tên: Nguyễn Đại Phát 
Mã sinh viên: N24DTCN062
Lớp: KS24-CNTT1
Repository: https://github.com/danhgianangluc-2/HCM-KS24-CNTT1_AppliedAI_DanhGiaNangLuc
Công cụ AI đã dùng: ChatGPT, Codex.

## 1. Nhật ký dùng AI (Mục 4.4 – tối thiểu 5 dòng, mỗi dòng đủ 4 cột)

Ghi chú nguồn: Tôi dùng ChatGPT để hỏi cách sửa lỗi và triển khai, sau đó giao Codex review và viết test. Thông tin về việc tôi dùng ChatGPT là do tôi cung cấp, chưa kèm hội thoại gốc để đối chiếu. Bằng chứng gọi API thủ công của Mục 4.1 được giữ từ bản báo cáo trước; phiên cập nhật Mục 4.2 không chạy lại các lệnh gọi API đó. Kết quả test tự động và build của Mục 4.2 bên dưới do Codex trực tiếp chạy ở phiên review ngay trước lần cập nhật này; tôi không ghi chúng thành kết quả do mình tự chạy.

| # | Bạn hỏi / giao việc gì cho AI | AI trả lời / sinh ra gì (tóm tắt) | Bạn giữ, sửa hay bỏ – vì sao | Bạn kiểm chứng bằng cách nào (lệnh, test, kết quả) |
|---|---|---|---|---|
| 1 | Tôi nhờ ChatGPT phân tích nguyên nhân lỗi B1. | ChatGPT hướng dẫn kiểm tra thứ tự `createdAt` và `id` (theo thông tin tôi cung cấp). | Tôi giữ hướng sửa giảm dần ở cả hai trường theo Mục 4.1. | Bản báo cáo Mục 4.1 đã ghi thứ tự mẫu ID 4, 2, 1, 3. Codex trực tiếp chạy thêm test `b1SearchOrdersCreatedAtDescendingThenIdDescending`: PASS. |
| 2 | Tôi nhờ ChatGPT phân tích nguyên nhân lỗi B2. | ChatGPT xác định cấu hình cho phép `OPEN -> CLOSED` (theo thông tin tôi cung cấp). | Tôi bỏ riêng chuyển tiếp này, giữ các chuyển tiếp hợp lệ khác. | Bằng chứng Mục 4.1: `OPEN -> CLOSED` trả 409, trạng thái vẫn OPEN; `OPEN -> IN_PROGRESS -> RESOLVED` thành công. Codex chạy `b2OpenCannotCloseDirectly`: PASS. |
| 3 | Tôi nhờ ChatGPT phân tích nguyên nhân lỗi B3. | ChatGPT chỉ ra thời điểm ghi `resolvedAt` chưa đúng (theo thông tin tôi cung cấp). | Tôi giữ cách ghi lúc RESOLVED, xóa khi mở lại và giữ nguyên khi CLOSED. | Bằng chứng Mục 4.1: RESOLVED có thời điểm, CLOSED giữ nguyên, mở lại về IN_PROGRESS trả null. Codex chạy `b3ResolvedTimeIsSetClearedOnReopenAndPreservedOnClose`: PASS. |
| 4 | Tôi nhờ ChatGPT hướng dẫn sửa B1, B2, B3. | ChatGPT hướng dẫn chỉnh sort, chuyển trạng thái và cập nhật `resolvedAt` trong `TicketService` (theo thông tin tôi cung cấp). | Tôi áp dụng các sửa đổi phù hợp đặc tả. | Tôi giữ bằng chứng đối chiếu commit và API trong báo cáo cũ; Codex trực tiếp đọc code hiện tại và chạy ba test hồi quy B1–B3 thành công. |
| 5 | Tôi nhờ ChatGPT hướng dẫn lệnh kiểm chứng. | ChatGPT hướng dẫn chạy test và đóng gói Spring Boot (theo thông tin tôi cung cấp). | Tôi giữ các lệnh Gradle và yêu cầu không sửa `TuKiemTraTest.java`. | Báo cáo Mục 4.1 ghi test và `bootJar --rerun-tasks` thành công. Ở Mục 4.2, Codex trực tiếp chạy `test --rerun-tasks` và `bootJar`: đều BUILD SUCCESSFUL. |
| 6 | Tôi nhờ ChatGPT hướng dẫn triển khai Assign của Mục 4.2. | ChatGPT hướng dẫn triển khai phân công theo đặc tả tôi đưa ra; chưa kèm hội thoại gốc để đối chiếu chi tiết. | Tôi hoàn thành API và giữ yêu cầu chuyển trạng thái, chuẩn hóa email, validation và mã lỗi. | Codex trực tiếp chạy 12 ca Assign: PASS, gồm đọc lại CSDL sau thành công và kiểm tra không đổi dữ liệu khi thất bại. |
| 7 | Tôi nhờ ChatGPT hướng dẫn triển khai SLA. | ChatGPT hướng dẫn triển khai API SLA theo đặc tả; thông tin sử dụng này do tôi cung cấp. | Tôi giữ bốn ngưỡng SLA, phép làm tròn xuống, điều kiện `>` và thứ tự khi bằng độ trễ. | Codex trực tiếp chạy 8 ca SLA: PASS, có cố định thời gian để kiểm tra biên và thứ tự. |
| 8 | Tôi nhờ ChatGPT hướng dẫn triển khai Stats. | ChatGPT hướng dẫn triển khai thống kê ticket; chưa kèm hội thoại gốc để đối chiếu chi tiết. | Tôi giữ yêu cầu đếm từ CSDL và luôn đủ khóa, kể cả giá trị 0. | Codex trực tiếp chạy 2 ca Stats: PASS, kiểm tra CSDL rỗng và thay đổi thống kê sau phân công/xóa. |
| 9 | Tôi giao Codex review ba API và viết test tự động, chỉ sửa file test. | Codex tạo `src/test/java/vn/rikkei/helpdesk/TicketFeatureTest.java` với JUnit 5, `@SpringBootTest`, `@AutoConfigureMockMvc`; có thêm hồi quy B1–B3. | Tôi giữ bộ test dùng H2 riêng, dọn dữ liệu giữa các ca, không gọi LLM hoặc dùng API key thật, không thêm dependency. | Codex trực tiếp chạy: 25 ca mới và 2 ca có sẵn, tổng 27 PASS, 0 FAIL, 0 bỏ qua; `bootJar` thành công. Codex chưa phát hiện lỗi trái đặc tả trong phạm vi đã kiểm tra. |

## 2. Lỗi đã sửa (Mục 4.1)

| Lỗi | Nguyên nhân (tệp, dòng) | Cách sửa | Test chứng minh |
|---|---|---|---|
| B1 | `src/main/java/vn/rikkei/helpdesk/ticket/TicketService.java:38` (dòng trong mã ban đầu): sort dùng `createdAt` tăng dần rồi `id` tăng dần. | Dùng `createdAt` giảm dần và `id` giảm dần làm khóa phụ. | API GET danh sách trả mẫu theo thứ tự ID 4, 2, 1, 3; tạo hai ticket cùng giây cho kết quả cùng `createdAt` và ID mới hơn đứng trước (6, 5). |
| B2 | `src/main/java/vn/rikkei/helpdesk/ticket/TicketService.java:22` (dòng trong mã ban đầu): danh sách chuyển tiếp của `OPEN` có cả `IN_PROGRESS` và `CLOSED`. | Bỏ `CLOSED` khỏi các trạng thái đích của `OPEN`; giữ các chuyển tiếp khác. | API PATCH `OPEN -> CLOSED` trả 409 và ticket vẫn `OPEN`; `OPEN -> IN_PROGRESS -> RESOLVED` thành công. |
| B3 | `src/main/java/vn/rikkei/helpdesk/ticket/TicketService.java:65-66` (dòng trong mã ban đầu): `resolvedAt` được đặt lúc chuyển sang `CLOSED`, không phải `RESOLVED`. | Đặt thời điểm khi chuyển sang `RESOLVED`; đặt null khi chuyển sang `IN_PROGRESS`; không cập nhật trường này khi sang `CLOSED`. | API xác nhận `RESOLVED` có thời điểm; chuyển tiếp sang `CLOSED` giữ đúng thời điểm đó; `RESOLVED -> IN_PROGRESS` xóa về null. |

Bằng chứng giữ từ báo cáo Mục 4.1: `.\gradlew.bat test --rerun-tasks` và `.\gradlew.bat bootJar --rerun-tasks` đều thành công; API được kiểm tra trên ứng dụng chạy với H2 trong bộ nhớ, dữ liệu thử nghiệm không được lưu vào mã nguồn. Đây là nội dung báo cáo trước, không phải lần chạy lại ở bước cập nhật tài liệu này. `TuKiemTraTest.java` có hai test GET và được giữ nguyên. Sau Mục 4.2, ba test hồi quy riêng cho B1–B3 đã được bổ sung trong `TicketFeatureTest.java` và do Codex trực tiếp chạy thành công.

Báo cáo Mục 4.1 còn ghi nhận tình huống thử `CLOSED -> IN_PROGRESS` bị từ chối, đúng vì CLOSED không có chuyển tiếp hợp lệ; kiểm tra lại bằng `RESOLVED -> IN_PROGRESS` thì `resolvedAt` được xóa. Tôi giữ ghi chú này như bằng chứng điều chỉnh tình huống kiểm thử trong báo cáo trước, không coi đó là một lần ChatGPT gợi ý sai.

## 3. Tính năng mới và kết quả kiểm chứng (Mục 4.2)

### Bằng chứng tôi trực tiếp kiểm tra trên PowerShell

Các kết quả dưới đây do tôi thực hiện và cung cấp để cập nhật báo cáo; Codex không chạy lại những request PowerShell này:

| Thao tác | Kết quả tôi quan sát |
|---|---|
| Assign ticket ID 1 với `CS5@HELPDESK.VN` | Thành công, `status = IN_PROGRESS`, `assignee = cs5@helpdesk.vn`. |
| Đổi assignee thành `cs6@helpdesk.vn` | Thành công, giữ trạng thái IN_PROGRESS. |
| Assign với email `abc` | HTTP 400. |
| Assign ticket ID 99999 không tồn tại | HTTP 404. |
| Assign ticket đã RESOLVED | HTTP 409. |
| GET `/api/tickets/sla-breaches` | HTTP 200; ID 1: HIGH, `hoursOpen = 30`, `slaHours = 24`; sau đó ID 2: URGENT, `hoursOpen = 6`, `slaHours = 4`. Độ trễ 6 rồi 2 giờ, đúng thứ tự. |
| GET `/api/tickets/stats` | HTTP 200; `total = 4`; OPEN = 2, IN_PROGRESS = 1, RESOLVED = 1, CLOSED = 0; `byPriority` đủ bốn khóa và mỗi khóa bằng 1. |

Các HTTP 400/404/409 ở bảng này là bằng chứng tôi cung cấp về mã trạng thái; bằng chứng về mã lỗi JSON chi tiết đến từ test Codex chạy ở bảng tiêu chí bên dưới.

### Đối chiếu tiêu chí AI-F1 đến AI-F7

Tôi dùng đúng định nghĩa bảy tiêu chí tầng Fresher tại Mục 5.1 của đề Applied AI – Đề số 03 đã cung cấp. Tên test trong bảng thuộc `src/test/java/vn/rikkei/helpdesk/TicketFeatureTest.java`. Kết quả tự động là do Codex trực tiếp kiểm chứng.

| Mã | Tiêu chí | Bằng chứng và nguồn kiểm chứng | Kết quả |
|---|---|---|---|
| AI-F1 | Phân công: OPEN chuyển IN_PROGRESS, đổi người phụ trách, lưu email chữ thường | Tôi kiểm tra PowerShell như trên. Codex chạy `assignNormalizesEmailAndCommitsToDatabase` với OPEN và IN_PROGRESS, kiểm tra response và đọc lại CSDL qua giao dịch mới để xác nhận đã lưu. | PASS — 2 ca tự động. |
| AI-F2 | Phân công: các lỗi 400, 404, 409 INVALID_STATE đúng mã | Tôi quan sát HTTP 400/404/409 trên PowerShell. Codex chạy `invalidAssigneeReturnsValidationAndDoesNotMutate` (7 ca email thiếu/null/rỗng/khoảng trắng/sai định dạng), `assignMissingTicketReturnsNotFound` (1 ca), `assignFinishedTicketReturnsConflictAndPreservesData` (RESOLVED và CLOSED, 2 ca); xác nhận lần lượt VALIDATION_FAILED, NOT_FOUND, INVALID_STATE và dữ liệu không bị thay đổi. | PASS — 10 ca tự động. |
| AI-F3 | SLA: đúng tập yêu cầu trễ và thứ tự | Tôi quan sát ID 1 rồi ID 2 với độ trễ 6 rồi 2 giờ. Codex chạy `slaThresholdAndFlooringForEveryPriority` (4 mức), `slaSortsByExcessHoursThenAscendingId`, `slaExcludesFinishedTickets` (RESOLVED/CLOSED) và `slaEmptyDatabaseReturnsEmptyArray`; kiểm tra chỉ OPEN/IN_PROGRESS, biên `hoursOpen > slaHours`, sắp xếp độ trễ giảm dần rồi ID tăng dần. | PASS — 8 ca SLA tự động, dùng chung bằng chứng với AI-F4. |
| AI-F4 | SLA: hoursOpen, slaHours, priority, subject của từng phần tử đúng | Codex chạy `slaThresholdAndFlooringForEveryPriority` với URGENT = 4, HIGH = 24, MEDIUM = 72, LOW = 168; kiểm tra hoursOpen làm tròn xuống, priority và slaHours của các phần tử, subject của ticket đại diện mỗi mức; kiểm tra thêm status, createdAt và response đủ 7 trường. | PASS trong các dữ liệu test; chưa kiểm tra subject của mọi phần tử trong mọi bộ dữ liệu. |
| AI-F5 | Thống kê: total, byStatus, byPriority đúng, đủ khoá | Tôi kiểm tra mẫu 4 ticket trên PowerShell. Codex chạy `statsEmptyDatabaseIncludesAllZeroKeys` và `statsCountsDatabaseAndReflectsAssignmentAndDeletion`: so sánh đúng toàn bộ hai map, có khóa bằng 0, xác nhận thay đổi sau phân công và xóa. | PASS — 2 ca tự động. |
| AI-F6 | Tự viết từ 3 test trở lên (ngoài TuKiemTraTest), tất cả chạy xanh | Tôi giao Codex viết bộ test hỗ trợ bài làm, không sửa `TuKiemTraTest.java`. File mới có 13 phương thức test, mở rộng thành 25 ca khi chạy tham số hóa; Codex trực tiếp chạy tất cả xanh. Tôi khai báo rõ nguồn sinh test là Codex để người chấm đánh giá yêu cầu “tự viết”. | Đạt số lượng và chạy xanh; phần “tự viết” cần được đánh giá theo quy định sử dụng AI của đề. |
| AI-F7 | Có test cho tính năng mới của Mục 4.2 | Codex chạy 12 ca Assign, 8 ca SLA, 2 ca Stats; ngoài ra có 3 ca hồi quy B1–B3. | PASS — có 22 ca cho tính năng mới. |

### Kết quả test, build và giới hạn review

| Hạng mục | Kết quả Codex trực tiếp kiểm chứng ở phiên review Mục 4.2 |
|---|---|
| `.\gradlew.bat test --rerun-tasks` | BUILD SUCCESSFUL; tổng 27 PASS, 0 FAIL, 0 SKIPPED, 0 lỗi thực thi. |
| `TicketFeatureTest` | 25 ca PASS: Assign 12, SLA 8, Stats 2, hồi quy B1–B3 3. |
| `TuKiemTraTest` | 2 ca PASS; không sửa file. |
| `.\gradlew.bat bootJar` | BUILD SUCCESSFUL; tạo `build/libs/helpdesk.jar`. |
| Dependency và dịch vụ bên ngoài | Không thêm dependency; không gọi LLM thật, không dùng API key thật. |

Tôi lưu bằng chứng chạy test tại `build/test-results/test/TEST-vn.rikkei.helpdesk.TicketFeatureTest.xml`, `build/test-results/test/TEST-vn.rikkei.helpdesk.TuKiemTraTest.xml` và báo cáo HTML `build/reports/tests/test/index.html` trong workspace sau khi build. Đây là kết quả Codex đã chạy, không phải lệnh được chạy lại khi chỉ cập nhật `bai_lam.md`.

Codex review code và chưa phát hiện lỗi nghiệp vụ trái đặc tả trong phạm vi đã kiểm chứng; không sửa production code trong phiên review/test. Tôi ghi nhận rủi ro hiệu năng: Stats dùng `findAll()` tải toàn bộ ticket để đếm; SLA tải các ticket OPEN/IN_PROGRESS rồi tính và sắp xếp trong bộ nhớ. Đây là vấn đề ngoài phạm vi yêu cầu hiện tại, chưa kiểm thử tải lớn.

### Các commit tôi đã push

Danh sách dưới đây do tôi cung cấp là đã push thành công; Codex không xác minh trạng thái remote trong lần cập nhật tài liệu này:

| Commit | Nội dung |
|---|---|
| `4f8ca43` | feat: implement ticket assignment with state validation |
| `829001d` | feat: implement SLA breach detection and sorting |
| `771376f` | feat: implement ticket statistics by status and priority |
| `4707363` | test: cover ticket assignment SLA and statistics |

## 4. Tính năng AI POST /api/ai/triage (Mục 4.3)

### Prompt hệ thống bạn dùng (dán nguyên văn)

### Bạn xử lý thế nào khi mô hình trả sai định dạng, bịa dữ liệu, hoặc dịch vụ lỗi

### Một lần AI (trợ lý lập trình) gợi ý sai và bạn phát hiện ra
