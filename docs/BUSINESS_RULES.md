# Nghiệp vụ

## Danh tính và quyền

Khách chưa đăng nhập không được tự nhận hồ sơ hiện hữu theo email/số điện thoại. Thông tin trùng phải đi qua đăng nhập hoặc nhân viên tại quầy. Trang xác nhận đặt lịch khách chỉ xem được từ phiên đã tạo lịch, không dùng mã lịch làm mật khẩu.

Khách chỉ xem/thay đổi hồ sơ thuộc mình. Bác sĩ chỉ xử lý lịch được phân công. Quản trị điều phối và quản lý thu chi. Các thao tác ghi dùng CSRF khi đăng nhập bằng cookie session. OTP demo không có trong production và không trả mã cho người yêu cầu.

Khách vãng lai nhận lại quyền đăng nhập tại quầy sau khi liên hệ được xác nhận. Nhân viên cấp mật khẩu mới và ghi lý do; mật khẩu được băm, không ghi vào audit/log. Phiên dùng mật khẩu cũ bị từ chối và hủy khi tiếp tục truy cập. Tự đổi mật khẩu kết thúc phiên hiện tại và đưa về đăng nhập.

## Lịch hẹn

- Đặt trước ít nhất 30 phút, tối đa 30 ngày; giờ bắt đầu theo bước 30 phút.
- Dịch vụ kết thúc trong cùng ngày và nằm trong ca bác sĩ/giờ Spa.
- Không giao khoảng với lịch đang hoạt động của cùng bác sĩ hoặc cùng thú cưng.
- Chỗ Spa tính theo số lịch chạy đồng thời ở mỗi thời điểm, không đếm tổng lịch giao với cả khoảng.
- Các thao tác ghi lịch dùng thứ tự khóa tài nguyên bác sĩ/Spa → thú cưng → lịch hẹn. Đổi giữa hai bác sĩ khóa ID theo thứ tự tăng.
- Lịch đã hủy/vắng/hoàn tất không khôi phục trực tiếp. Đổi lịch tạo lịch thay thế trong cùng transaction; có lỗi thì rollback toàn bộ.

```text
Chờ xác nhận → Đã xác nhận → Đã tiếp nhận → Đang thực hiện → Hoàn tất
       ↘ Hủy        ↘ Hủy / Vắng mặt       ↘ Hủy
```

Tiếp nhận từ 30 phút trước giờ hẹn. Bắt đầu khám từ giờ hẹn. Đánh dấu vắng sau giờ hẹn 15 phút. Khách tự hủy/đổi trước khi đến giờ và trước tiếp nhận.

## Bệnh án

Chỉ lập bệnh án khám thú y khi đang khám. Lưu nháp không hoàn tất lịch và không cập nhật cân nặng đã xác nhận. Chốt bệnh án kết thúc khám và cập nhật cân nặng nếu không có lần khám mới hơn đã chốt. Khách chỉ xem bệnh án đã chốt.

Sửa bệnh án đã chốt cần lý do. Bản cũ được lưu kèm người thực hiện và thời gian, rồi mở nháp điều chỉnh. Không cho người không được phân công điều chỉnh bệnh án.

## Thu chi

Hoàn tất dịch vụ/đơn hàng không đồng nghĩa đã thu tiền. Nhân viên xác nhận thu tiền bằng thao tác riêng. Chỉ thu dịch vụ/đơn đã hoàn tất. Một lịch khám có một phiếu thu toàn phần; được hoàn toàn bộ một lần với lý do. Đơn hàng cũng lưu lần thu/hoàn toàn bộ; thanh toán lại sau hoàn tiền không thuộc luồng hiện tại.

Thu và hoàn được tính theo ngày giao dịch tương ứng. Báo cáo hiển thị chênh lệch thu–chi; không gọi là lợi nhuận kế toán vì chưa có đầy đủ giá vốn, thuế và phân bổ chi phí.

## Cửa hàng

Trừ kho có điều kiện tồn đủ; các dòng nhiều sản phẩm được cập nhật theo ID tăng. Checkout và thay đổi giỏ khóa chủ giỏ. Hủy đơn khóa dòng đơn, kiểm tra trạng thái rồi hoàn kho và ưu đãi trong cùng transaction. Hủy lặp không hoàn kho thêm.

Ảnh tải lên được giải mã và ghi lại dạng PNG, giới hạn 5 MB và 20 triệu điểm ảnh. Không lưu tệp thực thi hoặc SVG do người dùng tải lên.

## Phạm vi vận hành

Một cơ sở; ba vai trò. Nhắc lịch là danh sách trong ứng dụng. Không kê đơn có cấu trúc, quản lý lô thuốc, xét nghiệm, đa chi nhánh hay chuyển tiền trực tuyến. Những chức năng này cần mô hình nghiệp vụ và kiểm thử riêng trước khi bổ sung.
