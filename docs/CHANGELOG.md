# Thay đổi của bản nâng cấp

- Thiết kế lại trang chủ, trang dịch vụ và đăng nhập; chuẩn hóa giao diện khách/bác sĩ/quản trị, chuyển động và giảm motion.
- Đóng gói Bootstrap, biểu tượng và phông tiếng Việt vào source. Tách JavaScript booking khỏi template; hủy request availability cũ.
- Bỏ mật khẩu demo, thuật ngữ triển khai, mã business rule và các câu xác nhận vòng vo khỏi màn hình thông thường.
- Sửa guest identity, CSRF API, OTP demo, quyền bệnh án nháp và truy cập xác nhận guest bằng mã lịch.
- Thống nhất khóa lịch, sửa công suất Spa, thêm đổi lịch rollback, thời gian tiếp nhận/vắng mặt.
- Tách bệnh án nháp/chốt/điều chỉnh; lưu phiên bản và bảo vệ cân nặng mới nhất.
- Tách thu/hoàn tiền khỏi hoàn tất dịch vụ/đơn; báo cáo theo thời điểm giao dịch.
- Bổ sung khôi phục tài khoản khách tại quầy và thu hồi phiên dùng mật khẩu cũ.
- Thêm bàn điều phối, nhắc tái khám trong ứng dụng, xác nhận liên hệ tại quầy và lịch sử hoạt động.
- Khóa hủy đơn, tuần tự checkout/giỏ hàng, cập nhật version sản phẩm; bảo vệ ảnh tải lên.
- Chia module và tầng; chuyển giao dịch ghi ra khỏi controller; thêm ArchUnit và Spotless.
- Bổ sung H2 demo/test, Maven Wrapper, Flyway migrations, bootstrap quản trị, scripts kiểm tra/đóng gói và cấu hình production.

Các tài liệu tự đánh giá cũ và script reset bảng không đưa vào bản nâng cấp. Bản ZIP gốc được giữ riêng, không sửa.
