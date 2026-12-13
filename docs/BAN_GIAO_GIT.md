# Bàn giao source và database

## Thành phần

- `src/main`: toàn bộ mã Java, Thymeleaf, CSS, JavaScript, phông chữ và ảnh.
- `src/test`: kiểm thử đơn vị, tích hợp, kiến trúc, bảo mật và đồng thời.
- `database/h2/demo.sql`: schema và dữ liệu mẫu để phục hồi database H2.
- `database/sqlserver`: script tạo database, schema, dữ liệu mẫu và kiểm tra dữ liệu SQL Server.
- `src/main/resources/db/migration/sqlserver`: các migration Flyway gốc V1–V3.
- `docs`: kiến trúc, nghiệp vụ, vận hành, kiểm thử, minh chứng và liên kết Figma.
- `tools`: kiểm tra trình duyệt và xuất lại database mẫu.
- `mvnw`, `mvnw.cmd`, `.mvn`: Maven Wrapper để dựng ứng dụng từ source.

## Chạy sau khi nhận source

Cài JDK 21. Mở terminal tại thư mục có `pom.xml`.

Windows: chạy `start-local.bat`. macOS/Linux: chạy `./start-local.command`.

Lần đầu, script dựng JAR, chạy kiểm thử và nạp database mẫu. Mở http://localhost:8080. Các lần sau dùng lại database đã tạo. Nếu hệ điều hành không giữ quyền chạy khi giải nén, dùng `chmod +x mvnw start*.command scripts/*.sh tools/database-export/export.sh` trên macOS/Linux.

| Vai trò | Email | Mật khẩu mẫu |
|---|---|---|
| Quản trị | admin@cuncung.vn | Test@123 |
| Bác sĩ | bs.minh@cuncung.vn | Test@123 |
| Khách | khach1@cuncung.vn | Test@123 |

Dữ liệu và tài khoản trên chỉ dùng cho bài tập. Để chạy bản mẫu mới mỗi lần, dùng `start.bat` hoặc `start.command` thay cho `start-local`.

## Đưa lên Git

Giải nén gói source, mở terminal ngay trong thư mục `cun-cung`, rồi chạy:

```sh
git init
git add .
git status
git commit -m "Ban giao source va database Cun Cung"
git branch -M main
git remote add origin <URL-repository-cua-nhom>
git push -u origin main
```

Thay `<URL-repository-cua-nhom>` bằng repository trống do nhóm tạo. Nếu thư mục đã nằm trong repository của nhóm, bỏ các bước `git init` và thêm remote; dùng nhánh và quy trình hiện có. Nếu Git chưa có tên/email tác giả, cấu hình theo tài khoản của người thực hiện.

`.gitignore` giữ lại mã nguồn, SQL và dữ liệu mẫu; loại JAR, thư mục build, database đang sử dụng, upload của người dùng, thông tin kết nối thật và cấu hình IDE. `.env.example` là mẫu cấu hình; ứng dụng không tự đọc `.env`, cần đưa giá trị vào biến môi trường hoặc cấu hình chạy của IDE.

Không đưa thư mục cha chứa các dự án khác lên Git. Không dùng `git add -f` cho `.env`, `database/local`, `uploads` hoặc `release/*.jar`. Nếu cần chia sẻ JAR, đính kèm ở mục Releases của repository theo quy định của nhóm.

## Database SQL Server

Đọc `database/README.md`. Có bộ SQL độc lập để người nhận nạp bằng công cụ SQL Server. Database H2 dùng để chạy và kiểm thử tại máy; không thay thế việc kiểm tra SQL Server trên môi trường đích.

## Chi phí

Bộ source, thư viện, kiểm thử, dữ liệu mẫu và prototype bàn giao không yêu cầu API key hoặc dịch vụ trả phí. Các lệnh trên không tạo tài nguyên đám mây hay kích hoạt pipeline tính phí.
