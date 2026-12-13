-- Chọn CunCungDB trước khi chạy.
SELECT N'audit_events' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[audit_events]
UNION ALL
SELECT N'categories' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(2 AS BIGINT) AS expected_rows FROM dbo.[categories]
UNION ALL
SELECT N'clinic_receipts' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[clinic_receipts]
UNION ALL
SELECT N'expense_categories' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(1 AS BIGINT) AS expected_rows FROM dbo.[expense_categories]
UNION ALL
SELECT N'medical_record_revisions' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[medical_record_revisions]
UNION ALL
SELECT N'products' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(5 AS BIGINT) AS expected_rows FROM dbo.[products]
UNION ALL
SELECT N'promotions' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[promotions]
UNION ALL
SELECT N'roles' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(3 AS BIGINT) AS expected_rows FROM dbo.[roles]
UNION ALL
SELECT N'service_resources' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(1 AS BIGINT) AS expected_rows FROM dbo.[service_resources]
UNION ALL
SELECT N'services' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(5 AS BIGINT) AS expected_rows FROM dbo.[services]
UNION ALL
SELECT N'users' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(7 AS BIGINT) AS expected_rows FROM dbo.[users]
UNION ALL
SELECT N'carts' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[carts]
UNION ALL
SELECT N'customer_profiles' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(4 AS BIGINT) AS expected_rows FROM dbo.[customer_profiles]
UNION ALL
SELECT N'doctor_profiles' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(2 AS BIGINT) AS expected_rows FROM dbo.[doctor_profiles]
UNION ALL
SELECT N'doctor_schedules' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(14 AS BIGINT) AS expected_rows FROM dbo.[doctor_schedules]
UNION ALL
SELECT N'doctor_time_offs' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[doctor_time_offs]
UNION ALL
SELECT N'expenses' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[expenses]
UNION ALL
SELECT N'orders' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[orders]
UNION ALL
SELECT N'pets' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(4 AS BIGINT) AS expected_rows FROM dbo.[pets]
UNION ALL
SELECT N'phone_verification_codes' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[phone_verification_codes]
UNION ALL
SELECT N'product_pet_details' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(2 AS BIGINT) AS expected_rows FROM dbo.[product_pet_details]
UNION ALL
SELECT N'promotion_usages' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[promotion_usages]
UNION ALL
SELECT N'appointments' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(4 AS BIGINT) AS expected_rows FROM dbo.[appointments]
UNION ALL
SELECT N'cart_items' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[cart_items]
UNION ALL
SELECT N'medical_records' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(1 AS BIGINT) AS expected_rows FROM dbo.[medical_records]
UNION ALL
SELECT N'order_items' AS table_name, COUNT_BIG(*) AS actual_rows, CAST(0 AS BIGINT) AS expected_rows FROM dbo.[order_items];

DBCC CHECKCONSTRAINTS WITH ALL_CONSTRAINTS;
