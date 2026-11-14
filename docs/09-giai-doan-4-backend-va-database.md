# 09. GIAI ĐOẠN 4 – XÂY DỰNG BACKEND NỀN & DATABASE

> Mục tiêu: Tạo toàn bộ 23 bảng SQL Server (`02_schema.sql`), ánh xạ 12 Enum + `BaseEntity` + 23 lớp JPA Entity, 23 interface Repository, nạp dữ liệu mẫu tiếng Việt (`03_seed_data.sql`), xây dựng khung xử lý lỗi tập trung (`GlobalExceptionHandler`) và bộ giao diện khung Thymeleaf Layout (`public`, `customer`, `doctor`, `admin`).

---

## 1. TỔNG HỢP CÁC FILE ĐÃ TẠO TRONG GIAI ĐOẠN 4

| Nhóm | Số lượng | Đường dẫn |
|---|---|---|
| Script tạo bảng SQL | 1 file (23 bảng) | `database/02_schema.sql` |
| Script nạp dữ liệu mẫu | 1 file | `database/03_seed_data.sql` |
| Enum trạng thái & phân loại | 12 file | `src/main/java/com/cuncung/entity/enums/*.java` |
| Lớp cơ sở & JPA Entity | 1 + 23 file | `src/main/java/com/cuncung/entity/*.java` |
| Spring Data JPA Repository | 23 file | `src/main/java/com/cuncung/repository/*.java` |
| Cấu hình hệ thống (`Clock`, `AppProperties`, `WebMvcConfig`) | 3 file | `src/main/java/com/cuncung/config/*.java` |
| Exception & `@ControllerAdvice` | 6 file | `src/main/java/com/cuncung/exception/*.java` |
| Giao diện khung Thymeleaf Layout & Trang lỗi | 8 file | `src/main/resources/templates/layout/**`, `templates/error/**` |
| CSS & JavaScript dùng chung | 2 file | `src/main/resources/static/css/style.css`, `static/js/app.js` |

---

## 2. DANH SÁCH TÀI KHOẢN DEMO (MẬT KHẨU CHUNG: `Test@123`)

| Vai trò | Email | Họ tên | Số điện thoại | Ghi chú |
|---|---|---|---|---|
| `ROLE_ADMIN` | `admin@cuncung.vn` | Quản trị viên Cún Cưng | `0909000001` | Tài khoản Admin duy nhất (`UX_users_single_admin`) |
| `ROLE_DOCTOR` | `bs.minh@cuncung.vn` | BS. Nguyễn Quang Minh | `0909000002` | Nội khoa & Tiêm phòng chó mèo |
| `ROLE_DOCTOR` | `bs.lan@cuncung.vn` | BS. Trần Phương Lan | `0909000003` | Ngoại khoa & Da liễu thú y |
| `ROLE_CUSTOMER` | `khach1@cuncung.vn` | Lê Hoàng Nam | `0901234567` | Đã xác thực SĐT, có 2 thú cưng (`Milo`, `Miu`) |
| `ROLE_CUSTOMER` | `khach2@cuncung.vn` | Phạm Thu Hà | `0902345678` | Đã xác thực SĐT, có 2 thú cưng (`Bơ`, `Tuyết`) |
| `ROLE_CUSTOMER` | `khach3@cuncung.vn` | Võ Minh Tuấn | `0903456789` | Chưa xác thực SĐT (dùng để test OTP ở Giai đoạn 5) |

---

## 3. CHECKLIST HOÀN THÀNH GIAI ĐOẠN 4

- [x] Chạy `database/02_schema.sql` tạo đủ 23 bảng, PK, FK, UNIQUE, CHECK, INDEX trong `CunCungDB`
- [x] Tạo 12 Enum + `BaseEntity` + 23 lớp JPA Entity khớp 100% với 23 bảng SQL Server
- [x] Tạo 23 Repository (có `@Lock(LockModeType.PESSIMISTIC_WRITE)` và câu trừ kho nguyên tử `@Modifying`)
- [x] Chạy `mvn test` vượt qua kiểm tra `spring.jpa.hibernate.ddl-auto=validate` (`BUILD SUCCESS`)
- [x] Chạy `database/03_seed_data.sql` nạp đầy đủ dữ liệu mẫu tiếng Việt có dấu
- [x] Tạo bộ Exception + `GlobalExceptionHandler` + 4 Layout Thymeleaf (`public`, `customer`, `doctor`, `admin`)
- [x] Hiển thị danh sách Thú cưng đang bán, Sản phẩm, Dịch vụ Khám & Spa, Bác sĩ và Khuyến mãi từ `CunCungDB` lên Trang chủ `http://localhost:8080`

