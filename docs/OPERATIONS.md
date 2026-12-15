# Cài đặt và vận hành

## Tại máy cá nhân

Java 21 là điều kiện chạy. `start.command`/`start.bat` mở `release/cun-cung.jar` với profile demo và chỉ nghe trên localhost. Dữ liệu mẫu nằm trong RAM và được tạo lại khi khởi động. Dừng bằng Ctrl+C. Đổi cổng bằng `PORT` khi cổng 8080 đã được dùng.

Chạy source: `./mvnw spring-boot:run`. Kiểm tra: `./scripts/verify.sh`. Đóng gói: `./scripts/package.sh`.

## SQL Server

Dùng một database riêng. Profile `dev` cho phép chứng chỉ SQL Server tự ký ở máy phát triển; profile `prod` xác minh chứng chỉ và dùng cookie Secure qua HTTPS.

Thiết lập biến môi trường theo `.env.example`. Không lưu mật khẩu thật vào source. Production tách tài khoản migration có quyền DDL và tài khoản runtime có quyền DML cần thiết. Các biến bootstrap chỉ dùng khi chưa có quản trị; sau khi tạo quản trị, xóa chúng khỏi cấu hình triển khai.

```sh
SPRING_PROFILES_ACTIVE=prod java -jar release/cun-cung.jar
```

Với database mới rỗng, Flyway chạy V1 → V2 → V3. Với database bản gốc đã có đủ schema V1, sao lưu và đối chiếu schema trước, rồi baseline Flyway ở version 1 bằng công cụ Flyway trên máy; tiếp tục chạy V2/V3. Không bật baseline tự động cho mọi database và không chạy lại script DROP TABLE cũ. Kiểm tra trên bản sao trước khi áp dụng dữ liệu cần giữ.

Không có mật khẩu quản trị production mặc định. Khi database chưa có quản trị, cần `APP_BOOTSTRAP_EMAIL`, `APP_BOOTSTRAP_PASSWORD` (ít nhất 12 ký tự) và `APP_BOOTSTRAP_PHONE`. Các vai trò và khu Spa mặc định được chuẩn bị; quản trị khai báo dịch vụ và giá phù hợp trước khi sử dụng.

## Docker cục bộ

`docker compose up --build` chạy bản demo trên localhost:8080. Dockerfile kiểm tra bằng H2 trong giai đoạn build và chạy JRE bằng user riêng. Không tạo máy chủ đám mây, tài nguyên thuê ngoài hoặc kết nối thanh toán.

Tài liệu riêng cho Docker của Cổng khách hàng, Docker Hub và quy tắc đặt tag: xem [DOCKER_CUSTOMER.md](DOCKER_CUSTOMER.md).

## Sao lưu và khôi phục

SQL Server: sao lưu database bằng BACKUP DATABASE, lưu bản sao ngoài thư mục ứng dụng, kiểm tra RESTORE trên database riêng. Sao lưu cả thư mục `uploads`. Trước mỗi migration, có bản backup và ghi nhận version ứng dụng. Sau restore, kiểm tra số bản ghi, quyền truy cập, một luồng đặt lịch và số liệu thu chi.

Demo H2 không dùng cho lưu trữ thật. Không sao chép database chứa hồ sơ thật vào dữ liệu demo/test.

## Theo dõi

`GET /actuator/health` trả trạng thái, không công khai thông tin kết nối. Log không chứa OTP hoặc mật khẩu. Audit nghiệp vụ ở mục Lịch sử hoạt động. Throttle hiện ở bộ nhớ một tiến trình; khi triển khai nhiều instance phải thay bằng bộ giới hạn dùng chung và cấu hình proxy tin cậy.

Production SQL Server, chứng chỉ TLS và Docker cần được kiểm tra trên môi trường đích. Bằng chứng kiểm thử của bản bàn giao ghi trong TESTING.md; không suy rộng kết quả H2 thành chứng nhận SQL Server.

Dừng ứng dụng trước khi thay tệp JAR bằng bản mới. Giữ bản JAR đang chạy tách khỏi thư mục build.

Khách quên mật khẩu hoặc nhận lại hồ sơ khách vãng lai: xác nhận liên hệ tại quầy, vào Tài khoản → Cấp lại đăng nhập, nhập email/mật khẩu mới và căn cứ xác nhận. Bàn giao trực tiếp cho chủ hồ sơ. Phiên dùng mật khẩu cũ bị thu hồi khi truy cập tiếp.
