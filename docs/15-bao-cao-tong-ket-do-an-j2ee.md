# BÁO CÁO TỔNG KẾT ĐỒ ÁN MÔN HỌC
## Đề tài: Hệ thống Thương mại điện tử & Quản lý Phòng khám Thú y – Cún Cưng (Pet Care & Veterinary Booking System)

**Môn học**: Phát triển ứng dụng với J2EE  
**Mã nguồn dự án**: `2410060219-cun-cung`  
**Repository**: https://github.com/Tino1505/j2ee-dat-lich-thu-y.git

---

## CHƯƠNG 1. TỔNG QUAN ĐỀ TÀI

### 1.1. Lý do chọn đề tài
Nhu cầu chăm sóc sức khỏe thú cưng, mua sắm thức ăn/phụ kiện và sử dụng dịch vụ Spa Grooming tại Việt Nam ngày càng tăng nhanh. Tuy nhiên, nhiều phòng khám thú y và cửa hàng thú cưng quy mô vừa và nhỏ vẫn quản lý lịch hẹn bằng sổ tay hoặc tin nhắn rời rạc, dễ xảy ra tình trạng **trùng ca khám của bác sĩ (double booking)**, **quá tải khu Spa**, **bán vượt tồn kho (overselling)** và khó theo dõi **lịch sử bệnh án** của từng thú cưng cũng như **lợi nhuận thực tế** sau khi trừ chi phí vận hành.

Đề tài **Cún Cưng – Pet Care & Veterinary Booking System** được xây dựng nhằm giải quyết trọn vẹn bài toán thực tế đó trên một nền tảng Web tập trung sử dụng công nghệ **Java 21 + Spring Boot 3.5.16 + Microsoft SQL Server**.

### 1.2. Đối tượng sử dụng (3 Actors chính & Khách vãng lai)
1. **Khách vãng lai (Guest)**: Xem trang chủ, danh mục thú cưng đang bán, sản phẩm phụ kiện, bảng giá dịch vụ khám & Spa, chương trình khuyến mãi, đăng ký tài khoản.
2. **Khách hàng (`ROLE_CUSTOMER`)**: Quản lý hồ sơ & xác thực SĐT bằng OTP 6 số; quản lý hồ sơ thú cưng riêng; mua sắm qua giỏ hàng và đặt hàng theo 2 hình thức (**Giao hàng tận nơi COD** hoặc **Hẹn đến cửa hàng nhận**); đặt lịch khám thú y với bác sĩ hoặc lịch Spa Grooming theo khung giờ 30 phút; tra cứu lịch sử bệnh án của thú cưng.
3. **Bác sĩ thú y (`ROLE_DOCTOR`)**: Xem tổng quan lịch khám trong ngày; xem ca trực hàng tuần và đăng ký khoảng nghỉ phép; duyệt/hủy/đánh dấu vắng mặt cho lịch khám; xem tiền sử bệnh án và **lập hồ sơ bệnh án** (tự động hoàn thành ca khám và đồng bộ cân nặng thú cưng); hỗ trợ **đặt lịch qua điện thoại giúp khách** (`BR-APT-20`).
4. **Quản trị viên (`ROLE_ADMIN` – tài khoản duy nhất, `UX_users_single_admin`)**: Quản trị toàn diện 13 phân hệ gồm tài khoản, đội ngũ bác sĩ & ca trực, thú cưng đang bán, danh mục, sản phẩm & tồn kho, dịch vụ & sức chứa khu Spa, điều phối lịch hẹn, tra cứu bệnh án, xử lý đơn hàng 2 hình thức nhận, mã khuyến mãi, chi phí vận hành và báo cáo Doanh thu – Chi phí – Lợi nhuận ròng.

---

## CHƯƠNG 2. CÔNG NGHỆ SỬ DỤNG & KIẾN TRÚC HỆ THỐNG

### 2.1. Ngăn xếp công nghệ (Tech Stack)
- **Ngôn ngữ & Runtime**: Java 21 (Eclipse Temurin JDK 21)
- **Framework Backend**: Spring Boot 3.5.16 (Spring Web MVC, Spring Data JPA / Hibernate 6.6, Spring Security 6, Spring Validation, Spring Boot DevTools)
- **Build Tool**: Apache Maven 3.9.16
- **Giao diện (SSR)**: Thymeleaf + `thymeleaf-extras-springsecurity6` + Bootstrap 5.3.3 + Bootstrap Icons
- **Cơ sở dữ liệu**: Microsoft SQL Server 2022 Express (`.\SQLEXPRESS`, DB `CunCungDB`) + SSMS 20 + JDBC Driver `mssql-jdbc`
- **Kiểm thử**: JUnit 5, Mockito, AssertJ, Spring Security Test (MockMvc)

### 2.2. Kiến trúc phân tầng (Layered Architecture)
Ứng dụng tuân thủ chặt chẽ kiến trúc 4 tầng với `spring.jpa.open-in-view=false`:
1. **Presentation Layer (`controller/`, `templates/`, `static/`)**: 31 Controller phân tách rõ 4 gói `publicsite/`, `customer/`, `doctor/`, `admin/` kết hợp 47 mẫu Thymeleaf và 4 layout riêng (`public.html`, `customer.html`, `doctor.html`, `admin.html`).
2. **Security & Validation Layer (`security/`, `validation/`, `exception/`)**: `SecurityFilterChain`, `CustomUserDetailsService`, `RoleBasedSuccessHandler`, `CurrentUser`, custom annotation `@PhoneNumber` & `@PasswordMatches`, `GlobalExceptionHandler`.
3. **Business Logic Layer (`service/`)**: 16 lớp xử lý toàn bộ nghiệp vụ, giao dịch `@Transactional`, khóa đồng thời và tính toán báo cáo.
4. **Data Access Layer (`entity/`, `repository/`)**: 23 Entity (`ddl-auto=validate`) + 12 Enum + 23 Spring Data JPA Repository.

---

## CHƯƠNG 3. THIẾT KẾ CƠ SỞ DỮ LIỆU & GIẢI PHÁP KỸ THUẬT TRỌNG TÂM

### 3.1. Cơ sở dữ liệu 23 bảng trên SQL Server
Lược đồ được chuẩn hóa trong [02_schema.sql](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/database/02_schema.sql) và dữ liệu mẫu trong [03_seed_data.sql](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/database/03_seed_data.sql), gồm 4 nhóm bảng:
- **Nhóm Tài khoản & Xác thực**: `roles`, `users`, `customer_profiles`, `doctor_profiles`, `phone_verification_codes`.
- **Nhóm Thú cưng, Khám bệnh & Dịch vụ**: `pets`, `doctor_schedules`, `doctor_time_offs`, `service_resources`, `services`, `appointments`, `medical_records`.
- **Nhóm Bán hàng & Khuyến mãi**: `categories`, `products`, `product_pet_details`, `carts`, `cart_items`, `promotions`, `orders`, `order_items`, `promotion_usages`.
- **Nhóm Tài chính**: `expense_categories`, `expenses`.

Các ràng buộc nổi bật ở mức Database:
- Filtered Unique Index `UX_users_single_admin`: đảm bảo toàn hệ thống chỉ tồn tại **duy nhất 1 tài khoản `ROLE_ADMIN`**.
- `CK_orders_delivery`: đảm bảo logic địa chỉ giao hàng / giờ hẹn nhận phù hợp theo `fulfillment_method`.

### 3.2. Giải pháp kỹ thuật trọng tâm

#### 1. Chống đặt trùng lịch đồng thời (Double Booking) bằng Pessimistic Locking
Trong [AppointmentService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/AppointmentService.java):
- Áp dụng `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`WITH (UPDLOCK, ROWLOCK)` trên SQL Server) theo **thứ tự khóa cố định** để tránh Deadlock:
  1. Khóa dòng `DoctorProfile` (nếu dịch vụ là `VET_EXAM`) hoặc dòng `ServiceResource` (nếu là `GROOMING`).
  2. Khóa tiếp dòng `Pet` được đặt lịch.
- Kiểm tra trùng khoảng thời gian theo công thức chuẩn `ExistingStart < NewEnd AND ExistingEnd > NewStart` cho: thú cưng, ca trực bác sĩ, lịch nghỉ bác sĩ, và công suất khu vực Spa (`capacity = 2`).

#### 2. Chống bán vượt tồn kho (Overselling) bằng Atomic Conditional Update
Trong [ProductRepository.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/repository/ProductRepository.java) và [OrderService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/OrderService.java):
- Trừ tồn kho bằng câu lệnh SQL nguyên tử:
  `UPDATE Product p SET p.stockQuantity = p.stockQuantity - :qty WHERE p.id = :productId AND p.visible = true AND p.stockQuantity >= :qty`
- Chỉ khi số dòng cập nhật trả về `1` mới cho phép tạo đơn hàng; nếu trả về `0`, ném `OutOfStockException` và rollback toàn bộ transaction.
- Áp dụng cơ chế tương tự cho `incrementUsedCountIfAvailable` đối với mã khuyến mãi, và hoàn trả cả tồn kho lẫn lượt dùng voucher khi hủy đơn (`BR-ORD-05`, `BR-ORD-13`).

#### 3. Bảo mật & Xác thực
- Mật khẩu và mã OTP 6 chữ số được băm bằng **BCrypt (strength 10)**.
- Phân quyền URL chặt chẽ tại [SecurityConfig.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/security/SecurityConfig.java): `/admin/**` (`ADMIN`), `/doctor/**` (`DOCTOR`), `/customer/**`, `/account/**`, `/cart/**`, `/checkout/**` (`CUSTOMER`).

---

## CHƯƠNG 4. THỐNG KÊ MÃ NGUỒN & KẾT QUẢ KIỂM THỬ

### 4.1. Thống kê quy mô dự án đã hoàn thiện
- **Tổng số lớp Java nghiệp vụ (`src/main/java`)**: **137 files** (gồm 31 Controller, 16 Service/SMS/Util, 23 Repository, 23 Entity, 12 Enum, và các lớp Config, Security, Validation, Exception, DTO).
- **Giao diện Thymeleaf (`templates/`)**: **47 files HTML** (4 layout + alerts fragment + 42 trang chức năng & trang lỗi).
- **Script Database (`database/`)**: **4 files SQL** (tạo login, database, 23 bảng và dữ liệu mẫu tiếng Việt có dấu).
- **Tài liệu dự án (`docs/`)**: **15 tài liệu markdown** + biểu đồ Use Case PlantUML.

### 4.2. Kết quả kiểm thử tự động (`mvn test`)
Toàn bộ **8 bộ kiểm thử / 30 test cases** đều đạt kết quả thành công (`Tests run: 30, Failures: 0, Errors: 0, Skipped: 0 – BUILD SUCCESS`):
- `CunCungApplicationTests` (1/1): Khởi động Spring Context & xác thực 23 bảng SQL Server (`ddl-auto=validate`).
- `SecurityAccessTest` (7/7): Kiểm thử phân quyền MockMvc cho 3 vai trò và trang Public.
- `PromotionServiceTest` (6/6): Kiểm thử quy tắc mã khuyến mãi `PERCENT`/`FIXED`, hạn dùng, đơn tối thiểu, giới hạn lượt.
- `OrderServiceTest` (5/5): Kiểm thử đặt đơn `DELIVERY` / `IN_STORE`, hết hàng và quy tắc hủy đơn hoàn kho.
- `AppointmentServiceTest` (5/5): Kiểm thử đặt lịch online, đặt qua điện thoại (`BR-APT-20`), kiểm tra slot 30 phút và giới hạn khu Spa.
- `MedicalRecordServiceTest` (3/3): Kiểm thử lập bệnh án tự động hoàn tất ca khám và cập nhật cân nặng thú cưng.
- `ConcurrentBookingTest` (2/2 – chạy trên SQL Server thực): 4 luồng đồng thời đặt 1 khung giờ Bác sĩ → chỉ **1 luồng thành công**; 4 luồng đặt 1 khung giờ Spa (`capacity = 2`) → đúng **2 luồng thành công**.
- `StockConcurrencyTest` (1/1 – chạy trên SQL Server thực): 5 luồng đồng thời mua sản phẩm tồn kho `= 2` → đúng **2 luồng thành công**, tồn kho cuối `= 0`.

---

## CHƯƠNG 5. HƯỚNG DẪN CÀI ĐẶT, CHẠY DEMO & ĐÁNH GIÁ

### 5.1. Quy trình chạy ứng dụng trên máy mới
1. Cài đặt JDK 21, Maven 3.9+, SQL Server 2022 Express (bật TCP/IP port `1433`).
2. Chạy lần lượt 4 file SQL trong thư mục `database/`: `00_create_login.sql` -> `01_create_database.sql` -> `02_schema.sql` -> `03_seed_data.sql`.
3. Thiết lập biến môi trường `DB_USERNAME=cuncung_app` và `DB_PASSWORD=CunCung@2026`.
4. Chạy kiểm thử và khởi động ứng dụng tại thư mục `2410060219-cun-cung`:
   ```powershell
   mvn test
   mvn spring-boot:run
   ```
5. Truy cập `http://localhost:8080` và đăng nhập bằng các tài khoản demo có sẵn (mật khẩu chung `Test@123`):
   - **Admin**: `admin@cuncung.vn`
   - **Bác sĩ**: `bs.minh@cuncung.vn`, `bs.lan@cuncung.vn`
   - **Khách hàng**: `khach1@cuncung.vn`, `khach2@cuncung.vn`, `khach3@cuncung.vn`

### 5.2. Hướng phát triển mở rộng trong tương lai
- Tích hợp cổng thanh toán trực tuyến (VNPay / MoMo) bên cạnh hình thức COD và thanh toán tại quầy.
- Kết nối nhà cung cấp SMS Brandname hoặc Zalo ZNS thay cho `LogSmsSender` khi triển khai Production.
- Tự động nhắc lịch tiêm phòng định kỳ và lịch tái khám qua Email / SMS cho chủ nuôi.
- Hỗ trợ tải lên hình ảnh thật (Upload ảnh đại diện, ảnh thú cưng bán, ảnh sản phẩm) kết hợp lưu trữ Cloud/MinIO.

