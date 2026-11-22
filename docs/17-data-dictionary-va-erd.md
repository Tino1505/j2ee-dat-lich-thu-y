# ERD & Data Dictionary – Hệ thống Đặt lịch Khám Thú y (`BE-02`)

Tài liệu mô hình dữ liệu chuẩn hóa (3NF) và **Data Dictionary** cho **9 nhóm dữ liệu cốt lõi** của hệ thống **Cún Cưng – Pet Care & Veterinary Booking System** trên Microsoft SQL Server (`CunCungDB`), đối chiếu trực tiếp với [database/02_schema.sql](../database/02_schema.sql).

---

## 1. Biểu đồ ERD (Entity-Relationship Diagram)

```mermaid
erDiagram
    ROLES ||--o{ USERS : "gán vai trò"
    USERS ||--o| CUSTOMER_PROFILES : "hồ sơ chủ nuôi (1-1)"
    USERS ||--o| DOCTOR_PROFILES : "hồ sơ bác sĩ (1-1)"
    USERS ||--o{ PETS : "sở hữu thú cưng"
    DOCTOR_PROFILES ||--o{ DOCTOR_SCHEDULES : "ca làm việc hằng tuần"
    DOCTOR_PROFILES ||--o{ DOCTOR_TIME_OFFS : "lịch nghỉ phép"
    USERS ||--o{ DOCTOR_TIME_OFFS : "người tạo"
    SERVICE_RESOURCES ||--o{ SERVICES : "tài nguyên dịch vụ"
    USERS ||--o{ APPOINTMENTS : "khách đặt lịch"
    USERS ||--o{ APPOINTMENTS : "người tạo lịch"
    PETS ||--o{ APPOINTMENTS : "thú cưng được khám"
    SERVICES ||--o{ APPOINTMENTS : "dịch vụ đặt"
    DOCTOR_PROFILES ||--o{ APPOINTMENTS : "bác sĩ phụ trách"
    SERVICE_RESOURCES ||--o{ APPOINTMENTS : "khu vực grooming"
    APPOINTMENTS ||--o| MEDICAL_RECORDS : "hồ sơ bệnh án (1-1)"

    ROLES {
        BIGINT id PK
        VARCHAR name UK
        NVARCHAR description
    }
    USERS {
        BIGINT id PK
        BIGINT role_id FK
        VARCHAR email UK
        VARCHAR password_hash
        NVARCHAR full_name
        VARCHAR phone UK
        BIT phone_verified
        BIT enabled
    }
    CUSTOMER_PROFILES {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR gender
        DATE date_of_birth
        NVARCHAR address
    }
    DOCTOR_PROFILES {
        BIGINT id PK
        BIGINT user_id FK
        NVARCHAR specialization
        VARCHAR license_number UK
        INT years_of_experience
        BIT accepting_appointments
    }
    PETS {
        BIGINT id PK
        BIGINT owner_id FK
        NVARCHAR name
        VARCHAR species
        NVARCHAR breed
        VARCHAR gender
        DATE birth_date
        DECIMAL weight_kg
        BIT deleted
    }
    DOCTOR_SCHEDULES {
        BIGINT id PK
        BIGINT doctor_id FK
        TINYINT day_of_week
        TIME start_time
        TIME end_time
        BIT active
    }
    DOCTOR_TIME_OFFS {
        BIGINT id PK
        BIGINT doctor_id FK
        DATETIME2 start_at
        DATETIME2 end_at
        NVARCHAR reason
        BIGINT created_by FK
    }
    SERVICES {
        BIGINT id PK
        VARCHAR code UK
        NVARCHAR name
        VARCHAR service_type
        BIGINT resource_id FK
        DECIMAL price
        INT duration_minutes
        BIT active
    }
    APPOINTMENTS {
        BIGINT id PK
        VARCHAR code UK
        BIGINT customer_id FK
        BIGINT pet_id FK
        BIGINT service_id FK
        BIGINT doctor_id FK
        BIGINT resource_id FK
        DATETIME2 start_at
        DATETIME2 end_at
        VARCHAR status
        DECIMAL price
        BIGINT created_by FK
    }
    MEDICAL_RECORDS {
        BIGINT id PK
        VARCHAR code UK
        BIGINT appointment_id FK
        DECIMAL weight_kg
        DECIMAL temperature_c
        NVARCHAR symptoms
        NVARCHAR diagnosis
        NVARCHAR treatment
        DATE follow_up_date
    }
```

---

## 2. Tổng hợp Quan hệ & Chuẩn hóa Dữ liệu

| Quan hệ | Loại | Ràng buộc toàn vẹn chính |
|---|---|---|
| `roles` → `users` | `1-N` | `FK_users_role`, `CK_roles_name`, Filtered Unique `UX_users_single_admin` (`role_id = 1`) |
| `users` ↔ `customer_profiles` | `1-1` | `UQ_customer_profiles_user`, `FK_customer_profiles_user` |
| `users` ↔ `doctor_profiles` | `1-1` | `UQ_doctor_profiles_user`, `UQ_doctor_profiles_license`, `FK_doctor_profiles_user` |
| `users` → `pets` | `1-N` | `FK_pets_owner`, xóa mềm bằng `deleted` để bảo toàn lịch sử khám |
| `doctor_profiles` → `doctor_schedules` | `1-N` | `UQ_doctor_schedules_slot(doctor_id, day_of_week, start_time)`, `end_time > start_time` |
| `doctor_profiles` → `doctor_time_offs` | `1-N` | `CK_doctor_time_offs_time (end_at > start_at)` |
| `services` → `appointments` | `1-N` | `CK_services_duration` (bội số 30 phút), `CK_appointments_target` (độc quyền `doctor_id` hoặc `resource_id`) |
| `appointments` ↔ `medical_records` | `1-1` | `UQ_medical_records_appointment` (mỗi lịch khám chỉ có tối đa 1 hồ sơ bệnh án) |

---

## 3. Data Dictionary Chi tiết (10 bảng cốt lõi)

### 3.1. `dbo.roles` (Vai trò hệ thống)
| Cột | Kiểu dữ liệu | Null | Ràng buộc / Khóa | Mô tả |
|---|---|---|---|---|
| `id` | `BIGINT IDENTITY(1,1)` | NO | `PK_roles` | Khóa chính |
| `name` | `VARCHAR(30)` | NO | `UQ_roles_name`, `CK_roles_name` | `ROLE_ADMIN`, `ROLE_DOCTOR`, `ROLE_CUSTOMER` |
| `description` | `NVARCHAR(255)` | YES | — | Mô tả vai trò |

### 3.2. `dbo.users` (Tài khoản đăng nhập)
| Cột | Kiểu dữ liệu | Null | Ràng buộc / Khóa | Mô tả |
|---|---|---|---|---|
| `id` | `BIGINT IDENTITY(1,1)` | NO | `PK_users` | Khóa chính |
| `role_id` | `BIGINT` | NO | `FK_users_role` → `roles(id)` | Vai trò tài khoản |
| `email` | `VARCHAR(150)` | NO | `UQ_users_email` | Email đăng nhập duy nhất |
| `password_hash` | `VARCHAR(100)` | NO | — | Mật khẩu băm BCrypt |
| `full_name` | `NVARCHAR(100)` | YES | — | Họ tên hiển thị |
| `phone` | `VARCHAR(15)` | YES | `UX_users_phone` (`WHERE phone IS NOT NULL`) | Số điện thoại duy nhất nếu có |
| `phone_verified` | `BIT` | NO | `DEFAULT (0)` | Trạng thái xác thực OTP |
| `phone_verified_at` | `DATETIME2(0)` | YES | — | Thời điểm xác thực SĐT |
| `avatar_url` | `VARCHAR(255)` | YES | — | Ảnh đại diện |
| `enabled` | `BIT` | NO | `DEFAULT (1)` | Trạng thái hoạt động tài khoản |
| `last_login_at` | `DATETIME2(0)` | YES | — | Lần đăng nhập cuối |
| `created_at` / `updated_at` | `DATETIME2(0)` | NO | `DEFAULT (SYSDATETIME())` | Dấu thời gian tạo / cập nhật |

### 3.3. `dbo.customer_profiles` (Hồ sơ Chủ nuôi)
| Cột | Kiểu dữ liệu | Null | Ràng buộc / Khóa | Mô tả |
|---|---|---|---|---|
| `id` | `BIGINT IDENTITY(1,1)` | NO | `PK_customer_profiles` | Khóa chính |
| `user_id` | `BIGINT` | NO | `UQ_customer_profiles_user`, `FK` → `users(id)` | Liên kết 1-1 tài khoản khách |
| `gender` | `VARCHAR(10)` | YES | `CK`: `MALE`, `FEMALE`, `OTHER` | Giới tính |
| `date_of_birth` | `DATE` | YES | — | Ngày sinh |
| `address` | `NVARCHAR(255)` | YES | — | Địa chỉ liên hệ |
| `created_at` / `updated_at` | `DATETIME2(0)` | NO | `DEFAULT (SYSDATETIME())` | Dấu thời gian |

### 3.4. `dbo.doctor_profiles` (Hồ sơ Bác sĩ thú y)
| Cột | Kiểu dữ liệu | Null | Ràng buộc / Khóa | Mô tả |
|---|---|---|---|---|
| `id` | `BIGINT IDENTITY(1,1)` | NO | `PK_doctor_profiles` | Khóa chính |
| `user_id` | `BIGINT` | NO | `UQ_doctor_profiles_user`, `FK` → `users(id)` | Liên kết 1-1 tài khoản bác sĩ |
| `specialization` | `NVARCHAR(100)` | NO | — | Chuyên khoa (Nội khoa, Ngoại khoa...) |
| `license_number` | `VARCHAR(50)` | NO | `UQ_doctor_profiles_license` | Số chứng chỉ hành nghề duy nhất |
| `years_of_experience` | `INT` | NO | `DEFAULT (0)`, `CK >= 0` | Số năm kinh nghiệm |
| `bio` | `NVARCHAR(1000)` | YES | — | Giới thiệu bác sĩ |
| `accepting_appointments` | `BIT` | NO | `DEFAULT (1)` | Đang mở nhận lịch khám hay không |
| `created_at` / `updated_at` | `DATETIME2(0)` | NO | `DEFAULT (SYSDATETIME())` | Dấu thời gian |

### 3.5. `dbo.pets` (Thú cưng của Khách hàng)
| Cột | Kiểu dữ liệu | Null | Ràng buộc / Khóa | Mô tả |
|---|---|---|---|---|
| `id` | `BIGINT IDENTITY(1,1)` | NO | `PK_pets` | Khóa chính |
| `owner_id` | `BIGINT` | NO | `FK_pets_owner` → `users(id)` | Chủ sở hữu thú cưng |
| `name` | `NVARCHAR(50)` | NO | — | Tên thú cưng |
| `species` | `VARCHAR(20)` | NO | `CK`: `DOG`, `CAT`, `BIRD`, `RABBIT`, `HAMSTER`, `OTHER` | Loài |
| `breed` | `NVARCHAR(100)` | YES | — | Giống |
| `gender` | `VARCHAR(10)` | NO | `CK`: `MALE`, `FEMALE`, `UNKNOWN` | Giới tính |
| `birth_date` | `DATE` | YES | — | Ngày sinh |
| `weight_kg` | `DECIMAL(5,2)` | YES | `CK > 0` | Cân nặng (kg), tự đồng bộ sau khám |
| `color` | `NVARCHAR(50)` | YES | — | Màu lông |
| `neutered` | `BIT` | NO | `DEFAULT (0)` | Đã triệt sản hay chưa |
| `notes` | `NVARCHAR(500)` | YES | — | Ghi chú tiền sử dị ứng / lưu ý |
| `image_url` | `VARCHAR(255)` | YES | — | Ảnh thú cưng |
| `deleted` | `BIT` | NO | `DEFAULT (0)` | Cờ xóa mềm (Soft Delete) |
| `created_at` / `updated_at` | `DATETIME2(0)` | NO | `DEFAULT (SYSDATETIME())` | Dấu thời gian |

### 3.6. `dbo.doctor_schedules` (Ca làm việc hằng tuần)
| Cột | Kiểu dữ liệu | Null | Ràng buộc / Khóa | Mô tả |
|---|---|---|---|---|
| `id` | `BIGINT IDENTITY(1,1)` | NO | `PK_doctor_schedules` | Khóa chính |
| `doctor_id` | `BIGINT` | NO | `FK_doctor_schedules_doctor` → `doctor_profiles(id)` | Bác sĩ phụ trách ca |
| `day_of_week` | `TINYINT` | NO | `CK BETWEEN 1 AND 7` | 1 = Thứ Hai … 7 = Chủ Nhật |
| `start_time` | `TIME(0)` | NO | `UQ(doctor_id, day_of_week, start_time)` | Giờ bắt đầu ca |
| `end_time` | `TIME(0)` | NO | `CK (end_time > start_time)` | Giờ kết thúc ca |
| `active` | `BIT` | NO | `DEFAULT (1)` | Trạng thái áp dụng ca |

### 3.7. `dbo.doctor_time_offs` (Lịch nghỉ phép / bận đột xuất)
| Cột | Kiểu dữ liệu | Null | Ràng buộc / Khóa | Mô tả |
|---|---|---|---|---|
| `id` | `BIGINT IDENTITY(1,1)` | NO | `PK_doctor_time_offs` | Khóa chính |
| `doctor_id` | `BIGINT` | NO | `FK` → `doctor_profiles(id)` | Bác sĩ đăng ký nghỉ |
| `start_at` | `DATETIME2(0)` | NO | — | Thời điểm bắt đầu nghỉ |
| `end_at` | `DATETIME2(0)` | NO | `CK (end_at > start_at)` | Thời điểm kết thúc nghỉ |
| `reason` | `NVARCHAR(255)` | YES | — | Lý do nghỉ |
| `created_by` | `BIGINT` | NO | `FK` → `users(id)` | Người tạo bản ghi |
| `created_at` | `DATETIME2(0)` | NO | `DEFAULT (SYSDATETIME())` | Thời điểm tạo |

### 3.8. `dbo.services` & `dbo.service_resources` (Dịch vụ Khám & Spa)
| Cột (`services`) | Kiểu dữ liệu | Null | Ràng buộc / Khóa | Mô tả |
|---|---|---|---|---|
| `id` | `BIGINT IDENTITY(1,1)` | NO | `PK_services` | Khóa chính |
| `code` | `VARCHAR(30)` | NO | `UQ_services_code` | Mã dịch vụ duy nhất |
| `name` | `NVARCHAR(100)` | NO | — | Tên dịch vụ |
| `service_type` | `VARCHAR(20)` | NO | `CK`: `VET_EXAM`, `GROOMING` | Loại dịch vụ |
| `resource_id` | `BIGINT` | YES | `FK` → `service_resources(id)`, `CK_services_resource_rule` | `NULL` với `VET_EXAM`, bắt buộc với `GROOMING` |
| `description` | `NVARCHAR(1000)` | YES | — | Mô tả chi tiết |
| `price` | `DECIMAL(18,2)` | NO | `CK >= 0` | Giá niêm yết (VNĐ) |
| `duration_minutes` | `INT` | NO | `CK > 0 AND % 30 = 0` | Thời lượng (bội số 30 phút) |
| `active` | `BIT` | NO | `DEFAULT (1)` | Chỉ dịch vụ `active=1` mới được đặt |

### 3.9. `dbo.appointments` (Lịch hẹn Khám / Dịch vụ)
| Cột | Kiểu dữ liệu | Null | Ràng buộc / Khóa | Mô tả |
|---|---|---|---|---|
| `id` | `BIGINT IDENTITY(1,1)` | NO | `PK_appointments` | Khóa chính |
| `code` | `VARCHAR(30)` | NO | `UQ_appointments_code` | Mã lịch hẹn duy nhất (`APT-...`) |
| `customer_id` | `BIGINT` | NO | `FK` → `users(id)` | Khách hàng đặt lịch |
| `pet_id` | `BIGINT` | NO | `FK` → `pets(id)` | Thú cưng khám |
| `service_id` | `BIGINT` | NO | `FK` → `services(id)` | Dịch vụ đã chọn |
| `doctor_id` | `BIGINT` | YES | `FK` → `doctor_profiles(id)`, `CK_appointments_target` | Bác sĩ (bắt buộc cho `VET_EXAM`) |
| `resource_id` | `BIGINT` | YES | `FK` → `service_resources(id)`, `CK_appointments_target` | Khu vực (bắt buộc cho `GROOMING`) |
| `start_at` / `end_at` | `DATETIME2(0)` | NO | `CK (end_at > start_at)` | Khung giờ bắt đầu & kết thúc |
| `status` | `VARCHAR(20)` | NO | `CK`: `PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED`, `NO_SHOW` | Trạng thái lịch hẹn |
| `price` | `DECIMAL(18,2)` | NO | `CK >= 0` | Giá chốt tại thời điểm đặt |
| `customer_note` / `staff_note` / `cancel_reason` | `NVARCHAR` | YES | — | Ghi chú khách, nội bộ, lý do hủy |
| `created_by` | `BIGINT` | NO | `FK` → `users(id)` | Người tạo (Khách tự đặt hoặc Bác sĩ đặt qua điện thoại) |
| `confirmed_at` / `completed_at` / `cancelled_at` | `DATETIME2(0)` | YES | — | Mốc thời gian chuyển trạng thái |

### 3.10. `dbo.medical_records` (Hồ sơ khám bệnh)
| Cột | Kiểu dữ liệu | Null | Ràng buộc / Khóa | Mô tả |
|---|---|---|---|---|
| `id` | `BIGINT IDENTITY(1,1)` | NO | `PK_medical_records` | Khóa chính |
| `code` | `VARCHAR(30)` | NO | `UQ_medical_records_code` | Mã hồ sơ bệnh án (`MR-...`) |
| `appointment_id` | `BIGINT` | NO | `UQ_medical_records_appointment`, `FK` → `appointments(id)` | Quan hệ 1-1 với lịch khám `VET_EXAM` |
| `weight_kg` | `DECIMAL(5,2)` | YES | `CK > 0` | Cân nặng đo khi khám (kg) |
| `temperature_c` | `DECIMAL(4,1)` | YES | `CK BETWEEN 30.0 AND 45.0` | Thân nhiệt (°C) |
| `symptoms` | `NVARCHAR(1000)` | NO | — | Triệu chứng lâm sàng |
| `diagnosis` | `NVARCHAR(1000)` | NO | — | Chẩn đoán của bác sĩ |
| `treatment` | `NVARCHAR(2000)` | YES | — | Phác đồ điều trị / Đơn thuốc |
| `notes` | `NVARCHAR(1000)` | YES | — | Dặn dò chủ nuôi |
| `follow_up_date` | `DATE` | YES | — | Ngày hẹn tái khám |

---

## 4. Danh mục Index tối ưu truy vấn

| Tên Index | Bảng | Cột lập chỉ mục | Mục đích |
|---|---|---|---|
| `UX_users_phone` | `users` | `(phone) WHERE phone IS NOT NULL` | Đảm bảo SĐT duy nhất & tìm nhanh |
| `UX_users_single_admin` | `users` | `(role_id) WHERE role_id = 1` | Bảo đảm toàn hệ thống có duy nhất 1 Admin |
| `IX_pets_owner_deleted` | `pets` | `(owner_id, deleted)` | Tải nhanh danh sách thú cưng chưa xóa của khách |
| `IX_doctor_time_offs_doctor_range` | `doctor_time_offs` | `(doctor_id, start_at, end_at)` | Kiểm tra bác sĩ có nghỉ trong khung giờ đặt |
| `IX_appointments_doctor_time` | `appointments` | `(doctor_id, start_at, end_at) INCLUDE (status)` | Kiểm tra trùng lịch bác sĩ tức thời |
| `IX_appointments_pet_time` | `appointments` | `(pet_id, start_at, end_at) INCLUDE (status)` | Chặn đặt 2 lịch chồng chéo cho cùng 1 thú cưng |
| `IX_appointments_customer` | `appointments` | `(customer_id, start_at DESC)` | Hiển thị lịch sử đặt lịch của khách hàng |
| `IX_appointments_status_start` | `appointments` | `(status, start_at)` | Bộ lọc trạng thái & thống kê Admin/Doctor |

