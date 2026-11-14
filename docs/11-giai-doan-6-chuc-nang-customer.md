# GIAI ĐOẠN 6: XÂY DỰNG CHỨC NĂNG KHÁCH HÀNG (CUSTOMER) & CỔNG PUBLIC

## 1. Mục tiêu Giai đoạn 6
Xây dựng trọn vẹn phân hệ **Khách hàng (`ROLE_CUSTOMER`)** và **Cổng thông tin công khai (Public Catalog)** của hệ thống **Cún Cưng**:
1. **Cổng thông tin công khai (Public Catalog)**:
   - Danh mục **Thú cưng đang bán** (`/pets`, `/pets/{slug}`) với bộ lọc theo loài (`DOG`, `CAT`), từ khóa và sắp xếp giá.
   - Danh mục **Sản phẩm & Phụ kiện** (`/products`, `/products/{slug}`) với bộ lọc theo danh mục (`Category`), từ khóa và sắp xếp giá.
   - Bảng giá **Dịch vụ Khám thú y & Spa Grooming** (`/services`) kèm danh sách đội ngũ Bác sĩ thú y đang tiếp nhận lịch hẹn.
   - Trang **Chương trình khuyến mãi** (`/promotions`) hiển thị các voucher đang hoạt động.
2. **Hồ sơ cá nhân & Thú cưng của khách hàng**:
   - Quản lý thông tin cá nhân & đổi mật khẩu (`/account/profile`, `/account/password`).
   - Quản lý **Thú cưng của tôi** (`/customer/pets`): thêm, cập nhật, xóa mềm thú cưng (chặn xóa khi thú cưng còn lịch hẹn sắp tới theo `BR-PET-03`).
3. **Giỏ hàng, Mã giảm giá & Đặt hàng 2 hình thức nhận (`DELIVERY` vs `IN_STORE`)**:
   - Giỏ hàng lưu trữ bền vững trong SQL Server (`carts`, `cart_items`) gắn với tài khoản khách hàng (`/cart`).
   - Kiểm tra và tính toán **Mã khuyến mãi** (`PromotionService`) với đầy đủ ràng buộc thời gian, đơn tối thiểu, giới hạn lượt dùng toàn hệ thống và mỗi khách hàng (`BR-PRM-01` .. `BR-PRM-06`).
   - Thanh toán & Đặt hàng (`/checkout`) hỗ trợ 2 hình thức nhận hàng:
     - **`DELIVERY` (Giao hàng tận nơi – COD)**: phí vận chuyển mặc định `30.000đ` (`ShippingFeeCalculator`), yêu cầu địa chỉ giao hàng.
     - **`IN_STORE` (Hẹn đến cửa hàng nhận & thanh toán tại quầy)**: phí vận chuyển `0đ`, yêu cầu chọn ngày hẹn và khung giờ 30 phút trong giờ mở cửa (`08:00 - 20:00`).
   - Trừ tồn kho nguyên tử (`ProductRepository.decrementStockAtomically`) chống bán vượt tồn kho (overselling).
   - Theo dõi & Hủy đơn hàng (`/customer/orders`, `/customer/orders/{code}`) với quy tắc hoàn tồn kho & hoàn lượt dùng voucher (`BR-ORD-05`, `BR-ORD-13`).
4. **Đặt lịch hẹn Khám thú y (`VET_EXAM`) & Spa Grooming (`GROOMING`)**:
   - Tính toán khung giờ trống 30 phút (`AvailabilityService`):
     - Dịch vụ `VET_EXAM`: đối chiếu ca làm việc theo thứ của Bác sĩ (`doctor_schedules`), khoảng nghỉ phép (`doctor_time_offs`), và các lịch hẹn đang giữ chỗ.
     - Dịch vụ `GROOMING`: đối chiếu công suất khu vực Spa (`service_resources.capacity = 2`) trên từng khung giờ.
   - Khóa bi quan **`PESSIMISTIC_WRITE`** (`SELECT ... WITH (UPDLOCK, ROWLOCK)`) theo thứ tự cố định `DoctorProfile / ServiceResource -> Pet` trong `AppointmentService` để chống đặt trùng lịch (double-booking).
   - Quản lý danh sách lịch hẹn (`/customer/appointments`), hủy lịch trước giờ hẹn tối thiểu 2 giờ (`BR-APT-14`), và tra cứu **Hồ sơ bệnh án & Lịch sử khám** của thú cưng (`/customer/medical-records`).

---

## 2. Danh sách các file đã tạo ở Giai đoạn 6

### 2.1. Tiện ích nghiệp vụ & DTO (`service/`, `dto/`)
- [CodeGenerator.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/CodeGenerator.java): Sinh mã nghiệp vụ dễ đọc (`ORD-yyyyMMdd-XXXX`, `APT-yyyyMMdd-XXXX`, `MR-yyyyMMdd-XXXX`).
- [ShippingFeeCalculator.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/ShippingFeeCalculator.java): Tính phí vận chuyển (`30.000 VND` cho `DELIVERY`, `0 VND` cho `IN_STORE`).
- [ProfileUpdateRequest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/dto/request/ProfileUpdateRequest.java): DTO cập nhật hồ sơ khách hàng.
- [PasswordChangeRequest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/dto/request/PasswordChangeRequest.java): DTO đổi mật khẩu có kiểm tra xác nhận mật khẩu mới (`@PasswordMatches`).
- [PetRequest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/dto/request/PetRequest.java): DTO thêm/sửa thú cưng của khách hàng.
- [CheckoutRequest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/dto/request/CheckoutRequest.java): DTO đặt hàng (`DELIVERY` / `IN_STORE`).
- [BookingRequest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/dto/request/BookingRequest.java): DTO đặt lịch khám / spa.
- [TimeSlotView.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/dto/response/TimeSlotView.java): DTO biểu diễn khung giờ 30 phút kèm số chỗ còn trống và trạng thái khả dụng.

### 2.2. Tầng xử lý nghiệp vụ (`service/`)
- [PetService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/PetService.java)
- [CartService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/CartService.java)
- [PromotionService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/PromotionService.java)
- [OrderService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/OrderService.java)
- [AvailabilityService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/AvailabilityService.java)
- [AppointmentService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/AppointmentService.java)

### 2.3. Tầng điều khiển (`controller/publicsite/`, `controller/customer/`)
- [PetListingController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/publicsite/PetListingController.java)
- [ProductController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/publicsite/ProductController.java)
- [PublicCatalogController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/publicsite/PublicCatalogController.java)
- [ProfileController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/customer/ProfileController.java)
- [MyPetController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/customer/MyPetController.java)
- [CartController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/customer/CartController.java)
- [CheckoutController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/customer/CheckoutController.java)
- [MyOrderController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/customer/MyOrderController.java)
- [BookingController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/customer/BookingController.java)

### 2.4. Giao diện Thymeleaf (`templates/public/`, `templates/customer/`)
- Public Views: `pets.html`, `pet-detail.html`, `products.html`, `product-detail.html`, `services.html`, `promotions.html`.
- Customer Views: `profile.html`, `pets.html`, `cart.html`, `checkout.html`, `orders.html`, `order-detail.html`, `booking.html`, `appointments.html`, `medical-records.html`.

---

## 3. Hướng dẫn kiểm tra Giai đoạn 6
1. Biên dịch & chạy kiểm thử tự động:
   ```powershell
   mvn test
   ```
2. Khởi chạy ứng dụng:
   ```powershell
   mvn spring-boot:run
   ```
3. Mở trình duyệt tại `http://localhost:8080`:
   - Kiểm tra các trang Public: `/pets`, `/products`, `/services`, `/promotions`.
   - Đăng nhập bằng tài khoản Khách hàng mẫu (`khach1@cuncung.vn` / `Test@123`).
   - Thêm sản phẩm vào giỏ (`/cart`), thử đặt hàng Giao tận nơi hoặc Hẹn đến shop nhận (`/checkout`), xem đơn hàng (`/customer/orders`).
   - Quản lý thú cưng (`/customer/pets`), đặt lịch khám / spa (`/customer/booking`), xem lịch hẹn (`/customer/appointments`) và hồ sơ bệnh án (`/customer/medical-records`).

