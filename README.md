# Cún Cưng – Pet Care & Veterinary Booking System

Đồ án môn **Phát triển ứng dụng với J2EE** – Website thương mại điện tử kết hợp quản lý phòng khám thú y và đặt lịch dịch vụ.

## Trạng thái dự án (Hoàn thành 10/10 giai đoạn 🎉)

| Giai đoạn | Nội dung | Trạng thái |
|---|---|---|
| 1 | Phân tích và thiết kế | ✅ Hoàn thành |
| 2 | Chuẩn bị môi trường | ✅ Hoàn thành – xem [07-giai-doan-2-chuan-bi-moi-truong.md](docs/07-giai-doan-2-chuan-bi-moi-truong.md) |
| 3 | Khởi tạo project | ✅ Hoàn thành – xem [08-giai-doan-3-khoi-tao-project.md](docs/08-giai-doan-3-khoi-tao-project.md) |
| 4 | Xây dựng backend | ✅ Hoàn thành – xem [09-giai-doan-4-backend-va-database.md](docs/09-giai-doan-4-backend-va-database.md) |
| 5 | Đăng nhập và phân quyền | ✅ Hoàn thành – xem [10-giai-doan-5-dang-nhap-va-phan-quyen.md](docs/10-giai-doan-5-dang-nhap-va-phan-quyen.md) |
| 6 | Chức năng Customer | ✅ Hoàn thành – xem [11-giai-doan-6-chuc-nang-customer.md](docs/11-giai-doan-6-chuc-nang-customer.md) |
| 7 | Chức năng Doctor | ✅ Hoàn thành – xem [12-giai-doan-7-chuc-nang-doctor.md](docs/12-giai-doan-7-chuc-nang-doctor.md) |
| 8 | Chức năng Admin | ✅ Hoàn thành – xem [13-giai-doan-8-chuc-nang-admin.md](docs/13-giai-doan-8-chuc-nang-admin.md) |
| 9 | Kiểm thử và hoàn thiện | ✅ Hoàn thành – xem [14-giai-doan-9-kiem-thu-va-hoan-thien.md](docs/14-giai-doan-9-kiem-thu-va-hoan-thien.md) |
| 10 | Hoàn thiện báo cáo | ✅ Hoàn thành – xem [15-bao-cao-tong-ket-do-an-j2ee.md](docs/15-bao-cao-tong-ket-do-an-j2ee.md) |

## Tài liệu dự án (thư mục `docs/`)

| File | Nội dung |
|---|---|
| [01-tong-quan-va-phan-tich-nghiep-vu.md](docs/01-tong-quan-va-phan-tich-nghiep-vu.md) | Tổng quan dự án, phân tích nghiệp vụ, actor, business rules |
| [02-chuc-nang-va-use-case.md](docs/02-chuc-nang-va-use-case.md) | Chức năng theo role, MVP vs mở rộng, Use Case, đặc tả UC đặt lịch |
| [03-kien-truc-he-thong.md](docs/03-kien-truc-he-thong.md) | Kiến trúc Layered, công nghệ, chống double booking, sequence/activity |
| [04-thiet-ke-database.md](docs/04-thiet-ke-database.md) | Thiết kế database, ERD, giải thích quan hệ, index, constraint |
| [05-cau-truc-source-va-lo-trinh.md](docs/05-cau-truc-source-va-lo-trinh.md) | Cấu trúc thư mục source code, lộ trình triển khai chi tiết |
| [06-danh-gia-giai-doan-1.md](docs/06-danh-gia-giai-doan-1.md) | Đánh giá kết quả Giai đoạn 1, rủi ro, điểm chờ xác nhận |
| [07-giai-doan-2-chuan-bi-moi-truong.md](docs/07-giai-doan-2-chuan-bi-moi-truong.md) | Giai đoạn 2: cài JDK, Maven, cấu hình SQL Server, SSMS, VS Code |
| [08-giai-doan-3-khoi-tao-project.md](docs/08-giai-doan-3-khoi-tao-project.md) | Giai đoạn 3: tạo project Spring Boot 3.5.16, kết nối CunCungDB |
| [09-giai-doan-4-backend-va-database.md](docs/09-giai-doan-4-backend-va-database.md) | Giai đoạn 4: 23 bảng SQL, 23 Entity, 23 Repository, Seed Data, Layout |
| [10-giai-doan-5-dang-nhap-va-phan-quyen.md](docs/10-giai-doan-5-dang-nhap-va-phan-quyen.md) | Giai đoạn 5: Spring Security 6, BCrypt, phân quyền 3 role, OTP 6 số |
| [11-giai-doan-6-chuc-nang-customer.md](docs/11-giai-doan-6-chuc-nang-customer.md) | Giai đoạn 6: Cổng Public, Giỏ hàng, Đặt hàng 2 hình thức, Đặt lịch Khám & Spa |
| [12-giai-doan-7-chuc-nang-doctor.md](docs/12-giai-doan-7-chuc-nang-doctor.md) | Giai đoạn 7: Cổng Bác sĩ, Ca trực & Nghỉ phép, Bệnh án, Đặt lịch qua điện thoại |
| [13-giai-doan-8-chuc-nang-admin.md](docs/13-giai-doan-8-chuc-nang-admin.md) | Giai đoạn 8: Cổng Quản trị 13 mô-đun, Đơn hàng, Tồn kho, Báo cáo Lợi nhuận ròng |
| [14-giai-doan-9-kiem-thu-va-hoan-thien.md](docs/14-giai-doan-9-kiem-thu-va-hoan-thien.md) | Giai đoạn 9: Bộ 30 test case Unit, Security & Concurrency Integration Test |
| [15-bao-cao-tong-ket-do-an-j2ee.md](docs/15-bao-cao-tong-ket-do-an-j2ee.md) | Giai đoạn 10: Báo cáo tổng kết đồ án môn học J2EE |
| [16-backend-coding-convention.md](docs/16-backend-coding-convention.md) | BE-01: Tài liệu kiến trúc Backend, quy ước đặt tên, exception & hướng dẫn tạo module mới |
| [17-data-dictionary-va-erd.md](docs/17-data-dictionary-va-erd.md) | BE-02: Biểu đồ ERD & Data Dictionary chi tiết cho 10 bảng cốt lõi Đặt lịch khám thú y |
| [18-be-integration-test-report.md](docs/18-be-integration-test-report.md) | BE-18 & Audit: Báo cáo kiểm thử tích hợp 7 kịch bản đặt lịch & tổng kết 63/63 test PASS |
| [diagrams/use-case.puml](docs/diagrams/use-case.puml) | Use Case Diagram dạng PlantUML |

## Công nghệ

Java 21 · Spring Boot 3.5.16 · Maven · Spring MVC · Spring Data JPA / Hibernate · Spring Security · Thymeleaf · Bootstrap 5 · Microsoft SQL Server · SSMS 20 · JUnit 5 · Mockito.

## Cấu trúc dự án (Project Structure)

```text
2410060219-cun-cung/
├── database/                              # Script SQL khởi tạo SQL Server (chạy theo thứ tự 00 → 03)
│   ├── 00_create_login.sql                # Tạo SQL Login cuncung_app
│   ├── 01_create_database.sql             # Tạo database CunCungDB & cấp quyền
│   ├── 02_schema.sql                      # Tạo 23 bảng, khóa chính/ngoại, ràng buộc & index
│   └── 03_seed_data.sql                   # Nạp dữ liệu mẫu (tài khoản, thú cưng, dịch vụ, lịch hẹn...)
├── docs/                                  # Tài liệu phân tích, thiết kế & báo cáo 10 giai đoạn
│   ├── 01-tong-quan-va-phan-tich-nghiep-vu.md ... 15-bao-cao-tong-ket-do-an-j2ee.md
│   └── diagrams/use-case.puml             # Biểu đồ Use Case (PlantUML)
├── src/
│   ├── main/
│   │   ├── java/com/cuncung/
│   │   │   ├── CunCungApplication.java    # Entry point Spring Boot
│   │   │   ├── config/                    # Cấu hình Web MVC, Upload, Resource, Scheduling (4 files)
│   │   │   ├── controller/                # Tầng điều khiển Spring MVC (35 files)
│   │   │   │   ├── publicsite/            # Trang công khai: Trang chủ, Dịch vụ, Sản phẩm, Auth (6)
│   │   │   │   ├── customer/              # Cổng Khách hàng: Đặt lịch, Lịch hẹn, Thú cưng, Giỏ hàng, Đơn hàng (8)
│   │   │   │   ├── doctor/                # Cổng Bác sĩ: Dashboard, Lịch trực, Lịch khám, Bệnh án (7)
│   │   │   │   └── admin/                 # Cổng Quản trị: Dashboard, Bác sĩ, Lịch hẹn, Đơn hàng, Kho, Báo cáo (14)
│   │   │   ├── dto/                       # Data Transfer Objects (14 files)
│   │   │   │   ├── request/               # Form/Request DTO có Bean Validation (11)
│   │   │   │   └── response/              # View/Response DTO, khung giờ khám (3)
│   │   │   ├── entity/                    # JPA Entities ánh xạ 23 bảng SQL + enums/ (38 files)
│   │   │   │   └── enums/                 # Trạng thái lịch hẹn, đơn hàng, vai trò, loại dịch vụ... (13)
│   │   │   ├── exception/                 # Custom Exceptions & GlobalExceptionHandler (7 files)
│   │   │   ├── repository/                # Spring Data JPA Repositories & @EntityGraph (24 files)
│   │   │   ├── security/                  # Spring Security 6, BCrypt, phân quyền 3 role (6 files)
│   │   │   ├── service/                   # Tầng nghiệp vụ & xử lý chống trùng lịch bác sĩ (17 files)
│   │   │   │   └── sms/                   # Dịch vụ gửi / giả lập mã OTP (2)
│   │   │   └── validation/                # Custom Bean Validation annotations & validators (5 files)
│   │   └── resources/
│   │       ├── application.properties     # Cấu hình chung (DB qua env, JPA validate, UTF-8, Thymeleaf)
│   │       ├── application-dev.properties # Cấu hình profile phát triển local (dev)
│   │       ├── messages.properties        # Message bundle tiếng Việt UTF-8 cho Thymeleaf #{...}
│   │       ├── static/                    # Tài nguyên tĩnh (css/, js/, images/)
│   │       └── templates/                 # Giao diện Thymeleaf + Bootstrap 5
│   │           ├── layout/                # Layout chung & fragments tái sử dụng (navbar, footer, ui-components)
│   │           ├── public/                # Trang chủ, danh sách dịch vụ, sản phẩm, thú cưng (7)
│   │           ├── auth/                  # Đăng nhập, đăng ký, quên mật khẩu / OTP (3)
│   │           ├── customer/              # Giao diện đặt lịch, lịch hẹn, hồ sơ thú cưng, đơn hàng (9)
│   │           ├── doctor/                # Giao diện Dashboard, ca trực, lịch khám, hồ sơ bệnh án (7)
│   │           ├── admin/                 # Giao diện quản trị hệ thống (14)
│   │           └── error/                 # Trang lỗi 403, 404, 500 (3)
│   └── test/java/com/cuncung/             # Bộ kiểm thử tự động JUnit 5 & Mockito (9 lớp test)
│       ├── CunCungApplicationTests.java   # Kiểm tra khởi tạo Spring Context
│       ├── controller/admin/              # Test Controller quản trị
│       ├── security/                      # SecurityAccessTest (phân quyền & render giao diện 3 role)
│       ├── service/                       # Unit Test: Appointment, MedicalRecord, Order, Promotion
│       └── integration/                   # Concurrency Test: chống double booking & tranh chấp tồn kho
├── pom.xml                                # Khai báo Maven, Spring Boot 3.5.16, Java 21 & dependencies
└── README.md                              # Tài liệu hướng dẫn tổng quan & cài đặt
```

> Xem chi tiết hơn về quy ước kiến trúc và lộ trình tại [docs/05-cau-truc-source-va-lo-trinh.md](docs/05-cau-truc-source-va-lo-trinh.md).

## Hướng dẫn cài đặt & chạy dự án (cho người mới bắt đầu)

Hướng dẫn chi tiết từng bước từ lúc máy chưa có source code cho đến khi kết nối xong SQL Server và mở được website tại `http://localhost:8080` (áp dụng trên Windows 10/11).

### Bước 1: Cài đặt phần mềm cần thiết

Cài đặt trước các công cụ sau (có thể cài bằng trình cài đặt từ trang chủ hoặc qua `winget` trong PowerShell):

| Công cụ | Phiên bản yêu cầu | Mục đích |
|---|---|---|
| **Git** | Mới nhất | Clone source code từ GitHub |
| **JDK** | **21** (khuyến nghị Eclipse Temurin 21) | Biên dịch & chạy ứng dụng Java / Spring Boot |
| **Apache Maven** | **3.9+** | Quản lý thư viện (`pom.xml`), chạy test và khởi động Spring Boot |
| **SQL Server** | **2022 Express** (hoặc 2019+) | Lưu trữ cơ sở dữ liệu `CunCungDB` |
| **SSMS** | **20+** (SQL Server Management Studio) | Quản lý SQL Server & chạy script SQL bằng giao diện |
| **VS Code** (khuyến nghị) | Mới nhất | Soạn thảo/chạy code (cài thêm `Extension Pack for Java` và `Spring Boot Extension Pack`) |

Nếu muốn cài nhanh JDK 21 qua `winget`, mở PowerShell và chạy:

```powershell
winget install EclipseAdoptium.Temurin.21.JDK
```

Kiểm tra các công cụ đã có trong `PATH` chưa:

```powershell
git --version
java -version
mvn -v
sqlcmd -?
```

> Xem hướng dẫn cài đặt từng bước kèm ảnh/lưu ý chi tiết tại [docs/07-giai-doan-2-chuan-bi-moi-truong.md](docs/07-giai-doan-2-chuan-bi-moi-truong.md).

---

### Bước 2: Clone source code từ GitHub

Mở **PowerShell** tại thư mục bạn muốn lưu dự án (ví dụ `C:\Projects`), chạy lệnh:

```powershell
git clone https://github.com/Tino1505/j2ee-dat-lich-thu-y.git
cd j2ee-dat-lich-thu-y
```

Cấu trúc chính bên trong thư mục dự án:
- `pom.xml`: khai báo Spring Boot `3.5.16`, Java `21` và các thư viện.
- `src/main/resources/application.properties`: cấu hình kết nối DB và cổng web (`8080`).
- `database/`: 4 script SQL khởi tạo login, database, 23 bảng và dữ liệu mẫu.
- `docs/`: toàn bộ tài liệu phân tích, thiết kế và hướng dẫn các giai đoạn.

---

### Bước 3: Cấu hình SQL Server để Spring Boot kết nối được

Mặc định khi mới cài SQL Server Express, đăng nhập bằng tài khoản SQL (`cuncung_app`) và kết nối qua cổng TCP `1433` đang **tắt**. Bạn cần bật cả 2 mục này **1 lần duy nhất**:

1. **Bật Mixed Mode Authentication (đăng nhập bằng tài khoản SQL):**
   - Mở **SSMS 20**, kết nối vào Server name `.\SQLEXPRESS` với Authentication = **Windows Authentication** (đánh dấu ☑ **Trust server certificate**).
   - Chuột phải vào tên server ở thanh *Object Explorer* → **Properties** → tab **Security** → chọn **SQL Server and Windows Authentication mode** → **OK**.
2. **Bật giao thức TCP/IP và cố định port `1433`:**
   - Nhấn `Win + R`, gõ `SQLServerManager16.msc` (với SQL Server 2022; bản 2019 là `SQLServerManager15.msc`) → **Enter**.
   - Mở **SQL Server Network Configuration** → **Protocols for SQLEXPRESS**.
   - Chuột phải **TCP/IP** → **Enable**.
   - Chuột phải **TCP/IP** → **Properties** → tab **IP Addresses** → kéo xuống cuối cùng mục **IPAll**:
     - **TCP Dynamic Ports**: xóa trống (không để số `0` hay bất kỳ số nào).
     - **TCP Port**: nhập `1433`.
   - Nhấn **OK**.
3. **Khởi động lại SQL Server Service để áp dụng cấu hình:**
   - Trong `SQL Server Configuration Manager` → **SQL Server Services** → chuột phải **SQL Server (SQLEXPRESS)** → **Restart** (hoặc mở PowerShell với quyền Administrator và chạy `Restart-Service 'MSSQL$SQLEXPRESS'`).
4. **Kiểm tra cổng `1433` đã mở chưa:**

```powershell
Test-NetConnection -ComputerName localhost -Port 1433
```

Kết quả có dòng `TcpTestSucceeded : True` là đạt.

---

### Bước 4: Khởi tạo Database `CunCungDB`, 23 bảng và dữ liệu mẫu

Chạy **đúng thứ tự 4 file SQL** trong thư mục `database/`:
1. [00_create_login.sql](database/00_create_login.sql) – tạo SQL Login `cuncung_app` (mật khẩu mặc định local: `CunCung@2026`)
2. [01_create_database.sql](database/01_create_database.sql) – tạo database `CunCungDB` (`Vietnamese_100_CI_AS`) và cấp quyền đọc/ghi cho `cuncung_app`
3. [02_schema.sql](database/02_schema.sql) – tạo toàn bộ 23 bảng, khóa chính/ngoại, ràng buộc và index
4. [03_seed_data.sql](database/03_seed_data.sql) – nạp dữ liệu mẫu (tài khoản demo, thú cưng, sản phẩm, dịch vụ, lịch hẹn, mã khuyến mãi...)

#### Cách 1 – Chạy nhanh bằng PowerShell (`sqlcmd`)

Đứng tại thư mục gốc `j2ee-dat-lich-thu-y`, chạy lần lượt 4 lệnh sau:

```powershell
sqlcmd -S ".\SQLEXPRESS" -E -C -f 65001 -i "database\00_create_login.sql"
sqlcmd -S ".\SQLEXPRESS" -E -C -f 65001 -i "database\01_create_database.sql"
sqlcmd -S ".\SQLEXPRESS" -E -C -f 65001 -i "database\02_schema.sql"
sqlcmd -S ".\SQLEXPRESS" -E -C -f 65001 -i "database\03_seed_data.sql"
```

> Lưu ý: Tham số `-E` dùng Windows Authentication quyền quản trị để khởi tạo DB, `-C` bỏ qua cảnh báo chứng chỉ tự ký local, và `-f 65001` giữ đúng font tiếng Việt UTF-8 trong dữ liệu mẫu.

#### Cách 2 – Chạy bằng giao diện SSMS 20

1. Kết nối vào `.\SQLEXPRESS` bằng **Windows Authentication**.
2. Nhấn `Ctrl + O`, mở lần lượt từng file theo đúng thứ tự `00` → `01` → `02` → `03` rồi nhấn **Execute** (`F5`) cho từng file.

#### Kiểm tra đăng nhập bằng tài khoản ứng dụng `cuncung_app`

```powershell
sqlcmd -S "localhost,1433" -U cuncung_app -P "CunCung@2026" -C -Q "SELECT SUSER_SNAME() AS DangNhapVoi, DB_NAME() AS DatabaseMacDinh"
```

Kết quả trả về `cuncung_app | CunCungDB` là database đã sẵn sàng.

---

### Bước 5: Cấu hình biến môi trường kết nối Database

Ứng dụng đọc thông tin kết nối DB từ biến môi trường (xem [application.properties](src/main/resources/application.properties)), **không hardcode mật khẩu trong source code**:

| Biến môi trường | Bắt buộc | Mặc định (nếu không đặt) | Giá trị khi chạy local |
|---|---|---|---|
| `DB_USERNAME` | **Có** | *(không có)* | `cuncung_app` |
| `DB_PASSWORD` | **Có** | *(không có)* | `CunCung@2026` |
| `DB_HOST` | Không | `localhost` | `localhost` |
| `DB_PORT` | Không | `1433` | `1433` |
| `DB_NAME` | Không | `CunCungDB` | `CunCungDB` |
| `SPRING_PROFILES_ACTIVE` | Không | `dev` | `dev` |

Chọn **1 trong 2 cách** sau trên PowerShell:

- **Cách A – Nạp tạm cho phiên terminal hiện tại** (mỗi lần mở terminal mới cần chạy lại 2 dòng này):

```powershell
$env:DB_USERNAME="cuncung_app"
$env:DB_PASSWORD="CunCung@2026"
```

- **Cách B – Lưu cố định vào Windows User Environment** (chỉ làm 1 lần, sau đó **tắt và mở lại** PowerShell / VS Code để nhận biến mới):

```powershell
[Environment]::SetEnvironmentVariable("DB_USERNAME", "cuncung_app", "User")
[Environment]::SetEnvironmentVariable("DB_PASSWORD", "CunCung@2026", "User")
```

---

### Bước 6: Kiểm thử & Khởi chạy website

Tại thư mục gốc `j2ee-dat-lich-thu-y`:

```powershell
# 1. Chạy kiểm thử tự động (30 test case: Unit + Security + Concurrency SQL Server)
# Lần đầu chạy Maven sẽ tự tải các thư viện về máy (cần Internet)
mvn test

# 2. Khởi chạy website Spring Boot (cổng mặc định 8080)
mvn spring-boot:run
```

Khi console hiển thị 2 dòng tương tự bên dưới là ứng dụng đã chạy thành công:

```text
Tomcat started on port 8080 (http) with context path '/'
Started CunCungApplication in ... seconds
```

Mở trình duyệt và truy cập:
- Trang chủ website: **http://localhost:8080**
- Trang đăng nhập: **http://localhost:8080/login**

---

### Tài khoản demo

| Vai trò | Email | Mật khẩu | Trang sau khi đăng nhập |
|---|---|---|---|
| **Admin** (duy nhất, cố định) | `admin@cuncung.vn` | `Test@123` | `/admin` (Quản trị hệ thống) |
| **Doctor** (Bác sĩ thú y) | `bs.minh@cuncung.vn`, `bs.lan@cuncung.vn` | `Test@123` | `/doctor` (Cổng bác sĩ) |
| **Customer** (Khách hàng) | `khach1@cuncung.vn`, `khach2@cuncung.vn`, `khach3@cuncung.vn` | `Test@123` | `/` (Mua sắm & đặt lịch) |

**Không dùng tài khoản demo trên môi trường production.**

---

### Bước 7: Xử lý các lỗi thường gặp cho người mới

| Lỗi gặp phải | Nguyên nhân phổ biến | Cách khắc phục |
|---|---|---|
| `Login failed for user '${DB_USERNAME}'` hoặc `Property 'username' is required` | Chưa đặt biến môi trường `DB_USERNAME` / `DB_PASSWORD`, hoặc vừa chạy `SetEnvironmentVariable` nhưng chưa mở lại terminal | Chạy lại Bước 5; nếu dùng Cách B hãy đóng hẳn VS Code/PowerShell rồi mở lại |
| `Login failed for user 'cuncung_app'` | Chưa bật Mixed Mode trên SQL Server, chưa restart SQL Server, hoặc chưa chạy `00_create_login.sql` | Làm lại Bước 3.1, restart `MSSQL$SQLEXPRESS` và chạy `00_create_login.sql` |
| `The TCP/IP connection to the host localhost, port 1433 has failed` | Chưa bật TCP/IP hoặc vẫn để `TCP Dynamic Ports` khác trống / sai port `1433` | Làm lại Bước 3.2 – 3.4 cho đến khi `Test-NetConnection -ComputerName localhost -Port 1433` trả `True` |
| `Schema-validation: missing table [...]` | Hibernate bật `ddl-auto=validate` nhưng bạn chưa chạy `02_schema.sql` vào `CunCungDB` | Chạy `01_create_database.sql` rồi `02_schema.sql` (Bước 4) |
| `'mvn' is not recognized` hoặc lỗi phiên bản Java | Chưa cài Maven/JDK 21 hoặc chưa thêm thư mục `bin` vào biến `PATH` | Cài đủ JDK 21 & Maven ở Bước 1, sau đó mở lại terminal kiểm tra `java -version` và `mvn -v` |
| Dữ liệu hiển thị trên web bị lỗi font tiếng Việt | Chạy `03_seed_data.sql` bằng `sqlcmd` nhưng thiếu cờ `-f 65001` | Chạy lại `02_schema.sql` và `03_seed_data.sql` kèm `-f 65001` |


---

## Bước 8: Đóng gói Executable JAR & Triển khai bằng Docker (Bài 8)

### 1. Đóng gói và chạy bằng Executable JAR (`java -jar`)

```powershell
# Đóng gói ứng dụng thành Fat JAR (tích hợp sẵn Tomcat nhúng)
mvn clean package -DskipTests

# Nạp biến môi trường DB và khởi chạy trực tiếp từ file JAR
$env:DB_USERNAME="cuncung_app"
$env:DB_PASSWORD="CunCung@2026"
java -jar target\cun-cung-0.0.1-SNAPSHOT.jar
```

### 2. Đóng gói & Chạy bằng Docker / Docker Compose

Dự án đã có sẵn [Dockerfile](Dockerfile) (multi-stage build JDK 21 → JRE 21 Alpine) và [docker-compose.yml](docker-compose.yml):

```powershell
# Build Docker Image
docker build -t cuncung-app .

# Hoặc chạy nhanh bằng Docker Compose (truyền biến môi trường DB)
$env:DB_USERNAME="cuncung_app"
$env:DB_PASSWORD="CunCung@2026"
docker compose up --build -d
```

Sau khi container khởi động, mở trình duyệt tại **http://localhost:8080** hoặc kiểm tra RESTful API tại **http://localhost:8080/api/v1/services**.
