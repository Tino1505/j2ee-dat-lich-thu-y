# Kiến trúc

Một ứng dụng triển khai, một database, chia theo nghiệp vụ. Đây là monolith theo module; các module cùng dùng JPA và quan hệ dữ liệu. Source không được trình bày như các microservice độc lập.

```text
com.cuncung
├── identity       Tài khoản, phân quyền, xác nhận liên hệ
├── customer       Chủ nuôi, hồ sơ, thú cưng
├── scheduling     Bác sĩ, ca trực, dịch vụ, lịch hẹn
├── clinical       Bệnh án và phiên bản điều chỉnh
├── commerce       Danh mục, sản phẩm, giỏ hàng, đơn hàng, ưu đãi
├── billing        Phiếu thu dịch vụ và chi phí
├── reporting      Tổng hợp thu chi
├── operations     Bàn điều phối và lịch sử hoạt động
├── site           Trang công khai
└── platform       Cấu hình, lỗi, audit, đồng hồ, dữ liệu mẫu
```

Mỗi module có bốn nhóm trách nhiệm khi cần:

- `presentation`: controller, binding, render, redirect; không ghi JPA trực tiếp và không giữ transaction.
- `application`: use case, transaction, policy, DTO vào/ra.
- `domain`: entity, enum và quan hệ nghiệp vụ; không phụ thuộc controller/service/repository.
- `infrastructure`: JPA repository, cấu hình và adapter kỹ thuật.

Luồng chính: request → Spring Security/CSRF → controller → application service → repository/database → DTO hoặc model giao diện. Các truy vấn MVC đơn giản có thể gọi repository; giao dịch ghi đi qua application service.

`AppointmentService` là điểm tập trung của đặt lịch và khóa lịch. `ResourceCapacityPolicy` tính đỉnh công suất trên các khoảng [bắt đầu,kết thúc). `MedicalRecordService` quản lý nháp/chốt/điều chỉnh. `ClinicBillingService` giữ giao dịch phiếu thu. Các service quản trị catalog chịu trách nhiệm ghi dữ liệu và audit.

DTO nghiệp vụ nằm trong `application/dto`; template nằm trong `resources/templates`. Giao diện gồm token, component Bootstrap, CSS tùy biến và JavaScript theo trang. Hai tệp booking riêng nhận dữ liệu nguyên thủy từ `data-*`; không nhúng khối JavaScript dài vào template.

ArchUnit kiểm tra ba ranh giới: domain không phụ thuộc tầng ngoài; application không phụ thuộc presentation; presentation không chứa transaction/JPA API. Spotless kiểm tra định dạng Java. Maven Wrapper cố định Maven 3.9.12.

JPA entity có liên kết giữa module, vì vậy ranh giới persistence chưa phải database độc lập. Các truy vấn cần fetch dữ liệu trước khi trả về do `open-in-view=false`. Không mở session đến template để che lỗi lazy loading.

Migrations ở `resources/db/migration/sqlserver`. V1 tạo schema mới, V2 bổ sung phiên bản/khám/audit, V3 tách thanh toán. Không dùng script reset bảng để nâng cấp dữ liệu.

Các giao dịch lịch sử dụng cùng khóa bảo vệ ngay cả khi cập nhật bệnh án và thu tiền. Sau khi chờ khóa, lịch được refresh trước khi kiểm tra trạng thái để không dùng snapshot cũ trong persistence context.
