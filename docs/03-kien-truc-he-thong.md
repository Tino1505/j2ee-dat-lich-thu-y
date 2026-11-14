# 03. KIẾN TRÚC HỆ THỐNG

---

## 1. MÔ HÌNH TỔNG THỂ

Cún Cưng là một **Monolithic Web Application** (ứng dụng web nguyên khối – toàn bộ frontend và backend chạy trong **một** ứng dụng Spring Boot) theo mô hình **Server-Side Rendering** (máy chủ tạo sẵn HTML bằng Thymeleaf rồi gửi về trình duyệt).

> **Vì sao không tách React/Angular + REST API?** Với người mới học Spring Boot, Thymeleaf giúp: một project duy nhất, không phải học thêm framework JS, CSRF và đăng nhập được Spring Security lo sẵn, dễ chạy và dễ demo.

```mermaid
flowchart LR
    subgraph Client["Trình duyệt (PC / Mobile)"]
        B["HTML + Bootstrap 5<br/>+ JavaScript"]
    end
    subgraph App["Ứng dụng Spring Boot (Tomcat nhúng, cổng 8080)"]
        SEC["Spring Security<br/>Filter Chain"]
        C["Controller<br/>(Spring MVC)"]
        T["Thymeleaf<br/>Templates"]
        S["Service<br/>(Business logic + @Transactional)"]
        R["Repository<br/>(Spring Data JPA)"]
        H["Hibernate ORM"]
    end
    DB[("Microsoft SQL Server<br/>Database: CunCungDB")]
    SSMS["SSMS 20<br/>(công cụ quản lý)"]

    B -- "HTTP request" --> SEC --> C
    C --> S --> R --> H -- "JDBC (mssql-jdbc)" --> DB
    C -- "Model" --> T -- "HTML" --> B
    SSMS -. "kết nối quản trị" .-> DB
```

---

## 2. LAYERED ARCHITECTURE (KIẾN TRÚC PHÂN TẦNG)

> Hình dung như một nhà hàng: **Controller** là bồi bàn (nhận order, mang món ra), **Service** là đầu bếp (xử lý, quyết định), **Repository** là thủ kho (lấy/cất nguyên liệu), **Entity** là nguyên liệu, **DTO** là tờ order/đĩa món đã bày (dữ liệu trao đổi).

```mermaid
flowchart TB
    V["View – Thymeleaf templates (.html)"]
    C["Controller – nhận request, gọi Service, chọn View"]
    D["DTO – dữ liệu form / dữ liệu hiển thị"]
    S["Service – business rules, transaction, kiểm tra quyền sở hữu"]
    R["Repository – truy vấn DB (JPA, JPQL)"]
    E["Entity – ánh xạ bảng DB"]
    DB[("SQL Server")]

    V <--> C
    C <--> D
    C --> S
    S --> R
    R --> E
    E <--> DB

    X["Cross-cutting (dùng chung):<br/>Config · Security · Exception · Validation"]
    X -.-> C
    X -.-> S
```

| Tầng | Trách nhiệm | **Không được** làm |
|---|---|---|
| **Controller** | Nhận request, validate DTO (`@Valid`), gọi Service, đưa dữ liệu vào `Model`, redirect + flash message | Viết business logic, gọi Repository trực tiếp |
| **Service** | Thực thi business rules, quản lý `@Transactional`, kiểm tra quyền sở hữu, chuyển Entity ↔ DTO | Xử lý HTTP, trả về tên view |
| **Repository** | Interface kế thừa `JpaRepository`, query method, `@Query`, `@Lock` | Chứa business logic |
| **Entity** | Ánh xạ bảng (`@Entity`, `@Table`), quan hệ (`@ManyToOne`…) | Đưa thẳng ra form (dùng DTO thay thế) |
| **DTO** | Dữ liệu form (có annotation validation) và dữ liệu hiển thị | Chứa logic truy cập DB |
| **Config** | Cấu hình bean: `PasswordEncoder`, upload file, múi giờ… | |
| **Security** | `SecurityFilterChain`, `UserDetailsService`, xử lý đăng nhập thành công theo role | |
| **Exception** | Exception nghiệp vụ tùy biến + `@ControllerAdvice` xử lý lỗi tập trung | Hiện stack trace cho người dùng |
| **Validation** | Annotation tự định nghĩa (ví dụ `@PhoneNumber`, `@PasswordMatches`) | |

---

## 3. CÔNG NGHỆ SỬ DỤNG

| Công nghệ | Phiên bản dự kiến | Vai trò |
|---|---|---|
| Java (JDK) | 21 (LTS) | Ngôn ngữ lập trình |
| Spring Boot | **3.5.16** (bản mới nhất của nhánh 3.x – Spring Initializr chỉ còn 4.x nên tự tạo `pom.xml`) | Khung ứng dụng, tự cấu hình (auto-configuration), Tomcat nhúng |
| Maven | 3.9.16 | Quản lý thư viện (dependency) và build |
| Spring MVC (`spring-boot-starter-web`) | theo Boot | Xử lý request/response theo mô hình MVC |
| Thymeleaf (+ `thymeleaf-extras-springsecurity6`) | theo Boot | Template engine sinh HTML; ẩn/hiện menu theo role |
| Spring Data JPA + Hibernate 6 | theo Boot | ORM: ánh xạ object Java ↔ bảng SQL |
| Spring Security 6 | theo Boot | Đăng nhập, BCrypt, phân quyền, CSRF |
| Spring Validation (Hibernate Validator) | theo Boot | `@NotBlank`, `@Email`, `@Size`, `@Future`… |
| Spring Boot DevTools | theo Boot | Tự khởi động lại khi sửa code |
| Microsoft SQL Server | 2019/2022 Developer hoặc Express | Hệ quản trị CSDL |
| mssql-jdbc | theo Boot | JDBC driver kết nối SQL Server |
| SSMS | 20 | Công cụ giao diện quản lý SQL Server |
| Bootstrap | 5.3 | CSS framework, responsive |
| Bootstrap Icons, Chart.js | mới nhất (CDN) | Icon; biểu đồ dashboard |
| Lombok | theo Boot | Giảm code getter/setter – **đã chọn dùng**: chỉ `@Getter`, `@Setter`, `@NoArgsConstructor`, `@RequiredArgsConstructor`; không dùng `@Data` cho Entity |
| JUnit 5, Mockito, Spring Boot Test | theo Boot | Kiểm thử |
| H2 / SQL Server test DB | – | Integration test (ưu tiên SQL Server thật để test khóa) |

---

## 4. LUỒNG XỬ LÝ MỘT REQUEST (VÍ DỤ ĐẶT LỊCH)

```mermaid
sequenceDiagram
    autonumber
    actor U as Customer
    participant SF as Spring Security
    participant AC as AppointmentController
    participant AS as AppointmentService
    participant DR as DoctorProfileRepository
    participant PR as PetRepository
    participant AR as AppointmentRepository
    participant DB as SQL Server

    U->>SF: POST /customer/appointments (CSRF token + form)
    SF->>SF: Kiểm tra đăng nhập, role CUSTOMER, CSRF
    SF->>AC: Chuyển request
    AC->>AC: @Valid BookingRequest (ngày, giờ, petId, serviceId, doctorId)
    AC->>AS: book(currentUserId, request)
    Note over AS,DB: BEGIN TRANSACTION (@Transactional)
    AS->>AS: Kiểm tra SĐT đã xác thực, thời gian hợp lệ (tương lai, bội 30 phút)
    AS->>DR: findByIdForUpdate(doctorId)
    DR->>DB: SELECT ... WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
    Note right of DB: Request thứ 2 cho cùng bác sĩ<br/>phải CHỜ tại đây đến khi request 1 commit
    AS->>PR: findByIdForUpdate(petId)
    PR->>DB: SELECT ... WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
    AS->>AS: pet.owner == currentUser ?
    AS->>AS: Nằm trong ca làm việc? Không trùng ngày nghỉ?
    AS->>AR: existsDoctorOverlap(doctorId, start, end, ACTIVE)
    AR->>DB: SELECT COUNT ... WHERE start_at < :end AND end_at > :start
    AS->>AR: existsPetOverlap(petId, start, end, ACTIVE)
    alt Có vi phạm
        AS-->>AC: throw BookingConflictException
        Note over AS,DB: ROLLBACK
        AC-->>U: Redirect về form + thông báo lỗi
    else Hợp lệ
        AS->>AR: save(appointment PENDING)
        AR->>DB: INSERT appointments
        Note over AS,DB: COMMIT (nhả khóa)
        AS-->>AC: AppointmentDto
        AC-->>U: Redirect /customer/appointments + "Đặt lịch thành công"
    end
```

---

## 5. CHIẾN LƯỢC CHỐNG DOUBLE BOOKING (TRÙNG LỊCH ĐỒNG THỜI)

### 5.1. Vấn đề

Hai khách A và B cùng bấm "Đặt" bác sĩ X lúc 09:00 gần như đồng thời:

| Thời điểm | Request A | Request B |
|---|---|---|
| t1 | Kiểm tra: X rảnh lúc 09:00 ✅ | |
| t2 | | Kiểm tra: X rảnh lúc 09:00 ✅ (A chưa lưu) |
| t3 | INSERT lịch A | |
| t4 | | INSERT lịch B ❌ **Trùng lịch!** |

Chỉ kiểm tra "có lịch trùng không" là **không đủ** – đây gọi là lỗi **race condition** (tranh chấp).

### 5.2. Giải pháp được chọn: Pessimistic Lock trên dòng bác sĩ ("khóa theo bác sĩ")

- Trong transaction đặt lịch, **bước đầu tiên** là khóa dòng `doctor_profiles` của bác sĩ được chọn bằng `@Lock(LockModeType.PESSIMISTIC_WRITE)`. Với SQL Server, Hibernate sinh câu lệnh `SELECT ... WITH (UPDLOCK, HOLDLOCK, ROWLOCK)`.
- Mọi transaction khác muốn đặt lịch cho **cùng bác sĩ** sẽ phải **chờ** tới khi transaction đầu commit/rollback → lúc đó kiểm tra trùng sẽ **thấy** lịch vừa được lưu và từ chối.
- Đặt lịch cho **bác sĩ khác** không bị chờ (khóa mức dòng – row lock).
- Tương tự khóa dòng `pets` để chống một thú cưng bị đặt 2 lịch đồng thời với 2 bác sĩ khác nhau.
- **Thứ tự khóa cố định: bác sĩ trước, thú cưng sau** → tránh deadlock (hai transaction chờ nhau vô hạn).
- Đặt `jakarta.persistence.lock.timeout` (ví dụ 5 giây) → nếu chờ quá lâu báo "Hệ thống bận, vui lòng thử lại".

| Phương án | Ưu | Nhược | Chọn? |
|---|---|---|---|
| Chỉ kiểm tra ở giao diện | Đơn giản | Sai hoàn toàn khi đồng thời / sửa request | ❌ |
| UNIQUE (doctor_id, start_at) | DB tự chặn | Không bắt được **chồng lấn khoảng** (09:00–10:00 vs 09:30–10:00) | ❌ (không đủ) |
| Optimistic lock (`@Version`) trên doctor | Không chờ | Phải tự retry, khó hiểu với người mới | ❌ |
| Isolation SERIALIZABLE toàn transaction | Đúng | Dễ deadlock, khóa phạm vi rộng | ❌ |
| **Pessimistic lock dòng bác sĩ + pet** | Đúng, dễ hiểu, khóa hẹp | Request cùng bác sĩ phải xếp hàng (chấp nhận được) | ✅ |

> Điều chỉnh lịch (reschedule), Admin tạo lịch giúp và Doctor đặt lịch giúp khách gọi điện **dùng chung** hàm kiểm tra + khóa này → đảm bảo BR-APT-13.

### 5.2b. Dịch vụ grooming – chống vượt số chỗ

Grooming không có bác sĩ nên không có "dòng bác sĩ" để khóa. Thay vào đó:

1. Khóa dòng `service_resources` (khu grooming) bằng `PESSIMISTIC_WRITE` → mọi lượt đặt grooming đồng thời phải xếp hàng.
2. Khóa dòng `pets` (thứ tự cố định: **tài nguyên trước – thú cưng sau**, giống bác sĩ).
3. Đếm lịch grooming active chồng lấn: `COUNT(*) WHERE resource_id = ? AND status IN (PENDING, CONFIRMED) AND start_at < :end AND end_at > :start`.
4. Nếu `count >= capacity` → từ chối "Khung giờ đã kín chỗ"; ngược lại INSERT, COMMIT.

> Tính khung giờ trống cho grooming: duyệt từ `open_time` đến `close_time` bước 30 phút, giữ lại các mốc mà số lịch chồng lấn `< capacity`.

### 5.3. Chống trừ kho sai và hoàn kho hai lần

| Tình huống | Giải pháp |
|---|---|
| 2 khách mua món cuối cùng cùng lúc | `UPDATE products SET stock_quantity = stock_quantity - :q WHERE id = :id AND stock_quantity >= :q` → kiểm tra **số dòng bị ảnh hưởng**; = 0 ⇒ hết hàng ⇒ rollback toàn đơn |
| Tồn kho âm do lỗi code | `CHECK (stock_quantity >= 0)` ở DB là "lưới an toàn" cuối cùng |
| Bấm "Hủy đơn" 2 lần / Admin và khách cùng hủy | Khóa dòng `orders` (`PESSIMISTIC_WRITE`), chỉ hoàn kho nếu trạng thái **cũ** thuộc tập được hủy; sau khi chuyển `CANCELLED` lần hai sẽ bị từ chối |
| Mã giảm giá vượt số lượt | Khóa dòng `promotions` khi áp dụng trong transaction đặt hàng; tăng `used_count` |

---

## 6. ACTIVITY DIAGRAM – NGHIỆP VỤ ĐẶT LỊCH

```mermaid
flowchart TD
    A([Bắt đầu]) --> B{"Đã đăng nhập?"}
    B -- Không --> B1["Chuyển tới /login"] --> B
    B -- Có --> C{"SĐT đã xác thực?"}
    C -- Không --> C1["Xác thực OTP"] --> C
    C -- Có --> D{"Có thú cưng?"}
    D -- Không --> D1["Thêm thú cưng"] --> D
    D -- Có --> E["Chọn thú cưng, dịch vụ, ngày"]
    E --> F["Hệ thống tính khung giờ trống"]
    F --> G{"Còn khung giờ?"}
    G -- Không --> E
    G -- Có --> H["Chọn giờ + bác sĩ / đề xuất"]
    H --> I["Nhấn Xác nhận"]
    I --> J["BEGIN TRANSACTION<br/>Khóa bác sĩ → khóa thú cưng"]
    J --> K{"Thời gian hợp lệ?<br/>tương lai, ≥60 phút, ≤30 ngày"}
    K -- Không --> X["ROLLBACK + báo lỗi"]
    K -- Có --> L{"Trong ca làm việc<br/>và không trùng ngày nghỉ?"}
    L -- Không --> X
    L -- Có --> M{"Bác sĩ trùng lịch active?"}
    M -- Có --> X
    M -- Không --> N{"Thú cưng trùng lịch active?"}
    N -- Có --> X
    N -- Không --> O["INSERT lịch PENDING<br/>COMMIT"]
    O --> P["Thông báo thành công"] --> Z([Kết thúc])
    X --> F
```

---

## 7. THUẬT TOÁN TÍNH KHUNG GIỜ TRỐNG

Đầu vào: `date`, `serviceId` (→ `duration`), tùy chọn `doctorId`.

```text
slots = []
với mỗi bác sĩ đang hoạt động (hoặc chỉ doctorId nếu có chọn):
    windows    = ca làm việc của bác sĩ ứng với thứ của `date`
    timeOffs   = ngày nghỉ của bác sĩ giao với `date`
    busy       = lịch active (PENDING, CONFIRMED) của bác sĩ trong `date`
    với mỗi window [ws, we):
        t = ws (làm tròn lên bội số 30 phút)
        trong khi t + duration <= we:
            end = t + duration
            nếu  t >= now + 60 phút
             và  không giao timeOffs   (off.start < end AND off.end > t)
             và  không giao busy       (b.start   < end AND b.end   > t)
            thì  thêm (bác sĩ, t, end) vào slots
            t = t + 30 phút
trả về slots, nhóm theo giờ bắt đầu
```

> Kết quả hiển thị chỉ để **gợi ý**. Khi xác nhận, Service vẫn **kiểm tra lại toàn bộ** trong transaction có khóa (vì khung giờ có thể vừa bị người khác đặt).

---

## 8. BẢO MẬT

| Hạng mục | Thiết kế |
|---|---|
| Xác thực | Form login (email + password), `UserDetailsService` đọc từ bảng `users` |
| Mã hóa mật khẩu | `BCryptPasswordEncoder` (strength 10) |
| Phân quyền URL | `/admin/**` → ADMIN; `/doctor/**` → DOCTOR; `/customer/**`, `/cart/**`, `/checkout/**` → CUSTOMER; trang công khai `permitAll` |
| Phân quyền dữ liệu | Service luôn lọc theo `currentUserId` (ví dụ `findByIdAndOwnerId`), Doctor lọc theo `doctorId` của mình → chống **IDOR** (đoán ID để xem dữ liệu người khác) |
| Sau đăng nhập | `AuthenticationSuccessHandler` chuyển hướng theo role: ADMIN → `/admin`, DOCTOR → `/doctor`, CUSTOMER → `/` |
| CSRF | Bật mặc định; Thymeleaf `th:action` tự chèn token |
| Thông tin nhạy cảm | Mật khẩu DB lấy từ biến môi trường `DB_USERNAME`, `DB_PASSWORD`; `server.error.include-stacktrace=never` |
| Profile | `dev` (OTP in log, dữ liệu demo), `prod` (tắt demo, tắt log OTP) |
| OTP | Lưu **hash** BCrypt của mã; interface `SmsSender` – bản dev dùng `LogSmsSender` |
| Upload ảnh | Chỉ nhận `jpg/png/webp`, ≤ 2MB, đổi tên file bằng UUID, lưu thư mục `uploads/` ngoài source |

