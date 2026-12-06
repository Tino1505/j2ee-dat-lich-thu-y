# HƯỚNG DẪN TỪNG BƯỚC CHUẨN BỊ & CHẠY DEMO DỰ ÁN CÚN CƯNG

> **Mục tiêu tài liệu:** Bất kỳ thành viên nào trong nhóm 4 người cũng có thể tự cài đặt môi trường, khởi chạy dự án **Cún Cưng** từ đầu và thực hiện trọn vẹn kịch bản Demo 3 phút (cả trường hợp **Thành công** và **Lỗi**) mà không cần hỏi người khác.

---

## 1. Giới thiệu Dự án

- **Tên dự án:** Cún Cưng – Pet Care & Veterinary Booking System (`com.cuncung:cun-cung:0.0.1-SNAPSHOT`)
- **Mục tiêu:** Website quản lý phòng khám thú y, đặt lịch Khám bệnh & Spa Grooming theo khung 30 phút (chống trùng lịch bác sĩ bằng khóa bi quan) và thương mại điện tử thú cưng/sản phẩm.
- **Chức năng Demo chuyên đề:** Luồng công khai **Xem danh sách Dịch vụ (`/services`) → Đặt lịch Khám bệnh / Spa (`/booking`) → Xác nhận lịch hẹn (`/booking/success/{id}`)** (không cần đăng nhập).
- **Công nghệ thực tế (đã xác minh từ `pom.xml`):**
  - Java `21` · Spring Boot `3.5.16` · Apache Maven `3.9+`
  - Spring MVC · Spring Data JPA / Hibernate (`ddl-auto=validate`) · Spring Security 6 · Jakarta Bean Validation
  - **Thymeleaf** (`spring-boot-starter-thymeleaf` + `thymeleaf-extras-springsecurity6`)
  - **Bootstrap `5.3.3`** + **Bootstrap Icons `1.11.3`** (CDN jsDelivr) + Custom CSS (`static/css/style.css`)
  - Microsoft SQL Server (`mssql-jdbc`)

---

## 2. Yêu cầu Môi trường

| Thành phần | Phiên bản yêu cầu | Ghi chú kiểm chứng |
|---|---|---|
| **JDK (Java)** | **Java 21 LTS** (ví dụ: Eclipse Temurin `21.0.13`) | Bắt buộc khớp `<java.version>21</java.version>` trong `pom.xml` |
| **Apache Maven** | **3.9.x** (đã kiểm thử trên `3.9.16`) | Dùng để build & chạy `mvn spring-boot:run` |
| **SQL Server** | **SQL Server 2019 / 2022** (Express hoặc Developer) | Bật TCP/IP trên cổng mặc định `1433`, chế độ xác thực Mixed Mode (SQL + Windows Auth) |
| **SSMS** | SQL Server Management Studio 19 / 20 | Dùng để chạy 4 script khởi tạo database trong thư mục `database/` |
| **IDE** | VS Code (Extension Pack for Java + Spring Boot) hoặc IntelliJ IDEA | Dùng để mở 2 file code minh họa khi demo |
| **Trình duyệt** | Chrome hoặc Microsoft Edge | **Cần kết nối Internet** để tải Bootstrap 5.3.3 & Bootstrap Icons từ CDN |

---

## 3. Cài đặt & Chuẩn bị Môi trường (Từng bước)

### Bước 3.1. Kiểm tra Java và Maven
Mở **PowerShell** hoặc **Command Prompt** và chạy:
```powershell
java -version
mvn -version
```
Kết quả đạt yêu cầu:
- `java -version` hiển thị `openjdk version "21.x.x"`.
- `mvn -version` hiển thị `Apache Maven 3.9.x` và dòng `Java version: 21.x.x`.

### Bước 3.2. Chuẩn bị Database SQL Server (`CunCungDB`)
1. Mở **SQL Server Configuration Manager** → đảm bảo dịch vụ `SQL Server (MSSQLSERVER)` đang **Running** và giao thức **TCP/IP** trên cổng `1433` ở trạng thái **Enabled**.
2. Mở **SQL Server Management Studio (SSMS)**, đăng nhập bằng tài khoản quản trị (`sa` hoặc Windows Authentication).
3. Mở và chạy lần lượt **4 file SQL** trong thư mục `database/` theo đúng thứ tự:
   1. `database/00_create_login.sql` — Tạo SQL Login cho ứng dụng (đổi mật khẩu theo ý bạn trước khi chạy nếu cần).
   2. `database/01_create_database.sql` — Tạo database `CunCungDB` và cấp quyền cho user.
   3. `database/02_schema.sql` — Tạo đầy đủ 23 bảng, khóa chính, khóa ngoại, ràng buộc và index.
   4. `database/03_seed_data.sql` — Nạp sẵn dữ liệu mẫu (dịch vụ Khám & Spa, bác sĩ, lịch trực, sản phẩm và các tài khoản demo).

### Bước 3.3. Mở Source code trong IDE
1. Mở **VS Code** → `File` → `Open Folder...` → chọn thư mục `2410060219-cun-cung`.
2. Mở sẵn 2 tab file code cần trình chiếu trong lúc Demo để chuyển cửa sổ thật nhanh:
   - `src/main/java/com/cuncung/controller/publicsite/PublicBookingController.java`
   - `src/main/resources/templates/public/booking.html`

---

## 4. Cấu hình Project

Dự án đọc thông tin kết nối database từ **biến môi trường** (không ghi cứng mật khẩu vào file cấu hình) tại `src/main/resources/application.properties`:

```properties
server.port=8080
spring.profiles.active=${SPRING_PROFILES_ACTIVE:dev}
spring.datasource.url=jdbc:sqlserver://${DB_HOST:localhost}:${DB_PORT:1433};databaseName=${DB_NAME:CunCungDB};encrypt=true;trustServerCertificate=true
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
```

Và file `src/main/resources/application-dev.properties` đã tắt cache Thymeleaf (`spring.thymeleaf.cache=false`).

### Cách thiết lập biến môi trường trên Windows PowerShell (trước khi chạy app)
Thay `<ten_dang_nhap_sql>` và `<mat_khau_sql>` bằng tài khoản SQL Server bạn đã tạo ở Bước 3.2 (**không lưu mật khẩu thật vào Git hoặc tài liệu**):

```powershell
$env:DB_USERNAME = "<ten_dang_nhap_sql>"
$env:DB_PASSWORD = "<mat_khau_sql>"
# Tùy chọn nếu khác mặc định:
# $env:DB_HOST = "localhost"
# $env:DB_PORT = "1433"
# $env:DB_NAME = "CunCungDB"
```

---

## 5. Chạy Project

Mở terminal tại thư mục gốc `2410060219-cun-cung` (sau khi đã thiết lập `DB_USERNAME` và `DB_PASSWORD`) và chạy lần lượt:

```powershell
java -version
mvn -version
mvn clean compile
mvn spring-boot:run
```

Khi ứng dụng khởi động thành công, màn hình console sẽ in ra thông báo từ `CunCungApplication.java`:
```text
==================================================
  Cun Cung Web App is running!
  URL: http://localhost:8080
==================================================
```

---

## 6. Truy cập Giao diện

- **Trang dịch vụ Khám bệnh & Spa (điểm bắt đầu Demo):** `http://localhost:8080/services`
- **Trang Đặt lịch công khai (không cần đăng nhập):** `http://localhost:8080/booking`
- **REST API đối chiếu `@RestController` (tùy chọn):** `http://localhost:8080/api/v1/services`
- **Trang đăng nhập (nếu muốn demo thêm `/customer/pets` có Bootstrap Modal):** `http://localhost:8080/login`

### Tài khoản Demo có sẵn trong `03_seed_data.sql` (hiển thị sẵn ở Footer `layout/public.html`)
*(Mật khẩu mặc định của seed data: `Test@123`)*

| Vai trò | Email đăng nhập | Trang truy cập chính |
|---|---|---|
| **CUSTOMER** | `khach1@cuncung.vn` (hoặc `khach3@cuncung.vn`) | `/customer/booking`, `/customer/pets`, `/customer/appointments` |
| **DOCTOR** | `bs.minh@cuncung.vn` (hoặc `bs.lan@cuncung.vn`) | `/doctor/dashboard`, `/doctor/appointments` |
| **ADMIN** | `admin@cuncung.vn` | `/admin/dashboard` |

---

## 7. Thực hiện Demo Trường hợp Thành công

1. Mở trình duyệt vào **`http://localhost:8080/services`**, giới thiệu nhanh Navbar, Hero Grid và các Card dịch vụ.
2. Bấm nút **"Đặt lịch ngay →"** (hoặc bấm trực tiếp nút đặt lịch trên thẻ **Tắm sấy khử mùi** → chuyển sang `/booking?serviceId=...`).
3. Trên trang `/booking`:
   - Tab **Dịch vụ** (Spa/Grooming) đã được chọn; kiểm tra dropdown **Tên dịch vụ** đã chọn dịch vụ (ví dụ: *Tắm sấy khử mùi*).
   - Ở mục **Ngày hẹn**, bấm nút chọn nhanh **"Ngày mai"**.
   - Chờ 1 giây để hệ thống gọi `/api/v1/availability/slots` và hiển thị danh sách khung giờ còn trống → bấm chọn **1 khung giờ xanh** (ví dụ `09:00`).
   - Điền thông tin hợp lệ:
     - **Họ tên chủ nuôi:** `Nguyễn Minh Anh`
     - **Số điện thoại:** `0901234567`
     - **Email:** `demo.seminar@cuncung.vn`
     - **Tên thú cưng:** `Milo`
     - **Loài:** `Chó`
     - **Cân nặng (kg):** `4.5`
4. Bấm nút **"XÁC NHẬN ĐẶT LỊCH"**.
5. **Kết quả mong đợi:**
   - Trình duyệt chuyển hướng (HTTP 302 → 200) sang `/booking/success/{id}?code=APT-...`.
   - Trang `public/booking-success.html` hiển thị thông báo đặt lịch thành công kèm **mã lịch hẹn `APT-...`**, tên dịch vụ, ngày giờ hẹn, thông tin chủ nuôi, thú cưng và tổng chi phí.

---

## 8. Thực hiện Demo Trường hợp Lỗi

Dự án Cún Cưng có **2 lớp kiểm tra lỗi** hoàn chỉnh — nhóm có thể trình diễn ngay trên trang `/booking`:

### Cách A: Lỗi Validation phía Client (Bootstrap `is-invalid` + `alert-danger` – trực quan, nhanh nhất)
1. Tại trang `/booking`, đã chọn dịch vụ, ngày mai và 1 khung giờ trống.
2. **Bỏ trống** ô `Họ tên chủ nuôi`, nhập `Số điện thoại` sai định dạng **`12345`**, nhập `Email` sai **`abc`**.
3. Bấm **"XÁC NHẬN ĐẶT LỊCH"**.
4. **Kết quả mong đợi & Cách giải thích:**
   - Sự kiện `submit` trong `booking.html` chặn gửi request, tự động gắn class Bootstrap **`is-invalid`** (viền đỏ) vào các ô sai và hiện hộp **`alert alert-danger`** liệt kê rõ từng lỗi (*"Vui lòng nhập họ tên chủ nuôi"*, *"Số điện thoại Việt Nam phải gồm 10 chữ số, bắt đầu bằng 0"*, *"Vui lòng nhập email hợp lệ"*).

### Cách B: Lỗi Validation phía Server (`@Valid` + `BindingResult` + Thymeleaf `th:errors`)
1. Tại trang `/booking`, điền đủ các trường bắt buộc hợp lệ (`Nguyễn Minh Anh`, `0901234567`, `demo.seminar@cuncung.vn`, `Milo`, `Chó`), nhưng cố tình nhập **`Cân nặng (kg)` = `200`** (vượt giới hạn `@DecimalMax("150.0")` của `GuestBookingRequest.java` dòng 65; có thể gỡ thuộc tính `max="150"` hoặc nhập trực tiếp nếu trình duyệt cho qua vì form có `novalidate`).
2. Bấm **"XÁC NHẬN ĐẶT LỊCH"**.
3. **Kết quả mong đợi & Cách giải thích:**
   - Request `POST /booking` đi vào `PublicBookingController.submitGuestBooking()` (dòng 109–127).
   - Annotation **`@Valid`** kích hoạt kiểm tra trên `GuestBookingRequest`, phát hiện vi phạm `@DecimalMax("150.0")` và đưa lỗi vào **`BindingResult`**.
   - Controller kiểm tra `if (bindingResult.hasErrors())`, giữ nguyên dữ liệu đã nhập trong `Model` và trả lại view `"public/booking"`.
   - Thymeleaf render khối `<div th:if="${#fields.hasAnyErrors()}" class="alert alert-danger">` hiển thị dòng lỗi **`"Cân nặng tối đa 150 kg"`** ngay đầu form.

---

## 9. Các Lỗi Thường Gặp & Cách Khắc Phục

| # | Lỗi thường gặp | Dấu hiệu | Nguyên nhân | Cách kiểm tra | Cách khắc phục |
|---|---|---|---|---|---|
| 1 | **Java version không tương thích** | `invalid target release: 21` hoặc `UnsupportedClassVersionError` khi chạy `mvn` | Máy đang dùng JDK 11/17 thay vì JDK 21 | Chạy `java -version` và `mvn -version` | Cài JDK 21 LTS và cập nhật biến môi trường `JAVA_HOME` + `Path` |
| 2 | **Maven dependency lỗi / thiếu mạng** | `Could not resolve dependencies` khi `mvn compile` | Mất Internet lần đầu tải thư viện hoặc proxy chặn Maven Central | Chạy `mvn compile -e` xem log artifact lỗi | Kết nối mạng ổn định, xóa thư mục lỗi trong `~/.m2/repository` rồi chạy `mvn clean compile -U` |
| 3 | **SQL Server không kết nối được** | `The TCP/IP connection to the host localhost, port 1433 has failed` hoặc `Login failed` | Dịch vụ SQL Server chưa bật, cổng 1433 chưa mở, hoặc chưa set `DB_USERNAME`/`DB_PASSWORD` | Chạy `Test-NetConnection localhost -Port 1433` và kiểm tra `$env:DB_USERNAME` | Bật SQL Server + TCP/IP port 1433; thiết lập lại `$env:DB_USERNAME`, `$env:DB_PASSWORD`; chạy lại 4 file SQL |
| 4 | **Thymeleaf không tìm thấy template** | `TemplateInputException: Error resolving template [...]` (HTTP 500) | Controller trả sai tên file view (ví dụ thừa dấu `/` đầu hoặc sai chữ hoa/thường) | So sánh chuỗi `return "..."` trong Controller với đường dẫn thật trong `src/main/resources/templates/` | Đảm bảo trả đúng đường dẫn tương đối không có đuôi `.html` (VD: `return "public/booking";`) |
| 5 | **Lỗi binding dữ liệu form** | `Neither BindingResult nor plain target object for bean name '...' available` hoặc 400 Bad Request | `th:object="${...}"` không khớp tên attribute trong `Model`, hoặc sai kiểu ngày/số | Kiểm tra `model.addAttribute("guestBookingRequest", ...)` và tên trường trong `GuestBookingRequest.java` | Đảm bảo mọi nhánh trả về view đều nạp object vào `Model` và tên `th:field="*{...}"` khớp chính xác tên field Java |
| 6 | **Port `8080` bị chiếm** | `Web server failed to start. Port 8080 was already in use.` | Một tiến trình Spring Boot cũ vẫn đang chạy ngầm ở cổng 8080 | Chạy `netstat -ano \| findstr :8080` | Dừng tiến trình cũ (`taskkill /PID <pid> /F`) hoặc chạy cổng khác: `mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"` |
| 7 | **Controller không map đúng route / 404** | Truy cập URL báo trang 404 hoặc redirect về `/login` | Sai đường dẫn `@RequestMapping`/`@GetMapping` hoặc URL chưa được `permitAll()` trong `SecurityConfig.java` | Kiểm tra annotation mapping trong Controller và danh sách `.requestMatchers(...).permitAll()` trong `SecurityConfig.java` | Truy cập đúng URL (`/services`, `/booking`) hoặc đăng nhập bằng tài khoản demo đúng vai trò |

---

## 10. Checklist Trước Giờ Thuyết Trình

- [ ] Project build thành công (`mvn clean compile` ra `BUILD SUCCESS`) và server chạy sẵn ở `http://localhost:8080`.
- [ ] SQL Server đang chạy và kết nối `CunCungDB` ổn định (còn khung giờ trống cho ngày mai).
- [ ] Tài khoản demo (`khach1@cuncung.vn` / `Test@123`) hoạt động bình thường (nếu cần demo thêm `/customer/pets`).
- [ ] Giao diện `/services` và `/booking` tải đúng đầy đủ CSS Bootstrap 5.3.3 và hình ảnh (đã kiểm tra kết nối Wi-Fi/4G).
- [ ] Đã chạy thử trọn vẹn **Kịch bản Thành công** (tạo ra mã `APT-...`).
- [ ] Đã chạy thử trọn vẹn **Kịch bản Lỗi** (Client validation & Server `@Valid`).
- [ ] Slide `.pptx` và `.pdf` đã kiểm tra lại trên máy chiếu, đã điền tên 4 thành viên ở Trang bìa.
- [ ] Script thuyết trình (`SCRIPT_THUYET_TRINH.md`) đã chia rõ mốc phút và cả 4 thành viên đã tập khớp đúng 8 phút.
- [ ] Source code + file `.pptx`/`.pdf` đã sao lưu lên GitHub/Google Drive và USB.
- [ ] Đã chuẩn bị phương án dự phòng (ảnh chụp màn hình hoặc video quay sẵn 3 phút demo phòng trường hợp mất mạng hoặc lỗi máy chiếu).

