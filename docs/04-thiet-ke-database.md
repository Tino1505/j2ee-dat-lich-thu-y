# 04. THIẾT KẾ DATABASE VÀ ERD

> Hệ quản trị: **Microsoft SQL Server**. Tên database: **`CunCungDB`**. Công cụ quản lý: **SSMS 20**.

---

## 1. NGUYÊN TẮC THIẾT KẾ

| Nguyên tắc | Áp dụng |
|---|---|
| Đặt tên | Bảng và cột dạng `snake_case`, tên bảng số nhiều (`users`, `order_items`). Lý do: Spring Boot mặc định chuyển `fullName` (Java) → `full_name` (DB), giảm cấu hình |
| Khóa chính | `id BIGINT IDENTITY(1,1)` cho mọi bảng (tự tăng) |
| Chuỗi | `NVARCHAR` (hỗ trợ tiếng Việt có dấu) |
| Tiền tệ | `DECIMAL(18,2)` – **không** dùng `FLOAT` (sai số làm tròn) |
| Ngày giờ | `DATETIME2(0)` cho thời điểm; `DATE` cho ngày; `TIME(0)` cho giờ trong ca làm việc |
| Boolean | `BIT` |
| Enum | `VARCHAR(20)` + `CHECK` ràng buộc giá trị (Java dùng `@Enumerated(EnumType.STRING)`) |
| Xóa | **Xóa mềm** (`deleted`/`active`/`visible`) cho dữ liệu đã có lịch sử (pets, products, services) để không phá hồ sơ/đơn cũ |
| Snapshot | Đơn hàng lưu tên + giá sản phẩm; lịch khám lưu giá dịch vụ tại thời điểm đặt |
| Audit | `created_at`, `updated_at` ở các bảng chính |
| Quản lý schema | Viết script SQL (`database/*.sql`) chạy trong SSMS; Spring dùng `spring.jpa.hibernate.ddl-auto=validate` (chỉ kiểm tra Entity khớp DB, không tự sửa DB) |

---

## 2. DANH SÁCH BẢNG (23 BẢNG)

| Nhóm | Bảng | Mục đích |
|---|---|---|
| Tài khoản | `roles`, `users`, `phone_verification_codes` | Đăng nhập, phân quyền, OTP |
| Hồ sơ | `customer_profiles`, `doctor_profiles` | Thông tin riêng theo role (1-1 với users) |
| Thú cưng | `pets` | Thú cưng **của khách** (đặt lịch khám, hồ sơ bệnh án) |
| Bác sĩ | `doctor_schedules`, `doctor_time_offs` | Ca làm việc hằng tuần, ngày nghỉ |
| Lịch hẹn (Đến shop) | `service_resources`, `services`, `appointments`, `medical_records` | Khu grooming, dịch vụ (khám bệnh / tắm, cắt tỉa), lịch hẹn, hồ sơ khám |
| Bán hàng | `categories`, `products`, `product_pet_details`, `carts`, `cart_items`, `orders`, `order_items` | Catalog hàng hóa **và thú cưng đang bán**, tồn kho, giỏ hàng, đơn hàng |
| Khuyến mãi | `promotions`, `promotion_usages` | Mã giảm giá, lượt sử dụng |
| Tài chính | `expense_categories`, `expenses` | Chi phí |

> Tổng: 23 bảng. Các đề xuất **không tạo** so với danh sách định hướng: không có bảng `revenues` riêng – doanh thu **tính từ** `orders` (DELIVERED) và `appointments` (COMPLETED) để tránh dữ liệu trùng lặp; không có `user_roles` (n-n) vì mỗi tài khoản chỉ có **một** role (xem mục 6).

---

## 3. CHI TIẾT CÁC BẢNG

### 3.1. Nhóm tài khoản

**`roles`**

| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | BIGINT | PK, IDENTITY | |
| name | VARCHAR(30) | NOT NULL, UNIQUE | `ROLE_ADMIN`, `ROLE_DOCTOR`, `ROLE_CUSTOMER` |
| description | NVARCHAR(255) | NULL | |

**`users`**

| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | BIGINT | PK | |
| role_id | BIGINT | FK → roles, NOT NULL | |
| email | VARCHAR(150) | NOT NULL, UNIQUE | Tên đăng nhập |
| password_hash | VARCHAR(100) | NOT NULL | BCrypt (60 ký tự) |
| full_name | NVARCHAR(100) | NULL | Customer không nhập khi đăng ký, bổ sung sau; Doctor/Admin bắt buộc (kiểm tra ở Service) |
| phone | VARCHAR(15) | NULL, UNIQUE (filtered: `WHERE phone IS NOT NULL`) | Bắt buộc khi Customer đăng ký (kiểm tra ở DTO) |
| phone_verified | BIT | NOT NULL, DEFAULT 0 | Tự đặt lại `0` khi đổi SĐT (BR-ACC-08) |
| phone_verified_at | DATETIME2(0) | NULL | |
| avatar_url | VARCHAR(255) | NULL | |
| enabled | BIT | NOT NULL, DEFAULT 1 | `0` = bị khóa (không áp dụng cho Admin) |
| last_login_at | DATETIME2(0) | NULL | |
| created_at, updated_at | DATETIME2(0) | NOT NULL | |

> **Đảm bảo chỉ có một Admin (BR-ACC-10):** ngoài việc giao diện không có chức năng tạo Admin, database thêm "lưới an toàn": `CREATE UNIQUE INDEX UX_users_single_admin ON users(role_id) WHERE role_id = 1;` (role `ROLE_ADMIN` luôn có `id = 1` trong dữ liệu khởi tạo) → không thể chèn tài khoản Admin thứ hai.

**`phone_verification_codes`**

| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | BIGINT | PK | |
| user_id | BIGINT | FK → users, NOT NULL | |
| phone | VARCHAR(15) | NOT NULL | SĐT tại thời điểm gửi |
| code_hash | VARCHAR(100) | NOT NULL | Hash của OTP 6 số |
| expires_at | DATETIME2(0) | NOT NULL | now + 5 phút |
| attempt_count | INT | NOT NULL, DEFAULT 0, CHECK ≥ 0 | Tối đa 5 |
| used_at | DATETIME2(0) | NULL | Đã dùng thành công |
| created_at | DATETIME2(0) | NOT NULL | Dùng để tính cooldown 60 giây |

Index: `(user_id, created_at DESC)`.

### 3.2. Nhóm hồ sơ

**`customer_profiles`** (1-1 với `users` role CUSTOMER)

| Cột | Kiểu | Ràng buộc |
|---|---|---|
| id | BIGINT | PK |
| user_id | BIGINT | FK → users, NOT NULL, **UNIQUE** (đảm bảo 1-1) |
| gender | VARCHAR(10) | NULL, CHECK IN (`MALE`,`FEMALE`,`OTHER`) |
| date_of_birth | DATE | NULL |
| address | NVARCHAR(255) | NULL – địa chỉ mặc định khi đặt hàng |

**`doctor_profiles`** (1-1 với `users` role DOCTOR)

| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | BIGINT | PK | **Dòng này bị khóa khi đặt lịch** |
| user_id | BIGINT | FK → users, NOT NULL, UNIQUE | |
| specialization | NVARCHAR(100) | NOT NULL | Ví dụ "Nội khoa chó mèo" |
| license_number | VARCHAR(50) | NOT NULL, UNIQUE | Số chứng chỉ hành nghề |
| years_of_experience | INT | NOT NULL, CHECK ≥ 0 | |
| bio | NVARCHAR(1000) | NULL | |
| accepting_appointments | BIT | NOT NULL, DEFAULT 1 | Tạm ngừng nhận lịch |

### 3.3. Nhóm thú cưng

**`pets`** – thú cưng **của khách hàng**

| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | BIGINT | PK | Bị khóa khi đặt lịch |
| owner_id | BIGINT | FK → users, NOT NULL | Chủ sở hữu |
| name | NVARCHAR(50) | NOT NULL | |
| species | VARCHAR(20) | NOT NULL, CHECK IN (`DOG`,`CAT`,`BIRD`,`RABBIT`,`HAMSTER`,`OTHER`) | Loài |
| breed | NVARCHAR(100) | NULL | Giống (Poodle, Mèo Anh lông ngắn…) |
| gender | VARCHAR(10) | NOT NULL, CHECK IN (`MALE`,`FEMALE`,`UNKNOWN`) | |
| birth_date | DATE | NULL | Tính tuổi động, không lưu tuổi |
| weight_kg | DECIMAL(5,2) | NULL, CHECK > 0 | |
| color | NVARCHAR(50) | NULL | |
| neutered | BIT | NOT NULL, DEFAULT 0 | Đã triệt sản |
| notes | NVARCHAR(500) | NULL | Dị ứng, bệnh nền |
| image_url | VARCHAR(255) | NULL | |
| deleted | BIT | NOT NULL, DEFAULT 0 | Xóa mềm |
| created_at, updated_at | DATETIME2(0) | NOT NULL | |

Index: `(owner_id, deleted)`.

**Thú cưng shop đang bán** – không có bảng riêng: được lưu là **sản phẩm loại `PET`** trong `products` + bảng chi tiết `product_pet_details` (xem mục 3.6).

> **Vì sao thú cưng đang bán không dùng chung bảng `pets` của khách?** Hai loại có nghiệp vụ khác hẳn nhau: thú cưng đang bán có giá, tồn kho, nằm trong giỏ hàng/đơn hàng; thú cưng của khách có chủ, lịch khám, hồ sơ bệnh án. Gộp chung sẽ có nhiều cột NULL và dễ nhầm lẫn (ví dụ đặt lịch khám cho thú cưng của shop).
>
> **Vì sao đưa thú cưng đang bán vào `products`?** Để **dùng lại toàn bộ** giỏ hàng, đơn hàng, trừ kho nguyên tử, hoàn kho, khuyến mãi, báo cáo doanh thu – không phải viết lại logic bán hàng lần thứ hai.

### 3.4. Nhóm bác sĩ

**`doctor_schedules`** – ca làm việc lặp hằng tuần

| Cột | Kiểu | Ràng buộc |
|---|---|---|
| id | BIGINT | PK |
| doctor_id | BIGINT | FK → doctor_profiles, NOT NULL |
| day_of_week | TINYINT | NOT NULL, CHECK BETWEEN 1 AND 7 (1 = Thứ 2 … 7 = Chủ nhật, theo `java.time.DayOfWeek`) |
| start_time | TIME(0) | NOT NULL |
| end_time | TIME(0) | NOT NULL, CHECK `end_time > start_time` |
| active | BIT | NOT NULL, DEFAULT 1 |

UNIQUE `(doctor_id, day_of_week, start_time)`. Một ngày có thể có nhiều ca (sáng, chiều). Service kiểm tra các ca cùng ngày của một bác sĩ **không chồng lấn** nhau.

**`doctor_time_offs`** – thời gian nghỉ

| Cột | Kiểu | Ràng buộc |
|---|---|---|
| id | BIGINT | PK |
| doctor_id | BIGINT | FK → doctor_profiles, NOT NULL |
| start_at | DATETIME2(0) | NOT NULL |
| end_at | DATETIME2(0) | NOT NULL, CHECK `end_at > start_at` |
| reason | NVARCHAR(255) | NULL |
| created_by | BIGINT | FK → users (Admin tạo) |
| created_at | DATETIME2(0) | NOT NULL |

Index: `(doctor_id, start_at, end_at)`.

> Khi Admin thêm ngày nghỉ trùng lịch khám đang active → hệ thống **cảnh báo** và liệt kê các lịch bị ảnh hưởng để Admin đổi bác sĩ/hủy (không tự động hủy).

### 3.5. Nhóm lịch hẹn (Khám bệnh & Dịch vụ grooming)

**`service_resources`** – tài nguyên phục vụ dịch vụ **không cần bác sĩ** (khu grooming)

| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | BIGINT | PK | **Dòng này bị khóa khi đặt lịch grooming** (BR-GRM-05) |
| code | VARCHAR(30) | NOT NULL, UNIQUE | `GROOMING_AREA` |
| name | NVARCHAR(100) | NOT NULL | "Khu tắm & cắt tỉa" |
| capacity | INT | NOT NULL, CHECK > 0 | Số chỗ phục vụ đồng thời (mặc định 2) |
| open_time | TIME(0) | NOT NULL | 08:00 |
| close_time | TIME(0) | NOT NULL, CHECK `close_time > open_time` | 18:00 |
| active | BIT | NOT NULL, DEFAULT 1 | |

> Bản demo chỉ có **1 dòng** (`GROOMING_AREA`). Tách thành bảng để Admin sửa số chỗ/giờ mở cửa trên giao diện, và sau này thêm khu mới (ví dụ "Phòng spa") mà không đổi code.

**`services`**

| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | BIGINT | PK | |
| code | VARCHAR(30) | NOT NULL, UNIQUE | `VET_GENERAL`, `VET_VACCINE`, `GRM_BATH`, `GRM_CUT`… |
| name | NVARCHAR(100) | NOT NULL | |
| service_type | VARCHAR(20) | NOT NULL, CHECK IN (`VET_EXAM`,`GROOMING`) | Khám bệnh / Dịch vụ tắm, cắt tỉa, spa |
| resource_id | BIGINT | FK → service_resources, NULL | **Bắt buộc** khi `GROOMING`, **trống** khi `VET_EXAM` |
| description | NVARCHAR(1000) | NULL | |
| price | DECIMAL(18,2) | NOT NULL, CHECK ≥ 0 | |
| duration_minutes | INT | NOT NULL, CHECK `> 0 AND duration_minutes % 30 = 0` | Bội số 30 phút |
| image_url | VARCHAR(255) | NULL | |
| active | BIT | NOT NULL, DEFAULT 1 | |

CHECK: `(service_type = 'VET_EXAM' AND resource_id IS NULL) OR (service_type = 'GROOMING' AND resource_id IS NOT NULL)`.

**`appointments`** – bảng quan trọng nhất (lịch hẹn Đến shop: khám bệnh + dịch vụ)

| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | BIGINT | PK | |
| code | VARCHAR(30) | NOT NULL, UNIQUE | `APT-20261112-0001` |
| customer_id | BIGINT | FK → users, NOT NULL | Khách hàng đặt |
| pet_id | BIGINT | FK → pets, NOT NULL | |
| service_id | BIGINT | FK → services, NOT NULL | |
| doctor_id | BIGINT | FK → doctor_profiles, **NULL** | Có giá trị khi **Khám bệnh** |
| resource_id | BIGINT | FK → service_resources, **NULL** | Có giá trị khi **Dịch vụ grooming** (sao chép từ service để đếm chỗ nhanh) |
| start_at | DATETIME2(0) | NOT NULL | |
| end_at | DATETIME2(0) | NOT NULL, CHECK `end_at > start_at` | = start + duration |
| status | VARCHAR(20) | NOT NULL, CHECK IN (`PENDING`,`CONFIRMED`,`COMPLETED`,`CANCELLED`,`NO_SHOW`) | |
| price | DECIMAL(18,2) | NOT NULL | Snapshot giá dịch vụ |
| customer_note | NVARCHAR(500) | NULL | Triệu chứng ban đầu / yêu cầu kiểu cắt tỉa |
| staff_note | NVARCHAR(500) | NULL | Ghi chú khi hoàn thành (dùng cho grooming) |
| cancel_reason | NVARCHAR(255) | NULL | |
| created_by | BIGINT | FK → users, NOT NULL | Khách tự đặt, hoặc Admin/Doctor đặt giúp qua điện thoại |
| confirmed_at, completed_at, cancelled_at | DATETIME2(0) | NULL | Mốc thời gian chuyển trạng thái |
| created_at, updated_at | DATETIME2(0) | NOT NULL | |

CHECK "đúng một trong hai": `(doctor_id IS NOT NULL AND resource_id IS NULL) OR (doctor_id IS NULL AND resource_id IS NOT NULL)` → lịch khám luôn có bác sĩ, lịch grooming luôn có khu phục vụ.

Index:
- `IX_appointments_doctor_time (doctor_id, start_at, end_at) INCLUDE (status)` → kiểm tra trùng lịch bác sĩ, lịch theo ngày.
- `IX_appointments_resource_time (resource_id, start_at, end_at) INCLUDE (status)` → **đếm số chỗ grooming** đang dùng.
- `IX_appointments_pet_time (pet_id, start_at, end_at) INCLUDE (status)` → kiểm tra trùng lịch thú cưng.
- `IX_appointments_customer (customer_id, start_at DESC)` → "Lịch hẹn của tôi".
- `IX_appointments_status_start (status, start_at)` → Admin lọc, báo cáo doanh thu.

> `customer_id` có thể suy ra từ `pet.owner_id`, nhưng vẫn lưu vì: (1) ghi nhận **người đặt** tại thời điểm đặt, (2) truy vấn "lịch của tôi" nhanh, (3) Service luôn kiểm tra `pet.owner_id = customer_id` khi tạo nên không mâu thuẫn.

**`medical_records`**

| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | BIGINT | PK | |
| code | VARCHAR(30) | NOT NULL, UNIQUE | `MR-20261112-0001` |
| appointment_id | BIGINT | FK → appointments, NOT NULL, **UNIQUE** | Quan hệ **1-1** |
| weight_kg | DECIMAL(5,2) | NULL | Cân nặng lúc khám |
| temperature_c | DECIMAL(4,1) | NULL | Nhiệt độ |
| symptoms | NVARCHAR(1000) | NOT NULL | Triệu chứng |
| diagnosis | NVARCHAR(1000) | NOT NULL | Chẩn đoán |
| treatment | NVARCHAR(2000) | NULL | Phương pháp điều trị / đơn thuốc |
| notes | NVARCHAR(1000) | NULL | |
| follow_up_date | DATE | NULL | Ngày tái khám dự kiến |
| created_at, updated_at | DATETIME2(0) | NOT NULL | |

> Thú cưng, bác sĩ, ngày khám **lấy qua `appointment`** (JOIN) thay vì lưu lại → tránh dữ liệu trùng lặp và mâu thuẫn.

### 3.6. Nhóm bán hàng

**`categories`**: `id` PK · `name` NVARCHAR(100) UNIQUE · `slug` VARCHAR(120) UNIQUE · `product_type` VARCHAR(10) CHECK IN (`GOODS`,`PET`) · `description` · `active` BIT.
Ví dụ: "Chó cảnh", "Mèo cảnh" (`PET`); "Thức ăn", "Phụ kiện", "Đồ chơi", "Thuốc & vệ sinh" (`GOODS`). Service kiểm tra `products.product_type` phải trùng với loại của danh mục.

**`products`** – dùng chung cho hàng hóa **và** thú cưng đang bán

| Cột | Kiểu | Ràng buộc |
|---|---|---|
| id | BIGINT | PK |
| category_id | BIGINT | FK → categories, NOT NULL |
| product_type | VARCHAR(10) | NOT NULL, CHECK IN (`GOODS`,`PET`) |
| sku | VARCHAR(50) | NOT NULL, UNIQUE (mã hàng) |
| name | NVARCHAR(200) | NOT NULL |
| slug | VARCHAR(220) | NOT NULL, UNIQUE (URL thân thiện) |
| brand | NVARCHAR(100) | NULL (hàng hóa) |
| short_description | NVARCHAR(500) | NULL |
| description | NVARCHAR(MAX) | NULL |
| price | DECIMAL(18,2) | NOT NULL, CHECK ≥ 0 |
| stock_quantity | INT | NOT NULL, **CHECK ≥ 0** – với `PET` là **số con còn bán** |
| image_url | VARCHAR(255) | NULL |
| visible | BIT | NOT NULL, DEFAULT 1 |
| created_at, updated_at | DATETIME2(0) | NOT NULL |

Index: `(product_type, category_id, visible)`, `(name)`, `(price)`, `(stock_quantity)` (Admin lọc hàng sắp hết).

**`product_pet_details`** – thông tin riêng của thú cưng đang bán (1-1 với `products` loại `PET`)

| Cột | Kiểu | Ràng buộc |
|---|---|---|
| id | BIGINT | PK |
| product_id | BIGINT | FK → products, NOT NULL, **UNIQUE** |
| species | VARCHAR(20) | NOT NULL, CHECK IN (`DOG`,`CAT`,`BIRD`,`RABBIT`,`HAMSTER`,`OTHER`) |
| breed | NVARCHAR(100) | NOT NULL |
| gender | VARCHAR(10) | NOT NULL, CHECK IN (`MALE`,`FEMALE`,`UNKNOWN`) |
| age_months | INT | NOT NULL, CHECK ≥ 0 (tuổi tại thời điểm đăng bán) |
| color | NVARCHAR(50) | NULL |
| vaccinated | BIT | NOT NULL, DEFAULT 0 |
| dewormed | BIT | NOT NULL, DEFAULT 0 (đã tẩy giun) |
| health_note | NVARCHAR(500) | NULL |

Index: `(species, breed)`.

> Trang `/pets` = `products` JOIN `product_pet_details` với `product_type = 'PET'`. Trang `/products` = `product_type = 'GOODS'`.

**`carts`**: `id` PK · `user_id` FK → users **UNIQUE** (mỗi khách 1 giỏ – quan hệ 1-1) · `updated_at`.

**`cart_items`**: `id` PK · `cart_id` FK → carts · `product_id` FK → products · `quantity` INT CHECK > 0 · `added_at`. **UNIQUE `(cart_id, product_id)`** – thêm lại cùng sản phẩm thì cộng số lượng.

**`orders`**

| Cột | Kiểu | Ràng buộc |
|---|---|---|
| id | BIGINT | PK |
| code | VARCHAR(30) | NOT NULL, UNIQUE (`ORD-20261112-0001`) |
| customer_id | BIGINT | FK → users, NOT NULL |
| promotion_id | BIGINT | FK → promotions, NULL |
| receiver_name | NVARCHAR(100) | NOT NULL |
| receiver_phone | VARCHAR(15) | NOT NULL |
| fulfillment_method | VARCHAR(20) | NOT NULL, CHECK IN (`DELIVERY`,`IN_STORE`) – **Giao hàng** / **Đến shop** |
| shipping_address | NVARCHAR(255) | NULL – **bắt buộc** khi `DELIVERY` |
| pickup_at | DATETIME2(0) | NULL – giờ hẹn đến shop nhận, **bắt buộc** khi `IN_STORE` |
| note | NVARCHAR(500) | NULL |
| subtotal | DECIMAL(18,2) | NOT NULL, CHECK ≥ 0 |
| discount_amount | DECIMAL(18,2) | NOT NULL, DEFAULT 0, CHECK ≥ 0 |
| shipping_fee | DECIMAL(18,2) | NOT NULL, DEFAULT 0, CHECK ≥ 0 (IN_STORE luôn 0) |
| total_amount | DECIMAL(18,2) | NOT NULL, CHECK ≥ 0 (= subtotal − discount + shipping) |
| payment_method | VARCHAR(20) | NOT NULL, CHECK IN (`COD`,`PAY_AT_STORE`) |
| payment_status | VARCHAR(20) | NOT NULL, CHECK IN (`UNPAID`,`PAID`,`REFUNDED`) |
| status | VARCHAR(20) | NOT NULL, CHECK IN (`PENDING`,`CONFIRMED`,`SHIPPING`,`DELIVERED`,`COMPLETED`,`CANCELLED`) |
| cancel_reason | NVARCHAR(255) | NULL |
| cancelled_by | BIGINT | FK → users, NULL – ai hủy (khách hay Admin) |
| confirmed_at, shipped_at, delivered_at, completed_at, cancelled_at | DATETIME2(0) | NULL |
| created_at, updated_at | DATETIME2(0) | NOT NULL |

Ràng buộc CHECK kết hợp (table-level) để database tự chặn dữ liệu sai hình thức (BR-ORD-09, BR-ORD-11):

```sql
CONSTRAINT CK_orders_delivery CHECK (
    (fulfillment_method = 'DELIVERY'
        AND payment_method = 'COD'
        AND shipping_address IS NOT NULL
        AND status IN ('PENDING','CONFIRMED','SHIPPING','DELIVERED','CANCELLED'))
 OR (fulfillment_method = 'IN_STORE'
        AND payment_method = 'PAY_AT_STORE'
        AND pickup_at IS NOT NULL
        AND shipping_fee = 0
        AND status IN ('PENDING','CONFIRMED','COMPLETED','CANCELLED'))
)
```

> Vẫn giữ cột `payment_method` riêng (dù hiện tại suy ra được từ `fulfillment_method`) để sau này thêm thanh toán online (VNPay, MoMo) mà không phải đổi cấu trúc bảng.

Index: `(customer_id, created_at DESC)`, `(status, created_at)`, `(fulfillment_method, status)`.

**`order_items`**: `id` PK · `order_id` FK → orders · `product_id` FK → products · `product_name` NVARCHAR(200) (snapshot) · `unit_price` DECIMAL(18,2) (snapshot) · `quantity` INT CHECK > 0 · `line_total` DECIMAL(18,2). UNIQUE `(order_id, product_id)`.

### 3.7. Nhóm khuyến mãi

**`promotions`**

| Cột | Kiểu | Ràng buộc |
|---|---|---|
| id | BIGINT | PK |
| code | VARCHAR(30) | NOT NULL, UNIQUE (`WELCOME10`) |
| name | NVARCHAR(150) | NOT NULL |
| description | NVARCHAR(500) | NULL |
| discount_type | VARCHAR(10) | NOT NULL, CHECK IN (`PERCENT`,`FIXED`) |
| discount_value | DECIMAL(18,2) | NOT NULL, CHECK > 0 (PERCENT thì ≤ 100) |
| max_discount_amount | DECIMAL(18,2) | NULL (trần giảm cho PERCENT) |
| min_order_amount | DECIMAL(18,2) | NOT NULL, DEFAULT 0 |
| start_at, end_at | DATETIME2(0) | NOT NULL, CHECK `end_at > start_at` |
| usage_limit | INT | NULL (NULL = không giới hạn) |
| used_count | INT | NOT NULL, DEFAULT 0 |
| per_user_limit | INT | NOT NULL, DEFAULT 1 |
| active | BIT | NOT NULL, DEFAULT 1 |
| created_at, updated_at | DATETIME2(0) | NOT NULL |

**`promotion_usages`**: `id` PK · `promotion_id` FK · `user_id` FK · `order_id` FK **UNIQUE** · `discount_amount` · `used_at`. Index `(promotion_id, user_id)` để đếm lượt dùng mỗi khách. Hủy đơn → xóa usage và giảm `used_count`.

### 3.8. Nhóm tài chính

**`expense_categories`**: `id` PK · `name` NVARCHAR(100) UNIQUE · `description` · `active`.

**`expenses`**: `id` PK · `category_id` FK · `title` NVARCHAR(200) · `amount` DECIMAL(18,2) CHECK > 0 · `expense_date` DATE · `note` · `created_by` FK → users · `created_at`. Index `(expense_date)`.

**Công thức báo cáo (tính động, không lưu bảng):**

$$\text{Doanh thu bán hàng} = \sum \text{orders.total\_amount} \quad (\text{Giao hàng: DELIVERED, theo delivered\_at; Đến shop: COMPLETED, theo completed\_at})$$

$$\text{Doanh thu lịch hẹn} = \sum \text{appointments.price} \quad (\text{COMPLETED, theo start\_at; tách Khám bệnh / Grooming})$$

$$\text{Lợi nhuận} = \text{Doanh thu bán hàng} + \text{Doanh thu lịch hẹn} - \sum \text{expenses.amount}$$

---

## 4. ERD (ENTITY RELATIONSHIP DIAGRAM)

> Ký hiệu crow's foot: `||` = đúng một, `o|` = không hoặc một, `|{` = một hoặc nhiều, `o{` = không hoặc nhiều.

```mermaid
erDiagram
    roles ||--o{ users : "phân quyền"
    users ||--o| customer_profiles : "có hồ sơ khách"
    users ||--o| doctor_profiles : "có hồ sơ bác sĩ"
    users ||--o{ phone_verification_codes : "nhận OTP"
    users ||--o{ pets : "sở hữu"
    users ||--o| carts : "có giỏ hàng"
    users ||--o{ orders : "đặt hàng"
    users ||--o{ appointments : "đặt lịch"

    doctor_profiles ||--o{ doctor_schedules : "có ca làm việc"
    doctor_profiles ||--o{ doctor_time_offs : "có ngày nghỉ"
    doctor_profiles |o--o{ appointments : "được phân công (khám)"

    pets ||--o{ appointments : "được khám"
    services ||--o{ appointments : "thuộc dịch vụ"
    service_resources ||--o{ services : "phục vụ"
    service_resources ||--o{ appointments : "chiếm chỗ"
    appointments ||--o| medical_records : "tạo hồ sơ"

    categories ||--o{ products : "chứa"
    products ||--o| product_pet_details : "chi tiết thú cưng"
    carts ||--o{ cart_items : "gồm"
    products ||--o{ cart_items : "nằm trong"
    orders ||--|{ order_items : "gồm"
    products ||--o{ order_items : "được bán"

    promotions ||--o{ orders : "áp dụng cho"
    promotions ||--o{ promotion_usages : "được dùng"
    users ||--o{ promotion_usages : "sử dụng"
    orders ||--o| promotion_usages : "ghi nhận"

    expense_categories ||--o{ expenses : "phân loại"
    users ||--o{ expenses : "ghi chi phí"

    roles {
        bigint id PK
        varchar name UK
    }
    users {
        bigint id PK
        bigint role_id FK
        varchar email UK
        varchar password_hash
        nvarchar full_name
        varchar phone UK
        bit phone_verified
        bit enabled
    }
    phone_verification_codes {
        bigint id PK
        bigint user_id FK
        varchar code_hash
        datetime2 expires_at
        int attempt_count
        datetime2 used_at
    }
    customer_profiles {
        bigint id PK
        bigint user_id FK,UK
        nvarchar address
        date date_of_birth
    }
    doctor_profiles {
        bigint id PK
        bigint user_id FK,UK
        nvarchar specialization
        varchar license_number UK
        bit accepting_appointments
    }
    pets {
        bigint id PK
        bigint owner_id FK
        nvarchar name
        varchar species
        nvarchar breed
        date birth_date
        bit deleted
    }
    product_pet_details {
        bigint id PK
        bigint product_id FK,UK
        varchar species
        nvarchar breed
        varchar gender
        int age_months
        bit vaccinated
    }
    doctor_schedules {
        bigint id PK
        bigint doctor_id FK
        tinyint day_of_week
        time start_time
        time end_time
    }
    doctor_time_offs {
        bigint id PK
        bigint doctor_id FK
        datetime2 start_at
        datetime2 end_at
    }
    service_resources {
        bigint id PK
        varchar code UK
        int capacity
        time open_time
        time close_time
    }
    services {
        bigint id PK
        varchar code UK
        varchar service_type
        bigint resource_id FK
        decimal price
        int duration_minutes
        bit active
    }
    appointments {
        bigint id PK
        varchar code UK
        bigint customer_id FK
        bigint pet_id FK
        bigint doctor_id FK
        bigint resource_id FK
        bigint service_id FK
        datetime2 start_at
        datetime2 end_at
        varchar status
        decimal price
    }
    medical_records {
        bigint id PK
        varchar code UK
        bigint appointment_id FK,UK
        nvarchar symptoms
        nvarchar diagnosis
        nvarchar treatment
        date follow_up_date
    }
    categories {
        bigint id PK
        nvarchar name UK
        varchar slug UK
    }
    products {
        bigint id PK
        bigint category_id FK
        varchar product_type
        varchar sku UK
        nvarchar name
        decimal price
        int stock_quantity
        bit visible
    }
    carts {
        bigint id PK
        bigint user_id FK,UK
    }
    cart_items {
        bigint id PK
        bigint cart_id FK
        bigint product_id FK
        int quantity
    }
    orders {
        bigint id PK
        varchar code UK
        bigint customer_id FK
        bigint promotion_id FK
        decimal subtotal
        decimal discount_amount
        decimal total_amount
        varchar fulfillment_method
        datetime2 pickup_at
        varchar status
        varchar payment_method
    }
    order_items {
        bigint id PK
        bigint order_id FK
        bigint product_id FK
        nvarchar product_name
        decimal unit_price
        int quantity
    }
    promotions {
        bigint id PK
        varchar code UK
        varchar discount_type
        decimal discount_value
        decimal min_order_amount
        datetime2 start_at
        datetime2 end_at
        int usage_limit
        int used_count
    }
    promotion_usages {
        bigint id PK
        bigint promotion_id FK
        bigint user_id FK
        bigint order_id FK,UK
    }
    expense_categories {
        bigint id PK
        nvarchar name UK
    }
    expenses {
        bigint id PK
        bigint category_id FK
        decimal amount
        date expense_date
        bigint created_by FK
    }
```

> `pets` (thú cưng của khách) **không** có quan hệ với `products`/`product_pet_details` (thú cưng đang bán) – đúng chủ ý tách biệt hai khái niệm.

---

## 5. GIẢI THÍCH CÁC QUAN HỆ

### 5.1. Quan hệ 1-1 (One-to-One)

| Quan hệ | Cách hiện thực | Ý nghĩa |
|---|---|---|
| `users` – `customer_profiles` | FK `user_id` + UNIQUE | Chỉ tài khoản CUSTOMER có hồ sơ khách |
| `users` – `doctor_profiles` | FK `user_id` + UNIQUE | Chỉ tài khoản DOCTOR có hồ sơ bác sĩ |
| `users` – `carts` | FK `user_id` + UNIQUE | Mỗi khách đúng một giỏ hàng |
| `products` – `product_pet_details` | FK `product_id` + UNIQUE | Chỉ sản phẩm loại `PET` có thông tin loài, giống, tuổi… |
| `appointments` – `medical_records` | FK `appointment_id` + UNIQUE | Mỗi lịch khám tối đa một hồ sơ (BR-MR-01) |
| `orders` – `promotion_usages` | FK `order_id` + UNIQUE | Mỗi đơn dùng tối đa một mã (BR-PRO-04) |

> **Mẹo:** Trong SQL, quan hệ 1-1 = khóa ngoại + ràng buộc UNIQUE trên khóa ngoại đó.

### 5.2. Quan hệ 1-n (One-to-Many)

| Phía "1" | Phía "n" | Ý nghĩa |
|---|---|---|
| roles | users | Một role có nhiều tài khoản |
| users (customer) | pets, orders, appointments | Một khách có nhiều thú cưng, đơn hàng, lịch khám |
| doctor_profiles | doctor_schedules, doctor_time_offs, appointments | Một bác sĩ có nhiều ca, ngày nghỉ, lịch khám |
| pets | appointments | Một thú cưng khám nhiều lần → lịch sử khám |
| services | appointments | Một dịch vụ được đặt nhiều lần |
| service_resources | services, appointments | Khu grooming phục vụ nhiều dịch vụ, nhiều lịch hẹn (đếm chỗ) |
| categories | products | Một danh mục nhiều sản phẩm |
| expense_categories | expenses | Một loại chi phí nhiều khoản chi |

### 5.3. Quan hệ n-n (Many-to-Many) – tách qua bảng trung gian

| Quan hệ n-n | Bảng trung gian | Thuộc tính thêm trên bảng trung gian |
|---|---|---|
| `orders` ↔ `products` | `order_items` | quantity, unit_price, product_name |
| `carts` ↔ `products` | `cart_items` | quantity |
| `promotions` ↔ `users` | `promotion_usages` | order_id, discount_amount, used_at |
| `pets` ↔ `doctor_profiles` (qua thời gian) | `appointments` | thời gian, dịch vụ, trạng thái |

> Vì bảng trung gian có **thêm thuộc tính**, trong JPA ta ánh xạ chúng thành Entity riêng (`OrderItem`, `CartItem`…) với hai `@ManyToOne`, **không** dùng `@ManyToMany`.

---

## 6. CÁC QUYẾT ĐỊNH THIẾT KẾ CẦN BẠN XÁC NHẬN

| # | Quyết định | Lý do | Phương án thay thế |
|---|---|---|---|
| 1 | Mỗi user **một role** (`users.role_id`) | Đề bài có 3 role tách biệt; đơn giản cho người mới | Bảng `user_roles` n-n (một người vừa là bác sĩ vừa là admin) |
| 2 | Schema bằng **script SQL chạy trong SSMS**, Hibernate `ddl-auto=validate` | Bạn học được SQL/SSMS, kiểm soát chính xác constraint/index, dễ đưa vào báo cáo | `ddl-auto=update` (Hibernate tự tạo bảng – nhanh nhưng khó kiểm soát constraint) |
| 3 | Dữ liệu demo bằng **script SQL** (`03_seed_data.sql`), mật khẩu đã băm BCrypt sẵn | Xem/sửa trực tiếp trong SSMS | Class Java `DataSeeder` chạy khi khởi động profile `dev` |
| 4 | Trừ kho **ngay khi đặt hàng** | Giữ hàng cho khách, tránh bán vượt | Trừ kho khi Admin xác nhận |
| 5 | Bước giờ khung lịch **30 phút** | Phổ biến ở phòng khám | 15 phút |
