# HƯỚNG DẪN CÀI ĐẶT VÀ CHẠY CHƯƠNG TRÌNH – WEBSITE CÚN CƯNG

Tài liệu này hướng dẫn cài đặt môi trường, cấu hình cơ sở dữ liệu và khởi chạy website **Cún Cưng** (Đặt lịch khám thú cưng – Java 21 / Spring Boot 3.5.16).

---

## 1. Yêu cầu môi trường

- **Hệ điều hành:** Windows 10/11, macOS hoặc Linux.
- **JDK:** OpenJDK 21 (khuyến nghị Eclipse Temurin 21 LTS). Kiểm tra bằng lệnh:
  ```powershell
  java -version
  ```
- **Maven:** Không bắt buộc cài đặt sẵn vì dự án đã tích hợp Maven Wrapper (`mvnw.cmd` trên Windows, `./mvnw` trên macOS/Linux).
- **IDE (tùy chọn):** IntelliJ IDEA hoặc Visual Studio Code (Extension Pack for Java).
- **Cơ sở dữ liệu:**
  - Chế độ Demo / Học tập: dùng sẵn **H2 Database** (không cần cài đặt thêm).
  - Chế độ Phát triển / Triển khai: **Microsoft SQL Server 2019/2022** (SQL Server Authentication bật sẵn).

---

## 2. Tải mã nguồn và chạy nhanh trên máy cá nhân (Profile `demo` – H2 trong bộ nhớ)

Đây là cách nhanh nhất để giảng viên và sinh viên chạy thử toàn bộ chức năng với dữ liệu mẫu.

1. Tải mã nguồn từ GitHub:
   ```powershell
   git clone https://github.com/Tino1505/j2ee-dat-lich-thu-y.git
   cd j2ee-dat-lich-thu-y
   ```
2. Mở terminal tại thư mục gốc của dự án và chạy ứng dụng:
   ```powershell
   # Windows PowerShell / CMD
   .\mvnw.cmd spring-boot:run

   # macOS / Linux
   ./mvnw spring-boot:run
   ```
3. Mở trình duyệt và truy cập: **http://localhost:8080**
4. Nếu cổng `8080` đang được ứng dụng khác sử dụng, đổi cổng qua biến môi trường `PORT`:
   ```powershell
   $env:PORT="8089"
   .\mvnw.cmd spring-boot:run
   ```

> **Lưu ý:** Ở profile `demo`, dữ liệu mẫu nằm trong RAM và sẽ được tạo lại mới mỗi lần khởi động lại ứng dụng. Nếu muốn giữ lại dữ liệu giữa các lần chạy trên máy cá nhân, sử dụng `start-local.bat` (Windows) hoặc `start-local.command` (macOS/Linux).

---

## 3. Tài khoản kiểm thử cục bộ (chỉ có ở profile `demo` / `local` / `test`)

| Vai trò | Email đăng nhập | Ghi chú |
|---|---|---|
| Quản trị viên (`ROLE_ADMIN`) | `admin@cuncung.vn` | Mật khẩu mẫu cục bộ xem trong `README.md` |
| Bác sĩ thú y (`ROLE_DOCTOR`) | `bs.minh@cuncung.vn` | Mật khẩu mẫu cục bộ xem trong `README.md` |
| Khách hàng (`ROLE_CUSTOMER`) | `khach1@cuncung.vn` | Đã xác nhận SĐT, có sẵn thú cưng và lịch hẹn mẫu |

*(Không có mật khẩu quản trị mặc định ở profile `prod`.)*

---

## 4. Cấu hình chạy với Microsoft SQL Server (Profile `dev` / `prod`)

### Bước 1: Tạo cơ sở dữ liệu trống trên SQL Server
Chạy tệp `database/sqlserver/00-create-database.sql` trên SQL Server Management Studio (SSMS) hoặc tạo database trống tên `CunCungDB`.

### Bước 2: Thiết lập biến môi trường (tham khảo `.env.example`)
Không ghi mật khẩu thật vào tệp `application-*.properties` hay mã nguồn. Truyền thông tin qua biến môi trường:

```powershell
$env:SPRING_PROFILES_ACTIVE="dev"
$env:DB_HOST="localhost"
$env:DB_PORT="1433"
$env:DB_NAME="CunCungDB"
$env:DB_USERNAME="<ten_dang_nhap_sql>"
$env:DB_PASSWORD="<mat_khau_sql>"
.\mvnw.cmd spring-boot:run
```

Khi khởi động trên database trống, **Flyway** tự động chạy lần lượt 3 tệp migration trong `src/main/resources/db/migration/sqlserver/`:
- `V1__initial_schema.sql`
- `V2__clinical_workflow_and_audit.sql`
- `V3__explicit_payments.sql`

*(Tùy chọn: để nạp dữ liệu mẫu trên SQL Server cho mục đích demo học tập, chạy thêm `database/sqlserver/02-demo-data.sql` và kiểm tra bằng `03-check-data.sql`.)*

---

## 5. Chạy bộ kiểm thử tự động

Chạy toàn bộ 99 bài kiểm thử JUnit 5 (bao gồm ArchUnit, Unit Test, Security Test, Booking Concurrency Test và Stock/Order Concurrency Test):

```powershell
.\mvnw.cmd test
```

Kiểm tra sức khỏe ứng dụng khi đang chạy:
```text
GET http://localhost:8080/actuator/health
```
