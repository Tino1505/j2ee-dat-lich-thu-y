/* =====================================================================
   File   : database/01_create_database.sql
   Mục đích: Tạo database CunCungDB và cấp quyền cho login cuncung_app.
   Chạy   : Giai đoạn 3 – trong SSMS 20, kết nối .\SQLEXPRESS bằng
            Windows Authentication (tài khoản quản trị), mở file và F5.
   Yêu cầu: Đã chạy 00_create_login.sql (Giai đoạn 2).
   ===================================================================== */

USE master;
GO

/* 1. Tạo database
      COLLATE Vietnamese_100_CI_AS:
        - Vietnamese : sắp xếp/so sánh chuỗi theo quy tắc tiếng Việt
        - CI         : Case Insensitive  – không phân biệt hoa/thường ('A' = 'a')
        - AS         : Accent Sensitive  – phân biệt dấu ('a' khác 'á')          */
IF DB_ID(N'CunCungDB') IS NULL
BEGIN
    CREATE DATABASE CunCungDB COLLATE Vietnamese_100_CI_AS;
    PRINT N'Đã tạo database CunCungDB.';
END
ELSE
BEGIN
    PRINT N'Database CunCungDB đã tồn tại – bỏ qua.';
END
GO

/* 2. Tạo USER trong database, ánh xạ tới LOGIN cuncung_app
      - LOGIN : "chìa khóa vào tòa nhà" (cấp server)
      - USER  : "chìa khóa vào một phòng" (cấp database)                        */
USE CunCungDB;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'cuncung_app')
BEGIN
    CREATE USER cuncung_app FOR LOGIN cuncung_app;
    PRINT N'Đã tạo user cuncung_app trong CunCungDB.';
END
GO

/* 3. Cấp quyền vừa đủ cho ứng dụng (least privilege)
      - db_datareader : đọc dữ liệu (SELECT) mọi bảng
      - db_datawriter : thêm/sửa/xóa dữ liệu (INSERT, UPDATE, DELETE)
      Ứng dụng KHÔNG có quyền tạo/xóa bảng; bảng được tạo bằng script
      02_schema.sql do quản trị viên chạy trong SSMS (Giai đoạn 4).            */
ALTER ROLE db_datareader ADD MEMBER cuncung_app;
ALTER ROLE db_datawriter ADD MEMBER cuncung_app;
GO

/* 4. Đặt database mặc định của login là CunCungDB */
ALTER LOGIN cuncung_app WITH DEFAULT_DATABASE = CunCungDB;
GO

/* 5. Kiểm tra kết quả: phải thấy 2 dòng db_datareader, db_datawriter */
SELECT  dp.name   AS user_name,
        r.name    AS role_name
FROM    sys.database_role_members drm
JOIN    sys.database_principals r  ON r.principal_id  = drm.role_principal_id
JOIN    sys.database_principals dp ON dp.principal_id = drm.member_principal_id
WHERE   dp.name = N'cuncung_app';
GO

