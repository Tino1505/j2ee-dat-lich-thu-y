/* =====================================================================
   File   : database/00_create_login.sql
   Mục đích: Tạo tài khoản đăng nhập SQL Server (LOGIN) riêng cho ứng dụng
            Cún Cưng, thay vì dùng tài khoản Windows hoặc 'sa'.
   Chạy   : Giai đoạn 2 – trong SSMS 20, kết nối .\SQLEXPRESS bằng
            Windows Authentication, mở file này và nhấn Execute (F5).
   Lưu ý  : - Mật khẩu dưới đây CHỈ dùng cho máy local khi học tập.
            - Ứng dụng Spring Boot KHÔNG ghi mật khẩu này trong source code,
              mà đọc từ biến môi trường DB_PASSWORD (cấu hình ở Giai đoạn 3).
            - Quyền truy cập database CunCungDB sẽ được cấp ở Giai đoạn 3,
              sau khi tạo database.
   ===================================================================== */

USE master;
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'cuncung_app')
BEGIN
    CREATE LOGIN cuncung_app
        WITH PASSWORD         = N'CunCung@2026',
             CHECK_POLICY     = ON,    -- áp dụng chính sách mật khẩu của Windows
             CHECK_EXPIRATION = OFF,   -- không bắt đổi mật khẩu định kỳ (môi trường học tập)
             DEFAULT_DATABASE = master;
    PRINT N'Đã tạo login cuncung_app.';
END
ELSE
BEGIN
    PRINT N'Login cuncung_app đã tồn tại – bỏ qua.';
END
GO

-- Kiểm tra kết quả: phải thấy 1 dòng cuncung_app, type_desc = SQL_LOGIN, is_disabled = 0
SELECT name, type_desc, is_disabled, create_date
FROM sys.server_principals
WHERE name = N'cuncung_app';
GO

