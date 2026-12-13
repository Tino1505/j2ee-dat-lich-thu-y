# Database

Bộ bàn giao gồm schema và dữ liệu giả lập do `DemoData.java` tạo. Không chứa dữ liệu người dùng thật. `demo-manifest.json` ghi số bản ghi theo bảng.

## H2 — Chạy ngay tại máy

Chạy `start-local.bat` trên Windows hoặc `./start-local.command` trên macOS/Linux. Lần đầu script phục hồi `h2/demo.sql` vào `database/local/cuncung.mv.db`; các lần sau giữ nguyên dữ liệu. Database đang sử dụng và tệp upload không đưa lên Git.

Tài khoản mẫu trong README của dự án. H2 không mở cổng mạng và ứng dụng chỉ nghe trên localhost. Đây là cấu hình phục vụ học tập, không dùng làm cấu hình triển khai thật.

`h2/demo.sql` dùng cú pháp H2. Không chạy tệp này trên SQL Server. Muốn quay lại dữ liệu mẫu ban đầu, tắt ứng dụng, chuyển thư mục `database/local` sang nơi sao lưu khác rồi chạy lại `start-local`; không thao tác khi ứng dụng đang mở database.

Sao lưu chế độ local: tắt ứng dụng rồi sao chép toàn bộ `database/local` và `uploads`. Khôi phục: tắt ứng dụng, giữ bản sao hiện tại, đặt hai thư mục đã sao lưu về đúng vị trí và chạy lại `start-local`.

## SQL Server — Nạp database mẫu độc lập

Dùng một SQL Server phục vụ phát triển/học tập tại máy mà nhóm đã có quyền sử dụng. Không cần dịch vụ SQL trên đám mây. Người nhận cần có quyền tạo database và schema trên máy đó.

Mở lần lượt các tệp sau trong SSMS hoặc công cụ SQL Server tương đương:

1. `sqlserver/00-create-database.sql`: tạo database `CunCungDB` nếu chưa có.
2. Chọn đúng database `CunCungDB`, chạy `sqlserver/01-schema.sql` trên database mới rỗng.
3. Vẫn trên `CunCungDB`, chạy `sqlserver/02-demo-data.sql` một lần.
4. Chạy `sqlserver/03-check-data.sql`, đối chiếu với `demo-manifest.json`.

`01-schema.sql` ghép nguyên các migration V1–V3 theo đúng thứ tự. Các dấu `GO` là dấu phân cách batch của công cụ SQL Server. Không chạy schema trên database đã có bảng của ứng dụng. Không dùng các tệp mẫu để ghi đè database đang vận hành.

Dữ liệu SQL Server gồm người dùng mẫu, bác sĩ, lịch làm việc, thú cưng, dịch vụ, sản phẩm, lịch hẹn và một bệnh án mẫu. Ngày trong SQL mẫu được tính tương đối theo ngày nạp ở múi giờ Việt Nam, để lịch bác sĩ không cố định ở thời điểm xuất. Hash mật khẩu mẫu là BCrypt; mật khẩu đăng nhập mẫu được ghi rõ trong README, không phải bí mật triển khai.

### Chạy ứng dụng với database đã nạp thủ công

Tạo tài khoản SQL Server riêng cho đồ án và cấp quyền trên `CunCungDB`. Đặt các biến môi trường `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` theo máy nhận; xem `.env.example`. Profile `dev` dùng chứng chỉ tự ký của máy phát triển. Không dùng tài khoản SQL quản trị máy chủ làm tài khoản ứng dụng khi triển khai thật.

Do schema đã được nạp bằng SQL, lần chạy đầu cần ghi nhận baseline Flyway ở phiên bản 3:

```sh
java -jar release/cun-cung.jar --spring.profiles.active=dev --spring.flyway.baseline-on-migrate=true --spring.flyway.baseline-version=3
```

Chỉ dùng hai tham số baseline này cho database mẫu mới vừa nạp đủ V1–V3. Sau khi bảng `flyway_schema_history` đã được tạo, bỏ hai tham số; chạy các lần sau bằng:

```sh
java -jar release/cun-cung.jar --spring.profiles.active=dev
```

Nếu chưa có JAR, chạy `./scripts/package.sh` trên macOS/Linux, hoặc `mvnw.cmd clean spotless:check verify` trên Windows rồi lấy JAR trong `target`.

Với database triển khai mới không dùng dữ liệu mẫu, để Flyway tự chạy các migration và tạo quản trị theo `docs/OPERATIONS.md`; không nạp `02-demo-data.sql`, không đặt baseline thủ công.

## Xuất lại dữ liệu mẫu

Trên macOS/Linux có JDK 21 và Python 3, sau khi build JAR:

```sh
./tools/database-export/export.sh release/cun-cung.jar
```

Công cụ tạo một ứng dụng demo H2 tách biệt, xuất `h2/demo.sql`, `sqlserver/02-demo-data.sql` và `demo-manifest.json`, rồi đóng ứng dụng. Không kết nối database đang dùng. Schema SQL Server chính thức vẫn nằm trong `src/main/resources/db/migration/sqlserver`.

## Mức kiểm chứng

Đã chạy bộ kiểm thử Java, phục hồi dữ liệu H2, kiểm tra đăng nhập mẫu và giữ dữ liệu qua khởi động lại. Bộ SQL Server được đối chiếu tên bảng/cột với migration nguồn; chưa thực thi trên một SQL Server tại máy bàn giao. Người nhận cần chạy `03-check-data.sql` và kiểm tra ứng dụng trên SQL Server của mình trước khi dùng cho buổi báo cáo.
