# Cún Cưng – Pet Care & Veterinary Booking System

Ứng dụng web **Quản lý Phòng khám Thú y, Đặt lịch Khám & Spa Grooming và Thương mại điện tử Thú cưng** xây dựng trên **Java 21** và **Spring Boot 3.5.16**.

---

## 1. Công nghệ sử dụng

| Nhóm | Công nghệ / Phiên bản |
|---|---|
| **Backend** | Java 21, Spring Boot `3.5.16`, Spring MVC, Spring Data JPA (Hibernate), Jakarta Validation, Spring Security 6 (BCrypt), Lombok |
| **Frontend** | Thymeleaf, `thymeleaf-extras-springsecurity6`, Bootstrap `5.3.3`, Bootstrap Icons `1.11.3`, CSS/JS tùy biến |
| **Cơ sở dữ liệu** | Microsoft SQL Server (`mssql-jdbc`), `ddl-auto=validate` |
| **Build & Test** | Apache Maven `3.9+`, JUnit 5, Mockito, Spring Security Test |
| **Đóng gói** | Executable Fat JAR, Docker & Docker Compose |

---

## 2. Chức năng chính

- **Khách vãng lai (Public):** Xem trang chủ, danh sách dịch vụ Khám & Spa (`/services`), thú cưng (`/pets`), sản phẩm (`/products`), khuyến mãi (`/promotions`) và đặt lịch trực tiếp không cần đăng nhập (`/booking`).
- **Khách hàng (`ROLE_CUSTOMER`):** Quản lý hồ sơ cá nhân & xác thực OTP SĐT, quản lý danh sách thú cưng (`/customer/pets`), đặt lịch & quản lý lịch hẹn (`/customer/booking`, `/customer/appointments`), xem hồ sơ bệnh án điện tử, giỏ hàng và đặt mua sản phẩm/thú cưng.
- **Bác sĩ thú y (`ROLE_DOCTOR`):** Dashboard lịch khám trong ngày, quản lý ca trực & lịch nghỉ phép, xác nhận/hoàn tất lịch khám, lập hồ sơ bệnh án điện tử và đặt lịch giúp khách qua điện thoại.
- **Quản trị viên (`ROLE_ADMIN`):** Quản lý toàn diện người dùng, bác sĩ, danh mục, sản phẩm, thú cưng, khuyến mãi, lịch hẹn, đơn hàng, hồ sơ bệnh án, chi phí và báo cáo doanh thu/lợi nhuận.
- **RESTful API (`/api/v1/**`):** Tra cứu dịch vụ, bác sĩ, kiểm tra khung giờ trống theo thời gian thực (`/api/v1/availability/slots`) và đặt/hủy lịch hẹn.
- **Nghiệp vụ cốt lõi:** Chống trùng lịch bác sĩ & khu Spa theo khung **30 phút** bằng khóa bi quan (`PESSIMISTIC_WRITE`).

---

## 3. Cấu trúc dự án

```text
2410060219-cun-cung/
├── database/                              # Script SQL Server (chạy theo thứ tự 00 → 03)
│   ├── 00_create_login.sql                # Tạo SQL Login cuncung_app
│   ├── 01_create_database.sql             # Tạo database CunCungDB & cấp quyền
│   ├── 02_schema.sql                      # Tạo 23 bảng, khóa ngoại, ràng buộc & index
│   └── 03_seed_data.sql                   # Nạp dữ liệu mẫu (tài khoản, dịch vụ, bác sĩ, sản phẩm...)
├── src/
│   ├── main/
│   │   ├── java/com/cuncung/
│   │   │   ├── CunCungApplication.java    # Entry point Spring Boot
│   │   │   ├── config/                    # Cấu hình AppProperties, TimeConfig (Clock), WebMvcConfig (3)
│   │   │   ├── controller/                # Tầng điều khiển MVC & REST API (31)
│   │   │   │   ├── publicsite/            # Trang chủ, Dịch vụ, Sản phẩm, Thú cưng, Đặt lịch Guest, Auth (6)
│   │   │   │   ├── customer/              # Đặt lịch, Lịch hẹn, Thú cưng, Giỏ hàng, Thanh toán, Hồ sơ (7)
│   │   │   │   ├── doctor/                # Dashboard, Lịch khám, Ca trực, Bệnh án, Hồ sơ bác sĩ (5)
│   │   │   │   ├── admin/                 # Quản trị 12 phân hệ nghiệp vụ & báo cáo (12)
│   │   │   │   └── api/                   # BookingApiController (/api/v1/**) (1)
│   │   │   ├── dto/                       # Request DTO (13) & Response DTO (7)
│   │   │   ├── entity/                    # JPA Entities (24) & Enums (12)
│   │   │   ├── exception/                 # Custom Exceptions, GlobalExceptionHandler & ApiExceptionHandler (7)
│   │   │   ├── repository/                # 23 interface Spring Data JPA (JpaRepository)
│   │   │   ├── security/                  # Spring Security 6, BCrypt, phân quyền 3 role (5)
│   │   │   ├── service/                   # Tầng nghiệp vụ, đặt lịch chống trùng & sms/ OTP (21)
│   │   │   └── validation/                # Custom Bean Validation (@PhoneNumber) (4)
│   │   └── resources/
│   │       ├── application.properties     # Cấu hình chung (DB qua biến môi trường, UTF-8, port 8080)
│   │       ├── application-dev.properties # Cấu hình profile dev (tắt cache Thymeleaf)
│   │       ├── messages.properties        # Chuỗi thông điệp tiếng Việt UTF-8
│   │       ├── static/                    # Tài nguyên tĩnh (css/style.css, js/app.js, images/)
│   │       └── templates/                 # 55 template Thymeleaf + Bootstrap 5.3.3
│   │           ├── layout/                # 4 layout (public, customer, doctor, admin) & 4 fragments
│   │           ├── public/                # Trang công khai & đặt lịch Guest (9)
│   │           ├── auth/                  # Đăng nhập, đăng ký, xác thực OTP (3)
│   │           ├── customer/              # Cổng Khách hàng (13)
│   │           ├── doctor/                # Cổng Bác sĩ (6)
│   │           ├── admin/                 # Cổng Quản trị (13)
│   │           └── error/                 # Trang lỗi 403, 404, 500 (3)
│   └── test/java/com/cuncung/             # 11 lớp test (Unit, Security, API & Concurrency Integration)
├── Dockerfile                             # Multi-stage build (JDK 21 → JRE 21 Alpine)
├── docker-compose.yml                     # Khởi chạy nhanh container ứng dụng
└── pom.xml                                # Cấu hình Maven, Spring Boot 3.5.16 & Java 21
```

---

## 4. Hướng dẫn cài đặt & chạy dự án (Windows)

### Bước 1: Yêu cầu môi trường

| Công cụ | Phiên bản yêu cầu |
|---|---|
| **Git** | Mới nhất |
| **JDK** | **Java 21** (khuyến nghị Eclipse Temurin 21) |
| **Apache Maven** | **3.9+** |
| **SQL Server** | **2019 / 2022 Express** |
| **SSMS** *(tùy chọn)* | **20+** (SQL Server Management Studio) |

Kiểm tra nhanh trên PowerShell:

```powershell
git --version
java -version
mvn -v
sqlcmd -?
```

### Bước 2: Clone source code

```powershell
git clone https://github.com/Tino1505/j2ee-dat-lich-thu-y.git
cd j2ee-dat-lich-thu-y
```

### Bước 3: Bật SQL Authentication & cổng TCP `1433` (chỉ làm 1 lần)

1. **Bật Mixed Mode:** Mở SSMS kết nối `.\SQLEXPRESS` (Windows Authentication) → chuột phải Server → **Properties** → **Security** → chọn **SQL Server and Windows Authentication mode** → **OK**.
2. **Bật TCP/IP port `1433`:** Mở `SQLServerManager16.msc` (SQL Server 2022) → **SQL Server Network Configuration** → **Protocols for SQLEXPRESS** → **Enable** mục **TCP/IP** → tab **IP Addresses** → mục **IPAll**: xóa trống `TCP Dynamic Ports`, đặt `TCP Port` = `1433`.
3. **Restart SQL Server Service** (`SQL Server (SQLEXPRESS)`) và kiểm tra cổng:

```powershell
Test-NetConnection -ComputerName localhost -Port 1433
# Mong đợi: TcpTestSucceeded : True
```

### Bước 4: Khởi tạo Database `CunCungDB` và dữ liệu mẫu

Chạy đúng thứ tự 4 script trong thư mục `database/` bằng PowerShell (`-f 65001` để giữ đúng tiếng Việt UTF-8):

```powershell
sqlcmd -S ".\SQLEXPRESS" -E -C -f 65001 -i "database\00_create_login.sql"
sqlcmd -S ".\SQLEXPRESS" -E -C -f 65001 -i "database\01_create_database.sql"
sqlcmd -S ".\SQLEXPRESS" -E -C -f 65001 -i "database\02_schema.sql"
sqlcmd -S ".\SQLEXPRESS" -E -C -f 65001 -i "database\03_seed_data.sql"
```

*(Hoặc mở lần lượt `00` → `01` → `02` → `03` trong SSMS và nhấn `F5`).*

Kiểm tra đăng nhập tài khoản ứng dụng:

```powershell
sqlcmd -S "localhost,1433" -U cuncung_app -P "CunCung@2026" -C -Q "SELECT SUSER_SNAME() AS LoginName, DB_NAME() AS CurrentDB"
```

### Bước 5: Thiết lập biến môi trường

Ứng dụng đọc thông tin DB từ biến môi trường (xem [application.properties](src/main/resources/application.properties)):

| Biến môi trường | Bắt buộc | Mặc định | Giá trị local |
|---|---|---|---|
| `DB_USERNAME` | **Có** | *(trống)* | `cuncung_app` |
| `DB_PASSWORD` | **Có** | *(trống)* | `CunCung@2026` |
| `DB_HOST` | Không | `localhost` | `localhost` |
| `DB_PORT` | Không | `1433` | `1433` |
| `DB_NAME` | Không | `CunCungDB` | `CunCungDB` |
| `SPRING_PROFILES_ACTIVE` | Không | `dev` | `dev` |

Nạp cho phiên PowerShell hiện tại:

```powershell
$env:DB_USERNAME="cuncung_app"
$env:DB_PASSWORD="CunCung@2026"
```

Hoặc lưu cố định cho User Windows *(sau đó mở lại terminal / IDE)*:

```powershell
[Environment]::SetEnvironmentVariable("DB_USERNAME", "cuncung_app", "User")
[Environment]::SetEnvironmentVariable("DB_PASSWORD", "CunCung@2026", "User")
```

### Bước 6: Kiểm thử & khởi chạy ứng dụng

```powershell
# (Tùy chọn) Chạy bộ kiểm thử tự động
mvn test

# Khởi chạy Spring Boot tại cổng 8080
mvn spring-boot:run
```

Khi console hiển thị thông báo sau là ứng dụng đã sẵn sàng:

```text
==================================================
  Cun Cung Web App is running!
  URL: http://localhost:8080
==================================================
```

Truy cập trình duyệt:
- Trang chủ: **http://localhost:8080**
- Danh sách dịch vụ: **http://localhost:8080/services**
- Đặt lịch trực tuyến: **http://localhost:8080/booking**
- Đăng nhập: **http://localhost:8080/login**

---

## 5. Tài khoản Demo

| Vai trò | Email | Mật khẩu | Trang sau đăng nhập |
|---|---|---|---|
| **Admin** | `admin@cuncung.vn` | `Test@123` | `/admin/dashboard` |
| **Doctor** | `bs.minh@cuncung.vn`, `bs.lan@cuncung.vn` | `Test@123` | `/doctor/dashboard` |
| **Customer** | `khach1@cuncung.vn`, `khach2@cuncung.vn`, `khach3@cuncung.vn` | `Test@123` | `/` |

> *Chỉ dùng tài khoản mẫu trên môi trường phát triển/demo.*

---

## 6. Đóng gói Executable JAR & Docker

### Chạy bằng Fat JAR

```powershell
mvn clean package -DskipTests
$env:DB_USERNAME="cuncung_app"
$env:DB_PASSWORD="CunCung@2026"
java -jar target\cun-cung-0.0.1-SNAPSHOT.jar
```

### Chạy bằng Docker / Docker Compose

```powershell
# Build image
docker build -t cuncung-app .

# Hoặc chạy với Docker Compose
$env:DB_USERNAME="cuncung_app"
$env:DB_PASSWORD="CunCung@2026"
docker compose up --build -d
```

---

## 7. Xử lý lỗi thường gặp

| Lỗi | Nguyên nhân | Cách khắc phục |
|---|---|---|
| `Login failed for user '${DB_USERNAME}'` | Chưa nạp biến môi trường hoặc chưa mở lại terminal sau khi set User Env | Chạy lại Bước 5 rồi khởi động lại terminal/IDE |
| `Login failed for user 'cuncung_app'` | Chưa bật Mixed Mode, chưa restart SQL Server hoặc chưa chạy `00_create_login.sql` | Bật Mixed Mode, restart `MSSQL$SQLEXPRESS`, chạy `00_create_login.sql` |
| `TCP/IP connection to localhost:1433 failed` | Chưa bật TCP/IP hoặc sai cấu hình `TCP Dynamic Ports` / `TCP Port` | Làm lại Bước 3 đến khi `Test-NetConnection` trả `True` |
| `Schema-validation: missing table [...]` | Hibernate bật `ddl-auto=validate` nhưng chưa chạy `02_schema.sql` | Chạy `01_create_database.sql` và `02_schema.sql` |
| Lỗi font tiếng Việt trong dữ liệu mẫu | Chạy `sqlcmd` thiếu cờ UTF-8 `-f 65001` | Chạy lại `02_schema.sql` và `03_seed_data.sql` kèm `-f 65001` |
| Port `8080` đã bị chiếm | Có tiến trình khác đang dùng cổng `8080` | Dừng tiến trình cũ hoặc chạy kèm `--server.port=8081` |
