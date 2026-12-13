# BẢNG PHÂN CÔNG, KỊCH BẢN THUYẾT TRÌNH DEMO & BỘ CÂU HỎI VẤN ĐÁP

**Đề tài:** Xây dựng Website Đặt lịch khám thú cưng – **Cún Cưng**  
**Học phần:** Phát triển ứng dụng với J2EE (Spring Boot) – Trường Đại học Công nghệ TP.HCM (HUTECH)  
**Giảng viên hướng dẫn:** Trịnh Đồng Thạch Trúc  
**Mã nguồn GitHub:** https://github.com/Tino1505/j2ee-dat-lich-thu-y  
**Thời lượng thuyết trình & demo dự kiến:** 13 – 15 phút (4 thành viên, mỗi người 3 – 4 phút)

---

## PHẦN 1. BẢNG PHÂN CÔNG NHIỆM VỤ TÌM HIỂU SOURCE CODE & DEMO

| STT | Thành viên (MSSV) | Vai trò & Khối phụ trách | File source code cần đọc hiểu kỹ | Chức năng & màn hình trực tiếp demo | Thời lượng |
|---:|---|---|---|---|---:|
| 1 | **Bùi Thành Đạt** (`2410060219`) | **Nhóm trưởng** – Tổng quan, Kiến trúc Modular Monolith, Bảo mật & Phân quyền (`identity`, `platform`) | `pom.xml`, `SecurityConfig.java`, `RoleBasedSuccessHandler.java`, `RequestThrottle.java`, `AuthController.java`, `AuthService.java`, `GlobalExceptionHandler.java`, `ArchitectureTest.java` | Trang chủ (`/`), Đăng ký/Đăng nhập (`/login`), thử truy cập trái quyền `/admin/dashboard` bằng tài khoản khách để chứng minh RBAC chặn lỗi `403` | ~3 phút |
| 2 | **Đoàn Tuấn Minh** (`2410060257`) | **Phân hệ Khách hàng & Đặt lịch trọng tâm** (`customer`, `scheduling`) | `MyPetController.java`, `PetService.java`, `BookingController.java`, `PublicBookingController.java`, `BookingApiController.java`, `AvailabilityService.java`, `AppointmentService.java`, `ResourceCapacityPolicy.java`, `booking-customer.js` | Quản lý thú cưng (`/customer/pets`), Đặt lịch khám (`/customer/booking`), **demo trực tiếp chống trùng lịch bác sĩ (đặt 08:30 → reload thấy ô 08:30 gạch đỏ vô hiệu hóa, chỉ chọn được ô trống)**, Đổi lịch / Hủy lịch (`/customer/appointments`) | ~4 phút |
| 3 | **Nguyễn Xuân Minh Vũ** (`2410060233`) | **Phân hệ Bác sĩ, Hồ sơ bệnh án & Cơ sở dữ liệu** (`clinical`, `database`, `flyway`) | `DoctorScheduleController.java`, `DoctorAppointmentController.java`, `MedicalRecordController.java`, `MedicalRecordService.java`, `MedicalRecord.java`, `MedicalRecordRevision.java`, `01-schema.sql`, `V1__..V3__*.sql` | Giới thiệu ERD 26 bảng & Flyway V1–V3; đăng nhập Bác sĩ (`bs.minh@cuncung.vn`), xem ca trực & lịch nghỉ (`/doctor/schedule`), tiếp nhận → bắt đầu khám → lưu nháp → **chốt bệnh án** (tự cập nhật cân nặng thú cưng) → mở điều chỉnh có lý do | ~3.5 phút |
| 4 | **Bùi Đức Hoàn** (`2410060261`) | **Quản trị điều phối, Thu chi, Cửa hàng & Kiểm thử** (`operations`, `billing`, `reporting`, `commerce`, `test`) | `OperationsController.java`, `ClinicBillingService.java`, `AdminReportController.java`, `OrderService.java`, `AuditService.java`, `ConcurrentBookingTest.java`, `SecurityAccessTest.java`, `RescheduleRollbackTest.java` | Đăng nhập Quản trị (`admin@cuncung.vn`), Bàn điều phối (`/admin/operations`), ghi nhận **Thu tiền (`ClinicReceipt`) & Hoàn tiền**, Báo cáo thu – chi (`/admin/reports`), Lịch sử hoạt động (`AuditEvent`), và chạy lệnh `.\mvnw.cmd test` chứng minh **99/99 test PASS** | ~3.5 phút |

---

## PHẦN 2. KỊCH BẢN THUYẾT TRÌNH & DEMO CHI TIẾT (SCRIPT NÓI TỪNG NGƯỜI)

> **Chuẩn bị trước giờ bảo vệ (5 phút):**
> 1. Khởi chạy sẵn ứng dụng tại thư mục dự án bằng lệnh `.\mvnw.cmd spring-boot:run` và kiểm tra `http://localhost:8080` hoạt động mượt.
> 2. Mở sẵn 1 tab trình duyệt ở `http://localhost:8080` và 1 cửa sổ PowerShell sẵn sàng chạy `.\mvnw.cmd test`.
> 3. Tài khoản demo cục bộ (profile `demo`):
>    - Khách hàng: `khach1@cuncung.vn` / `Test@123`
>    - Bác sĩ: `bs.minh@cuncung.vn` / `Test@123`
>    - Quản trị: `admin@cuncung.vn` / `Test@123`

---

### NGƯỜI 1: BÙI THÀNH ĐẠT (`2410060219`) – Mở đầu, Kiến trúc & Bảo mật (~3 phút)

- **Thao tác màn hình:** Mở trang chủ `http://localhost:8080`.
- **Lời nói:**
  > “Em chào thầy Trịnh Đồng Thạch Trúc. Em là Bùi Thành Đạt, đại diện nhóm 4 sinh viên gồm Đạt, Tuấn Minh, Minh Vũ và Đức Hoàn trình bày đồ án học phần Phát triển ứng dụng với J2EE: **Xây dựng Website Đặt lịch khám thú cưng – Cún Cưng**.
  >
  > Bài toán nhóm giải quyết là số hóa quy trình đặt lịch khám thú y và Spa Grooming, loại bỏ tình trạng trùng lịch bác sĩ, quá tải khu Spa và thất lạc hồ sơ bệnh án.
  >
  > Về công nghệ, hệ thống sử dụng **Java 21, Spring Boot 3.5.16, Spring MVC, Thymeleaf, Bootstrap 5, Spring Security 6, Spring Data JPA/Hibernate, SQL Server kết hợp Flyway V1–V3** và **H2** cho chế độ chạy demo/kiểm thử. Kiến trúc được tổ chức theo mô hình **Modular Monolith gồm 10 module nghiệp vụ và 4 tầng** (Presentation – Application – Domain – Infrastructure), có thư viện **ArchUnit** kiểm tra tự động ranh giới tầng để đảm bảo Controller không chứa `@Transactional` hay gọi JPA trực tiếp.”
- **Thao tác màn hình:** Bấm nút **Đăng nhập**, đăng nhập tài khoản khách `khach1@cuncung.vn` / `Test@123`. Sau đó gõ trực tiếp lên thanh địa chỉ `http://localhost:8080/admin/dashboard` → hiện trang từ chối truy cập `403`.
- **Lời nói:**
  > “Về bảo mật, `SecurityConfig` mã hóa mật khẩu bằng **BCrypt độ mạnh 10**, bật chống **CSRF**, giới hạn tần suất yêu cầu qua `RequestThrottle` và phân quyền **RBAC 3 vai trò**. Như thầy thấy, khi tài khoản Khách hàng cố truy cập `/admin/dashboard`, hệ thống lập tức chặn và trả về lỗi `403`. Tiếp theo, bạn **Đoàn Tuấn Minh** sẽ demo phần trọng tâm là Quản lý thú cưng và Đặt lịch khám chống trùng lịch bác sĩ.”

---

### NGƯỜI 2: ĐOÀN TUẤN MINH (`2410060257`) – Thú cưng & Đặt lịch chống trùng lịch bác sĩ (~4 phút)

- **Thao tác màn hình:** Vào **Thú cưng của tôi** (`/customer/pets`) → chỉ nhanh thú cưng `Milo`, nhấn **Đặt lịch khám / Spa** (`/customer/booking`).
- **Lời nói:**
  > “Em chào thầy, em là Đoàn Tuấn Minh. Em xin trình bày phân hệ Khách hàng và nghiệp vụ cốt lõi nhất của đề tài là **Đặt lịch khám thú cưng**.
  >
  > Tại mục Quản lý thú cưng, khách hàng có thể thêm, sửa cân nặng, tải ảnh (được giải mã chuẩn hóa PNG tối đa 5 MB để chống upload file thực thi) và xóa mềm để không làm mất bệnh án cũ.
  >
  > Chuyển sang màn hình **Đặt lịch khám**: giao diện chia hai loại hình là **Dịch vụ Spa** và **Khám bệnh**. Khi em chọn **Khám bệnh**, chọn **BS. Nguyễn Hoàng Minh**, dịch vụ **Khám sức khỏe tổng quát (30 phút – 150.000đ)** và chọn **Ngày mai**, tệp `booking-customer.js` gọi REST API `/api/v1/availability/slots` để `AvailabilityService` tính toán và trả về các khung giờ trống theo ca trực và lịch nghỉ của bác sĩ.”
- **Thao tác màn hình:**
  1. Chọn khung giờ **`08:30`**, chọn thú cưng **`Milo`**, nhấn **XÁC NHẬN ĐẶT LỊCH** → chuyển sang trang Xác nhận đặt lịch thành công (`/customer/booking-success/{id}`).
  2. Bấm quay lại `/customer/booking`, chọn lại đúng **BS. Nguyễn Hoàng Minh** và **Ngày mai** → chỉ rõ **ô `08:30` hiện gạch ngang màu đỏ (“Đã đặt”, bị vô hiệu hóa không bấm được)**, số lượng giảm còn **23 khung giờ trống**, chỉ bấm chọn được các ô trống như **`09:00`**.
- **Lời nói:**
  > “Ở đây em nhấn mạnh yêu cầu **“Không trùng lịch bác sĩ; chỉ cho đặt lịch còn trống”**. Sau khi em vừa đặt khung `08:30`, khi mở lại trang đặt lịch của đúng bác sĩ đó, thầy có thể thấy ô **`08:30` đã tự động gạch ngang màu đỏ và bị vô hiệu hóa**, chỉ cho phép chọn các khung giờ còn trống như `09:00`.
  >
  > Đặc biệt, hệ thống không chỉ chặn ở giao diện mà còn bảo vệ ở tầng Backend trong `AppointmentService`: khi giao dịch ghi diễn ra, hệ thống **khóa bi quan (`findByIdForUpdate`) theo thứ tự cố định Bác sĩ (hoặc khu Spa) → Thú cưng**, rồi kiểm tra lại trùng lịch bác sĩ và trùng lịch thú cưng. Nếu hai người cùng bấm đặt `08:30` cùng một lúc, chỉ 1 người thành công, người còn lại nhận `BookingConflictException` (HTTP 409) và rollback giao dịch. Ngoài ra, với dịch vụ Spa, `ResourceCapacityPolicy` dùng thuật toán quét mốc thời gian (`TreeMap`) để tính đỉnh công suất đồng thời theo số chỗ của khu Spa.
  >
  > Tại trang **Lịch hẹn của tôi**, khách cũng có thể đổi lịch (nếu khung giờ mới lỗi thì rollback giữ nguyên lịch cũ) hoặc hủy lịch trước giờ hẹn. Tiếp theo, bạn **Nguyễn Xuân Minh Vũ** sẽ trình bày cơ sở dữ liệu và luồng khám bệnh của Bác sĩ.”

---

### NGƯỜI 3: NGUYỄN XUÂN MINH VŨ (`2410060233`) – CSDL 26 bảng, Bác sĩ & Bệnh án (~3.5 phút)

- **Thao tác màn hình:** Đăng xuất khách hàng → Đăng nhập tài khoản Bác sĩ (`bs.minh@cuncung.vn` / `Test@123`). Mở `/doctor/schedule` rồi sang `/doctor/operations`.
- **Lời nói:**
  > “Em chào thầy, em là Nguyễn Xuân Minh Vũ. Về cơ sở dữ liệu, hệ thống thiết kế **26 bảng quan hệ trên SQL Server**, quản lý tiến hóa phiên bản bằng **Flyway** qua 3 tệp `V1`, `V2`, `V3` — trong đó có đầy đủ khóa ngoại, ràng buộc `CHECK` (như `end_at > start_at`, `duration_minutes % 30 = 0`, lịch khám chỉ gắn `doctor_id` hoặc `resource_id`) và cột `version` cho khóa lạc quan.
  >
  > Khi đăng nhập bằng tài khoản **Bác sĩ Nguyễn Hoàng Minh**, tại mục **Lịch trực**, bác sĩ khai báo ca trực theo thứ trong tuần (`doctor_schedules`) và đăng ký lịch nghỉ (`doctor_time_offs`). Mọi thay đổi ở đây lập tức phản ánh lên API kiểm tra khung giờ trống của khách hàng.
  >
  > Tại **Bàn điều phối bác sĩ**, bác sĩ chỉ thấy các lịch được phân công cho mình và thao tác đúng theo máy trạng thái vòng đời lịch hẹn: **Chờ xác nhận → Đã xác nhận → Đã tiếp nhận (từ 30 phút trước giờ hẹn) → Đang khám (từ giờ hẹn) → Hoàn tất**.”
- **Thao tác màn hình:** Mở một lịch khám mẫu đang ở trạng thái khám / hoặc lịch đã chốt, trình bày phần lập bệnh án nháp, chốt bệnh án và tính năng mở bản điều chỉnh.
- **Lời nói:**
  > “Trong `MedicalRecordService`, bác sĩ có thể **lưu nháp** nhiều lần khi đang khám; khi nhấn **Chốt bệnh án**, hệ thống tự động chuyển lịch sang `COMPLETED` và tự động cập nhật **cân nặng mới nhất** vào hồ sơ thú cưng (nếu chưa có lần khám nào mới hơn đã chốt). Khách hàng chỉ xem được bệnh án sau khi đã chốt. Nếu bác sĩ cần sửa bệnh án đã chốt, hệ thống bắt buộc nhập lý do (10–255 ký tự) và tự động chụp lưu toàn bộ bản cũ vào bảng `medical_record_revisions` để đảm bảo tính minh bạch y khoa. Sau đây bạn **Bùi Đức Hoàn** sẽ trình bày phần Quản trị, Thu chi và Kiểm thử tự động.”

---

### NGƯỜI 4: BÙI ĐỨC HOÀN (`2410060261`) – Quản trị, Thu chi, Audit & Kiểm thử (~3.5 phút)

- **Thao tác màn hình:** Đăng xuất bác sĩ → Đăng nhập Quản trị viên (`admin@cuncung.vn` / `Test@123`). Mở `/admin/operations`, `/admin/reports`, `/admin/activity`.
- **Lời nói:**
  > “Em chào thầy, em là Bùi Đức Hoàn. Em phụ trách phân hệ Quản trị vận hành, Thu chi và Kiểm thử hệ thống.
  >
  > Tại **Bàn điều phối quản trị** (`/admin/operations`), nhân viên quầy quản lý tập trung các lịch chờ xác nhận, lịch sắp đến giờ, danh sách **nhắc tái khám** và thực hiện xác nhận liên hệ / cấp lại mật khẩu tại quầy cho khách vãng lai.
  >
  > Một điểm nghiệp vụ quan trọng là hệ thống **tách bạch giữa Hoàn tất dịch vụ và Thu tiền**: chỉ khi lịch hẹn đã `COMPLETED`, quản trị viên mới được bấm ghi nhận thu tiền qua `ClinicBillingService` để tạo 1 phiếu thu toàn phần (`clinic_receipts`) và chuyển `payment_status` sang `PAID`. Nếu hoàn tiền, bắt buộc ghi lý do và chỉ cho hoàn 1 lần. Nhờ vậy, trang **Báo cáo thu – chi** (`/admin/reports`) tổng hợp chính xác dòng tiền thực thu từ khám bệnh, đơn hàng cửa hàng trừ đi hoàn tiền và chi phí vận hành theo đúng ngày giao dịch. Mọi thao tác nhạy cảm đều được ghi vết tại **Lịch sử hoạt động** (`audit_events`).”
- **Thao tác màn hình:** Chuyển sang cửa sổ PowerShell, chạy lệnh `.\mvnw.cmd test` (hoặc hiển thị kết quả chạy `mvn test`) cho giảng viên xem **99/99 tests PASS**.
- **Lời nói:**
  > “Cuối cùng, nhóm đã xây dựng bộ **99 bài kiểm thử tự động JUnit 5** bao phủ từ bảo mật RBAC/CSRF (`SecurityAccessTest` – 41 test), đặt lịch đồng thời (`ConcurrentBookingTest`), rollback đổi lịch (`RescheduleRollbackTest`), hoàn kho đồng thời (`OrderCancellationConcurrencyTest`) đến kiểm soát kiến trúc (`ArchitectureTest`). Kết quả đạt **99/99 PASS**, 0 lỗi.
  >
  > Phần trình bày và demo của nhóm đến đây là kết thúc. Nhóm em rất mong nhận được góp ý và câu hỏi từ thầy ạ!”

---

## PHẦN 3. BỘ CÂU HỎI VẤN ĐÁP (Q&A) DỰ KIẾN TỪ GIẢNG VIÊN

### Câu 1: Làm sao hệ thống đảm bảo 2 khách hàng bấm đặt cùng một bác sĩ vào cùng khung giờ 08:30 tại cùng một thời điểm không bị trùng lịch?
- **Người trả lời chính:** Đoàn Tuấn Minh (hoặc Bùi Thành Đạt)
- **Trả lời mẫu:**
  > “Dạ thưa thầy, nhóm không chỉ ẩn khung giờ trên giao diện mà dùng **khóa bi quan (`LockModeType.PESSIMISTIC_WRITE`)** trong giao dịch `@Transactional` của `AppointmentService.createAppointmentInternal()`. Cụ thể, hệ thống gọi `doctorProfileRepository.findByIdForUpdate(doctorId)` rồi `petRepository.findByIdForUpdate(petId)` theo thứ tự khóa cố định để tránh deadlock. Giao dịch thứ hai phải chờ giao dịch thứ nhất commit xong; sau đó `validateDoctorAvailabilityUnderLock()` gọi `existsOverlappingDoctorAppointment()` phát hiện khung giờ đã có lịch và lập tức ném `BookingConflictException` (HTTP 409), rollback giao dịch thứ hai. Nhóm cũng đã viết `ConcurrentBookingTest` chạy 2 luồng song song để kiểm chứng cơ chế này.”

### Câu 2: Tại sao khi đổi lịch bác sĩ lại phải sắp xếp ID bác sĩ theo thứ tự tăng dần trước khi khóa?
- **Người trả lời chính:** Đoàn Tuấn Minh
- **Trả lời mẫu:**
  > “Dạ để **phòng chống deadlock** ạ. Trong `AppointmentService.rescheduleByCustomer()`, nếu luồng A đổi từ Bác sĩ 1 sang Bác sĩ 2, còn luồng B đồng thời đổi từ Bác sĩ 2 sang Bác sĩ 1, thì nếu khóa không theo thứ tự sẽ xảy ra khóa chéo (deadlock). Nhóm sắp xếp `Stream.of(oldDoctorId, newDoctorId).distinct().sorted()` rồi mới gọi `findByIdForUpdate()` nên hai luồng luôn khóa theo cùng một chiều tăng dần.”

### Câu 3: Với dịch vụ Spa Grooming không gắn bác sĩ cụ thể, hệ thống kiểm soát giới hạn chỗ như thế nào?
- **Người trả lời chính:** Đoàn Tuấn Minh
- **Trả lời mẫu:**
  > “Dạ mỗi dịch vụ Spa (`GROOMING`) được gắn với một `ServiceResource` có thuộc tính `capacity` (số chỗ phục vụ tối đa cùng lúc) và giờ mở/đóng cửa. Thay vì đếm tổng số lịch giao với cả khoảng (sẽ đếm thừa nếu 2 lịch nối tiếp nhau không chạy song song), lớp `ResourceCapacityPolicy` dùng thuật toán **quét mốc thời gian (Sweep-Line)** với `TreeMap<LocalDateTime, Integer>` cộng `+1` tại thời điểm bắt đầu và `-1` tại thời điểm kết thúc để tìm **đỉnh công suất đồng thời (peak)** trên khoảng `[start, end)`. Chỉ khi `capacity - peak >= 1` mới cho phép đặt.”

### Câu 4: Trong `application.properties`, nhóm cấu hình `spring.jpa.open-in-view=false` và `ddl-auto=validate` để làm gì?
- **Người trả lời chính:** Nguyễn Xuân Minh Vũ
- **Trả lời mẫu:**
  > “Dạ: (1) `open-in-view=false` tắt việc giữ phiên Hibernate mở đến tận tầng View Thymeleaf, giúp tránh rò rỉ kết nối database và ép buộc các Repository phải fetch đầy đủ dữ liệu cần thiết ngay trong tầng Service (như `findWithDetailsById`); (2) `ddl-auto=validate` buộc Hibernate chỉ kiểm tra Entity có khớp với schema thực tế do Flyway tạo ra hay không, tuyệt đối không tự động sửa bảng làm hỏng dữ liệu.”

### Câu 5: Tại sao nhóm dùng Flyway thay vì để Hibernate `ddl-auto=update` tạo bảng?
- **Người trả lời chính:** Nguyễn Xuân Minh Vũ
- **Trả lời mẫu:**
  > “Dạ `ddl-auto=update` của Hibernate không an toàn cho môi trường thực tế vì không kiểm soát được thứ tự thay đổi, không tạo được các ràng buộc `CHECK` phức tạp hay Filtered Unique Index của SQL Server (như `UX_users_single_admin` đảm bảo duy nhất 1 quản trị viên). Flyway giúp quản lý lịch sử thay đổi schema rõ ràng theo từng phiên bản `V1` → `V2` → `V3`.”

### Câu 6: Hệ thống xử lý trường hợp khách vãng lai (Guest) đặt lịch trùng số điện thoại/email với tài khoản đã có như thế nào?
- **Người trả lời chính:** Bùi Thành Đạt hoặc Đoàn Tuấn Minh
- **Trả lời mẫu:**
  > “Dạ trong `GuestBookingService.createGuestIdentity()`, hệ thống **chặn không cho khách chưa đăng nhập tự nhận hồ sơ hiện hữu** nếu số điện thoại hoặc email đã tồn tại trong bảng `users`, tránh lộ thông tin cá nhân của chủ tài khoản. Khách phải đăng nhập hoặc nhờ nhân viên tại quầy xác nhận liên hệ và cấp lại đăng nhập (`AccountAccessService`). Ngoài ra, trang xác nhận đặt lịch của khách vãng lai chỉ xem được trong đúng `HttpSession` đã tạo lịch (`SESSION_GUEST_BOOKING_IDS`).”

### Câu 7: Tại sao nhóm lại tách bước "Hoàn tất khám" (`COMPLETED`) và bước "Thu tiền" (`PAID`) thành hai thao tác riêng?
- **Người trả lời chính:** Bùi Đức Hoàn
- **Trả lời mẫu:**
  > “Dạ vì trong thực tế phòng khám, bác sĩ là người kết thúc khám và chốt bệnh án (chuyển lịch sang `COMPLETED`), còn nhân viên thu ngân/quản trị tại quầy mới là người thu tiền thực tế (`ClinicBillingService.collect()` tạo `ClinicReceipt`). Tách hai trạng thái giúp không bị ghi nhận nhầm doanh thu khi khách chưa thanh toán, đồng thời ghi nhận chính xác ngày thu tiền (`paid_at`) và ngày hoàn tiền (`refunded_at`) lên báo cáo thu chi.”

### Câu 8: ArchUnit trong dự án dùng để kiểm tra điều gì?
- **Người trả lời chính:** Bùi Thành Đạt
- **Trả lời mẫu:**
  > “Dạ trong `ArchitectureTest.java`, nhóm viết 3 quy tắc kiến trúc chạy tự động trong `mvn test`: (1) tầng `domain` không được phụ thuộc vào `application`, `presentation` hay `infrastructure`; (2) tầng `application` không được phụ thuộc vào `presentation`; và (3) tầng `presentation` (Controller) không được dùng trực tiếp `jakarta.persistence` hay `@Transactional` để đảm bảo ranh giới giao dịch luôn nằm ở tầng Service.”

### Câu 9: Khi bác sĩ chốt bệnh án, nếu sửa lại bệnh án của một lần khám cũ trong quá khứ thì cân nặng của thú cưng có bị ghi đè sai không?
- **Người trả lời chính:** Nguyễn Xuân Minh Vũ
- **Trả lời mẫu:**
  > “Dạ không ạ. Trong `MedicalRecordService.finalizeByDoctor()`, trước khi cập nhật `pet.setWeightKg()`, hệ thống kiểm tra biến `hasNewer` xem thú cưng có bệnh án nào đã chốt với thời điểm khám `startAt` mới hơn và có ghi cân nặng hay không. Chỉ khi đây là lần khám mới nhất thì mới cập nhật cân nặng hiện tại của thú cưng.”

### Câu 10: Hệ thống phòng chống các lỗ hổng bảo mật web phổ biến (XSS, CSRF, SQL Injection, Upload file độc hại) bằng cách nào?
- **Người trả lời chính:** Bùi Thành Đạt hoặc Bùi Đức Hoàn
- **Trả lời mẫu:**
  > “Dạ: (1) **XSS**: Thymeleaf dùng `th:text` tự động escape HTML (đã kiểm chứng bằng `xss-check.cjs` với tên khách chứa thẻ HTML); (2) **CSRF**: bật mặc định trong Spring Security cho mọi form POST/PATCH; (3) **SQL Injection**: dùng Spring Data JPA / JPQL có tham số hóa (parameter binding), không nối chuỗi SQL; (4) **Upload ảnh**: giới hạn 5 MB và 20 triệu pixel, giải mã ảnh và ghi lại dưới dạng PNG nên không thể lưu file thực thi hay SVG chứa mã độc.”

### Câu 11: Nếu thầy muốn triển khai ứng dụng này lên SQL Server thật thì cần làm những bước nào?
- **Người trả lời chính:** Bùi Đức Hoàn hoặc Nguyễn Xuân Minh Vũ
- **Trả lời mẫu:**
  > “Dạ chỉ cần tạo một database trống `CunCungDB` trên SQL Server, truyền thông tin kết nối qua biến môi trường (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`) theo `.env.example`, và chạy với `SPRING_PROFILES_ACTIVE=dev` (hoặc `prod` nếu có HTTPS). Flyway sẽ tự động chạy V1 → V2 → V3 tạo đủ 26 bảng mà không cần chạy script tay.”

### Câu 12: Nhóm thấy hệ thống hiện tại còn hạn chế gì và muốn nâng cấp gì tiếp theo?
- **Người trả lời chính:** Bùi Thành Đạt
- **Trả lời mẫu:**
  > “Dạ nhóm đánh giá thẳng thắn 3 hạn chế: chưa tích hợp cổng thanh toán trực tuyến và SMS/Email nhắc lịch tự động; hiện hỗ trợ 1 cơ sở phòng khám (chưa đa chi nhánh/quản lý lô thuốc); và `RequestThrottle` đang lưu trong bộ nhớ 1 tiến trình nên nếu scale nhiều server sẽ cần chuyển sang Redis. Đây cũng là 3 hướng phát triển ưu tiên tiếp theo của nhóm ạ.”
