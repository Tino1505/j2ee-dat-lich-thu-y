# Báo cáo môn Công cụ và môi trường phát triển phần mềm

## Chuẩn bị

Chạy bản demo bằng Java 21. Tài khoản trong README. Mở sẵn ba cửa sổ đăng nhập riêng cho khách, bác sĩ và quản trị. Dữ liệu mẫu tạo lại mỗi lần khởi động; dùng profile demo cho buổi báo cáo.

## Kịch bản

1. Khách chọn dịch vụ, bác sĩ và giờ trống; gửi đặt lịch, xem xác nhận và danh sách lịch.
2. Khách khác chọn cùng bác sĩ/giờ: hệ thống từ chối lịch giao nhau, giữ thông tin đã nhập.
3. Quản trị mở bàn điều phối. Bác sĩ mở lịch đã phân công, xác nhận, tiếp nhận và bắt đầu khám. Dùng lịch mẫu đã đến giờ để demo các bước này.
4. Lưu bản nháp bệnh án: lịch vẫn đang khám. Chốt bệnh án: lịch hoàn tất, khách xem được hồ sơ.
5. Quản trị xác nhận thu tiền. Xem báo cáo thu chi và lịch sử hoạt động.
6. Mở điều chỉnh bệnh án bằng lý do, xem bản trước và lưu bản mới.
7. Trình bày kết quả kiểm thử CSRF, quyền sở hữu, công suất Spa, đặt đồng thời, đổi lịch rollback và hoàn kho một lần.

## Minh chứng sử dụng công cụ

Theo dõi yêu cầu bằng issue có tiêu chí nghiệm thu; chia nhánh ngắn; PR có review chéo; chạy scripts/verify.sh trước khi hợp nhất; đóng gói bản release. Liên kết mỗi lỗi với test hồi quy. Dùng diagram trong tài liệu kiến trúc và state machine để giải thích các quyết định.

Pipeline bàn giao chạy cục bộ bằng Maven Wrapper, Spotless, JUnit, ArchUnit và đóng gói JAR. Không cấu hình runner đám mây có thể tính phí. Khi nhóm có máy runner riêng, dùng cùng lệnh verify trong pipeline tự quản lý.

## Phân công tham khảo

- Thành viên 1: identity, bảo mật, môi trường, migrations.
- Thành viên 2: scheduling, khóa, availability và đổi lịch.
- Thành viên 3: clinical, billing, reporting.
- Thành viên 4: design system, giao diện, kiểm thử trình duyệt.

Mỗi phần có reviewer khác tác giả. Mỗi thành viên trình bày được mã nguồn và tình huống lỗi của phần mình.

## Chạy kiểm tra trình duyệt

Máy kiểm tra cần Node.js và Google Chrome. Trong `tools/browser-check`, chạy `npm ci` rồi `npm test` khi bản demo đang mở tại localhost:8080. Dùng `BASE_URL` để đổi cổng. Đây là các công cụ chạy tại máy, không sử dụng dịch vụ kiểm thử thuê ngoài.

`check.cjs` chỉ đọc các màn hình, kiểm tra lỗi JavaScript, tràn ngang và axe. `flow.cjs` thực hiện hành trình khám; chạy trên bản demo vừa khởi động với `--app.clock.fixed=2026-12-12T10:00:00Z` để các lịch mẫu đã đến giờ. `shop-flow.cjs` thực hiện mua hàng và ghi thu/hoàn tiền. Hai luồng sau thay đổi dữ liệu mẫu; khởi động lại demo để bắt đầu từ đầu. Kết quả được ghi trong `tools/browser-check/results`.

Sau `flow.cjs`, chạy `account-flow.cjs` để kiểm tra xác nhận liên hệ và nhận lại quyền đăng nhập của chính hồ sơ khách vãng lai vừa tạo. `xss-check.cjs` kiểm tra tên khách chứa HTML được hiển thị như văn bản trong kết quả tìm kiếm của bác sĩ.
