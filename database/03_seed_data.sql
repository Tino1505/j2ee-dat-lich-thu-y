/* =====================================================================
   File   : database/03_seed_data.sql
   Mục đích: Nạp dữ liệu mẫu (Seed Data) tiếng Việt có dấu cho toàn bộ
            hệ thống Cún Cưng – Pet Care & Veterinary Booking System.
   Chạy   : Giai đoạn 4 (Bước 4.4) – chạy bằng lệnh sqlcmd:
            sqlcmd -S ".\SQLEXPRESS" -E -C -f 65001 -i "database\03_seed_data.sql"
   Mật khẩu tất cả tài khoản demo: Test@123
   BCrypt hash (strength 10): $2a$10$MwxVWttlusDucGTSt3f.ae6pJOBHnAdjjmL9du/QRFUExLv/dOL3y
   ===================================================================== */

USE CunCungDB;
GO

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET NOCOUNT ON;
GO

/* =====================================================================
   0. XÓA DỮ LIỆU CŨ THEO THỨ TỰ NGƯỢC KHÓA NGOẠI (ĐỂ CHẠY LẠI AN TOÀN)
   ===================================================================== */
DELETE FROM dbo.expenses;
DELETE FROM dbo.expense_categories;
DELETE FROM dbo.promotion_usages;
DELETE FROM dbo.order_items;
DELETE FROM dbo.orders;
DELETE FROM dbo.promotions;
DELETE FROM dbo.cart_items;
DELETE FROM dbo.carts;
DELETE FROM dbo.product_pet_details;
DELETE FROM dbo.products;
DELETE FROM dbo.categories;
DELETE FROM dbo.medical_records;
DELETE FROM dbo.appointments;
DELETE FROM dbo.services;
DELETE FROM dbo.service_resources;
DELETE FROM dbo.doctor_time_offs;
DELETE FROM dbo.doctor_schedules;
DELETE FROM dbo.pets;
DELETE FROM dbo.doctor_profiles;
DELETE FROM dbo.customer_profiles;
DELETE FROM dbo.phone_verification_codes;
DELETE FROM dbo.users;
DELETE FROM dbo.roles;
GO

/* =====================================================================
   1. ROLES (3 vai trò cố định: 1 = ROLE_ADMIN, 2 = ROLE_DOCTOR, 3 = ROLE_CUSTOMER)
   ===================================================================== */
SET IDENTITY_INSERT dbo.roles ON;
INSERT INTO dbo.roles (id, name, description) VALUES
(1, 'ROLE_ADMIN',    N'Quản trị viên hệ thống kiêm nhân viên cửa hàng (duy nhất 1 tài khoản)'),
(2, 'ROLE_DOCTOR',   N'Bác sĩ thú y phụ trách khám bệnh và lập hồ sơ bệnh án'),
(3, 'ROLE_CUSTOMER', N'Khách hàng mua sắm thú cưng, phụ kiện và đặt lịch hẹn');
SET IDENTITY_INSERT dbo.roles OFF;
GO

/* =====================================================================
   2. USERS (1 Admin duy nhất + 2 Bác sĩ + 3 Khách hàng)
      Tất cả mật khẩu đều là: Test@123
   ===================================================================== */
DECLARE @pwd VARCHAR(100) = '$2a$10$MwxVWttlusDucGTSt3f.ae6pJOBHnAdjjmL9du/QRFUExLv/dOL3y';
DECLARE @now DATETIME2(0) = SYSDATETIME();

SET IDENTITY_INSERT dbo.users ON;
INSERT INTO dbo.users (
    id, role_id, email, password_hash, full_name, phone,
    phone_verified, phone_verified_at, avatar_url, enabled, last_login_at, created_at, updated_at
) VALUES
(1, 1, 'admin@cuncung.vn',   @pwd, N'Quản trị viên Cún Cưng', '0909000001', 1, @now, NULL, 1, @now, @now, @now),
(2, 2, 'bs.minh@cuncung.vn', @pwd, N'BS. Nguyễn Quang Minh',  '0909000002', 1, @now, NULL, 1, @now, @now, @now),
(3, 2, 'bs.lan@cuncung.vn',  @pwd, N'BS. Trần Phương Lan',    '0909000003', 1, @now, NULL, 1, @now, @now, @now),
(4, 3, 'khach1@cuncung.vn',  @pwd, N'Lê Hoàng Nam',           '0901234567', 1, @now, NULL, 1, @now, @now, @now),
(5, 3, 'khach2@cuncung.vn',  @pwd, N'Phạm Thu Hà',            '0902345678', 1, @now, NULL, 1, @now, @now, @now),
(6, 3, 'khach3@cuncung.vn',  @pwd, N'Võ Minh Tuấn',           '0903456789', 0, NULL, NULL, 1, NULL, @now, @now);
SET IDENTITY_INSERT dbo.users OFF;
GO

/* =====================================================================
   3. CUSTOMER_PROFILES & DOCTOR_PROFILES
   ===================================================================== */
DECLARE @now DATETIME2(0) = SYSDATETIME();

SET IDENTITY_INSERT dbo.customer_profiles ON;
INSERT INTO dbo.customer_profiles (id, user_id, gender, date_of_birth, address, created_at, updated_at) VALUES
(1, 4, 'MALE',   '1998-05-14', N'475A Điện Biên Phủ, Phường 25, Quận Bình Thạnh, TP.HCM', @now, @now),
(2, 5, 'FEMALE', '2001-09-20', N'120 Nguyễn Gia Trí, Phường 25, Quận Bình Thạnh, TP.HCM', @now, @now),
(3, 6, 'MALE',   '2002-11-02', N'35 Lê Văn Việt, Phường Hiệp Phú, TP. Thủ Đức, TP.HCM',   @now, @now);
SET IDENTITY_INSERT dbo.customer_profiles OFF;

SET IDENTITY_INSERT dbo.doctor_profiles ON;
INSERT INTO dbo.doctor_profiles (
    id, user_id, specialization, license_number, years_of_experience, bio, accepting_appointments, created_at, updated_at
) VALUES
(1, 2, N'Nội khoa & Tiêm phòng chó mèo', 'CCHN-TY-2018-015', 8,
 N'Tốt nghiệp Bác sĩ Thú y ĐH Nông Lâm TP.HCM. Chuyên điều trị bệnh nội khoa, tiêu hóa, hô hấp và tư vấn phác đồ tiêm chủng cho chó mèo cảnh.',
 1, @now, @now),
(2, 3, N'Ngoại khoa & Da liễu thú y',    'CCHN-TY-2020-042', 6,
 N'Chuyên khám và điều trị các bệnh lý da liễu, nấm, ký sinh trùng máu và tiểu phẫu thú cưng với hơn 6 năm kinh nghiệm lâm sàng.',
 1, @now, @now);
SET IDENTITY_INSERT dbo.doctor_profiles OFF;
GO

/* =====================================================================
   4. PETS (Thú cưng thuộc sở hữu của khách hàng)
   ===================================================================== */
DECLARE @now DATETIME2(0) = SYSDATETIME();

SET IDENTITY_INSERT dbo.pets ON;
INSERT INTO dbo.pets (
    id, owner_id, name, species, breed, gender, birth_date, weight_kg, color,
    neutered, notes, image_url, deleted, created_at, updated_at
) VALUES
(1, 4, N'Milo',  'DOG', N'Poodle Toy',         'MALE',   '2024-03-10', 4.20, N'Nâu đỏ',     1, N'Hiếu động, hơi nhát khi sấy lông to tiếng.', NULL, 0, @now, @now),
(2, 4, N'Miu',   'CAT', N'Mèo Anh lông ngắn',  'FEMALE', '2024-07-22', 3.60, N'Xám xanh',   1, N'Dị ứng nhẹ với thức ăn nhiều hải sản.',       NULL, 0, @now, @now),
(3, 5, N'Bơ',    'DOG', N'Corgi Pembroke',     'MALE',   '2023-11-05', 9.50, N'Vàng trắng', 0, N'Thích ăn pate ức gà, rất thân thiện.',        NULL, 0, @now, @now),
(4, 5, N'Tuyết', 'CAT', N'Mèo Ba Tư',          'FEMALE', '2024-05-18', 3.20, N'Trắng tinh', 0, N'Lông dài cần chải gỡ rối kỹ trước khi tắm.', NULL, 0, @now, @now);
SET IDENTITY_INSERT dbo.pets OFF;
GO

/* =====================================================================
   5. DOCTOR_SCHEDULES (Ca làm việc Thứ 2 -> Chủ Nhật: 1..7)
   ===================================================================== */
INSERT INTO dbo.doctor_schedules (doctor_id, day_of_week, start_time, end_time, active) VALUES
-- BS. Nguyễn Quang Minh (id = 1): Thứ 2 -> Thứ 7 (ca sáng 08:00-12:00, ca chiều 13:30-17:30) + Chủ Nhật ca sáng
(1, 1, '08:00:00', '12:00:00', 1), (1, 1, '13:30:00', '17:30:00', 1),
(1, 2, '08:00:00', '12:00:00', 1), (1, 2, '13:30:00', '17:30:00', 1),
(1, 3, '08:00:00', '12:00:00', 1), (1, 3, '13:30:00', '17:30:00', 1),
(1, 4, '08:00:00', '12:00:00', 1), (1, 4, '13:30:00', '17:30:00', 1),
(1, 5, '08:00:00', '12:00:00', 1), (1, 5, '13:30:00', '17:30:00', 1),
(1, 6, '08:00:00', '12:00:00', 1), (1, 6, '13:30:00', '17:30:00', 1),
(1, 7, '08:00:00', '12:00:00', 1),
-- BS. Trần Phương Lan (id = 2): Thứ 2 -> Thứ 7 (ca sáng 08:00-12:00, ca chiều 13:30-17:30) + Chủ Nhật ca chiều
(2, 1, '08:00:00', '12:00:00', 1), (2, 1, '13:30:00', '17:30:00', 1),
(2, 2, '08:00:00', '12:00:00', 1), (2, 2, '13:30:00', '17:30:00', 1),
(2, 3, '08:00:00', '12:00:00', 1), (2, 3, '13:30:00', '17:30:00', 1),
(2, 4, '08:00:00', '12:00:00', 1), (2, 4, '13:30:00', '17:30:00', 1),
(2, 5, '08:00:00', '12:00:00', 1), (2, 5, '13:30:00', '17:30:00', 1),
(2, 6, '08:00:00', '12:00:00', 1), (2, 6, '13:30:00', '17:30:00', 1),
(2, 7, '13:30:00', '17:30:00', 1);
GO

/* =====================================================================
   6. SERVICE_RESOURCES & SERVICES (Khám bệnh VET_EXAM + Dịch vụ GROOMING)
   ===================================================================== */
DECLARE @now DATETIME2(0) = SYSDATETIME();

SET IDENTITY_INSERT dbo.service_resources ON;
INSERT INTO dbo.service_resources (id, code, name, capacity, open_time, close_time, active, created_at, updated_at) VALUES
(1, 'GROOMING_AREA', N'Khu tắm & cắt tỉa Spa Cún Cưng', 2, '08:00:00', '18:00:00', 1, @now, @now);
SET IDENTITY_INSERT dbo.service_resources OFF;

SET IDENTITY_INSERT dbo.services ON;
INSERT INTO dbo.services (
    id, code, name, service_type, resource_id, description, price, duration_minutes, image_url, active, created_at, updated_at
) VALUES
(1, 'VET_GENERAL',  N'Khám tổng quát & Tư vấn sức khỏe',     'VET_EXAM', NULL,
 N'Kiểm tra lâm sàng toàn diện (tim phổi, tiêu hóa, răng miệng, nhiệt độ, cân nặng) và tư vấn chế độ dinh dưỡng phù hợp.',
 150000, 30, '/images/services/vet-general.jpg', 1, @now, @now),
(2, 'VET_VACCINE',  N'Tiêm phòng vắc-xin 5 bệnh / 7 bệnh',   'VET_EXAM', NULL,
 N'Khám sàng lọc trước tiêm, tiêm vắc-xin phòng bệnh truyền nhiễm chính hãng và theo dõi phản ứng sau tiêm 30 phút.',
 250000, 30, '/images/services/vet-vaccine.jpg', 1, @now, @now),
(3, 'VET_DERMA',    N'Khám chuyên khoa Da liễu & Ký sinh trùng', 'VET_EXAM', NULL,
 N'Soi da, kiểm tra nấm, ghẻ Demodex, ve rận và lên phác đồ điều trị phục hồi da lông chuyên sâu.',
 220000, 60, '/images/services/vet-derma.svg', 1, @now, @now),
(4, 'GRM_BATH',     N'Tắm sấy khử mùi & Vệ sinh tai móng',   'GROOMING', 1,
 N'Combo tắm 2 bước bằng sữa tắm chuyên dụng, vắt tuyến hôi, cắt mài móng, vệ sinh tai và sấy bông lông.',
 180000, 60, '/images/services/grm-bath.jpg', 1, @now, @now),
(5, 'GRM_FULL_SPA', N'Combo Tắm + Cắt tỉa tạo kiểu + Spa',   'GROOMING', 1,
 N'Trọn gói tắm dưỡng thảo mộc, gỡ rối, cắt tỉa tạo kiểu theo giống (Teddy, Poodle, Corgi...) và massage thư giãn.',
 350000, 90, '/images/services/grm-full-spa.svg', 1, @now, @now),
(6, 'GRM_SHAVE',    N'Cạo lông vệ sinh & Dưỡng lông chuyên sâu', 'GROOMING', 1,
 N'Cạo lông gọn gàng mùa nóng, vệ sinh bàn chân, bụng, hậu môn và ủ dưỡng mềm mượt.',
 250000, 60, '/images/services/grm-shave.svg', 1, @now, @now);
SET IDENTITY_INSERT dbo.services OFF;
GO

/* =====================================================================
   7. CATEGORIES, PRODUCTS & PRODUCT_PET_DETAILS (4 Thú cưng bán + 8 Hàng hóa)
   ===================================================================== */
DECLARE @now DATETIME2(0) = SYSDATETIME();

SET IDENTITY_INSERT dbo.categories ON;
INSERT INTO dbo.categories (id, name, slug, product_type, description, active, created_at, updated_at) VALUES
(1, N'Chó cảnh thuần chủng',        'cho-canh-thuan-chung',     'PET',   N'Các bé cún thuần chủng, khỏe mạnh, đã tiêm phòng và tẩy giun đầy đủ.', 1, @now, @now),
(2, N'Mèo cảnh nhập & nhân giống',  'meo-canh-nhap-nhan-giong', 'PET',   N'Các bé mèo cảnh đáng yêu, quấn chủ, bảo hành sức khỏe rõ ràng.',       1, @now, @now),
(3, N'Thức ăn & Dinh dưỡng',        'thuc-an-dinh-duong',       'GOODS', N'Hạt khô, pate, súp thưởng và vitamin chính hãng cho chó mèo.',         1, @now, @now),
(4, N'Phụ kiện & Chuồng nệm',       'phu-kien-chuong-nem',      'GOODS', N'Balo vận chuyển, vòng cổ, dây dắt, nệm ngủ êm ái cho thú cưng.',       1, @now, @now),
(5, N'Đồ chơi & Huấn luyện',        'do-choi-huan-luyen',       'GOODS', N'Đồ chơi gặm sạch răng, cần câu mèo, bóng tương tác giảm stress.',      1, @now, @now),
(6, N'Thuốc thú y & Vệ sinh',       'thuoc-thu-y-ve-sinh',      'GOODS', N'Sữa tắm khử mùi, xịt dưỡng lông, nhỏ gáy trị ve rận, cát vệ sinh.',    1, @now, @now);
SET IDENTITY_INSERT dbo.categories OFF;

SET IDENTITY_INSERT dbo.products ON;
INSERT INTO dbo.products (
    id, category_id, product_type, sku, name, slug, brand,
    short_description, description, price, stock_quantity, image_url, visible, created_at, updated_at
) VALUES
-- 4 Thú cưng đang bán (product_type = 'PET')
(1, 1, 'PET', 'PET-DOG-001', N'Chó Poodle Tiny màu Nâu Đỏ (Apricot) 3 tháng tuổi',
 'cho-poodle-tiny-mau-nau-do-3-thang', N'Cún Cưng Kennel',
 N'Bé Poodle Tiny lông xoăn tít, mặt gấu cực xinh, đã tiêm 2 mũi vắc-xin Vanguard.',
 N'Bé Poodle Tiny thuần chủng sinh tại trại Cún Cưng. Bé ăn hạt tốt, đi vệ sinh đúng khay, tính cách quấn chủ và rất thông minh. Tặng kèm sổ sức khỏe và gói khám tổng quát miễn phí.',
 6500000, 2, '/images/pets/poodle-tiny.jpg', 1, @now, @now),
(2, 1, 'PET', 'PET-DOG-002', N'Chó Corgi Pembroke Vàng Trắng chân lùn 3.5 tháng tuổi',
 'cho-corgi-pembroke-vang-trang-3-5-thang', N'Cún Cưng Kennel',
 N'Bé Corgi mông trái tim, chân ngắn đáng yêu, khung xương to khỏe, đã tiêm 2 mũi.',
 N'Corgi Pembroke thuần chủng màu vàng trắng cân đối. Bé rất lanh lợi, háu ăn, đã tẩy giun định kỳ và tiêm phòng 2 mũi 7 bệnh.',
 9800000, 1, '/images/pets/corgi-pembroke.jpg', 1, @now, @now),
(3, 2, 'PET', 'PET-CAT-001', N'Mèo Anh Lông Ngắn (ALN) màu Xám Xanh 3 tháng tuổi',
 'meo-anh-long-ngan-xam-xanh-3-thang', N'Cún Cưng Cattery',
 N'Bé mèo ALN mặt bánh bao, má phúng phính, lông dày mượt như nhung.',
 N'Bé mèo Anh lông ngắn màu Blue (Xám xanh) thuần chủng, mắt vàng đồng tròn xoe. Đã biết đi vệ sinh vào thau cát và ăn hạt Royal Canin Kitten.',
 5200000, 2, NULL, 1, @now, @now),
(4, 2, 'PET', 'PET-CAT-002', N'Mèo Munchkin chân ngắn màu Bicolor 4 tháng tuổi',
 'meo-munchkin-chan-ngan-bicolor-4-thang', N'Cún Cưng Cattery',
 N'Bé Munchkin chân siêu ngắn, dáng đi lạch bạch cực kỳ đáng yêu, tính tình ngọt ngào.',
 N'Bé mèo Munchkin Bicolor (Vàng trắng) khỏe mạnh, đã tiêm đủ 2 mũi vắc-xin 4 bệnh cho mèo và sổ giun đầy đủ.',
 8500000, 1, NULL, 1, @now, @now),

-- 8 Hàng hóa & Phụ kiện (product_type = 'GOODS')
(5, 3, 'GOODS', 'GDS-FD-001', N'Hạt Royal Canin Mini Adult cho chó giống nhỏ (Túi 2kg)',
 'hat-royal-canin-mini-adult-2kg', N'Royal Canin',
 N'Thức ăn hạt cao cấp giúp duy trì cân nặng lý tưởng và bóng mượt lông cho chó nhỏ từ 10 tháng tuổi.',
 N'Công thức dinh dưỡng chuyên biệt dành cho các giống chó nhỏ (Poodle, Phốc sóc, Chihuahua, Pug...). Chứa EPA & DHA giúp da khỏe, lông óng mượt và hạt thiết kế giảm mảng bám cao răng.',
 385000, 25, NULL, 1, @now, @now),
(6, 3, 'GOODS', 'GDS-FD-002', N'Hạt Royal Canin Indoor 27 cho mèo nuôi trong nhà (Túi 2kg)',
 'hat-royal-canin-indoor-27-meo-2kg', N'Royal Canin',
 N'Giảm mùi hôi phân rõ rệt, hỗ trợ tiêu búi lông và kiểm soát cân nặng cho mèo ít vận động.',
 N'Dành cho mèo trưởng thành sống trong căn hộ/nhà phố. Protein tiêu hóa cao (L.I.P) giúp giảm tới 60% mùi phân, kết hợp chất xơ tự nhiên giúp đào thải búi lông trong dạ dày.',
 410000, 20, NULL, 1, @now, @now),
(7, 3, 'GOODS', 'GDS-FD-003', N'Súp thưởng CIAO Churu cho mèo vị Cá ngừ (Gói 4 tuýp x 14g)',
 'sup-thuong-ciao-churu-ca-ngu-4-tuyp', N'Inaba CIAO',
 N'Món ăn vặt quốc dân khiến mọi bé mèo mê mẩn, bổ sung nước và trà xanh khử mùi.',
 N'Chế biến từ thịt cá ngừ tươi nguyên chất, dạng kem mịn giàu độ ẩm giúp ngăn ngừa sỏi thận cho mèo lười uống nước.',
 48000, 60, NULL, 1, @now, @now),
(8, 4, 'GOODS', 'GDS-AC-001', N'Balo phi hành gia trong suốt vận chuyển chó mèo cao cấp',
 'balo-phi-hanh-gia-van-chuyen-cho-meo', N'PetStar',
 N'Balo nhựa ABS kết hợp vải Oxford thoáng khí với 9 lỗ thông gió, chịu tải tới 7kg.',
 N'Thiết kế vòm kính trong suốt giúp thú cưng ngắm nhìn bên ngoài khi đi dạo hoặc đến phòng khám thú y. Có đệm lót êm ái tháo rời giặt dễ dàng.',
 290000, 12, NULL, 1, @now, @now),
(9, 4, 'GOODS', 'GDS-AC-002', N'Nệm bông tròn Donut ấm áp cho chó mèo Size M (Đường kính 50cm)',
 'nem-bong-tron-donut-cho-meo-size-m', N'PawComfort',
 N'Nệm lông nhung siêu mềm mịn giúp thú cưng ngủ sâu giấc, đáy chống trượt an toàn.',
 N'Chất liệu bông PP đàn hồi cao không xẹp lún, viền cao nâng đỡ cổ cho các bé cún và mèo dưới 6kg.',
 220000, 4, NULL, 1, @now, @now),
(10, 5, 'GOODS', 'GDS-TY-001', N'Cần câu mèo lông vũ tự nhiên kèm chuông vui nhộn',
 'can-cau-meo-long-vu-kem-chuong', N'CatJoy',
 N'Kích thích bản năng săn mồi, giúp mèo vận động mỗi ngày tránh béo phì.',
 N'Tay cầm sợi carbon dẻo dai dài 45cm, đầu lông vũ tự nhiên an toàn kèm lục lạc phát âm thanh thu hút sự chú ý của mèo.',
 35000, 40, NULL, 1, @now, @now),
(11, 5, 'GOODS', 'GDS-TY-002', N'Bóng cao su gai gặm sạch răng nhét thức ăn cho chó',
 'bong-cao-su-gai-gam-sach-rang-cho', N'DoggyFun',
 N'Cao su thiên nhiên siêu bền, kết hợp gai massage nướu và khe nhét bánh thưởng.',
 N'Giúp cún giải tỏa năng lượng, hạn chế cắn phá đồ đạc trong nhà và làm sạch mảng bám răng tự nhiên.',
 65000, 3, NULL, 1, @now, @now),
(12, 6, 'GOODS', 'GDS-HC-001', N'Sữa tắm SOS chuyên dụng khử mùi & dưỡng lông chó mèo (Chai 530ml)',
 'sua-tam-sos-khu-mui-duong-long-530ml', N'SOS',
 N'Lưu hương thơm mát tới 7 ngày, làm mềm mượt lông và dịu nhẹ cho da nhạy cảm.',
 N'Sữa tắm quốc dân dùng tại các Spa thú cưng, tạo bọt mịn dễ xả sạch, hỗ trợ kháng khuẩn và khử mùi hôi hiệu quả.',
 145000, 18, NULL, 1, @now, @now);
SET IDENTITY_INSERT dbo.products OFF;

SET IDENTITY_INSERT dbo.product_pet_details ON;
INSERT INTO dbo.product_pet_details (
    id, product_id, species, breed, gender, age_months, color, vaccinated, dewormed, health_note
) VALUES
(1, 1, 'DOG', N'Poodle Tiny',         'FEMALE', 3, N'Nâu đỏ (Apricot)', 1, 1, N'Đã tiêm 2 mũi Vanguard 7 bệnh, tẩy giun 2 lần, bảo hành Care & Parvo 15 ngày.'),
(2, 2, 'DOG', N'Corgi Pembroke',      'MALE',   4, N'Vàng trắng',       1, 1, N'Đã tiêm 2 mũi 7 bệnh, phom chân lùn chuẩn, ăn hạt Royal Canin tốt.'),
(3, 3, 'CAT', N'Mèo Anh lông ngắn',   'MALE',   3, N'Xám xanh (Blue)',  1, 1, N'Đã tiêm 1 mũi 4 bệnh Felocell, sạch nấm và rận tai 100%.'),
(4, 4, 'CAT', N'Mèo Munchkin',        'FEMALE', 4, N'Vàng trắng',       1, 1, N'Đã tiêm đủ 2 mũi 4 bệnh, kiểm tra tim phổi khỏe mạnh.');
SET IDENTITY_INSERT dbo.product_pet_details OFF;
GO

/* =====================================================================
   8. PROMOTIONS (3 mã khuyến mãi đang hoạt động)
   ===================================================================== */
DECLARE @now DATETIME2(0) = SYSDATETIME();
DECLARE @start DATETIME2(0) = DATEADD(DAY, -15, @now);
DECLARE @end   DATETIME2(0) = DATEADD(DAY, 90,  @now);

SET IDENTITY_INSERT dbo.promotions ON;
INSERT INTO dbo.promotions (
    id, code, name, description, discount_type, discount_value, max_discount_amount,
    min_order_amount, start_at, end_at, usage_limit, used_count, per_user_limit, active, created_at, updated_at
) VALUES
(1, 'WELCOME10',  N'Chào bạn mới – Giảm 10% đơn hàng đầu tiên',
 N'Giảm 10% (tối đa 100.000đ) cho đơn hàng từ 200.000đ trở lên.',
 'PERCENT', 10.00, 100000.00, 200000.00, @start, @end, 100, 1, 1, 1, @now, @now),
(2, 'FREESHIP30', N'Trợ giá vận chuyển 30.000đ',
 N'Giảm ngay 30.000đ tương đương phí giao hàng cho đơn từ 300.000đ.',
 'FIXED', 30000.00, NULL, 300000.00, @start, @end, 200, 0, 2, 1, @now, @now),
(3, 'PETLOVE100', N'Ưu đãi yêu thú cưng – Giảm 100.000đ',
 N'Giảm trực tiếp 100.000đ cho đơn hàng từ 1.000.000đ trở lên.',
 'FIXED', 100000.00, NULL, 1000000.00, @start, @end, 50, 0, 1, 1, @now, @now);
SET IDENTITY_INSERT dbo.promotions OFF;
GO

/* =====================================================================
   9. APPOINTMENTS & MEDICAL_RECORDS (Lịch hẹn mẫu + Bệnh án mẫu)
   ===================================================================== */
DECLARE @now DATETIME2(0) = SYSDATETIME();
DECLARE @yesterday9am  DATETIME2(0) = DATEADD(HOUR, 9,  CAST(CAST(DATEADD(DAY, -1, @now) AS DATE) AS DATETIME2(0)));
DECLARE @yesterday930  DATETIME2(0) = DATEADD(MINUTE, 30, @yesterday9am);
DECLARE @tomorrow9am   DATETIME2(0) = DATEADD(HOUR, 9,  CAST(CAST(DATEADD(DAY, 1, @now) AS DATE) AS DATETIME2(0)));
DECLARE @tomorrow930   DATETIME2(0) = DATEADD(MINUTE, 30, @tomorrow9am);
DECLARE @tomorrow10am  DATETIME2(0) = DATEADD(HOUR, 10, CAST(CAST(DATEADD(DAY, 1, @now) AS DATE) AS DATETIME2(0)));
DECLARE @tomorrow1130  DATETIME2(0) = DATEADD(MINUTE, 90, @tomorrow10am);
DECLARE @tomorrow14pm  DATETIME2(0) = DATEADD(HOUR, 14, CAST(CAST(DATEADD(DAY, 1, @now) AS DATE) AS DATETIME2(0)));
DECLARE @tomorrow15pm  DATETIME2(0) = DATEADD(MINUTE, 60, @tomorrow14pm);

SET IDENTITY_INSERT dbo.appointments ON;
INSERT INTO dbo.appointments (
    id, code, customer_id, pet_id, service_id, doctor_id, resource_id,
    start_at, end_at, status, price, customer_note, staff_note, cancel_reason,
    created_by, confirmed_at, completed_at, cancelled_at, created_at, updated_at
) VALUES
-- 1. Lịch khám đã hoàn tất (COMPLETED) hôm qua -> có bệnh án
(1, 'APT-20261111-0001', 4, 1, 1, 1, NULL,
 @yesterday9am, @yesterday930, 'COMPLETED', 150000,
 N'Bé Milo ăn ít hơn bình thường 2 ngày nay, nhờ bác sĩ kiểm tra.',
 N'Đã khám tổng quát và kê men tiêu hóa.', NULL,
 4, @yesterday9am, @yesterday930, NULL, @yesterday9am, @yesterday930),

-- 2. Lịch tiêm phòng ngày mai 09:00 (CONFIRMED) với BS. Minh
(2, 'APT-20261113-0002', 5, 3, 2, 1, NULL,
 @tomorrow9am, @tomorrow930, 'CONFIRMED', 250000,
 N'Tiêm nhắc mũi vắc-xin hằng năm cho bé Bơ.', NULL, NULL,
 5, @now, NULL, NULL, @now, @now),

-- 3. Lịch khám da liễu ngày mai 14:00 (PENDING) với BS. Lan
(3, 'APT-20261113-0003', 4, 2, 3, 2, NULL,
 @tomorrow14pm, @tomorrow15pm, 'PENDING', 220000,
 N'Bé Miu hay gãi vùng cổ và vành tai.', NULL, NULL,
 4, NULL, NULL, NULL, @now, @now),

-- 4. Lịch dịch vụ Grooming Combo Spa ngày mai 10:00 (CONFIRMED) tại GROOMING_AREA
(4, 'APT-20261113-0004', 5, 4, 5, NULL, 1,
 @tomorrow10am, @tomorrow1130, 'CONFIRMED', 350000,
 N'Nhờ shop cắt tỉa gọn lông bụng và bàn chân cho bé Tuyết.', NULL, NULL,
 5, @now, NULL, NULL, @now, @now);
SET IDENTITY_INSERT dbo.appointments OFF;

SET IDENTITY_INSERT dbo.medical_records ON;
INSERT INTO dbo.medical_records (
    id, code, appointment_id, weight_kg, temperature_c, symptoms, diagnosis, treatment, notes, follow_up_date, created_at, updated_at
) VALUES
(1, 'MR-20261111-0001', 1, 4.20, 38.6,
 N'Ăn ít, bụng hơi đầy hơi nhẹ, không nôn, phân khuôn bình thường, niêm mạc hồng hào.',
 N'Rối loạn tiêu hóa nhẹ do đổi khẩu phần thức ăn đột ngột.',
 N'1. Men vi sinh Bene-Bac Plus: 1g/ngày x 5 ngày sau ăn.\n2. Chia nhỏ bữa ăn (3 bữa/ngày), trộn hạt cũ và hạt mới theo tỷ lệ 70/30.',
 N'Theo dõi thêm 3 ngày, nếu bé ăn uống tốt trở lại thì không cần dùng thêm thuốc.',
 CAST(DATEADD(DAY, 7, @now) AS DATE), @yesterday930, @yesterday930);
SET IDENTITY_INSERT dbo.medical_records OFF;
GO

/* =====================================================================
   10. ORDERS, ORDER_ITEMS & PROMOTION_USAGES (3 đơn hàng mẫu)
   ===================================================================== */
DECLARE @now DATETIME2(0) = SYSDATETIME();
DECLARE @twoDaysAgo DATETIME2(0) = DATEADD(DAY, -2, @now);
DECLARE @oneDayAgo  DATETIME2(0) = DATEADD(DAY, -1, @now);
DECLARE @tomorrow15 DATETIME2(0) = DATEADD(HOUR, 15, CAST(CAST(DATEADD(DAY, 1, @now) AS DATE) AS DATETIME2(0)));

SET IDENTITY_INSERT dbo.orders ON;
INSERT INTO dbo.orders (
    id, code, customer_id, promotion_id, receiver_name, receiver_phone,
    fulfillment_method, shipping_address, pickup_at, note,
    subtotal, discount_amount, shipping_fee, total_amount,
    payment_method, payment_status, status, cancel_reason, cancelled_by,
    confirmed_at, shipped_at, delivered_at, completed_at, cancelled_at, created_at, updated_at
) VALUES
-- Đơn 1: Giao hàng COD đã giao thành công (DELIVERED), áp dụng mã WELCOME10
(1, 'ORD-20261110-0001', 4, 1, N'Lê Hoàng Nam', '0901234567',
 'DELIVERY', N'475A Điện Biên Phủ, Phường 25, Quận Bình Thạnh, TP.HCM', NULL,
 N'Giao giờ hành chính giúp mình nhé.',
 675000, 67500, 30000, 637500,
 'COD', 'PAID', 'DELIVERED', NULL, NULL,
 @twoDaysAgo, @oneDayAgo, @oneDayAgo, NULL, NULL, @twoDaysAgo, @oneDayAgo),

-- Đơn 2: Hẹn đến shop nhận (IN_STORE) đã hoàn tất (COMPLETED)
(2, 'ORD-20261111-0002', 5, NULL, N'Phạm Thu Hà', '0902345678',
 'IN_STORE', NULL, @oneDayAgo,
 N'Mình ghé shop lấy lúc chiều sau giờ làm.',
 506000, 0, 0, 506000,
 'PAY_AT_STORE', 'PAID', 'COMPLETED', NULL, NULL,
 @oneDayAgo, NULL, NULL, @oneDayAgo, NULL, @oneDayAgo, @oneDayAgo),

-- Đơn 3: Giao hàng COD đang chờ Admin xác nhận (PENDING)
(3, 'ORD-20261112-0003', 4, NULL, N'Lê Hoàng Nam', '0901234567',
 'DELIVERY', N'475A Điện Biên Phủ, Phường 25, Quận Bình Thạnh, TP.HCM', NULL,
 N'Gọi trước 15 phút khi giao hàng.',
 180000, 0, 30000, 210000,
 'COD', 'UNPAID', 'PENDING', NULL, NULL,
 NULL, NULL, NULL, NULL, NULL, @now, @now);
SET IDENTITY_INSERT dbo.orders OFF;

INSERT INTO dbo.order_items (order_id, product_id, product_name, unit_price, quantity, line_total) VALUES
-- Chi tiết Đơn 1 (subtotal = 385.000 + 290.000 = 675.000)
(1, 5, N'Hạt Royal Canin Mini Adult cho chó giống nhỏ (Túi 2kg)',     385000, 1, 385000),
(1, 8, N'Balo phi hành gia trong suốt vận chuyển chó mèo cao cấp',     290000, 1, 290000),
-- Chi tiết Đơn 2 (subtotal = 410.000 + 2 * 48.000 = 506.000)
(2, 6, N'Hạt Royal Canin Indoor 27 cho mèo nuôi trong nhà (Túi 2kg)', 410000, 1, 410000),
(2, 7, N'Súp thưởng CIAO Churu cho mèo vị Cá ngừ (Gói 4 tuýp x 14g)',  48000, 2,  96000),
-- Chi tiết Đơn 3 (subtotal = 145.000 + 35.000 = 180.000)
(3, 12, N'Sữa tắm SOS chuyên dụng khử mùi & dưỡng lông chó mèo (Chai 530ml)', 145000, 1, 145000),
(3, 10, N'Cần câu mèo lông vũ tự nhiên kèm chuông vui nhộn',                   35000, 1,  35000);

INSERT INTO dbo.promotion_usages (promotion_id, user_id, order_id, discount_amount, used_at) VALUES
(1, 4, 1, 67500, @twoDaysAgo);
GO

/* =====================================================================
   11. EXPENSE_CATEGORIES & EXPENSES (Danh mục chi phí & Khoản chi mẫu)
   ===================================================================== */
DECLARE @now DATETIME2(0) = SYSDATETIME();
DECLARE @today DATE = CAST(@now AS DATE);

SET IDENTITY_INSERT dbo.expense_categories ON;
INSERT INTO dbo.expense_categories (id, name, description, active, created_at, updated_at) VALUES
(1, N'Nhập hàng hóa & Vắc-xin',      N'Chi phí nhập thức ăn, phụ kiện, thuốc thú y và vắc-xin', 1, @now, @now),
(2, N'Mặt bằng & Điện nước',         N'Chi phí thuê mặt bằng, tiền điện, nước, internet hằng tháng', 1, @now, @now),
(3, N'Lương & Phụ cấp nhân sự',      N'Chi phí lương bác sĩ, nhân viên chăm sóc thú cưng', 1, @now, @now),
(4, N'Vật tư tiêu hao khu Spa & Y tế', N'Khăn tắm, sữa tắm spa, bông băng, ống tiêm y tế', 1, @now, @now);
SET IDENTITY_INSERT dbo.expense_categories OFF;

INSERT INTO dbo.expenses (category_id, title, amount, expense_date, note, created_by, created_at, updated_at) VALUES
(1, N'Nhập lô hạt Royal Canin & Súp thưởng CIAO đầu tháng', 3500000, DATEADD(DAY, -5, @today), N'Thanh toán chuyển khoản nhà phân phối', 1, @now, @now),
(4, N'Mua vật tư y tế & dung dịch sát khuẩn phòng khám',      450000, DATEADD(DAY, -3, @today), N'Hóa đơn nhà thuốc thú y Trung Ương',   1, @now, @now),
(2, N'Tiền điện nước & Internet cửa hàng',                   1200000, DATEADD(DAY, -1, @today), N'Kỳ thanh toán tháng hiện tại',         1, @now, @now);
GO

/* =====================================================================
   12. THỐNG KÊ KIỂM TRA DỮ LIỆU MẪU SAU KHI NẠP
   ===================================================================== */
SELECT N'roles'              AS bang, COUNT(*) AS so_dong FROM dbo.roles
UNION ALL SELECT N'users',              COUNT(*) FROM dbo.users
UNION ALL SELECT N'customer_profiles',  COUNT(*) FROM dbo.customer_profiles
UNION ALL SELECT N'doctor_profiles',    COUNT(*) FROM dbo.doctor_profiles
UNION ALL SELECT N'pets',               COUNT(*) FROM dbo.pets
UNION ALL SELECT N'doctor_schedules',   COUNT(*) FROM dbo.doctor_schedules
UNION ALL SELECT N'service_resources',  COUNT(*) FROM dbo.service_resources
UNION ALL SELECT N'services',           COUNT(*) FROM dbo.services
UNION ALL SELECT N'categories',         COUNT(*) FROM dbo.categories
UNION ALL SELECT N'products',           COUNT(*) FROM dbo.products
UNION ALL SELECT N'product_pet_details',COUNT(*) FROM dbo.product_pet_details
UNION ALL SELECT N'promotions',         COUNT(*) FROM dbo.promotions
UNION ALL SELECT N'appointments',       COUNT(*) FROM dbo.appointments
UNION ALL SELECT N'medical_records',    COUNT(*) FROM dbo.medical_records
UNION ALL SELECT N'orders',             COUNT(*) FROM dbo.orders
UNION ALL SELECT N'order_items',        COUNT(*) FROM dbo.order_items
UNION ALL SELECT N'expenses',           COUNT(*) FROM dbo.expenses;
GO

