# 05. CẤU TRÚC SOURCE CODE VÀ LỘ TRÌNH TRIỂN KHAI

---

## 1. CẤU TRÚC THƯ MỤC DỰ KIẾN

- Thư mục gốc project: `C:\Users\Admin\Documents\2. HUTECH\spring-e2e\2410060219-cun-cung\`
- Maven `groupId`: `com.cuncung` · `artifactId`: `cun-cung` · Package gốc: **`com.cuncung`** (ngắn gọn, dễ nhớ)

```text
2410060219-cun-cung/
├── pom.xml                         # Khai báo dependency, phiên bản Java 21, Spring Boot 3.x
├── README.md                       # Giới thiệu, cách chạy, tài khoản demo
├── .gitignore
├── database/                       # Script SQL chạy trong SSMS
│   ├── 01_create_database.sql      # Tạo database CunCungDB
│   ├── 02_schema.sql               # Tạo bảng, PK, FK, UNIQUE, CHECK, INDEX
│   └── 03_seed_data.sql            # Dữ liệu demo
├── docs/                           # Tài liệu báo cáo
│   ├── 01-...md → 05-...md
│   ├── diagrams/                   # PlantUML / Mermaid
│   └── images/                     # Ảnh chụp giao diện (Giai đoạn 10)
├── uploads/                        # Ảnh người dùng upload (không commit)
└── src/
    ├── main/
    │   ├── java/com/cuncung/
    │   │   ├── CunCungApplication.java          # Hàm main – điểm khởi động
    │   │   │
    │   │   ├── config/                          # Cấu hình chung
    │   │   │   ├── WebMvcConfig.java            # Map /uploads/** ra thư mục ảnh
    │   │   │   ├── TimeConfig.java              # Bean Clock múi giờ Asia/Ho_Chi_Minh (dễ test)
    │   │   │   └── AppProperties.java           # Đọc cấu hình app.* (OTP, booking…)
    │   │   │
    │   │   ├── security/                        # Đăng nhập & phân quyền
    │   │   │   ├── SecurityConfig.java          # SecurityFilterChain, PasswordEncoder
    │   │   │   ├── CustomUserDetails.java       # Thông tin user đã đăng nhập
    │   │   │   ├── CustomUserDetailsService.java
    │   │   │   ├── RoleBasedSuccessHandler.java # Đăng nhập xong chuyển trang theo role
    │   │   │   └── CurrentUser.java             # Tiện ích lấy user hiện tại
    │   │   │
    │   │   ├── entity/                          # Ánh xạ bảng
    │   │   │   ├── BaseEntity.java              # id, createdAt, updatedAt dùng chung
    │   │   │   ├── Role.java, User.java, CustomerProfile.java, DoctorProfile.java
    │   │   │   ├── PhoneVerificationCode.java
    │   │   │   ├── Pet.java, ProductPetDetail.java   # Thú cưng của khách / chi tiết thú cưng đang bán
    │   │   │   ├── DoctorSchedule.java, DoctorTimeOff.java
    │   │   │   ├── ServiceItem.java, ServiceResource.java   # ServiceItem tránh trùng tên @Service; ServiceResource = khu grooming
    │   │   │   ├── Appointment.java, MedicalRecord.java
    │   │   │   ├── Category.java, Product.java, Cart.java, CartItem.java
    │   │   │   ├── Order.java, OrderItem.java   # @Table(name = "orders") – ORDER là từ khóa SQL
    │   │   │   ├── Promotion.java, PromotionUsage.java
    │   │   │   ├── ExpenseCategory.java, Expense.java
    │   │   │   └── enums/                       # AppointmentStatus, OrderStatus, Species…
    │   │   │
    │   │   ├── repository/                      # Interface Spring Data JPA
    │   │   │   ├── UserRepository.java, PetRepository.java, AppointmentRepository.java
    │   │   │   ├── DoctorProfileRepository.java # có findByIdForUpdate (@Lock)
    │   │   │   └── ... (mỗi Entity một Repository)
    │   │   │
    │   │   ├── dto/                             # Dữ liệu trao đổi
    │   │   │   ├── request/                     # Form gửi lên: RegisterRequest, BookingRequest, CheckoutRequest…
    │   │   │   └── response/                    # Dữ liệu hiển thị: AppointmentView, TimeSlotView, DashboardStats…
    │   │   │
    │   │   ├── service/                         # Business logic
    │   │   │   ├── AuthService.java             # Đăng ký
    │   │   │   ├── PhoneVerificationService.java
    │   │   │   ├── sms/SmsSender.java           # Interface
    │   │   │   ├── sms/LogSmsSender.java        # Bản dev: in OTP ra log
    │   │   │   ├── PetService.java, PetListingService.java   # Thú cưng của khách / trang thú cưng đang bán
    │   │   │   ├── DoctorService.java, DoctorScheduleService.java
    │   │   │   ├── ServiceItemService.java
    │   │   │   ├── AvailabilityService.java     # Tính khung giờ trống (bác sĩ + khu grooming)
    │   │   │   ├── AppointmentService.java      # Đặt / hủy / xác nhận / đổi lịch hẹn (khám + grooming) – có khóa
    │   │   │   ├── BookingValidator.java        # Gom toàn bộ BR-APT để tái sử dụng
    │   │   │   ├── MedicalRecordService.java
    │   │   │   ├── CategoryService.java, ProductService.java
    │   │   │   ├── CartService.java, OrderService.java, PromotionService.java
    │   │   │   ├── ExpenseService.java, ReportService.java
    │   │   │   ├── FileStorageService.java      # Lưu ảnh upload
    │   │   │   └── CodeGenerator.java           # Sinh mã APT-/ORD-/MR-
    │   │   │
    │   │   ├── controller/                      # Tiếp nhận request (chia theo khu vực)
    │   │   │   ├── publicsite/                  # HomeController, ProductController, PetListingController (/pets), AuthController…
    │   │   │   ├── customer/                    # ProfileController, MyPetController, BookingController (khám + dịch vụ), CartController, CheckoutController, MyOrderController…
    │   │   │   ├── doctor/                      # DoctorDashboardController, DoctorAppointmentController, DoctorBookingController (đặt lịch giúp), MedicalRecordController…
    │   │   │   └── admin/                       # AdminDashboardController, AdminUserController, AdminProductController, AdminAppointmentController, ReportController…
    │   │   │
    │   │   ├── exception/                       # Xử lý lỗi
    │   │   │   ├── BusinessException.java       # Lỗi nghiệp vụ chung
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   ├── AccessDeniedBusinessException.java
    │   │   │   ├── BookingConflictException.java
    │   │   │   ├── OutOfStockException.java
    │   │   │   └── GlobalExceptionHandler.java  # @ControllerAdvice
    │   │   │
    │   │   └── validation/                      # Annotation kiểm tra tự định nghĩa
    │   │       ├── PhoneNumber.java + PhoneNumberValidator.java
    │   │       └── PasswordMatches.java + PasswordMatchesValidator.java
    │   │
    │   └── resources/
    │       ├── application.properties           # Cấu hình chung
    │       ├── application-dev.properties       # Cấu hình máy local (đọc mật khẩu từ biến môi trường)
    │       ├── static/
    │       │   ├── css/style.css                # Màu kem, xanh pastel, cam nhạt
    │       │   ├── js/app.js, js/booking.js     # Tải khung giờ trống, xác nhận xóa…
    │       │   └── images/                      # Logo, banner, ảnh demo
    │       └── templates/                       # Thymeleaf
    │           ├── layout/                      # Khung trang dùng chung (fragments)
    │           │   ├── public.html, customer.html, doctor.html, admin.html
    │           │   └── fragments/ (header, footer, sidebar, pagination, alerts)
    │           ├── public/                      # home, about, products, product-detail, pets, pet-detail, services, promotions
    │           ├── auth/                        # login, register, verify-phone
    │           ├── customer/                    # profile, pets, booking, appointments, medical-records, cart, checkout, orders
    │           ├── doctor/                      # dashboard, schedule, appointments, appointment-detail, medical-record-form, history, profile
    │           ├── admin/                       # dashboard, users, customers, doctors, pet-listings, products, inventory, categories, services, appointments, medical-records, orders, promotions, expenses, reports
    │           └── error/                       # 403, 404, 500
    └── test/java/com/cuncung/
        ├── service/                             # Unit test: AppointmentServiceTest, OrderServiceTest, PromotionServiceTest…
        ├── security/                            # Test phân quyền URL (MockMvc)
        └── integration/                         # ConcurrentBookingIT, StockConcurrencyIT
```

### Quy ước đặt tên

| Loại | Quy ước | Ví dụ |
|---|---|---|
| Entity | Danh từ số ít, PascalCase | `Appointment` |
| Repository | `<Entity>Repository` | `AppointmentRepository` |
| Service | `<Nghiệp vụ>Service` | `AppointmentService` |
| Controller | `<Khu vực><Chức năng>Controller` | `AdminProductController` |
| DTO request | `<Hành động>Request` | `BookingRequest` |
| DTO response | `<Tên>View` | `TimeSlotView` |
| URL | chữ thường, gạch ngang | `/customer/medical-records` |
| Template | chữ thường, gạch ngang | `customer/medical-records.html` |

### Bản đồ URL chính

| Khu vực | Prefix | Quyền |
|---|---|---|
| Công khai | `/`, `/about`, `/products/**`, `/pets/**`, `/services`, `/promotions`, `/login`, `/register` | Ai cũng truy cập |
| Customer | `/account/**`, `/customer/**`, `/cart/**`, `/checkout/**` | CUSTOMER |
| Doctor | `/doctor/**` | DOCTOR |
| Admin | `/admin/**` | ADMIN |
| Tĩnh | `/css/**`, `/js/**`, `/images/**`, `/uploads/**` | Ai cũng truy cập |

---

## 2. LỘ TRÌNH TRIỂN KHAI CHI TIẾT

> Mỗi giai đoạn kết thúc bằng **điểm kiểm tra (checkpoint)** chạy được. Chỉ sang giai đoạn sau khi bạn gửi **TIẾP TỤC**.

```mermaid
flowchart LR
    G1["GĐ1<br/>Phân tích<br/>thiết kế"] --> G2["GĐ2<br/>Môi trường"] --> G3["GĐ3<br/>Khởi tạo<br/>project"] --> G4["GĐ4<br/>Backend nền<br/>+ Database"] --> G5["GĐ5<br/>Security"]
    G5 --> G6["GĐ6<br/>Customer"] --> G7["GĐ7<br/>Doctor"] --> G8["GĐ8<br/>Admin"] --> G9["GĐ9<br/>Kiểm thử"] --> G10["GĐ10<br/>Báo cáo"]
```

| GĐ | Bước nhỏ | Kết quả / Checkpoint |
|---|---|---|
| **1. Phân tích & thiết kế** | Nghiệp vụ, actor, use case, MVP, kiến trúc, database, ERD, cấu trúc code | Bộ tài liệu `docs/01–05` ✅ |
| **2. Môi trường** | 2.1 Kiểm tra Java (`java -version`) · 2.2 Cài JDK 21 + `JAVA_HOME` · 2.3 Cài Maven + PATH · 2.4 Cài SQL Server Developer/Express, bật **SQL Server Authentication**, bật **TCP/IP cổng 1433** · 2.5 Cài SSMS 20, tạo login `cuncung_app` · 2.6 Cài extension VS Code · 2.7 Kiểm tra kết nối bằng `sqlcmd` và SSMS | `java -version` = 21, `mvn -v` OK, đăng nhập SSMS bằng `cuncung_app` thành công |
| **3. Khởi tạo project** | 3.1 Tạo project bằng Spring Initializr trong VS Code · 3.2 Giải thích `pom.xml` · 3.3 Chạy `01_create_database.sql` · 3.4 Cấu hình `application.properties` + biến môi trường · 3.5 Tạo cấu trúc package · 3.6 Trang "Hello Cún Cưng" | `mvn spring-boot:run` chạy, mở http://localhost:8080 thấy trang chào, log không lỗi kết nối DB |
| **4. Backend nền & Database** | 4.1 Chạy `02_schema.sql` · 4.2 Entity + enum (nhóm tài khoản → thú cưng → bác sĩ → phòng khám → bán hàng → khuyến mãi → tài chính) · 4.3 Repository · 4.4 `ddl-auto=validate` chạy không lỗi · 4.5 `03_seed_data.sql` · 4.6 Exception + `GlobalExceptionHandler` + trang lỗi · 4.7 Layout Thymeleaf + Bootstrap (header, footer, alert, phân trang) | Ứng dụng khởi động với đủ 22 Entity; trang chủ hiển thị sản phẩm từ DB |
| **5. Đăng nhập & phân quyền** | 5.1 `SecurityConfig` + BCrypt · 5.2 Đăng ký Customer + validation · 5.3 Đăng nhập/đăng xuất, chuyển trang theo role · 5.4 Trang 403 · 5.5 OTP demo (gửi, nhập, hết hạn, giới hạn lần thử, cooldown) | Đăng nhập 3 tài khoản demo vào đúng khu vực; Customer vào `/admin` bị 403 |
| **6. Customer** | 6.1 Trang chủ · 6.2 Danh sách sản phẩm (tìm, lọc, phân trang) · 6.3 Chi tiết sản phẩm · 6.4 Giỏ hàng · 6.5 Checkout + khuyến mãi + trừ kho · 6.6 Lịch sử/hủy đơn · 6.7 Quản lý thú cưng · 6.8 Khung giờ trống · 6.9 **Đặt lịch khám có khóa** · 6.9b **Đặt dịch vụ grooming theo số chỗ** · 6.10 Xem/hủy lịch hẹn · 6.11 Hồ sơ khám · 6.12 Trang danh sách & chi tiết thú cưng đang bán · 6.13 Trang giới thiệu, dịch vụ, khuyến mãi, tài khoản | Mua hàng và đặt lịch trọn vẹn bằng tài khoản customer demo |
| **7. Doctor** | 7.1 Dashboard · 7.2 Lịch làm việc · 7.3 Danh sách lịch được phân công · 7.4 Chi tiết + lịch sử thú cưng · 7.5 Xác nhận / NO_SHOW · 7.6 Tạo/sửa hồ sơ khám · 7.7 Lịch sử khám · 7.8 Thông tin cá nhân · 7.9 Đặt lịch giúp khách gọi điện | Bác sĩ hoàn tất một ca khám, khách thấy hồ sơ |
| **8. Admin** | 8.1 Layout + Dashboard (Chart.js) · 8.2 Tài khoản · 8.3 Khách hàng · 8.4 Bác sĩ + ca làm việc + ngày nghỉ · 8.5 Thú cưng đang bán + upload ảnh · 8.6 Danh mục + sản phẩm + tồn kho (cảnh báo sắp hết hàng) · 8.7 Dịch vụ + cấu hình khu grooming · 8.8 Lịch hẹn (tạo giúp, xác nhận, hủy, đổi lịch, xử lý grooming) · 8.9 Hồ sơ khám · 8.10 Đơn hàng · 8.11 Khuyến mãi · 8.12 Thu chi · 8.13 Báo cáo | Admin quản lý đủ 14 màn hình |
| **9. Kiểm thử** | 9.1 Unit test Service (Mockito) · 9.2 Test phân quyền (MockMvc) · 9.3 Integration test trùng lịch & **đặt lịch đồng thời** (nhiều thread) · 9.4 Test tồn kho đồng thời · 9.5 Bảng test case Pass/Fail · 9.6 Sửa lỗi, tinh chỉnh responsive | `mvn test` xanh; bảng test case đầy đủ |
| **10. Báo cáo** | 10.1 Hoàn thiện 18 mục tài liệu · 10.2 Chụp ảnh giao diện · 10.3 README + tài khoản demo · 10.4 Kịch bản demo 10 phút · 10.5 Dàn ý thuyết trình | Bộ tài liệu nộp + sẵn sàng bảo vệ |

### Thứ tự ưu tiên nếu thiếu thời gian

1. **Không được bỏ:** Security 3 role, đặt lịch không trùng (có khóa), hồ sơ khám, giỏ hàng/đặt hàng/tồn kho, dashboard + báo cáo cơ bản, dữ liệu demo, test case nghiệp vụ chính.
2. **Có thể đơn giản hóa:** upload ảnh (dùng URL ảnh có sẵn), biểu đồ (1 biểu đồ doanh thu tháng), điều chỉnh lịch (hủy + tạo lại).
3. **Để hướng phát triển:** spa/grooming, thanh toán online, SMS thật, email, xuất Excel/PDF.

