# Kế hoạch & Phân công Nhóm (3 Thành viên)

**Đề tài:** Hoàn thành chức năng và giao diện của quá trình **Đặt lịch khám**, **Quản lý lịch khám Bác sĩ** và **Đơn hàng đặt lịch**.

---

## 1. Bảng Phân công Nhiệm vụ (Chia đều cho 3 thành viên)

Mỗi thành viên phụ trách trọn gói **1 mảng riêng biệt** (từ Giao diện đến Xử lý dữ liệu), giúp lúc làm không bị đụng code của nhau và lúc báo cáo ai cũng có luồng demo rõ ràng.

| Thành viên | Mảng phụ trách | Công việc chính (Chức năng & Giao diện) | Trang màn hình đảm nhận | File Code chính |
| :--- | :--- | :--- | :--- | :--- |
| **Thành viên 1** | **Khách hàng đặt lịch khám & Spa** | • Hiển thị danh sách dịch vụ Khám bệnh & Spa.<br>• Kiểm tra giờ trống theo ca 30 phút (tránh giờ bác sĩ nghỉ hoặc đã kín lịch).<br>• Form đặt lịch 4 bước: Chọn dịch vụ → Chọn thú cưng → Chọn bác sĩ/giờ → Xác nhận.<br>• Trang lịch hẹn của khách: Xem trạng thái, hủy lịch và xem kết quả bệnh án. | • `/services`<br>• `/customer/booking`<br>• `/customer/appointments`<br>• `/customer/medical-records` | • `PublicCatalogController`<br>• `BookingController`<br>• `AvailabilityService`<br>• `AppointmentService` |
| **Thành viên 2** | **Quản lý lịch khám Bác sĩ & Bệnh án** | • **Cổng Bác sĩ**: Xem lịch trực, đăng ký ngày nghỉ phép, bật/tắt nhận lịch.<br>• Duyệt lịch hẹn của khách, đánh dấu vắng mặt hoặc hủy lịch.<br>• Đặt lịch hộ cho khách gọi điện tới phòng khám.<br>• Khám bệnh & ghi hồ sơ bệnh án (cân nặng, chẩn đoán, đơn thuốc, ngày tái khám).<br>• **Admin**: Quản lý danh sách bác sĩ và điều phối tất cả lịch hẹn. | • `/doctor/dashboard`<br>• `/doctor/schedule`<br>• `/doctor/appointments`<br>• `/doctor/bookings/new`<br>• `/admin/appointments`<br>• `/admin/doctors` | • `DoctorScheduleController`<br>• `DoctorAppointmentController`<br>• `DoctorBookingController`<br>• `MedicalRecordService`<br>• `AdminAppointmentController` |
| **Thành viên 3** | **Đơn hàng đặt lịch nhận tại Shop & Giao hàng** | • Giỏ hàng & kiểm tra tồn kho khi mua thú cưng/phụ kiện.<br>• Đặt hàng với 2 lựa chọn: **Hẹn giờ đến shop nhận** (chọn khung 30 phút, miễn phí ship) hoặc **Giao tận nơi (COD 30.000đ)**.<br>• Áp dụng mã giảm giá & trừ tồn kho tự động.<br>• Khách xem lịch sử đơn, hủy đơn (tự động hoàn lại kho).<br>• **Admin**: Xem món hàng, giờ khách hẹn đến lấy và cập nhật trạng thái đơn. | • `/cart`<br>• `/checkout`<br>• `/customer/orders`<br>• `/customer/orders/{id}`<br>• `/admin/orders` | • `CartController`<br>• `CheckoutController`<br>• `MyOrderController`<br>• `AdminOrderController`<br>• `OrderService` |

---

## 2. Những điểm cần làm tiếp để hoàn thiện giao diện & chức năng

Hiện tại phần xử lý bên dưới (Backend) đã chạy tốt, nhóm sẽ nâng cấp thêm giao diện ở 3 mảng cho đẹp và dễ thao tác hơn:

| Mảng | Việc cần hoàn thiện | Lợi ích khi sử dụng / Demo |
| :--- | :--- | :--- |
| **1. Đặt lịch (TV1)** | • Cho phép **bấm chọn trực tiếp vào các ô giờ còn trống** trên trang đặt lịch.<br>• Thêm ô nhập lý do khi khách hủy lịch và nút bấm xem nhanh bệnh án khi đã khám xong. | Khách đặt lịch nhanh, trực quan như các web phòng khám thực tế. |
| **2. Lịch Bác sĩ (TV2)** | • Thêm nút lọc nhanh **"Lịch khám hôm nay"** cho Bác sĩ.<br>• Hiển thị sẵn ghi chú triệu chứng của khách ngay trên bảng danh sách lịch khám.<br>• Thêm bảng thống kê số lượng lịch hẹn ở trang Admin. | Bác sĩ nhìn vào thấy ngay hôm nay có bao nhiêu ca, bé bị triệu chứng gì trước khi khám. |
| **3. Đơn hàng (TV3)** | • Hiển thị rõ **Giờ hẹn khách đến shop nhận** và **Danh sách món hàng đã mua** ngay trên bảng quản lý đơn của Admin.<br>• Thêm thống kê nhanh số đơn hẹn nhận tại shop và đơn giao tận nơi. | Admin dễ dàng chuẩn bị sẵn hàng trước giờ khách đến shop lấy. |
| **4. Tài liệu nhóm** | • Tạo file báo cáo ngắn gọn `docs/16-phan-cong-nhom-dat-lich-va-don-hang.md` lưu lại bảng phân công và kịch bản demo của 3 người. | Dùng để nộp báo cáo hoặc mở ra xem nhanh khi thuyết trình với giảng viên. |

---

## 3. Kịch bản Phối hợp Demo khi Báo cáo (3 người nối tiếp nhau)

1. **Người 1 (Đóng vai Khách hàng - `khach1@cuncung.vn`)**:
   - Mở trang **Khám & Spa** → Chọn dịch vụ *Khám tổng quát* → Chọn bé *Milo*, chọn *BS. Minh*, bấm chọn giờ trống → Đặt lịch thành công.
2. **Người 2 (Đóng vai Bác sĩ - `bs.minh@cuncung.vn`)**:
   - Mở cổng Bác sĩ → Thấy ngay lịch hẹn vừa đặt của Người 1 → Bấm **Duyệt lịch** → Vào ghi **Bệnh án & Đơn thuốc** → Hoàn tất ca khám (Người 1 mở lại trang cá nhân sẽ thấy ngay bệnh án mới).
   - Demo thêm chức năng đăng ký nghỉ phép (khóa giờ không cho khách đặt) và đặt lịch hộ khách gọi điện.
3. **Người 3 (Đóng vai Khách mua hàng & Admin - `admin@cuncung.vn`)**:
   - Đặt mua sản phẩm và chọn hình thức **"Hẹn đến shop nhận"**, chọn khung giờ hẹn đến lấy và nhập mã giảm giá.
   - Chuyển sang trang **Admin Đơn hàng** → Kiểm tra đơn hẹn giờ vừa tạo, xem danh sách món hàng và xác nhận **Khách đã nhận tại shop**.

