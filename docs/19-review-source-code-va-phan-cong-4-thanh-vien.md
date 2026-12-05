# Báo cáo Review Source Code & Phân công Đồ án J2EE (4 Thành viên)

- **Học phần**: Phát triển Ứng dụng với J2EE (`COS141`) – HUTECH
- **Đề tài**: **Đặt lịch khám thú cưng (Thú y)** – *Cún Cưng Pet Care & Veterinary Booking System*
- **Phạm vi trọng tâm (IN SCOPE)**:
  - **5 đối tượng/chức năng cốt lõi**: **Chủ nuôi**, **Thú cưng**, **Bác sĩ**, **Lịch khám**, **Hồ sơ khám** *(kết hợp mở rộng Giỏ hàng & Đặt hàng đáp ứng đầy đủ nội dung Bài 7 giáo trình COS141)*.
  - **Nghiệp vụ bắt buộc**: **Không trùng lịch bác sĩ; chỉ cho đặt lịch còn trống**.
- **Nhóm thực hiện**: 4 thành viên (`TV1`, `TV2`, `TV3`, `TV4`).
- **Trạng thái dự án**: **✅ Đã hoàn thành 4/4 Phase nâng cấp** (Commit `0bd8838` trên nhánh `main` · **70/70 tests PASS** · Đóng gói **Executable JAR** & **Docker** sẵn sàng).
- **Tài liệu đối chiếu**:
  - Giáo trình `[COS141] Phát triển Ứng dụng với J2EE.pdf` (Bài 1 → Bài 8)
  - Đề cương Seminar `De_cuong_seminar_10_nhom_J2EE_Spring_Boot_Buoi_3.docx` (10 chuyên đề)
  - Source code hiện tại: `2410060219-cun-cung` (Java 21 · Spring Boot 3.5.16 · SQL Server · Thymeleaf · Bootstrap 5)

---

## PHẦN 1: REVIEW SOURCE CODE, KIẾN TRÚC, BACKEND & FRONTEND

### 1.1. Tổng quan Cấu trúc Source Code hiện tại (Sau khi hoàn tất 4 Phase)

Dự án được tổ chức theo **Layered Architecture (MVC + RESTful API chuẩn doanh nghiệp)** với đầy đủ kiểm thử tự động và cấu hình đóng gói triển khai:

```text
2410060219-cun-cung/
├── Dockerfile                     # Multi-stage build (Maven JDK 21 -> JRE 21 Alpine)
├── docker-compose.yml             # Chạy ứng dụng qua Docker kết nối DB bằng biến môi trường
├── .dockerignore                  # Loại trừ target/, docs/, database/, .git/ khi build image
├── database/                      # 4 script SQL Server (00_create_login -> 03_seed_data)
├── src/main/java/com/cuncung/
│   ├── config/                    # 4 files: AppProperties, TimeConfig (Clock Bean), WebMvcConfig
│   ├── controller/                # 36 Controllers chia theo 5 nhóm rõ ràng:
│   │   ├── api/                   #   BookingApiController (@RestController /api/v1/**)
│   │   ├── publicsite/            #   Home, Auth, Catalog (Services/Products/Pets)
│   │   ├── customer/              #   Booking, MyPet, Profile, PhoneVerification, Cart, Checkout, MyOrder
│   │   ├── doctor/                #   Dashboard, Schedule, Appointment, Booking (đặt hộ), MedicalRecord, Profile
│   │   └── admin/                 #   Dashboard, Doctor, Appointment, MedicalRecord, User, Order, Product...
│   ├── dto/                       # 20 files: request/ (12 DTO có Bean Validation) + response/ (8 Response DTO)
│   ├── entity/                    # 25 JPA Entities + BaseEntity + 13 enums/ (ánh xạ 23 bảng SQL Server)
│   ├── exception/                 # GlobalExceptionHandler (MVC HTML) + ApiExceptionHandler (REST JSON) + 5 custom exceptions
│   ├── repository/                # 24 Spring Data JPA Repositories (@EntityGraph, PESSIMISTIC_WRITE, DB Pageable)
│   ├── security/                  # Spring Security 6: SecurityConfig (MVC + API 401/403 JSON), BCrypt(10), CurrentUser
│   ├── service/                   # 19 Services (gồm DoctorManagementService, AppointmentQueryService) + sms/ (OTP)
│   └── validation/                # Custom Bean Validation (@PhoneNumber, @PasswordMatches)
├── src/main/resources/
│   ├── application.properties & application-dev.properties (ddl-auto=validate, open-in-view=false)
│   ├── messages.properties        # i18n tiếng Việt UTF-8
│   ├── static/                    # css/style.css, js/app.js, images/
│   └── templates/                 # layout/ (4 layout + fragments), public/, auth/, customer/, doctor/, admin/, error/
└── src/test/java/com/cuncung/
    └── 11 lớp test (70/70 test PASS): Unit Test, SecurityAccessTest, BookingApiControllerTest,
        BookingFlowIntegrationTest, ConcurrentBookingTest, StockConcurrencyTest
```

---

### 1.2. Review Chi tiết Backend (BE)

#### A. Điểm mạnh nổi bật
1. **Nghiệp vụ chống trùng lịch bác sĩ chặt chẽ (`AppointmentService` + `AvailabilityService`)**:
   - Dùng **Pessimistic Locking (`PESSIMISTIC_WRITE` → `UPDLOCK, ROWLOCK` trên SQL Server)** theo thứ tự cố định `(DoctorProfile / ServiceResource) → Pet` để chống **Double Booking** khi $\ge 2$ khách hàng bấm đặt cùng 1 bác sĩ và cùng 1 khung giờ, đồng thời tránh **Deadlock**.
   - Kiểm tra đầy đủ 6 tầng điều kiện: khung giờ bội số 30 phút (`:00` / `:30`), đặt trước tối thiểu 30 phút & tối đa 30 ngày, bác sĩ còn nhận lịch & có ca trực (`DoctorSchedule`), không rơi vào lịch nghỉ (`DoctorTimeOff`), không trùng lịch bác sĩ, không trùng lịch của chính thú cưng.
   - Đã kiểm chứng bằng `ConcurrentBookingTest` (4 luồng đặt đồng thời → đúng 1 người thành công, 3 người nhận `BookingConflictException`) và `BookingApiControllerTest` (trả `201 Created` cho người đặt trước và `409 Conflict` JSON cho người đặt trùng).
2. **RESTful API hoàn chỉnh (`/api/v1/**`) & Xử lý lỗi JSON tập trung**:
   - `BookingApiController` cung cấp 5 endpoint chuẩn REST (`GET /services`, `GET /doctors`, `GET /availability/slots`, `POST /appointments`, `PATCH /appointments/{id}/cancel`), chỉ trả DTO Record sạch, không expose JPA Entity.
   - `ApiExceptionHandler` (`@RestControllerAdvice`, `@Order(HIGHEST_PRECEDENCE)`) trả chuẩn `ApiErrorResponse` JSON (`400`, `403`, `404`, `409`).
3. **Thiết kế JPA, Phân trang phía DB & Transaction chuẩn Production**:
   - Tắt `spring.jpa.open-in-view=false`, bật `ddl-auto=validate`.
   - `AppointmentQueryService` + `AppointmentRepository` / `MedicalRecordRepository` thực hiện tìm kiếm, sắp xếp và phân trang trực tiếp trên SQL Server (`Pageable` / `Page<T>`), tự chống lỗi khi `page < 0` hoặc `page >= totalPages`.
   - Sử dụng `@Transactional` cho đặt lịch, tạo bác sĩ (`DoctorManagementService`), lập bệnh án (tự chuyển `CONFIRMED → COMPLETED` và đồng bộ cân nặng `Pet.weightKg`), đặt hàng (trừ kho nguyên tử & hoàn kho khi hủy).
4. **Bảo mật Spring Security 6 toàn diện cho cả MVC & API**:
   - Phân quyền URL cho 3 vai trò (`ADMIN`, `DOCTOR`, `CUSTOMER`), mã hóa mật khẩu bằng `BCryptPasswordEncoder(10)`, `@EnableMethodSecurity`, IDOR protection (`403`).
   - Request `/api/**` chưa đăng nhập trả JSON `401 Unauthorized`, sai role trả JSON `403 Forbidden`; các form MVC vẫn giữ nguyên bảo vệ CSRF 100% và redirect `/login` / `/access-denied`.

#### B. Kết quả xử lý các vấn đề Backend đã phát hiện khi Review

| Mức độ | Hạng mục phát hiện ban đầu | Giải pháp đã triển khai | Trạng thái |
|---|---|---|---|
| **Cao** | Thiếu hoàn toàn RESTful API (`@RestController`) | Xây dựng `BookingApiController` (`/api/v1/**`) cùng 4 Response DTO + `@EntityGraph` (`findWithResourceById`, `findWithUserById`) | ✅ Đã hoàn thành (Phase 2) |
| **Cao** | Thiếu Phân trang & Sắp xếp phía DB cho Lịch khám & Hồ sơ khám | Bổ sung JPQL `Pageable` + `COUNT` tại `AppointmentRepository` & `MedicalRecordRepository`, tạo `AppointmentQueryService` và áp dụng cho 4 Controller (Customer, Doctor, Admin Appointments & Admin Medical Records) | ✅ Đã hoàn thành (Phase 3) |
| **Trung bình** | Vi phạm phân tầng MVC & thiếu DTO Validation tại `AdminDoctorController` | Tạo `DoctorCreateRequest` (`@Valid`) và `DoctorManagementService` (`@Transactional`), tách toàn bộ logic tạo/sửa/bật-tắt bác sĩ khỏi Controller | ✅ Đã hoàn thành (Phase 1) |
| **Trung bình** | Chưa có `@RestControllerAdvice` cho API JSON | Tạo `ApiErrorResponse` & `ApiExceptionHandler` + cập nhật `SecurityConfig` trả JSON `401`/`403` cho `/api/**` | ✅ Đã hoàn thành (Phase 1) |
| **Trung bình** | Mất `petId` & `customerNote` khi đặt lịch gặp `BusinessException` | Giữ lại `bookingRequest` qua `RedirectAttributes` & truyền `petId` trên URL redirect tại `BookingController` | ✅ Đã hoàn thành (Phase 2) |
| **Trung bình** | Thiếu cấu hình Đóng gói & Triển khai Docker | Tạo `Dockerfile` (multi-stage JDK 21 → JRE 21), `docker-compose.yml`, `.dockerignore`, cập nhật `README.md` và build kiểm chứng `target/cun-cung-0.0.1-SNAPSHOT.jar` | ✅ Đã hoàn thành (Phase 4) |

---

### 1.3. Review Chi tiết Frontend (FE) & Trải nghiệm Người dùng (UX)

#### A. Điểm mạnh nổi bật
- **4 Layout tách biệt rõ ràng**: `layout/public.html`, `layout/customer.html`, `layout/doctor.html`, `layout/admin.html` + các fragment tái sử dụng (`alerts.html`, `ui-components.html`, `service-card.html`).
- **Tích hợp `sec:authorize`** ẩn/hiện nút chức năng đúng 3 vai trò và `messages.properties` tiếng Việt đầy đủ.

#### B. Kết quả nâng cấp UX cho người dùng cuối

| Trang / Luồng | Điểm nghẽn UX ban đầu | Cải tiến đã hoàn thành | Trạng thái |
|---|---|---|---|
| **Đặt lịch khám** (`customer/booking.html`) | Đổi Dịch vụ / Bác sĩ / Ngày phải reload toàn trang (`this.form.submit()`) gây giật màn hình & mất ghi chú | Gọi **AJAX `fetch('/api/v1/availability/slots')`** kèm spinner loading, tự động cập nhật lưới slot 4 màu, thẻ dịch vụ, cột Bác sĩ/Khu Spa & hộp xác nhận Bước 4 không reload trang; thêm nút chọn nhanh ngày (**Hôm nay**, **Ngày mai**, **+1 ngày**) | ✅ Đã hoàn thành (Phase 2) |
| **Đặt lịch khám** (`customer/booking.html`) | Stepper 4 bước tĩnh & trùng lặp 2 dropdown kỹ thuật với Thẻ thú cưng / Lưới khung giờ | Làm **Stepper 4 bước động** tự đánh dấu tích xanh theo tiến độ; ẩn gọn `#petIdSelect`, `#startTimeSelect` (`d-none`) để người dùng thao tác trực quan | ✅ Đã hoàn thành (Phase 2) |
| **Lịch hẹn khách hàng** (`customer/appointments.html`) | Form hủy lịch inline chật chội trong bảng; chưa có tìm kiếm, sắp xếp & phân trang | Thay bằng **Bootstrap Modal `#cancelAppointmentModal`** có 3 chip chọn nhanh lý do hủy; bổ sung ô tìm kiếm, chọn sắp xếp & thanh phân trang phía DB | ✅ Đã hoàn thành (Phase 2 & 3) |
| **Cổng Bác sĩ** (`doctor/appointments.html`) | Bấm **Duyệt** bị nhảy sang trang chi tiết; chưa có sắp xếp & phân trang | Thêm `returnTo=list` giúp **Duyệt nhanh** nhiều lịch liên tiếp ngay trên bảng; bổ sung sắp xếp cột `Khung giờ ▲/▼` & phân trang phía DB | ✅ Đã hoàn thành (Phase 3) |
| **Quản lý Thú cưng** (`customer/pets.html`) | Thêm thú cưng từ trang đặt lịch bị đứt mạch phải tự quay lại; thiếu hiển thị lỗi inline | Hỗ trợ `?returnToBooking=true` tự đưa khách quay về `/customer/booking?petId={id}` chọn sẵn bé vừa tạo + hiển thị lỗi validation inline từng ô | ✅ Đã hoàn thành (Phase 1) |
| **Quản trị Admin** (`admin/doctors.html`, `admin/appointments.html`, `admin/medical-records.html`, `admin/orders.html`) | Form thêm bác sĩ chưa báo lỗi inline; bảng lịch/bệnh án chưa phân trang; link mã bệnh án trỏ chung chung; lỗi icon voucher | Hiển thị lỗi inline `is-invalid`/`invalid-feedback` trên `admin/doctors.html`; thêm sắp xếp & phân trang cho `admin/appointments.html` & `admin/medical-records.html`; sửa link `#MR-...` lọc đúng bệnh án; sửa icon voucher trên `admin/orders.html` | ✅ Đã hoàn thành (Phase 1, 3 & 4) |

---

### 1.4. Đánh giá Đối chiếu với 10 Chuyên đề Giáo trình COS141 (Cập nhật mới nhất)

| STT | Chuyên đề trong Đề cương / Báo cáo | Trạng thái hiện tại | Minh chứng thực tế trong Source Code |
|---|---|---|---|
| 1 | Spring Bean, Dependency Injection & Kiến trúc MVC | ✅ **Đạt 100%** | Phân tầng chuẩn `Controller → Service → Repository`, Constructor Injection (`@RequiredArgsConstructor`), tách `DoctorManagementService` & `AppointmentQueryService` |
| 2 | Thiết kế giao diện với Thymeleaf & Bootstrap | ✅ **Đạt 100%** | 4 layout + fragments tái sử dụng, Booking AJAX không reload, Stepper 4 bước động, Modal Hủy lịch thân thiện |
| 3 | Spring Boot Validation & xử lý lỗi dữ liệu | ✅ **Đạt 100%** | 12 Request DTO (`@Valid`), Custom Validator (`@PhoneNumber`, `@PasswordMatches`), `GlobalExceptionHandler` (HTML) + `ApiExceptionHandler` (JSON `fieldErrors`) |
| 4 | Spring Data JPA & xây dựng CRUD | ✅ **Đạt 100%** | 25 Entities ánh xạ 23 bảng SQL Server, quan hệ `1-1`/`1-N`, `@EntityGraph`, `ddl-auto=validate`, CRUD trọn vẹn Chủ nuôi, Thú cưng, Bác sĩ, Lịch khám, Hồ sơ khám |
| 5 | **Xây dựng RESTful API với Spring Boot** | ✅ **Đạt 100%** | `BookingApiController` (`/api/v1/services`, `/doctors`, `/availability/slots`, `/appointments`, `/appointments/{id}/cancel`) + `BookingApiControllerTest` (6/6 PASS) |
| 6 | Spring Security – Đăng nhập & phân quyền | ✅ **Đạt 100%** | `SecurityConfig` phân quyền 3 role + `/api/**`, mã hóa `BCrypt(10)`, IDOR protection, trả JSON `401`/`403` cho API & redirect `/login`, `/access-denied` cho MVC |
| 7 | Tìm kiếm, sắp xếp & phân trang | ✅ **Đạt 100%** | Phân trang & sắp xếp phía DB (`Pageable`, `Page<T>`, `Sort`) trên cả Lịch khám (Customer/Doctor/Admin), Hồ sơ khám, Đơn hàng, Sản phẩm, Danh mục, Người dùng |
| 8 | Xây dựng chức năng giỏ hàng | ✅ **Đạt 100%** | `CartService` lưu DB 1-1 với `User` (bền vững hơn Session trong Bài 7.2), kiểm tra tồn kho real-time |
| 9 | Xây dựng chức năng đặt hàng | ✅ **Đạt 100%** | `OrderService` (`@Transactional`, trừ kho nguyên tử `decreaseStockIfAvailable`, hoàn kho khi hủy, hỗ trợ 2 hình thức: Hẹn nhận tại shop & Giao COD) |
| 10 | Kiểm thử & triển khai ứng dụng Spring Boot | ✅ **Đạt 100%** | **70/70 tests PASS** (`mvn clean package`), đóng gói `target/cun-cung-0.0.1-SNAPSHOT.jar`, có sẵn `Dockerfile` & `docker-compose.yml` |

---

## PHẦN 2: BẢNG PHÂN CÔNG NHIỆM VỤ CHI TIẾT CHO 4 THÀNH VIÊN

Nguyên tắc chia việc: **Mỗi thành viên phụ trách trọn gói (BE + FE + Viết báo cáo + Slide/Demo) trên nhóm module độc lập** nhằm hạn chế tối đa xung đột Git và đảm bảo khi vấn đáp ai cũng nắm chắc cả code lẫn lý thuyết.

### 2.1. Bảng Phân công Tổng thể (4 Thành viên)

| Thành viên | Vai trò & Mảng nghiệp vụ phụ trách | Đầu việc Backend (BE) | Đầu việc Frontend (FE) | Chương Báo cáo phụ trách (Word/MD) | Phần Slide & Kịch bản Demo |
|---|---|---|---|---|---|
| **TV1** | **Kiến trúc lõi, Bảo mật, Chủ nuôi & Thú cưng** *(Phase 1 – ✅ Xong)* | • Tạo `DoctorCreateRequest` DTO (`@Valid`) + `DoctorManagementService` (`@Transactional`).<br>• Refactor `AdminDoctorController` tách sạch logic khỏi Controller.<br>• Tạo `ApiErrorResponse` + `ApiExceptionHandler` (`@RestControllerAdvice`).<br>• Cập nhật `SecurityConfig` phân quyền `/api/**` (trả `401`/`403` JSON) & giữ nguyên CSRF/redirect cho MVC.<br>• Hoàn thiện Chủ nuôi (Đăng ký, OTP, Profile) & CRUD Thú cưng. | • Nâng cấp `customer/pets.html` + `booking.html`: luồng `returnToBooking=true` quay lại đặt lịch ngay sau khi thêm bé + lỗi Validation inline.<br>• Nâng cấp `admin/doctors.html`: hiển thị lỗi Validation inline (`is-invalid`, `invalid-feedback`).<br>• Rà soát ẩn/hiện menu & nút theo `sec:authorize` cho 3 role. | **1.** Spring Bean, Dependency Injection & Kiến trúc MVC *(Bài 2–3)*<br>**2.** Spring Boot Validation & xử lý lỗi dữ liệu *(Bài 4)*<br>**3.** Spring Security – Đăng nhập & phân quyền *(Bài 6)* | • Slide Giới thiệu đề tài, Kiến trúc hệ thống, Security & Validation.<br>• **Demo**: Đăng nhập 3 role, test truy cập trái phép (`403`), thêm thú cưng từ trang đặt lịch (có test nhập sai dữ liệu Validation). |
| **TV2** | **Đặt lịch khám cốt lõi & RESTful API chống trùng lịch** *(Phase 2 – ✅ Xong)* | • Xây dựng `BookingApiController` (`/api/v1/**`: `services`, `doctors`, `availability/slots`, `appointments`, `cancel`) + 4 DTO Response sạch.<br>• Bổ sung `@EntityGraph` tại `ServiceItemRepository` & `DoctorProfileRepository`.<br>• Giữ lại `petId` & `customerNote` khi đặt lịch lỗi nghiệp vụ tại `BookingController`.<br>• Rà soát khóa bi quan `PESSIMISTIC_WRITE` chống trùng lịch bác sĩ. | • Nâng cấp `customer/booking.html` gọi **AJAX `fetch('/api/v1/availability/slots')`** không reload trang, có loading spinner & nút chọn nhanh ngày.<br>• Làm **Stepper 4 bước động**, ẩn gọn dropdown kỹ thuật trùng lặp.<br>• Thay form hủy inline trên `customer/appointments.html` bằng **Modal `#cancelAppointmentModal`** có 3 chip lý do nhanh. | **4.** Thiết kế giao diện với Thymeleaf & Bootstrap *(Bài 3)*<br>**5.** Xây dựng RESTful API với Spring Boot *(Mở rộng Bài 2–3)* | • Slide Giao diện Thymeleaf/Bootstrap & Thiết kế RESTful API (JSON Request/Response).<br>• **Demo**: Khách hàng đặt lịch 4 bước mượt mà không reload trang; test REST API (1 thành công `201` + 1 lỗi trùng lịch bác sĩ `409`); hủy lịch qua Modal mở lại slot trống. |
| **TV3** | **Bác sĩ, Ca trực/Nghỉ phép, Hồ sơ khám & Tìm kiếm/Phân trang** *(Phase 3 – ✅ Xong)* | • Bổ sung truy vấn JPQL `Pageable` + `COUNT` tại `AppointmentRepository` & `MedicalRecordRepository`.<br>• Tạo `AppointmentQueryService` xử lý tìm kiếm, sắp xếp whitelist & phân trang an toàn (`page < 0`, `page >= totalPages`).<br>• Áp dụng cho `BookingController`, `DoctorAppointmentController`, `AdminAppointmentController`, `AdminMedicalRecordController`.<br>• Bổ sung `returnTo=list` duyệt nhanh cho Bác sĩ. | • Thêm Tìm kiếm, Sắp xếp cột (`▲/▼`) và Thanh Phân trang giữ nguyên bộ lọc trên 4 màn hình:<br>  - `customer/appointments.html`<br>  - `doctor/appointments.html`<br>  - `admin/appointments.html`<br>  - `admin/medical-records.html`<br>• Nút **Duyệt nhanh** trên `doctor/appointments.html` giữ nguyên trang danh sách.<br>• Sửa link badge `#MR-...` trên `admin/appointments.html` lọc đúng bệnh án. | **6.** Spring Data JPA & xây dựng CRUD *(Bài 5)*<br>**7.** Tìm kiếm, sắp xếp & phân trang *(Bài 7.1)* | • Slide ERD 10 bảng cốt lõi, JPA Mapping & Phân trang/Sắp xếp phía DB.<br>• **Demo**: Bác sĩ duyệt nhanh lịch hẹn, lập Hồ sơ bệnh án (tự chuyển `COMPLETED` + đồng bộ cân nặng bé), khóa lịch nghỉ phép & demo tìm kiếm + sắp xếp + phân trang giữ bộ lọc. |
| **TV4** | **Giỏ hàng, Đặt hàng (Mở rộng), Kiểm thử & Triển khai** *(Phase 4 – ✅ Xong)* | • Rà soát `CartService` (lưu DB 1-1) & `OrderService` (`@Transactional`, trừ/hoàn kho nguyên tử, nhận tại shop & COD).<br>• Viết `BookingApiControllerTest` (6 test tích hợp cho REST API, `401/403/400/409`, phân trang biên & Doctor Validation).<br>• Đóng gói **Executable JAR** (`mvn clean package`) và tạo **`Dockerfile` + `docker-compose.yml` + `.dockerignore`**. | • Rà soát & hoàn thiện `admin/orders.html` (4 thẻ KPI, giờ hẹn nhận tại shop, danh sách món hàng, sửa icon voucher).<br>• Kiểm tra giỏ hàng, thanh toán & responsive toàn trang.<br>• Cập nhật hướng dẫn build JAR & chạy Docker trong `README.md`. | **8.** Xây dựng chức năng giỏ hàng *(Bài 7.2)*<br>**9.** Xây dựng chức năng đặt hàng *(Bài 7.3)*<br>**10.** Kiểm thử & triển khai ứng dụng Spring Boot *(Bài 8)* | • Slide Giỏ hàng, Đặt hàng (`@Transactional`), Tổng kết **70/70 Tests PASS** & Kiến trúc Triển khai JAR/Docker.<br>• **Demo**: Đặt hàng Hẹn nhận tại shop → Admin xác nhận; chạy `mvn test` pass 70/70 (nhấn mạnh `ConcurrentBookingTest` & `BookingApiControllerTest`); giới thiệu file `.jar` / Docker. |

> **Lưu ý về mục báo cáo**: 2 dòng *"Spring Data JPA và xây dựng CRUD"* bị lặp trong đề bài đã được gộp thành **1 chương thống nhất do TV3 phụ trách**.

### 2.2. Trách nhiệm Chung về Slide & Kịch bản Thuyết trình (4 người nối tiếp)

- **Tổng thời lượng dự kiến**: 12–15 phút (hoặc rút gọn 8 phút cho buổi seminar).
- **Phân chia làm Slide**: Mỗi thành viên soạn 3–4 slide cho chuyên đề của mình theo cùng 1 template (tông màu xanh mint/trắng của *Cún Cưng*). **TV2** tổng hợp bố cục & ảnh chụp giao diện, **TV4** kiểm tra kịch bản demo tổng thể và chuẩn bị sẵn file `target/cun-cung-0.0.1-SNAPSHOT.jar` dự phòng.

---

## PHẦN 3: CHECKLIST CHI TIẾT TÍNH NĂNG ĐÃ ĐIỀU CHỈNH & EXPECT (ACCEPTANCE CRITERIA)

### 👤 THÀNH VIÊN 1 (TV1) – Phase 1 (`✅ Đã hoàn thành`)

- **Task 1.1 – Chuẩn hóa DTO + Validation & Tách Service cho Quản lý Bác sĩ** (`✅`):
  - Files: `DoctorCreateRequest.java`, `DoctorManagementService.java`, `AdminDoctorController.java`, `admin/doctors.html`.
  - **Expect đạt được**: Bỏ trống tên / sai email / sai SĐT VN / mật khẩu < 6 ký tự → form hiển thị lỗi màu đỏ ngay dưới từng ô (`is-invalid` + `invalid-feedback`), không mất dữ liệu đã nhập; `AdminDoctorController` không còn chứa `@Transactional` hay `PasswordEncoder`.
- **Task 1.2 – `ApiExceptionHandler` JSON & `SecurityConfig` cho `/api/**`** (`✅`):
  - Files: `ApiErrorResponse.java`, `ApiExceptionHandler.java`, `SecurityConfig.java`.
  - **Expect đạt được**: Gọi `POST /api/v1/appointments` chưa login → `401 UNAUTHORIZED` JSON; sai role → `403 FORBIDDEN` JSON; thiếu trường → `400 VALIDATION_ERROR` kèm `fieldErrors`; trùng lịch bác sĩ → `409 BOOKING_CONFLICT` JSON; mọi route MVC vẫn redirect `/login` và `/access-denied` bình thường.
- **Task 1.3 – Liền mạch luồng Thêm thú cưng ↔ Đặt lịch (`returnToBooking`)** (`✅`):
  - Files: `MyPetController.java`, `customer/pets.html`, `customer/booking.html`.
  - **Expect đạt được**: Bấm *"Thêm thú cưng ngay/mới"* từ `/customer/booking` → thêm bé thành công tự chuyển về `/customer/booking?petId={newPetId}` chọn sẵn bé vừa tạo.

### 👤 THÀNH VIÊN 2 (TV2) – Phase 2 (`✅ Đã hoàn thành`)

- **Task 2.1 – Bộ RESTful API `/api/v1/**`** (`✅`):
  - Files: `BookingApiController.java`, `ServiceSummaryResponse.java`, `DoctorSummaryResponse.java`, `SlotAvailabilityResponse.java`, `AppointmentSummaryResponse.java`, `ServiceItemRepository.java`, `DoctorProfileRepository.java`.
  - **Expect đạt được**: 5 endpoint trả DTO JSON sạch, không lỗi `LazyInitializationException`; `POST /api/v1/appointments` dùng chung `AppointmentService` (khóa bi quan `PESSIMISTIC_WRITE`), đảm bảo khi $\ge 2$ khách đặt cùng slot bác sĩ thì chỉ 1 khách đặt trước nhận `201 Created`, khách sau nhận `409 Conflict`.
- **Task 2.2 – Nâng cấp `customer/booking.html` AJAX không reload & Stepper 4 bước động** (`✅`):
  - Files: `customer/booking.html`, `BookingController.java`.
  - **Expect đạt được**: Đổi Dịch vụ / Bác sĩ / Ngày gọi `fetch('/api/v1/availability/slots')` mượt mà không reload trang, không mất ghi chú triệu chứng; ô đã đặt/nghỉ bị khóa `disabled`; có nút chọn nhanh ngày (**Hôm nay**, **Ngày mai**, **+1 ngày**); Stepper 4 bước tự đánh dấu xanh theo tiến độ.
- **Task 2.3 – Modal Hủy lịch thân thiện trên `customer/appointments.html`** (`✅`):
  - Files: `customer/appointments.html`.
  - **Expect đạt được**: Nút **Hủy lịch** mở `#cancelAppointmentModal` hiển thị tóm tắt lịch + 3 chip lý do nhanh; hủy xong slot lập tức mở lại trạng thái **Còn trống**.

### 👤 THÀNH VIÊN 3 (TV3) – Phase 3 (`✅ Đã hoàn thành`)

- **Task 3.1 – Tìm kiếm, Sắp xếp & Phân trang phía DB (`Pageable` / `Page<T>`)** (`✅`):
  - Files: `AppointmentRepository.java`, `MedicalRecordRepository.java`, `AppointmentQueryService.java`, `BookingController.java`, `DoctorAppointmentController.java`, `AdminAppointmentController.java`, `AdminMedicalRecordController.java`.
  - **Expect đạt được**: Phân trang thực sự dưới SQL Server (`OFFSET ... FETCH NEXT`), chịu lỗi tốt khi truyền `?page=-1` hoặc `?page=999`, whitelist cột sắp xếp an toàn.
- **Task 3.2 – Giao diện Tìm kiếm, Sắp xếp & Phân trang trên 4 màn hình** (`✅`):
  - Files: `customer/appointments.html`, `doctor/appointments.html`, `admin/appointments.html`, `admin/medical-records.html`.
  - **Expect đạt được**: Chuyển trang giữ nguyên từ khóa, bộ lọc & chiều sắp xếp; link mã bệnh án `#MR-...` trên `admin/appointments.html` mở lọc đúng bệnh án đó (`/admin/medical-records?q={code}`).
- **Task 3.3 – Duyệt lịch nhanh cho Bác sĩ** (`✅`):
  - Files: `DoctorAppointmentController.java`, `doctor/appointments.html`.
  - **Expect đạt được**: Nút **Duyệt** trên danh sách gửi `returnTo=list`, giữ bác sĩ ở lại trang danh sách để duyệt liên tiếp nhiều lịch hẹn chỉ bằng 1 click mỗi ca.

### 👤 THÀNH VIÊN 4 (TV4) – Phase 4 (`✅ Đã hoàn thành`)

- **Task 4.1 – Rà soát & Hoàn thiện UX Quản lý Đơn hàng Admin** (`✅`):
  - Files: `admin/orders.html`.
  - **Expect đạt được**: Hiển thị rõ 4 thẻ KPI (`Tổng đơn hàng`, `Hẹn nhận`, `Giao hàng`, `Doanh thu`), giờ hẹn đến shop nhận, danh sách sản phẩm trong đơn & icon voucher chuẩn xác.
- **Task 4.2 – Mở rộng Bộ Kiểm thử Tự động (70/70 Tests PASS)** (`✅`):
  - Files: `BookingApiControllerTest.java` (6 test tích hợp mới).
  - **Expect đạt được**: `mvn clean package` chạy pass **70/70 tests** (`0 Failures`, `0 Errors`, `0 Skipped`).
- **Task 4.3 – Đóng gói Executable JAR & Docker** (`✅`):
  - Files: `Dockerfile`, `docker-compose.yml`, `.dockerignore`, `README.md`.
  - **Expect đạt được**: Build thành công `target/cun-cung-0.0.1-SNAPSHOT.jar`, sẵn sàng chạy `java -jar` hoặc `docker compose up --build -d`.

---

## PHẦN 4: TỔNG KẾT KIỂM THỬ (70/70 PASS) & KỊCH BẢN DEMO 4 THÀNH VIÊN

### 4.1. Bảng Tổng hợp Kết quả Kiểm thử Tự động (`mvn clean package`)

| STT | Lớp kiểm thử (`src/test/java/com/cuncung/`) | Số test | Kết quả | Phạm vi kiểm thử chính |
|---|---|---:|---|---|
| 1 | `BookingApiControllerTest` *(Mới – Phase 4)* | 6 | ✅ PASS | RESTful API `/api/v1/**`, `401/403/400/409`, hủy lịch mở slot, phân trang biên (`-1`, `999`), Doctor DTO Validation |
| 2 | `ConcurrentBookingTest` | 2 | ✅ PASS | Khóa bi quan `PESSIMISTIC_WRITE`: 4 khách đặt đồng thời 1 bác sĩ → đúng 1 thành công; Spa capacity = 2 → đúng 2 thành công |
| 3 | `BookingFlowIntegrationTest` | 14 | ✅ PASS | 7 kịch bản đặt lịch tích hợp + State Machine Admin, chặn thú cưng xóa mềm, bảo vệ lịch khi khóa bác sĩ |
| 4 | `SecurityAccessTest` | 24 | ✅ PASS | Đăng nhập/xuất, phân quyền 3 role, chặn truy cập chéo thú cưng (`403`), CRUD ca trực & giao diện |
| 5 | `StockConcurrencyTest` | 1 | ✅ PASS | Chống tranh chấp tồn kho đồng thời khi đặt hàng |
| 6 | `AppointmentServiceTest` | 5 | ✅ PASS | Unit Test nghiệp vụ đặt / hủy / duyệt lịch hẹn |
| 7 | `MedicalRecordServiceTest` | 3 | ✅ PASS | Unit Test lập hồ sơ bệnh án & đồng bộ cân nặng |
| 8 | `OrderServiceTest` | 5 | ✅ PASS | Unit Test đặt hàng `@Transactional`, trừ & hoàn kho |
| 9 | `PromotionServiceTest` | 6 | ✅ PASS | Unit Test áp dụng mã giảm giá |
| 10 | `AdminPetListingControllerTest` | 3 | ✅ PASS | Kiểm thử Controller quản trị thú cưng đang bán |
| 11 | `CunCungApplicationTests` | 1 | ✅ PASS | Khởi tạo Spring Context & Hibernate `ddl-auto=validate` |
| | **Tổng cộng** | **70** | **✅ 100% PASS** | **0 Failures · 0 Errors · 0 Skipped · `BUILD SUCCESS`** |

### 4.2. Kịch bản Demo Nối tiếp 4 Thành viên khi Bảo vệ Đồ án

1. **TV1 (Chủ nuôi, Thú cưng & Bảo mật)**:
   - Giới thiệu kiến trúc 3 tầng, Spring Bean/DI & phân quyền Spring Security 6.
   - Đăng nhập Khách hàng (`khach1@cuncung.vn` / `Test@123`) → thử vào `/admin` chứng minh bị chặn `403 Forbidden`; gọi `POST /api/v1/appointments` chưa login chứng minh trả `401` JSON.
   - Bấm *"Thêm thú cưng mới"* từ trang Đặt lịch (cố tình bỏ trống tên để show Validation inline → nhập đúng để tự quay lại trang Đặt lịch chọn sẵn bé vừa tạo).
2. **TV2 (Đặt lịch khám & RESTful API chống trùng lịch)**:
   - Trên `/customer/booking`: đổi Dịch vụ / Bác sĩ / Ngày để trình diễn lưới khung giờ tải động qua **REST API `GET /api/v1/availability/slots`** không reload trang, Stepper 4 bước tự cập nhật.
   - Chọn 1 ô giờ xanh còn trống → đặt lịch thành công (`APT-...`).
   - Mở tài khoản Khách khác (hoặc Postman `POST /api/v1/appointments` cùng bác sĩ & khung giờ) → ô giờ đã khóa đỏ (`BOOKED`) và API trả **`409 Conflict`** chặn trùng lịch bác sĩ.
   - Demo hủy lịch qua **Modal Hủy lịch** (chọn nhanh lý do) → slot mở xanh trở lại.
3. **TV3 (Bác sĩ, Bệnh án & Tìm kiếm/Phân trang)**:
   - Đăng nhập Bác sĩ (`bs.minh@cuncung.vn` / `Test@123`) → bấm **Duyệt** nhanh ngay trên bảng danh sách (không nhảy trang).
   - Lập **Hồ sơ khám bệnh** (cân nặng, triệu chứng, chẩn đoán, đơn thuốc, ngày tái khám) → lưu thành công (lịch tự chuyển `COMPLETED`, cân nặng thú cưng tự đồng bộ).
   - Demo đăng ký lịch nghỉ phép của bác sĩ để khóa slot & demo **Tìm kiếm + Sắp xếp cột (`▲/▼`) + Phân trang** giữ nguyên bộ lọc trên cổng Bác sĩ / Admin.
4. **TV4 (Giỏ hàng, Đặt hàng, Kiểm thử & Triển khai)**:
   - Demo mua phụ kiện → Giỏ hàng → Đặt hàng **Hẹn đến shop nhận** (khung 30p, miễn phí ship) → Admin kiểm tra giờ hẹn nhận & 4 thẻ KPI trên `/admin/orders`.
   - Chạy `mvn test` trực tiếp cho giảng viên xem **70/70 tests PASS** (nhấn mạnh `ConcurrentBookingTest` & `BookingApiControllerTest`).
   - Giới thiệu file `target/cun-cung-0.0.1-SNAPSHOT.jar` và `Dockerfile` / `docker-compose.yml` cho phần Triển khai (Bài 8).
