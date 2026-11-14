# GIAI ĐOẠN 8: XÂY DỰNG CHỨC NĂNG QUẢN TRỊ VIÊN (ADMIN)

## 1. Mục tiêu Giai đoạn 8
Xây dựng trọn vẹn phân hệ **Quản trị hệ thống (`ROLE_ADMIN`)** tại đường dẫn `/admin/**` với đầy đủ 13 mô-đun quản trị:
1. **Bảng điều khiển tổng quan (`/admin/dashboard`)**:
   - Thống kê nhanh tổng số Khách hàng, Bác sĩ thú y, Sản phẩm & Thú cưng bán, Lịch hẹn, Cảnh báo tồn kho thấp (`stockQuantity <= 5`), Đơn hàng và Lịch hẹn gần đây.
2. **Quản lý Tài khoản & Khách hàng (`/admin/users`)**:
   - Tìm kiếm người dùng theo vai trò và từ khóa; khóa/mở khóa tài khoản; xác thực SĐT trực tiếp tại quầy.
   - Bảo vệ tuyệt đối tài khoản `ROLE_ADMIN` duy nhất không bị khóa hoặc chỉnh sửa vai trò (`BR-ACC-10`).
3. **Quản lý Đội ngũ Bác sĩ & Ca trực (`/admin/doctors`)**:
   - Tạo tài khoản Bác sĩ thú y mới (`ROLE_DOCTOR` + `DoctorProfile`) và tự động sinh lịch ca trực mặc định Thứ Hai – Thứ Bảy (`08:00-12:00`, `13:30-17:30`).
   - Thêm ca trực mới hoặc bật/tắt trạng thái tiếp nhận lịch hẹn.
4. **Quản lý Thú cưng đang bán (`/admin/pet-listings`)**:
   - Đăng bán thú cưng mới (`ProductType.PET` + `ProductPetDetail` 1-1: loài, giống, giới tính, tháng tuổi, màu lông, tiêm phòng, tẩy giun, sổ sức khỏe).
   - Cập nhật giá bán, trạng thái Còn hàng (`1`) / Đã bán (`0`), và ẩn/hiện trên cửa hàng.
5. **Quản lý Danh mục (`/admin/categories`)**:
   - Thêm danh mục mới phân loại rõ `PET` và `GOODS`; bật/tắt trạng thái hoạt động.
6. **Quản lý Sản phẩm & Tồn kho (`/admin/products`)**:
   - Thêm sản phẩm phụ kiện, thức ăn, thuốc thú y (`ProductType.GOODS`); cập nhật nhanh đơn giá & số lượng tồn kho; bật/tắt hiển thị.
7. **Quản lý Dịch vụ & Khu vực Spa Grooming (`/admin/services`)**:
   - Thêm dịch vụ Khám thú y (`VET_EXAM`) hoặc Spa Grooming (`GROOMING`) với thời lượng là bội số 30 phút.
   - Cấu hình sức chứa phục vụ đồng thời (`capacity`) và giờ mở/đóng cửa của khu vực Spa (`GROOMING_AREA`).
8. **Quản lý Lịch hẹn Khám & Spa (`/admin/appointments`)**:
   - Lọc theo loại dịch vụ, trạng thái và ngày hẹn; cập nhật trạng thái lịch hẹn (`CONFIRMED`, `COMPLETED`, `NO_SHOW`, `CANCELLED`).
9. **Tra cứu Hồ sơ bệnh án toàn phòng khám (`/admin/medical-records`)**:
   - Tra cứu toàn bộ bệnh án theo mã `MR-`, tên thú cưng, khách hàng hoặc chẩn đoán.
10. **Quản lý Đơn hàng 2 hình thức nhận (`/admin/orders`)**:
    - Điều phối đơn `DELIVERY` (`PENDING -> CONFIRMED -> SHIPPING -> DELIVERED`) và đơn `IN_STORE` (`PENDING -> CONFIRMED -> COMPLETED`); tự động ghi nhận `PaymentStatus.PAID` khi hoàn tất, hoặc hoàn tồn kho + voucher khi hủy đơn (`CANCELLED`).
11. **Quản lý Chương trình Khuyến mãi (`/admin/promotions`)**:
    - Tạo mã giảm giá theo `%` (`PERCENT`) hoặc số tiền cố định (`FIXED`), kiểm soát thời hạn và số lượt dùng tối đa.
12. **Quản lý Chi phí vận hành (`/admin/expenses`)**:
    - Ghi nhận khoản chi vận hành (`expenses`) và danh mục chi phí (`expense_categories`).
13. **Báo cáo Doanh thu – Chi phí – Lợi nhuận ròng (`/admin/reports`)**:
    - Tổng hợp theo kỳ (`fromDate` -> `toDate`): Doanh thu Bán hàng + Doanh thu Khám & Spa − Tổng Chi phí Vận hành = **Lợi nhuận ròng (Net Profit)** (`BR-RPT-01` .. `BR-RPT-04`).

---

## 2. Danh sách các file đã tạo / cập nhật ở Giai đoạn 8

### 2.1. Service (`service/`)
- [ReportService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/ReportService.java)
- [OrderService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/OrderService.java) (bổ sung `updateStatusByAdmin`)
- [AppointmentService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/AppointmentService.java) (bổ sung `updateStatusByAdmin`)

### 2.2. Controller (`controller/admin/`)
- [AdminDashboardController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminDashboardController.java)
- [AdminUserController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminUserController.java)
- [AdminDoctorController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminDoctorController.java)
- [AdminPetListingController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminPetListingController.java)
- [AdminCategoryController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminCategoryController.java)
- [AdminProductController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminProductController.java)
- [AdminServiceItemController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminServiceItemController.java)
- [AdminAppointmentController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminAppointmentController.java)
- [AdminMedicalRecordController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminMedicalRecordController.java)
- [AdminOrderController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminOrderController.java)
- [AdminPromotionController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminPromotionController.java)
- [AdminExpenseController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminExpenseController.java)
- [AdminReportController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/admin/AdminReportController.java)

### 2.3. Giao diện Thymeleaf (`templates/admin/`)
- `dashboard.html`, `users.html`, `doctors.html`, `pet-listings.html`, `categories.html`, `products.html`, `services.html`, `appointments.html`, `medical-records.html`, `orders.html`, `promotions.html`, `expenses.html`, `reports.html`.

