# Backend Architecture & Coding Convention – Cún Cưng (`BE-01`)

Tài liệu chuẩn hóa kiến trúc Backend, quy ước đặt tên, xử lý ngoại lệ, phản hồi giao diện và quy trình tạo module mới cho đồ án **Cún Cưng – Pet Care & Veterinary Booking System** (Java 21 · Spring Boot 3.5.16 · Spring MVC · Spring Data JPA · Spring Security 6 · Thymeleaf · SQL Server).

---

## 1. Kiến trúc hệ thống (Layered Architecture)

Hệ thống áp dụng mô hình **4 tầng chuẩn** kết hợp **Spring Security** và **Global Exception Handling**:

```text
Browser (Thymeleaf + Bootstrap 5)
        │  HTTP Request / Form POST (CSRF token)
        ▼
[1] Controller Layer   (com.cuncung.controller.{publicsite|customer|doctor|admin})
        │  Nhận Request, @Valid Bean Validation, gọi Service, trả View hoặc Redirect (PRG)
        ▼
[2] Service Layer      (com.cuncung.service)
        │  Xử lý nghiệp vụ, @Transactional, kiểm tra quyền sở hữu, khóa bi quan chống trùng lịch
        ▼
[3] Repository Layer   (com.cuncung.repository)
        │  Spring Data JPA, @EntityGraph / JOIN FETCH (do open-in-view=false)
        ▼
[4] Database Layer     (Microsoft SQL Server – CunCungDB, 23 bảng, ddl-auto=validate)
```

### Nguyên tắc bắt buộc
- **`spring.jpa.open-in-view=false`**: Không giữ Hibernate Session khi render Thymeleaf. Mọi quan hệ `LAZY` cần hiển thị trên HTML bắt buộc nạp sẵn trong Repository bằng `@EntityGraph` hoặc `JOIN FETCH`.
- **`spring.jpa.hibernate.ddl-auto=validate`**: Không để Hibernate tự tạo/sửa bảng. Mọi thay đổi schema thực hiện qua script SQL trong `database/` và ánh xạ chính xác vào `@Entity`.
- **Không hard-code bí mật**: Thông tin kết nối SQL Server lấy từ biến môi trường (`DB_USERNAME`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT`, `DB_NAME`).

---

## 2. Cấu trúc Package chuẩn (`com.cuncung`)

| Package | Trách nhiệm chính | Quy tắc đặt tên |
|---|---|---|
| `config` | Cấu hình Web MVC, Upload, Clock, Resource | `*Config.java` |
| `controller.publicsite` | Trang công khai (Trang chủ, Dịch vụ, Sản phẩm, Auth) | `*Controller.java` |
| `controller.customer` | Cổng Khách hàng (`/customer/**`, `/account/**`) | `BookingController`, `MyPetController`, `ProfileController` |
| `controller.doctor` | Cổng Bác sĩ (`/doctor/**`) | `Doctor*Controller.java`, `MedicalRecordController` |
| `controller.admin` | Cổng Quản trị (`/admin/**`) | `Admin*Controller.java` |
| `dto.request` | Form DTO nhận dữ liệu đầu vào kèm `@Valid` | `*Request.java` |
| `dto.response` | View/Projection DTO trả dữ liệu tổng hợp ra giao diện | `*View.java` / `*Summary.java` |
| `entity` & `entity.enums` | JPA Entities kế thừa `BaseEntity` và Enum nghiệp vụ | Danh từ số ít (`Appointment`, `MedicalRecord`, `Pet`) |
| `exception` | Ngoại lệ nghiệp vụ & `GlobalExceptionHandler` | `*Exception.java` |
| `repository` | Giao diện mở rộng `JpaRepository<Entity, Long>` | `*Repository.java` |
| `security` | `SecurityConfig`, `CustomUserDetailsService`, `CurrentUser` | Theo vai trò bảo mật |
| `service` & `service.sms` | Tầng nghiệp vụ `@Service` và dịch vụ gửi/mock OTP | `*Service.java` |
| `validation` | Custom Bean Validation annotation & validator | `@Valid*`, `*Validator.java` |

---

## 3. Quy tắc đặt tên Method & URL

### 3.1. Method trong Service & Repository
- **Truy vấn**: `find*` (trả `List` / `Optional`), `get*` (trả giá trị chắc chắn có), `count*`, `exists*`.
- **Kiểm tra & bắt buộc tồn tại / quyền sở hữu**: `require*` (ví dụ `requireOwnedPet(petId, ownerId)` — ném `ResourceNotFoundException` hoặc `AccessDeniedBusinessException`).
- **Ghi dữ liệu**: `create*`, `update*`, `saveOrUpdate*`, `cancel*`, `delete*` / `softDelete*`, `toggle*`.
- **Transaction**:
  - Method chỉ đọc: `@Transactional(readOnly = true)`.
  - Method ghi dữ liệu: `@Transactional`.
  - Truy vấn chống tranh chấp đồng thời (đặt lịch / trừ tồn kho): sử dụng `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`findByIdForUpdate`).

### 3.2. Quy ước URL theo vai trò
| Khu vực | Prefix URL | Quyền truy cập (`SecurityConfig`) |
|---|---|---|
| Công khai | `/`, `/services/**`, `/products/**`, `/pets/**`, `/login`, `/register` | `permitAll()` |
| Khách hàng | `/customer/**`, `/account/**`, `/cart/**`, `/checkout/**` | `hasRole("CUSTOMER")` |
| Bác sĩ | `/doctor/**` | `hasRole("DOCTOR")` |
| Quản trị | `/admin/**` | `hasRole("ADMIN")` |

---

## 4. Chuẩn xử lý Exception (`com.cuncung.exception`)

| Exception | HTTP Status | Trang hiển thị / Mục đích |
|---|---|---|
| `ResourceNotFoundException` | `404 Not Found` | `error/404` – Không tìm thấy bản ghi theo ID/mã |
| `AccessDeniedBusinessException` | `403 Forbidden` | `error/403` – Vi phạm quyền sở hữu (xem/sửa dữ liệu người khác) |
| `BookingConflictException` | Bắt tại Controller (hoặc `400`) | Trùng khung giờ khám, trùng lịch nghỉ, hoặc bác sĩ đang có lịch hẹn |
| `InsufficientStockException` | Bắt tại Controller (hoặc `400`) | Số lượng đặt vượt tồn kho khả dụng |
| `InvalidOtpException` | Bắt tại Controller (hoặc `400`) | Mã OTP sai, hết hạn hoặc vượt số lần thử |
| `BusinessException` | `400 Bad Request` | Lỗi nghiệp vụ chung (chuyển trạng thái sai, ngày sinh không hợp lệ...) |

### Quy tắc bắt lỗi giữa Controller và `GlobalExceptionHandler`
- **Lỗi form / thao tác người dùng dự kiến được** (`BusinessException`, `BookingConflictException`): bắt `try/catch` ngay trong `POST` Controller để gắn `errorMessage` và chuyển hướng / giữ lại form thân thiện.
- **Lỗi truy cập trái phép / không tìm thấy tài nguyên** (`ResourceNotFoundException`, `AccessDeniedBusinessException`): để lan lên `GlobalExceptionHandler` trả đúng mã HTTP `404` / `403`.

---

## 5. Chuẩn phản hồi giao diện (Flash Message & Thymeleaf)

1. **Mẫu PRG (Post-Redirect-Get)**: Mọi thao tác `POST` thành công bắt buộc `return "redirect:/..."` để tránh gửi lại form khi nhấn F5.
2. **Tên biến Flash Attribute thống nhất** (đã tích hợp sẵn trên mọi layout `public`, `customer`, `doctor`, `admin`):
   - `successMessage`: Thông báo thành công (Alert xanh lá).
   - `errorMessage`: Thông báo lỗi nghiệp vụ / hệ thống (Alert đỏ).
   - `warningMessage`: Cảnh báo cần lưu ý (Alert vàng).
3. **Validation Form**:
   - Dùng `@Valid @ModelAttribute("...")` + `BindingResult` ngay liền sau DTO.
   - Khi `bindingResult.hasErrors()`, trả trực tiếp về tên view (không redirect) để Thymeleaf giữ nguyên giá trị người dùng đã nhập và hiển thị lỗi qua `#fields.hasAnyErrors()` & `th:errors="*{field}"`.
4. **Chuẩn Thymeleaf J2EE**:
   - Dùng `<th:block>`, `th:text`, `th:each`, `th:if`, `th:unless`, `${...}`, `*{...}`, `#{...}` (khai báo nhãn tiếng Việt trong `src/main/resources/messages.properties`), `@{...}` (không hard-code URL tĩnh).
   - Không dùng `th:utext` cho dữ liệu người dùng nhập để phòng chống XSS.

---

## 6. Hướng dẫn tạo một Module mới (Checklist 6 bước)

1. **Database & Entity**: Bổ sung bảng/cột vào `database/02_schema.sql`, tạo Entity trong `com.cuncung.entity` (kế thừa `BaseEntity`, dùng `@Nationalized` cho cột `NVARCHAR` tiếng Việt).
2. **Repository**: Tạo interface trong `com.cuncung.repository`, bổ sung `@EntityGraph` cho các quan hệ `LAZY` cần render.
3. **DTO**: Tạo `*Request` trong `com.cuncung.dto.request` kèm annotation Bean Validation (`@NotBlank`, `@NotNull`, `@Size`, `@DecimalMin`...).
4. **Service**: Tạo `*Service` trong `com.cuncung.service` với `@Transactional`, kiểm tra đầy đủ quyền sở hữu và quy tắc nghiệp vụ.
5. **Controller & View**: Tạo `*Controller` đúng sub-package theo role, thêm nhãn vào `messages.properties`, tạo template Thymeleaf tái sử dụng fragments từ `layout/fragments/ui-components.html`.
6. **Kiểm thử**: Bổ sung Unit Test trong `src/test/java/com/cuncung/service/` và Security/Render Test trong `SecurityAccessTest.java`, sau đó chạy `mvn test` xác nhận 100% PASS.

