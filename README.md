# Cún Cưng – Pet Care & Veterinary Booking System

Đồ án môn **Phát triển ứng dụng với J2EE** – Website thương mại điện tử kết hợp quản lý phòng khám thú y và đặt lịch dịch vụ.

## Trạng thái dự án

| Giai đoạn | Nội dung | Trạng thái |
|---|---|---|
| 1 | Phân tích và thiết kế | ✅ Hoàn thành |
| 2 | Chuẩn bị môi trường | ✅ Hoàn thành – xem [07-giai-doan-2-chuan-bi-moi-truong.md](docs/07-giai-doan-2-chuan-bi-moi-truong.md) |
| 3 | Khởi tạo project | ✅ Hoàn thành – xem [08-giai-doan-3-khoi-tao-project.md](docs/08-giai-doan-3-khoi-tao-project.md) |
| 4 | Xây dựng backend | ✅ Hoàn thành – xem [09-giai-doan-4-backend-va-database.md](docs/09-giai-doan-4-backend-va-database.md) |
| 5 | Đăng nhập và phân quyền | ✅ Hoàn thành – xem [10-giai-doan-5-dang-nhap-va-phan-quyen.md](docs/10-giai-doan-5-dang-nhap-va-phan-quyen.md) |
| 6 | Chức năng Customer | ✅ Hoàn thành – xem [11-giai-doan-6-chuc-nang-customer.md](docs/11-giai-doan-6-chuc-nang-customer.md) |
| 7 | Chức năng Doctor | 🔄 Đang chờ bắt đầu |
| 8 | Chức năng Admin | ⏳ |
| 9 | Kiểm thử và hoàn thiện | ⏳ |
| 10 | Hoàn thiện báo cáo | ⏳ |

## Tài liệu Giai đoạn 1 (thư mục `docs/`)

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
| [diagrams/use-case.puml](docs/diagrams/use-case.puml) | Use Case Diagram dạng PlantUML |

## Công nghệ

Java 21 · Spring Boot 3.5.16 · Maven · Spring MVC · Spring Data JPA / Hibernate · Spring Security · Thymeleaf · Bootstrap 5 · Microsoft SQL Server · SSMS 20 · JUnit 5 · Mockito.

## Tài khoản demo

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Admin (duy nhất, cố định) | `admin@cuncung.vn` | `Test@123` |
| Doctor (Bác sĩ thú y) | `bs.minh@cuncung.vn`, `bs.lan@cuncung.vn` | `Test@123` |
| Customer (Khách hàng) | `khach1@cuncung.vn`, `khach2@cuncung.vn`, `khach3@cuncung.vn` | `Test@123` |

**Không dùng tài khoản demo trên môi trường production.**

