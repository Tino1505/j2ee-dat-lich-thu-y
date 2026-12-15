# Cún Cưng

Ứng dụng quản lý lịch khám, bệnh án, Spa và cửa hàng thú cưng. Java 21 · Spring Boot · Thymeleaf · SQL Server / H2.

## Chạy bản đã đóng gói

Bộ source và database để chuyển cho thành viên khác: xem [Bàn giao và đưa lên Git](docs/BAN_GIAO_GIT.md).

Cài Java 21, sau đó mở `start.command` trên macOS hoặc `start.bat` trên Windows. Truy cập **http://localhost:8080**.

Bản chạy tại máy dùng H2 trong bộ nhớ. Dữ liệu mẫu được tạo lại mỗi lần khởi động. Không dùng chế độ này để lưu hồ sơ thật.

Muốn giữ dữ liệu qua lần khởi động sau, dùng `start-local.command` trên macOS/Linux hoặc `start-local.bat` trên Windows. Lần đầu script nạp `database/h2/demo.sql`; các lần sau dùng lại database trong `database/local`. Tài khoản mẫu giữ nguyên. Chế độ local chỉ phục vụ học tập, chạy trên localhost.

| Vai trò | Email | Mật khẩu bản mẫu |
|---|---|---|
| Quản trị | admin@cuncung.vn | Test@123 |
| Bác sĩ | bs.minh@cuncung.vn | Test@123 |
| Khách hàng | khach1@cuncung.vn | Test@123 |

Tài khoản mẫu chỉ được khởi tạo ở profile `demo` và `test`. Giao diện không công khai mật khẩu.

## Chạy từ source

```sh
./mvnw spring-boot:run
```

Windows: dùng `mvnw.cmd spring-boot:run`. Maven Wrapper tải Maven và thư viện nguồn mở ở lần chạy đầu.

## Kiểm tra và đóng gói

```sh
./scripts/verify.sh
./scripts/package.sh
```

Hoặc chạy `./mvnw clean spotless:check verify`. Các bài kiểm thử dùng database H2 riêng và đồng hồ cố định. Thư mục build mặc định là `target`; script trên macOS/Linux dùng thư mục tạm để tránh tệp bị nhân bản khi đồng bộ Documents/iCloud.

## Chức năng

- Khách hàng: hồ sơ, thú cưng, đặt/đổi/hủy lịch, bệnh án đã chốt, giỏ hàng và đơn mua.
- Bác sĩ: ca trực/nghỉ, lịch phân công, tiếp nhận, bắt đầu khám, bệnh án nháp/chốt/điều chỉnh.
- Quản trị: bàn điều phối, xác nhận liên hệ và cấp lại đăng nhập tại quầy, thu/hoàn tiền, danh mục và cửa hàng, báo cáo thu chi, lịch sử hoạt động.
- Chống trùng bác sĩ/thú cưng, giới hạn chỗ Spa theo từng thời điểm; đổi lịch thất bại giữ lịch cũ; hủy đơn chỉ hoàn kho một lần.
- Giao diện responsive, chuyển động có giảm motion, tài nguyên lưu trong project.

## Chi phí và tích hợp

Bản bàn giao chạy trên máy, không cần tài khoản đám mây, thẻ thanh toán, API key hay dịch vụ trả phí. Xác nhận số điện thoại thực hiện tại quầy. Nhắc tái khám hiển thị trong bàn điều phối. Thu và hoàn tiền được ghi nhận tại quầy; ứng dụng không chuyển tiền, gửi SMS/email hoặc gọi cổng thanh toán. Không có lịch chạy trên hạ tầng thuê ngoài.

## Tài liệu

- [Kiến trúc và cách đọc source](docs/ARCHITECTURE.md)
- [Nghiệp vụ và bất biến dữ liệu](docs/BUSINESS_RULES.md)
- [Cài đặt SQL Server và vận hành](docs/OPERATIONS.md)
- [Docker, Docker Compose và Docker Hub cho Cổng khách hàng](docs/DOCKER_CUSTOMER.md)
- [Kiểm thử và bằng chứng](docs/TESTING.md)
- [Kịch bản báo cáo môn học](docs/DEMO.md)
- [Các thay đổi](docs/CHANGELOG.md)
- [Thư viện và tài nguyên](THIRD_PARTY_NOTICES.md)
- [Database và cách phục hồi](database/README.md)
- [Thiết kế và prototype Figma](docs/FIGMA.md)
