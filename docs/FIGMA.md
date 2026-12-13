# Cún Cưng — Giao diện và prototype

Hoàn thành ngày 12/12/2026, đối chiếu bản web nâng cấp trong thư mục `cun-cung`.

- [File thiết kế](https://www.figma.com/design/LSBuSkJ7a9ZkEEZzNKD9hI?node-id=6-2)
- [Prototype desktop](https://www.figma.com/proto/LSBuSkJ7a9ZkEEZzNKD9hI?node-id=6-2&starting-point-node-id=6%3A2)
- [Prototype mobile](https://www.figma.com/proto/LSBuSkJ7a9ZkEEZzNKD9hI?node-id=8-2245&starting-point-node-id=8%3A2245)

## Nội dung

File có ba trang: Desktop & Luồng nghiệp vụ; Mobile; Components & Tokens. Tổng cộng 56 màn hình/trạng thái: 48 desktop và 8 mobile. Có 183 component, 407 instance, 12 biến giao diện liên kết cú pháp CSS và 152 kiểu chữ. Bộ chữ giao diện là Be Vietnam Pro. Chữ Georgia trang trí được chuyển từ phông có sẵn thành vector để giữ hình dáng.

Màn hình gồm trang chủ, dịch vụ, cửa hàng, thú cưng, đăng nhập, đăng ký, tài khoản, đặt lịch, lịch hẹn, hồ sơ khám, bàn điều phối bác sĩ/quản trị, quản lý khách hàng, cấp quyền truy cập, dịch vụ, sản phẩm, đơn hàng, báo cáo và nhật ký. Có các trạng thái tiếp nhận, đang khám, lưu nháp, chốt bệnh án, chờ thu tiền, đã thu tiền, giỏ hàng, giao hàng và nhận tại cửa hàng.

## Kịch bản trình bày

1. Trang chủ → Đặt lịch → Chọn giờ/điền thông tin mẫu → Xác nhận thành công.
2. Bác sĩ — Điều phối → Mở lịch đầu tiên → Tiếp nhận → Bắt đầu khám → Lưu bản nháp → Chốt bệnh án.
3. Bắt đầu tại Quản trị — Chờ thu tiền → Xác nhận đã thu tiền.
4. Sản phẩm — Đã đăng nhập → Mua/chi tiết sản phẩm → Giỏ hàng → Thanh toán → Nhận tại cửa hàng → Xác nhận đơn.
5. Mobile → Mở menu/đặt lịch → Chọn thông tin mẫu → Xác nhận thành công.

Trong chế độ Present, chọn kịch bản từ danh sách flow. Có 7 điểm bắt đầu desktop và 2 điểm bắt đầu mobile. Trang cuộn theo chiều dọc; chuyển màn hình dùng Dissolve, nút đặt lịch có trạng thái mặc định, hover và nhấn với Smart Animate.

## Phạm vi prototype

Prototype minh họa các luồng chính bằng dữ liệu demo được người dùng cho phép đưa lên Figma. Các trường nhập dùng trạng thái mẫu đã chuẩn bị; không thực thi đăng nhập, lưu bệnh án, ghi thu tiền hoặc đặt hàng vào backend. Các màn hình quản trị ngoài kịch bản chính phục vụ đối chiếu bố cục; không phải mọi thao tác CRUD, lỗi nhập liệu, hủy/đổi lịch, hoàn tiền đều có nhánh tương tác riêng. Menu mobile dùng màn hình trạng thái mở và nút quay lại màn hình trước. Các hiệu ứng CSS liên tục trên web không được đồng bộ tự động thành animation Figma.

## Kiểm tra

Đã đối chiếu hình thức desktop, mobile, bàn điều phối và component nút. Kiểm tra cấu trúc ghi nhận hơn 13.000 lớp; ảnh chỉ là các tài nguyên nội dung riêng, không dùng ảnh chụp toàn màn hình làm giao diện. Đã kiểm tra 15 kết nối bắt buộc của các kịch bản chính, phông chữ giao diện và đích điều hướng. Minh chứng trong `docs/evidence/figma-verification.json`. Tiếp tục chỉnh sửa trực tiếp trong file Figma đã liên kết ở đầu tài liệu.

Không sử dụng tính năng trả phí, plugin trả phí, tạo ảnh bằng tín dụng AI hoặc nâng cấp gói Figma.
