# Báo cáo Review Source Code & Phân công Đồ án J2EE (4 Thành viên)

- **Học phần**: Phát triển Ứng dụng với J2EE (`COS141`) – HUTECH
- **Đề tài**: **Đặt lịch khám thú cưng (Thú y)** – *Cún Cưng Pet Care & Veterinary Booking System*
- **Phạm vi trọng tâm (IN SCOPE)**:
  - **5 đối tượng/chức năng cốt lõi**: **Chủ nuôi**, **Thú cưng**, **Bác sĩ**, **Lịch khám**, **Hồ sơ khám** *(kết hợp mở rộng Giỏ hàng & Đặt hàng đáp ứng đầy đủ nội dung Bài 7 giáo trình COS141)*.
  - **Nghiệp vụ bắt buộc**: **Không trùng lịch bác sĩ; chỉ cho đặt lịch còn trống**.
- **Nhóm thực hiện**: 4 thành viên (`TV1`, `TV2`, `TV3`, `TV4`).
- **Tài liệu đối chiếu**:
  - Giáo trình `[COS141] Phát triển Ứng dụng với J2EE.pdf` (Bài 1 → Bài 8)
  - Đề cương Seminar `De_cuong_seminar_10_nhom_J2EE_Spring_Boot_Buoi_3.docx` (10 chuyên đề)
  - Source code hiện tại: `2410060219-cun-cung` (Java 21 · Spring Boot 3.5.16 · SQL Server · Thymeleaf · Bootstrap 5)

---

## PHẦN 1: REVIEW SOURCE CODE, KIẾN TRÚC, BACKEND & FRONTEND

### 1.1. Tổng quan Cấu trúc Source Code hiện tại

Dự án được tổ chức theo **Layered Architecture (MVC chuẩn doanh nghiệp)** với mức độ hoàn thiện nền tảng rất tốt:

```text
src/main/java/com/cuncung/
├── config/            # 4 files: AppProperties, TimeConfig (Clock Bean), WebMvcConfig
├── controller/        # 35 MVC @Controller chia theo 4 cổng vai trò:
│   ├── publicsite/    #   Home, Auth, Catalog (Services/Products/Pets)
│   ├── customer/      #   Booking, MyPet, Profile, PhoneVerification, Cart, Checkout, MyOrder
│   ├── doctor/        #   Dashboard, Schedule, Appointment, Booking (đặt hộ), MedicalRecord, Profile
│   └── admin/         #   Dashboard, Doctor, Appointment, MedicalRecord, User, Order, Product...
├── dto/               # 14 files: request/ (11 DTO có Bean Validation) + response/ (TimeSlotView...)
├── entity/            # 25 JPA Entities + BaseEntity + 13 enums/ (ánh xạ 23 bảng SQL Server)
├── exception/         # GlobalExceptionHandler (@ControllerAdvice) + 5 custom exceptions
├── repository/        # 24 Spring Data JPA Repositories (có @EntityGraph & PESSIMISTIC_WRITE)
├── security/          # Spring Security 6: SecurityConfig, BCrypt(10), RoleBasedSuccessHandler, CurrentUser
├── service/           # 17 Services + sms/ (OTP) – xử lý nghiệp vụ & transaction
└── validation/        # Custom Bean Validation (@PhoneNumber, @PasswordMatches)

src/main/resources/
├── application.properties & application-dev.properties (ddl-auto=validate, open-in-view=false)
├── messages.properties (i18n tiếng Việt UTF-8)
├── static/            # css/style.css, js/app.js, images/
└── templates/         # layout/ (4 layout + fragments), public/, auth/, customer/, doctor/, admin/, error/

src/test/java/com/cuncung/
└── 10 lớp test (63/63 test PASS): Unit Test, SecurityAccessTest, BookingFlowIntegrationTest, ConcurrentBookingTest
```

---

### 1.2. Review Chi tiết Backend (BE)

#### A. Điểm mạnh nổi bật (Giữ nguyên & phát huy khi báo cáo)
1. **Nghiệp vụ chống trùng lịch bác sĩ cực kỳ chặt chẽ (`AppointmentService` + `AvailabilityService`)**:
   - Dùng **Pessimistic Locking (`PESSIMISTIC_WRITE`)** theo thứ tự cố định `(DoctorProfile / ServiceResource) → Pet` để chống **Double Booking** khi nhiều khách đặt cùng khung giờ và tránh **Deadlock**.
   - Kiểm tra đầy đủ 6 tầng điều kiện: khung giờ bội số 30 phút (`:00` / `:30`), đặt trước tối thiểu 30 phút & tối đa 30 ngày, bác sĩ còn nhận lịch & có ca trực (`DoctorSchedule`), không rơi vào lịch nghỉ (`DoctorTimeOff`), không trùng lịch bác sĩ, không trùng lịch của chính thú cưng.
   - Đã có **ConcurrentBookingTest** và **BookingFlowIntegrationTest** (63/63 PASS).
2. **Thiết kế JPA & Transaction chuẩn Production**:
   - Tắt `spring.jpa.open-in-view=false` (tránh N+1 query ẩn ở View), bật `ddl-auto=validate` kết hợp script SQL chuẩn hóa (`00` → `03`).
   - Sử dụng `@Transactional` cho các nghiệp vụ nhạy cảm: đặt lịch, lưu bệnh án (tự động chuyển `CONFIRMED → COMPLETED` và đồng bộ cân nặng `Pet.weightKg`), đặt hàng (trừ kho nguyên tử `decreaseStockIfAvailable` & hoàn kho khi hủy).
3. **Bảo mật Spring Security 6 bài bản**:
   - Phân quyền URL theo 3 vai trò (`ADMIN`, `DOCTOR`, `CUSTOMER`), mã hóa mật khẩu bằng `BCryptPasswordEncoder(10)`, kích hoạt `@EnableMethodSecurity`, điều hướng sau đăng nhập theo role (`RoleBasedSuccessHandler`), kiểm tra quyền sở hữu tài nguyên (IDOR protection → ném `AccessDeniedBusinessException` trả HTTP 403).
4. **State Machine rõ ràng cho trạng thái lịch hẹn**:
   - Không cho chuyển ngược trạng thái kết thúc (`COMPLETED`, `CANCELLED`, `NO_SHOW`) về trạng thái mở để tránh phá vỡ tính toàn vẹn lịch bác sĩ.

#### B. Các vấn đề & lỗ hổng cần cải thiện ở Backend (Action Items)

| Mức độ | Hạng mục | Thực trạng trong Source Code | Tác động & Hướng khắc phục |
|---|---|---|---|
| **Cao** | **Thiếu hoàn toàn RESTful API (`@RestController`)** | 35/35 Controller đều là `@Controller` trả View HTML; chưa có bất kỳ `@RestController` hay endpoint `/api/**` nào. | **Thiếu chuyên đề 4** (*Xây dựng RESTful API với Spring Boot*) trong đề cương. Cần tạo các `@RestController` phục vụ tải khung giờ trống động, tra cứu bác sĩ/dịch vụ và thao tác lịch hẹn dạng JSON. |
| **Cao** | **Thiếu Phân trang & Sắp xếp phía DB cho Lịch khám & Hồ sơ khám** | `BookingController.myAppointments()`, `DoctorAppointmentController.listAppointments()`, `AdminAppointmentController.listAppointments()` đang gọi `findAll...()` tải toàn bộ vào RAM rồi lọc bằng Java Stream. `Pageable` hiện chỉ dùng cho Product/Category/Order/User. | Chưa đạt chuẩn Bài 7.1 (*Phân biệt phân trang phía DB vs giao diện*) ngay trên đối tượng **Lịch khám** cốt lõi của đề tài. Cần bổ sung `Page<Appointment>` với `Pageable` + `Sort` tại `AppointmentRepository`. |
| **Trung bình** | **Vi phạm phân tầng MVC ở một số Controller** | `BookingController`, `DoctorAppointmentController`, `AdminAppointmentController` inject trực tiếp `Repository`. Đặc biệt `AdminDoctorController.createDoctor()` nhận 8 `@RequestParam` thô, không dùng DTO `@Valid`, đặt `@Transactional` và gọi `PasswordEncoder` + `UserRepository` ngay trong Controller. | Dễ bị giảng viên hỏi xoáy khi chấm kiến trúc MVC & Validation. Cần tạo `DoctorCreateRequest` DTO (`@Valid`) và đưa logic tạo bác sĩ vào `DoctorManagementService`. |
| **Trung bình** | **Chưa có `@RestControllerAdvice` cho API JSON** | `GlobalExceptionHandler` hiện chỉ trả về trang HTML (`error/404`, `error/403`, `error/500`). | Khi có `/api/**`, nếu lỗi validation hoặc trùng lịch (`409 Conflict`) sẽ trả HTML thay vì JSON. Cần tách `ApiExceptionHandler` (`@RestControllerAdvice`) trả chuẩn JSON `ApiErrorResponse`. |
| **Trung bình** | **Mất dữ liệu form khi đặt lịch gặp `BusinessException`** | `BookingController.submitBooking()` (dòng 99–105) redirect về `/customer/booking?serviceId=...&doctorId=...&bookingDate=...` nhưng **bỏ quên** `petId` và `customerNote`. | Khách hàng bị mất ghi chú triệu chứng và thú cưng đã chọn khi chẳng may bị trùng slot. Cần giữ lại bằng `RedirectAttributes` hoặc xử lý qua AJAX. |
| **Trung bình** | **Thiếu cấu hình Đóng gói & Triển khai Docker** | Chưa có `Dockerfile`, `docker-compose.yml` và hướng dẫn build/chạy `java -jar` với biến môi trường. | Cần thiết cho **Bài 8 / Chuyên đề 10** (*Kiểm thử và triển khai ứng dụng Spring Boot*). |

---

### 1.3. Review Chi tiết Frontend (FE) & Trải nghiệm Người dùng (UX)

#### A. Điểm mạnh nổi bật
- **Bố cục tách bạch 4 layout rõ ràng**: `layout/public.html`, `layout/customer.html`, `layout/doctor.html`, `layout/admin.html` kèm các fragment tái sử dụng (`alerts.html`, `ui-components.html`, `service-card.html`).
- **Trang đặt lịch (`customer/booking.html`) trực quan**: Có thanh quy trình 4 bước, thẻ chọn thú cưng trực quan, lưới khung giờ phân 4 màu trạng thái (`SELECTED`, `AVAILABLE`, `BOOKED`, `UNAVAILABLE`), và hộp tóm tắt xác nhận ở Bước 4.
- **Tích hợp `sec:authorize`** để ẩn/hiện nút bấm đúng vai trò và hỗ trợ `messages.properties` tiếng Việt đầy đủ.

#### B. Các điểm nghẽn UX cần điều chỉnh để thân thiện hơn với người dùng

| Trang / Luồng | Vấn đề UX hiện tại trong code | Giải pháp nâng cấp thân thiện hơn |
|---|---|---|
| **Đặt lịch khám** (`customer/booking.html`) | Khi đổi Dịch vụ / Bác sĩ / Ngày hẹn, thẻ `<select>` và `<input type="date">` gọi `onchange="this.form.submit()"` → **reload toàn bộ trang**, giật màn hình, nhảy về đầu trang và dễ mất ghi chú triệu chứng đang gõ. | Gọi **REST API `GET /api/v1/availability/slots`** bằng `fetch()` để cập nhật lưới khung giờ mượt mà không reload trang, kèm trạng thái Loading spinner. |
| **Đặt lịch khám** (`customer/booking.html`) | Thanh 4 bước ở đầu trang hiện đang **tĩnh** (chỉ tô xanh cứng Bước 1, không đổi trạng thái khi người dùng đã chọn xong Bước 2, 3, 4). | Cập nhật JS tự động đổi trạng thái `completed / active` cho từng bước 1 → 4 khi khách chọn xong, giúp khách biết mình đang ở bước nào. |
| **Đặt lịch khám** (`customer/booking.html`) | Người dùng phải nhìn đồng thời cả **Thẻ thú cưng + Dropdown thú cưng** và cả **Lưới ô giờ + Dropdown giờ** (trùng lặp UI, hơi rối mắt trên màn hình nhỏ). | Ẩn 2 dropdown kỹ thuật (`d-none`) hoặc chỉ giữ dạng input ẩn đồng bộ, để người dùng chỉ cần bấm trực quan vào **Thẻ thú cưng** và **Ô giờ màu xanh**. |
| **Lịch hẹn khách hàng** (`customer/appointments.html`) | Form hủy lịch đặt ô `<input placeholder="Lý do hủy">` + nút Hủy nằm ngang trực tiếp trong cột Thao tác của bảng → làm bảng rất chật và khó bấm trên mobile; chưa có ô tìm kiếm & phân trang. | Đưa thao tác Hủy lịch vào **Bootstrap Modal xác nhận** (có gợi ý nhanh lý do hủy: *Bận đột xuất*, *Đổi giờ khác*, *Thú cưng đã khỏe* + ô nhập tự do) và bổ sung thanh tìm kiếm/sắp xếp/phân trang. |
| **Cổng Bác sĩ** (`doctor/appointments.html`) | Bấm nút **Duyệt** ở trang danh sách sẽ redirect sang trang chi tiết (`/doctor/appointments/{id}`), gây bất tiện nếu bác sĩ muốn duyệt nhanh nhiều lịch liên tiếp. Chưa có phân trang & sắp xếp theo giờ khám. | Giữ bác sĩ ở lại trang danh sách (hoặc hỗ trợ duyệt nhanh 1-click kèm toast thông báo), thêm sắp xếp theo giờ tăng/giảm và phân trang. |
| **Quản lý Thú cưng** (`customer/pets.html`) | Cần kiểm tra trải nghiệm thêm/sửa nhanh thú cưng ngay từ luồng đặt lịch (nếu khách chưa có thú cưng hoặc muốn thêm bé mới). | Bổ sung nút quay lại đặt lịch ngay sau khi tạo thú cưng thành công (`?returnToBooking=true`) để không bị đứt mạch trải nghiệm. |
| **Quản trị Admin** (`admin/doctors.html`, `admin/appointments.html`) | Form thêm bác sĩ chưa hiển thị lỗi validation chi tiết từng trường (`is-invalid` + `invalid-feedback`); bảng lịch hẹn chưa phân trang; link mã bệnh án ở `admin/appointments.html` (dòng 153) đang trỏ chung về `/admin/medical-records` thay vì lọc/mở đúng bệnh án đó. | Áp dụng hiển thị lỗi từng trường chuẩn Bootstrap 5, bổ sung phân trang/sắp xếp và liên kết chính xác đến chi tiết hồ sơ khám. |

---

### 1.4. Đánh giá Đối chiếu với 10 Chuyên đề Giáo trình COS141

| STT | Chuyên đề trong Đề cương / Báo cáo | Mức độ hiện có trong Source Code | Việc cần bổ sung để đạt điểm tối đa |
|---|---|---|---|
| 1 | Spring Bean, Dependency Injection & Kiến trúc MVC | ✅ Đạt 90% | Dọn dẹp Controller gọi trực tiếp Repository, vẽ sơ đồ Request Flow chuẩn |
| 2 | Thiết kế giao diện với Thymeleaf & Bootstrap | ✅ Đạt 90% | Tinh gọn UX form đặt lịch, Modal hủy lịch, active stepper 4 bước |
| 3 | Spring Boot Validation & xử lý lỗi dữ liệu | ⚠️ Đạt 80% | Chuẩn hóa DTO + `@Valid` cho `AdminDoctorController`, thêm `ApiExceptionHandler` JSON |
| 4 | Spring Data JPA & xây dựng CRUD | ✅ Đạt 95% | Đầy đủ Entity, quan hệ `1-N`/`1-1`, `@EntityGraph`, CRUD Chủ nuôi/Thú cưng/Bác sĩ/Lịch/Bệnh án |
| 5 | **Xây dựng RESTful API với Spring Boot** | ❌ **Chưa có (0%)** | **Bắt buộc bổ sung** cụm `/api/v1/**` (`@RestController`) + tài liệu test Postman/Swagger hoặc curl |
| 6 | Spring Security – Đăng nhập & phân quyền | ✅ Đạt 95% | Bổ sung cấu hình bảo vệ `/api/**` (trả `401/403` JSON thay vì redirect HTML) |
| 7 | Tìm kiếm, sắp xếp & phân trang | ⚠️ Đạt 65% | Mới có ở Product/Order/User; **cần bổ sung cho Lịch khám & Hồ sơ khám** |
| 8 | Xây dựng chức năng giỏ hàng | ✅ Đạt 95% | Đã có `CartService` lưu DB (vượt chuẩn Session trong giáo trình, phân tích so sánh trong báo cáo) |
| 9 | Xây dựng chức năng đặt hàng | ✅ Đạt 95% | Đã có `OrderService` (`@Transactional`, trừ/hoàn kho, nhận tại shop & COD) |
| 10 | Kiểm thử & triển khai ứng dụng Spring Boot | ⚠️ Đạt 75% | Đã có 63 test PASS; **cần thêm test cho REST API + tạo `Dockerfile` & hướng dẫn build JAR** |

---

## PHẦN 2: BẢNG PHÂN CÔNG NHIỆM VỤ CHI TIẾT CHO 4 THÀNH VIÊN

Nguyên tắc chia việc: **Mỗi thành viên phụ trách trọn gói (BE + FE + Viết báo cáo + Slide/Demo) trên nhóm module độc lập** nhằm hạn chế tối đa xung đột Git (`merge conflict`), đảm bảo khi vấn đáp ai cũng nắm chắc cả code lẫn lý thuyết.

### 2.1. Bảng Phân công Tổng thể (4 Thành viên)

| Thành viên | Vai trò & Mảng nghiệp vụ phụ trách | Đầu việc Backend (BE) | Đầu việc Frontend (FE) | Chương Báo cáo phụ trách (Word/MD) | Phần Slide & Kịch bản Demo |
|---|---|---|---|---|---|
| **TV1** | **Kiến trúc lõi, Bảo mật, Chủ nuôi & Thú cưng** | • Chuẩn hóa kiến trúc MVC, tách logic khỏi Controller gọi trực tiếp Repository (`AdminDoctorController`, `MyPetController`).<br>• Tạo `DoctorCreateRequest` DTO (`@Valid`) + `DoctorManagementService`.<br>• Cập nhật `SecurityConfig` phân quyền chuẩn cho cả MVC và `/api/**` (trả `401/403` JSON cho API).<br>• Bổ sung `ApiExceptionHandler` (`@RestControllerAdvice`) xử lý lỗi Validation & Exception trả JSON.<br>• Hoàn thiện luồng Chủ nuôi (Đăng ký, OTP, Profile) & CRUD Thú cưng. | • Nâng cấp trang Hồ sơ Thú cưng (`customer/pets.html`, `pet-detail.html`): hỗ trợ thêm nhanh thú cưng rồi quay lại đúng trang đặt lịch (`returnToBooking`).<br>• Hiển thị lỗi Validation inline (`is-invalid`, `invalid-feedback`) đồng bộ trên form Đăng ký, Hồ sơ cá nhân, Thêm thú cưng & Thêm bác sĩ.<br>• Kiểm tra ẩn/hiện menu & nút theo `sec:authorize` cho cả 3 role. | **1.** Spring Bean, Dependency Injection & Kiến trúc MVC *(Bài 2–3)*<br>**2.** Spring Boot Validation & xử lý lỗi dữ liệu *(Bài 4)*<br>**3.** Spring Security – Đăng nhập & phân quyền *(Bài 6)* | • Slide Giới thiệu đề tài, Kiến trúc hệ thống, Security & Validation.<br>• **Demo**: Đăng nhập 3 role, test truy cập trái phép (`403`), đăng ký/xác thực OTP & CRUD Thú cưng (có test nhập sai dữ liệu). |
| **TV2** | **Đặt lịch khám cốt lõi & RESTful API chống trùng lịch** | • **Xây dựng cụm RESTful API (`@RestController`)**:<br>  - `GET /api/v1/availability/slots` (lấy danh sách khung giờ trống theo dịch vụ, bác sĩ, ngày)<br>  - `GET /api/v1/doctors` & `GET /api/v1/services`<br>  - `POST /api/v1/appointments` & `PATCH /api/v1/appointments/{id}/cancel`<br>• Chuẩn hóa `BookingController` gọi qua `BookingQueryService` (không inject Repository trực tiếp).<br>• Giữ lại `petId` & `customerNote` khi đặt lịch lỗi nghiệp vụ.<br>• Rà soát khóa bi quan `PESSIMISTIC_WRITE` chống trùng lịch bác sĩ. | • **Nâng cấp `customer/booking.html` dùng `fetch()` gọi REST API**: đổi Dịch vụ / Bác sĩ / Ngày cập nhật lưới khung giờ mượt mà **không reload trang**, có hiệu ứng loading.<br>• Tinh gọn UI: dùng Thẻ thú cưng & Lưới khung giờ trực quan (ẩn dropdown trùng lặp), làm **Stepper 4 bước động** đổi màu theo tiến độ.<br>• Nâng cấp `customer/appointments.html`: thay form hủy inline bằng **Modal Hủy lịch** có lý do gợi ý nhanh. | **4.** Thiết kế giao diện với Thymeleaf & Bootstrap *(Bài 3)*<br>**5.** Xây dựng RESTful API với Spring Boot *(Mở rộng Bài 2–3)* | • Slide Giao diện Thymeleaf/Bootstrap & Thiết kế RESTful API (JSON Request/Response).<br>• **Demo**: Khách hàng đặt lịch 4 bước mượt mà không reload trang; test REST API trên Postman/Browser (1 thành công + 1 lỗi trùng lịch `409`); hủy lịch mở lại slot trống. |
| **TV3** | **Bác sĩ, Ca trực/Nghỉ phép, Hồ sơ khám & Tìm kiếm/Phân trang** | • Nâng cấp **Tìm kiếm, Sắp xếp & Phân trang phía DB (`Pageable`, `Page<T>`, `Sort`)** cho `AppointmentRepository` & `MedicalRecordRepository` trên cả 3 cổng: Customer, Doctor, Admin.<br>• Xử lý giới hạn `size` hợp lệ & chống lỗi khi truyền `page` âm hoặc vượt `totalPages`.<br>• Chuẩn hóa luồng Bác sĩ: duyệt lịch nhanh (không bắt buộc nhảy trang), đặt lịch hộ khách gọi điện, quản lý ca trực & ngày nghỉ phép (`DoctorScheduleService`), lập Hồ sơ khám bệnh (`MedicalRecordService`). | • Thêm thanh **Phân trang (Pagination)**, **Sắp xếp cột (Sort ↑/↓)** và giữ nguyên bộ lọc/từ khóa khi chuyển trang cho:<br>  - `customer/appointments.html`<br>  - `doctor/appointments.html`<br>  - `admin/appointments.html`<br>  - `admin/medical-records.html`<br>• Nâng cấp `doctor/appointments.html`: nút **Duyệt nhanh** giữ nguyên vị trí danh sách, bổ sung badge đếm ca hôm nay.<br>• Sửa link mã bệnh án trên `admin/appointments.html` mở đúng chi tiết hồ sơ khám. | **6.** Spring Data JPA & xây dựng CRUD *(Bài 5)*<br>**7.** Tìm kiếm, sắp xếp & phân trang *(Bài 7.1)* | • Slide ERD 10 bảng cốt lõi, JPA Mapping & Kỹ thuật phân trang/sắp xếp phía DB.<br>• **Demo**: Bác sĩ khóa ca nghỉ phép (kiểm chứng slot bị khóa bên khách), duyệt lịch, lập Hồ sơ bệnh án (tự chuyển `COMPLETED` + cập nhật cân nặng bé), demo tìm kiếm + sắp xếp + chuyển trang giữ bộ lọc. |
| **TV4** | **Giỏ hàng, Đặt hàng (Mở rộng), Kiểm thử & Triển khai** | • Rà soát `CartService` (lưu DB 1-1 với User) & `OrderService` (`@Transactional`, trừ/hoàn kho nguyên tử, nhận tại shop khung 30p & giao COD).<br>• Bổ sung **Unit Test & Integration Test cho RESTful API** (`BookingApiControllerTest` với `MockMvc`: test 200 OK, 400 Validation Error, 409 Conflict trùng lịch, 401/403 Unauthorized).<br>• Đóng gói **Executable JAR** (`mvn clean package`) và viết **`Dockerfile` + `docker-compose.yml`**. | • Nâng cấp `admin/orders.html`: hiển thị rõ **Giờ hẹn đến shop nhận hàng** và **Tóm tắt danh sách món hàng** ngay trên bảng, thêm thẻ thống kê đơn nhận tại shop vs giao COD.<br>• Kiểm tra hiển thị badge số lượng giỏ hàng trên navbar & thông báo lỗi hết hàng thân thiện trên `customer/cart.html`, `checkout.html`.<br>• Rà soát toàn bộ giao diện responsive (desktop/mobile) & không còn link chết. | **8.** Xây dựng chức năng giỏ hàng *(Bài 7.2)*<br>**9.** Xây dựng chức năng đặt hàng *(Bài 7.3)*<br>**10.** Kiểm thử & triển khai ứng dụng Spring Boot *(Bài 8)* | • Slide Giỏ hàng, Đặt hàng (`@Transactional`), Kết quả Kiểm thử & Kiến trúc Triển khai JAR/Docker.<br>• **Demo**: Mua phụ kiện/thú cưng → chọn Hẹn đến shop nhận → Admin xác nhận; chạy `mvn test` pass 100% (nhấn mạnh `ConcurrentBookingTest`); chạy ứng dụng từ file `.jar` / Docker. |

> **Lưu ý về mục báo cáo**: Trong danh sách yêu cầu có 2 dòng *"Spring Data JPA và xây dựng CRUD"* bị lặp — đã được gộp thành **1 chương thống nhất do TV3 phụ trách** để báo cáo mạch lạc, không trùng lặp nội dung.

### 2.2. Trách nhiệm Chung về Slide & Kịch bản Thuyết trình (4 người nối tiếp)

- **Tổng thời lượng dự kiến**: 12–15 phút (hoặc rút gọn 8 phút cho buổi seminar).
- **Phân chia làm Slide**: Mỗi thành viên tự soạn 3–4 slide cho phần chuyên đề của mình theo 1 template thống nhất (màu chủ đạo xanh mint/trắng của thương hiệu *Cún Cưng*). **TV2** tổng hợp bố cục & hình ảnh UI, **TV4** kiểm tra kịch bản demo tổng thể và chuẩn bị bản chạy dự phòng (`.jar` đã build sẵn).

---

## PHẦN 3: DANH SÁCH CHI TIẾT TÍNH NĂNG CẦN ĐIỀU CHỈNH & EXPECT (ACCEPTANCE CRITERIA) CHO TỪNG THÀNH VIÊN

Mục tiêu của phần này là giúp từng thành viên **đọc là hiểu ngay mình cần sửa file nào, logic thế nào và kết quả mong đợi (Expect) ra sao** để sản phẩm vừa đạt chuẩn kỹ thuật J2EE vừa cực kỳ dễ dùng, thân thiện với người dùng cuối.

---

### 👤 THÀNH VIÊN 1 (TV1) – Kiến trúc MVC, Validation, Security, Chủ nuôi & Thú cưng

#### Task 1.1: Chuẩn hóa DTO + Validation & Tách Service cho Quản lý Bác sĩ
- **File liên quan**:
  - `src/main/java/com/cuncung/controller/admin/AdminDoctorController.java`
  - Tạo mới: `src/main/java/com/cuncung/dto/request/DoctorCreateRequest.java`
  - Tạo mới: `src/main/java/com/cuncung/service/DoctorManagementService.java`
  - `src/main/resources/templates/admin/doctors.html`
- **Cần điều chỉnh**:
  - Thay 8 `@RequestParam` ở `createDoctor()` bằng `@Valid @ModelAttribute("doctorForm") DoctorCreateRequest` + `BindingResult`.
  - Di chuyển toàn bộ logic kiểm tra trùng email/SĐT, mã hóa `BCrypt`, lưu `User` và `DoctorProfile` vào `DoctorManagementService` (`@Transactional`).
  - Trên `admin/doctors.html`, hiển thị lỗi validation màu đỏ ngay dưới từng ô nhập (`th:errors`, class `is-invalid`) và giữ lại dữ liệu đã nhập khi sai.
- **Expect chi tiết**:
  - Khi Admin bỏ trống Họ tên / nhập Email sai định dạng / SĐT sai chuẩn VN / mật khẩu < 6 ký tự → Form không bị trắng, hiện đúng thông báo lỗi tiếng Việt ngay dưới từng trường bị lỗi.
  - Khi nhập email hoặc SĐT đã tồn tại → Hiện thông báo rõ ràng, không tạo bản ghi rác trong DB.
  - `AdminDoctorController` không còn chứa `@Transactional` hay gọi `PasswordEncoder` trực tiếp.

#### Task 1.2: Hoàn thiện xử lý lỗi tập trung cho REST API (`ApiExceptionHandler`) & Security cho `/api/**`
- **File liên quan**:
  - Tạo mới: `src/main/java/com/cuncung/exception/ApiExceptionHandler.java` (`@RestControllerAdvice(basePackages = "com.cuncung.controller.api")`)
  - Tạo mới: `src/main/java/com/cuncung/dto/response/ApiErrorResponse.java`
  - `src/main/java/com/cuncung/security/SecurityConfig.java`
- **Cần điều chỉnh**:
  - Cấu hình `ApiExceptionHandler` trả JSON thống nhất `{ "status": 409, "error": "CONFLICT", "message": "...", "fieldErrors": {...}, "timestamp": "..." }` cho các lỗi: `MethodArgumentNotValidException` (400), `BookingConflictException` (409), `BusinessException` (400), `ResourceNotFoundException` (404), `AccessDeniedBusinessException` (403).
  - Trong `SecurityConfig`: cho phép `GET /api/v1/services/**`, `GET /api/v1/doctors/**`, `GET /api/v1/availability/**` công khai (`permitAll()`), yêu cầu `ROLE_CUSTOMER` cho `POST/PATCH /api/v1/appointments/**`; cấu hình `exceptionHandling` sao cho request vào `/api/**` khi chưa đăng nhập trả JSON `401 Unauthorized` (không redirect về trang HTML `/login`).
- **Expect chi tiết**:
  - Gọi `POST /api/v1/appointments` khi chưa đăng nhập → Trả HTTP `401` kèm JSON thông báo *"Vui lòng đăng nhập để thực hiện chức năng này"*.
  - Gọi API với dữ liệu không hợp lệ → Trả HTTP `400` kèm danh sách `fieldErrors` rõ ràng từng trường.
  - Luồng MVC web (`/customer/**`, `/doctor/**`, `/admin/**`) vẫn hoạt động bình thường, không bị ảnh hưởng.

#### Task 1.3: Tối ưu UX Quản lý Chủ nuôi & Thú cưng liền mạch với Đặt lịch
- **File liên quan**:
  - `src/main/java/com/cuncung/controller/customer/MyPetController.java`
  - `src/main/resources/templates/customer/pets.html`
  - `src/main/resources/templates/customer/booking.html`
- **Cần điều chỉnh**:
  - Khi khách chưa có thú cưng bấm nút *"Thêm thú cưng ngay"* từ trang `/customer/booking`, truyền thêm `?returnToBooking=true`.
  - Sau khi thêm thú cưng thành công, nếu `returnToBooking=true` thì tự động chuyển thẳng về `/customer/booking?petId={newPetId}` kèm thông báo thành công.
  - Kiểm tra validation trên form Thêm/Sửa thú cưng (tên bắt buộc, cân nặng > 0 và ≤ 150kg, ngày sinh không ở tương lai) hiển thị mượt trên UI.
- **Expect chi tiết**:
  - Khách hàng mới đăng ký: thêm bé *Milo* xong được đưa ngay về màn hình Đặt lịch với bé *Milo* đã được chọn sẵn, giảm số bước thao tác từ 4 lần click xuống còn 1.
  - Khách A thử sửa/xóa/xem thú cưng của Khách B qua URL trực tiếp → Bị chặn `403 Forbidden` thân thiện.

---

### 👤 THÀNH VIÊN 2 (TV2) – Đặt lịch khám & RESTful API chống trùng lịch

#### Task 2.1: Xây dựng bộ RESTful API Đặt lịch khám (`/api/v1/**`)
- **File liên quan**:
  - Tạo mới: `src/main/java/com/cuncung/controller/api/BookingApiController.java` (`@RestController`, `@RequestMapping("/api/v1")`)
  - Tạo mới: `src/main/java/com/cuncung/dto/response/SlotAvailabilityResponse.java`, `AppointmentSummaryResponse.java`, `DoctorSummaryResponse.java`
- **Các endpoint cần xây dựng**:
  1. `GET /api/v1/services` — Trả danh sách dịch vụ đang hoạt động (lọc tùy chọn theo `type=VET_EXAM|GROOMING`).
  2. `GET /api/v1/doctors` — Trả danh sách bác sĩ đang nhận lịch (kèm chuyên khoa, số năm kinh nghiệm).
  3. `GET /api/v1/availability/slots?serviceId={id}&doctorId={id}&date={yyyy-MM-dd}` — Trả JSON gồm tổng số slot trống (`availableCount`), thông tin dịch vụ và mảng `slots` (`startTime`, `endTime`, `available`, `remainingCapacity`, `state`: `AVAILABLE|BOOKED|UNAVAILABLE`, `reason`).
  4. `POST /api/v1/appointments` — Nhận JSON `BookingRequest` (`@Valid`), gọi `AppointmentService.bookByCustomer(...)`, trả HTTP `201 Created` kèm mã lịch hẹn `APT-...`. Nếu trùng lịch bác sĩ → trả HTTP `409 Conflict` + message rõ ràng.
  5. `PATCH /api/v1/appointments/{id}/cancel` — Khách hủy lịch hẹn của mình, trả HTTP `200 OK` và giải phóng slot.
- **Expect chi tiết**:
  - Không trả trực tiếp Entity JPA (tránh vòng lặp JSON vô hạn & lộ `passwordHash`); mọi response đều dùng DTO sạch.
  - Khi 2 request gửi đồng thời vào cùng 1 bác sĩ & khung giờ → Đúng 1 request nhận `201 Created`, request còn lại nhận `409 Conflict`.

#### Task 2.2: Nâng cấp UX Trang Đặt lịch (`customer/booking.html`) bằng AJAX (Không reload trang)
- **File liên quan**:
  - `src/main/resources/templates/customer/booking.html`
  - `src/main/java/com/cuncung/controller/customer/BookingController.java`
  - `src/main/resources/static/css/style.css`
- **Cần điều chỉnh**:
  - Loại bỏ `onchange="this.form.submit()"` ở 3 ô chọn Dịch vụ, Bác sĩ, Ngày hẹn. Thay bằng JavaScript gọi `fetch('/api/v1/availability/slots?...')` để vẽ lại lưới khung giờ, cập nhật thẻ tóm tắt dịch vụ, số khung giờ trống và hộp Xác nhận Bước 4 ngay lập tức.
  - Hiển thị **Spinner loading** khi đang tải khung giờ và thông báo rõ ràng nếu bác sĩ nghỉ/hết lịch (gợi ý: *"Thử chọn ngày kế tiếp hoặc bác sĩ khác"* + nút bấm nhanh **"Ngày mai"** / **"Ngày tiếp theo"**).
  - Làm **Thanh quy trình 4 bước (Stepper)** hoạt động thật: bước đã xong hiện dấu tích xanh, bước đang thao tác nổi bật.
  - Ẩn 2 dropdown kỹ thuật trùng lặp (`#petIdSelect`, `#startTimeSelect` hoặc đặt `d-none`) để giao diện gọn gàng, người dùng chỉ thao tác trực tiếp trên **Thẻ thú cưng** và **Lưới ô giờ màu xanh**.
  - Trong `BookingController`: giữ lại `petId`, `customerNote` qua `RedirectAttributes` nếu submit truyền thống gặp `BusinessException`, và tách việc truy vấn sang Service thay vì inject Repository trực tiếp.
- **Expect chi tiết**:
  - Khách chọn dịch vụ → chọn bác sĩ → đổi ngày: trang **không bị chớp/reload**, ghi chú triệu chứng đã gõ **không bị mất**, vị trí cuộn trang giữ nguyên.
  - Ô giờ **Còn trống** màu xanh bấm chọn được; ô **Đã đặt** (đỏ nhạt) và **Bác sĩ nghỉ / Đã qua giờ** (xám) bị vô hiệu hóa (`disabled`) kèm lý do rõ ràng, tuyệt đối không bấm đặt nhầm được.
  - Khi không còn slot trống trong ngày → Nút *"Xác nhận Đặt lịch hẹn"* tự động `disabled` và hiện cảnh báo dễ hiểu.

#### Task 2.3: Nâng cấp UX Hủy lịch bằng Modal thân thiện trên `customer/appointments.html`
- **File liên quan**:
  - `src/main/resources/templates/customer/appointments.html`
- **Cần điều chỉnh**:
  - Thay ô `<input name="cancelReason">` nhỏ xíu trong bảng bằng 1 nút **"Hủy lịch"** gọn gàng mở **Bootstrap Modal**.
  - Trong Modal hiển thị tóm tắt lịch sắp hủy (Mã lịch, Thú cưng, Bác sĩ, Giờ hẹn), các chip chọn nhanh lý do (*"Bận việc đột xuất"*, *"Muốn đổi sang khung giờ khác"*, *"Thú cưng đã khỏe"*) + ô nhập lý do tùy chọn + nút xác nhận hủy.
- **Expect chi tiết**:
  - Bảng lịch hẹn thoáng, không bị tràn ngang trên màn hình laptop 13 inch và mobile.
  - Sau khi xác nhận hủy → Hiện thông báo *"Đã hủy lịch hẹn thành công. Khung giờ đã được mở trống lại"*, và khi quay lại trang Đặt lịch, slot đó lập tức hiện màu xanh **Còn trống**.

---

### 👤 THÀNH VIÊN 3 (TV3) – Bác sĩ, Hồ sơ khám & Tìm kiếm / Sắp xếp / Phân trang phía DB

#### Task 3.1: Xây dựng Tìm kiếm, Sắp xếp & Phân trang phía Database (`Pageable` / `Page<T>`) cho Lịch khám & Hồ sơ khám
- **File liên quan**:
  - `src/main/java/com/cuncung/repository/AppointmentRepository.java`
  - `src/main/java/com/cuncung/repository/MedicalRecordRepository.java`
  - `src/main/java/com/cuncung/service/AppointmentService.java` (hoặc `AppointmentQueryService.java`)
  - `src/main/java/com/cuncung/controller/customer/BookingController.java`
  - `src/main/java/com/cuncung/controller/doctor/DoctorAppointmentController.java`
  - `src/main/java/com/cuncung/controller/admin/AdminAppointmentController.java`
  - `src/main/java/com/cuncung/controller/admin/AdminMedicalRecordController.java`
- **Cần điều chỉnh**:
  - Thay thế các truy vấn tải toàn bộ `List<Appointment>` rồi lọc bằng Java Stream bằng truy vấn **JPQL / Specification có `Pageable`** tại Repository:
    - Tìm theo `keyword` (mã lịch `APT-...`, tên chủ nuôi, SĐT, tên thú cưng)
    - Lọc theo `status`, `serviceType`, `doctorId`, `date`
    - Sắp xếp linh hoạt (`sortBy`: `startAt`, `createdAt`, `price`, `status`; `sortDir`: `asc`/`desc`)
    - Phân trang chuẩn (`page` mặc định 0, `size` mặc định 10, giới hạn tối đa 50; nếu `page < 0` ép về 0, nếu `page >= totalPages` tự điều chỉnh về trang cuối).
- **Expect chi tiết**:
  - Mở log SQL thấy câu lệnh có `OFFSET ... ROWS FETCH NEXT ... ROWS ONLY` (SQL Server pagination thật dưới DB, không tải toàn bảng).
  - Chuyển sang Trang 2, Trang 3 vẫn **giữ nguyên từ khóa tìm kiếm, bộ lọc trạng thái/ngày và thứ tự sắp xếp** trên URL.
  - Truyền tay `?page=-5` hoặc `?page=999` trên URL không bị lỗi 500 mà tự hiển thị trang hợp lệ.

#### Task 3.2: Bổ sung UI Tìm kiếm, Sắp xếp & Thanh Phân trang dùng chung
- **File liên quan**:
  - `src/main/resources/templates/layout/fragments/ui-components.html` (thêm fragment `pagination`)
  - `src/main/resources/templates/customer/appointments.html`
  - `src/main/resources/templates/doctor/appointments.html`
  - `src/main/resources/templates/admin/appointments.html`
  - `src/main/resources/templates/admin/medical-records.html`
- **Cần điều chỉnh**:
  - Tạo fragment phân trang Bootstrap 5 dùng chung (nút `«`, số trang, `»`, hiển thị *"Hiển thị 1–10 trên tổng 25 bản ghi"*).
  - Thêm tiêu đề cột có thể bấm để đổi chiều sắp xếp (`Thời gian hẹn ▲/▼`, `Chi phí ▲/▼`) trên bảng lịch hẹn.
  - Sửa đường dẫn mã bệnh án `#MR-...` trên `admin/appointments.html` để mở thẳng chi tiết hoặc lọc đúng bệnh án đó thay vì trỏ chung chung về `/admin/medical-records`.
- **Expect chi tiết**:
  - Giao diện phân trang đồng bộ đẹp mắt trên cả 3 cổng (Customer, Doctor, Admin).
  - Khi tìm kiếm không có kết quả → Hiện Empty State rõ ràng kèm nút **"Xóa bộ lọc"** để quay lại danh sách đầy đủ ngay.

#### Task 3.3: Tối ưu UX Quy trình làm việc cho Bác sĩ (Ca trực, Duyệt nhanh & Bệnh án)
- **File liên quan**:
  - `src/main/java/com/cuncung/controller/doctor/DoctorAppointmentController.java`
  - `src/main/resources/templates/doctor/appointments.html`
  - `src/main/resources/templates/doctor/appointment-detail.html`
  - `src/main/resources/templates/doctor/schedule.html`
- **Cần điều chỉnh**:
  - Ở `DoctorAppointmentController.confirmAppointment()`: nhận thêm tham số tùy chọn `returnTo` (`list` hoặc `detail`) để khi Bác sĩ bấm **"Duyệt"** ngoài danh sách sẽ ở lại đúng danh sách lịch hẹn kèm thông báo xanh (không bị nhảy trang bất ngờ).
  - Trên trang `doctor/appointment-detail.html`: hiển thị rõ **Tiền sử bệnh án trước đây của thú cưng** ở cột bên cạnh form lập bệnh án mới, để bác sĩ dễ đối chiếu cân nặng/chẩn đoán cũ trước khi kê đơn.
  - Trên `doctor/schedule.html`: hiển thị thông báo rõ ràng khi đăng ký nghỉ phép trùng với lịch đã có khách đặt (chặn nghỉ hoặc cảnh báo xử lý lịch trước).
- **Expect chi tiết**:
  - Bác sĩ duyệt 3 lịch chờ liên tiếp trên cùng 1 trang chỉ cần 3 cú click, không phải bấm Back liên tục.
  - Khi Bác sĩ lưu Hồ sơ bệnh án (`MedicalRecord`) lần đầu → Lịch tự chuyển sang `COMPLETED`, cân nặng mới tự đồng bộ sang hồ sơ Thú cưng, và Khách hàng mở `/customer/medical-records` thấy ngay kết quả khám + ngày hẹn tái khám.

---

### 👤 THÀNH VIÊN 4 (TV4) – Giỏ hàng, Đặt hàng, Kiểm thử & Triển khai

#### Task 4.1: Nâng cấp UX Giỏ hàng & Quản lý Đơn hàng Admin (Mở rộng Bài 7.2 & 7.3)
- **File liên quan**:
  - `src/main/resources/templates/admin/orders.html`
  - `src/main/java/com/cuncung/controller/admin/AdminOrderController.java`
  - `src/main/resources/templates/customer/cart.html` & `checkout.html`
- **Cần điều chỉnh**:
  - Trên `admin/orders.html`: bổ sung 2 thẻ thống kê nhanh (**Đơn hẹn nhận tại shop** vs **Đơn giao tận nơi COD**), hiển thị nổi bật **Giờ hẹn khách đến shop nhận** (badge màu xanh/vàng) và danh sách tóm tắt các món hàng ngay trên dòng đơn để Admin chuẩn bị hàng kịp giờ.
  - Trên `customer/cart.html`: đảm bảo cập nhật số lượng có kiểm tra tồn kho mượt mà, thông báo rõ nếu số lượng vượt tồn kho, hiển thị đúng số lượng sản phẩm trên icon Giỏ hàng thanh navbar.
- **Expect chi tiết**:
  - Khách thêm sản phẩm vào giỏ, chọn **Hẹn đến shop nhận** (khung 30 phút, phí ship `0đ`) hoặc **Giao tận nơi COD** (phí ship `30.000đ`), áp dụng mã giảm giá và đặt hàng thành công.
  - Khi đơn hàng lỗi ở bước trừ tồn kho → `@Transactional` rollback toàn bộ, không tạo đơn rỗng và không trừ sai kho.
  - Khi hủy đơn → Tồn kho tự động được hoàn lại chính xác.

#### Task 4.2: Mở rộng Bộ Kiểm thử Tự động (JUnit 5 + Mockito + MockMvc) cho REST API & Phân trang
- **File liên quan**:
  - Tạo mới: `src/test/java/com/cuncung/controller/api/BookingApiControllerTest.java`
  - Cập nhật: `src/test/java/com/cuncung/integration/BookingFlowIntegrationTest.java`
- **Các test case bắt buộc bổ sung**:
  1. `GET /api/v1/availability/slots` trả `200 OK` với đúng trạng thái `AVAILABLE` / `BOOKED` / `UNAVAILABLE`.
  2. `POST /api/v1/appointments` thành công → trả `201 Created` + mã `APT-...`.
  3. `POST /api/v1/appointments` trùng lịch bác sĩ → trả `409 Conflict` JSON.
  4. `POST /api/v1/appointments` thiếu trường bắt buộc → trả `400 Bad Request` JSON kèm `fieldErrors`.
  5. `POST /api/v1/appointments` chưa đăng nhập → trả `401 Unauthorized` JSON.
  6. Kiểm thử phân trang & sắp xếp lịch khám (trang 0, trang 1, trang vượt giới hạn, lọc theo từ khóa & ngày).
- **Expect chi tiết**:
  - Chạy `mvn test` đạt **100% PASS** (dự kiến tăng từ 63 lên **70+ test cases**, `0 Failures`, `0 Errors`).
  - Có bảng tổng hợp Test Case (ID, Mô tả, Input, Expected, Actual, Status) đưa vào Chương 10 báo cáo.

#### Task 4.3: Đóng gói Executable JAR & Cấu hình Triển khai Docker (Bài 8)
- **File liên quan**:
  - Tạo mới: `Dockerfile` (multi-stage build: `maven:3.9-eclipse-temurin-21` → `eclipse-temurin:21-jre-alpine`)
  - Tạo mới: `docker-compose.yml` (chạy service `app` kết nối DB qua biến môi trường, không hardcode mật khẩu)
  - Tạo mới: `.dockerignore`
  - Cập nhật: `README.md` (thêm mục Build JAR & chạy bằng `java -jar` / Docker)
- **Expect chi tiết**:
  - Chạy `mvn clean package -DskipTests` tạo thành công file `target/cun-cung-0.0.1-SNAPSHOT.jar`.
  - Chạy `java -jar target/cun-cung-0.0.1-SNAPSHOT.jar` khởi động được ứng dụng ở cổng `8080` trên máy cá nhân.
  - Chạy `docker build -t cuncung-app .` build thành công Image gọn nhẹ, sẵn sàng demo cho Chuyên đề 10.

---

## PHẦN 4: LỘ TRÌNH THỰC HIỆN & QUY TRÌNH PHỐI HỢP NHÓM (GIT WORKFLOW)

### 4.1. Quy ước Git nhánh (Tránh xung đột code)
- Nhánh chính: `main` (luôn build xanh & pass `mvn test`).
- Mỗi thành viên làm trên nhánh riêng:
  - `TV1`: `feat/tv1-mvc-validation-security`
  - `TV2`: `feat/tv2-booking-rest-api-ux`
  - `TV3`: `feat/tv3-doctor-pagination-search`
  - `TV4`: `feat/tv4-order-testing-docker`
- **Thứ tự Merge khuyến nghị**: `TV1` (DTO/Security/ApiExceptionHandler) → `TV2` (REST API + Booking AJAX) → `TV3` (Pagination + Doctor UX) → `TV4` (API Tests + Docker + Order UI).

### 4.2. Kịch bản Demo Nối tiếp 4 Thành viên khi Bảo vệ Đồ án

1. **TV1 (Chủ nuôi, Thú cưng & Bảo mật)**:
   - Giới thiệu tổng quan kiến trúc 3 tầng & bảo mật Spring Security.
   - Đăng nhập bằng tài khoản Khách hàng (`khach1@cuncung.vn`) → Thử truy cập trực tiếp `/admin` để chứng minh bị chặn `403 Forbidden`.
   - Thêm mới 1 thú cưng (test cố tình bỏ trống tên để show Validation → nhập đúng để lưu thành công).
2. **TV2 (Đặt lịch khám & RESTful API chống trùng lịch)**:
   - Vào `/customer/booking` → Chọn dịch vụ *Khám tổng quát*, chọn thú cưng vừa tạo, chọn *BS. Minh*, đổi ngày để cho thấy lưới khung giờ tải động qua **REST API `GET /api/v1/availability/slots`** không reload trang.
   - Chọn 1 ô giờ xanh còn trống → Xác nhận đặt lịch thành công (`APT-...`).
   - Quay lại khung giờ đó (hoặc gọi Postman `POST /api/v1/appointments` cùng bác sĩ & khung giờ) → Cho thấy ô giờ đã khóa đỏ (`BOOKED`) và API trả `409 Conflict` chặn trùng lịch bác sĩ.
3. **TV3 (Bác sĩ, Bệnh án & Tìm kiếm/Phân trang)**:
   - Đăng nhập Bác sĩ (`bs.minh@cuncung.vn`) → Thấy ngay lịch hẹn vừa đặt của TV2 → Bấm **Duyệt** nhanh.
   - Vào lập **Hồ sơ khám bệnh** (nhập cân nặng, triệu chứng, chẩn đoán, đơn thuốc, ngày tái khám) → Lưu thành công (lịch tự chuyển `COMPLETED`, cân nặng thú cưng tự cập nhật).
   - Demo đăng ký lịch nghỉ phép của bác sĩ để khóa slot & demo **Tìm kiếm + Sắp xếp + Phân trang** trên danh sách lịch khám Admin/Doctor.
4. **TV4 (Giỏ hàng, Đặt hàng, Kiểm thử & Triển khai)**:
   - Demo nhanh mua phụ kiện → Giỏ hàng → Đặt hàng **Hẹn nhận tại shop** → Admin kiểm tra giờ hẹn nhận & xác nhận đơn.
   - Chạy lệnh `mvn test` trực tiếp trên terminal cho giảng viên xem **100% test PASS** (nhấn mạnh `ConcurrentBookingTest` chứng minh chống double booking đồng thời).
   - Trình bày kết quả đóng gói `cun-cung.jar` / `Dockerfile` và kết thúc phần trình bày.
