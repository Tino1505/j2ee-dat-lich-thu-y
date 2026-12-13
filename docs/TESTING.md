# Kiểm thử bản bàn giao

Ghi nhận: 2026-12-12T16:44:23+07:00. Bản JAR và source được kiểm tra trên máy cục bộ.

## Kết quả

- **99 kiểm thử Java: PASS**, 0 failure, 0 error, 0 skipped. Chạy bằng `scripts/verify.sh` từ thư mục build sạch.
- **19 màn hình Chrome: PASS**. Public kiểm tra 390/768/1440px; các màn hình có đăng nhập kiểm tra 390/1440px. Không có tràn ngang hay lỗi JavaScript trong bộ kiểm tra.
- **axe: 0 vi phạm** với tập quy tắc WCAG 2 A/AA và WCAG 2.1 AA trên 19 màn hình đã kiểm tra. Đây là kết quả quét các màn hình này, không phải chứng nhận tiếp cận toàn bộ sản phẩm.
- Hành trình khám: guest đặt lịch → bác sĩ tiếp nhận/bắt đầu → lưu nháp → chốt bệnh án → quản trị ghi thu → audit: PASS.
- Nhận lại tài khoản: xác nhận liên hệ guest tại quầy → cấp đăng nhập → khách đăng nhập và xem được lịch đã tạo: PASS.
- Cửa hàng: thêm giỏ → đặt nhận tại quầy → xác nhận/hoàn tất → ghi thu → hoàn tiền: PASS.
- Dữ liệu tên khách chứa HTML: được hiển thị như văn bản, không tạo ảnh và không thực thi sự kiện: PASS.
- Availability trên H2 demo: 150 request, tối đa 30 request đồng thời; p50 38ms, p95 89ms, lớn nhất 107ms trong lần đo đã lưu. Đây là số đo cục bộ trên dữ liệu mẫu.

## Bộ kiểm thử Java

| Lớp | Tests | Failures | Errors |
|---|---:|---:|---:|
| com.cuncung.ArchitectureTest | 3 | 0 | 0 |
| com.cuncung.CunCungApplicationTests | 1 | 0 | 0 |
| com.cuncung.clinical.application.MedicalRecordServiceTest | 3 | 0 | 0 |
| com.cuncung.commerce.application.OrderServiceTest | 5 | 0 | 0 |
| com.cuncung.commerce.application.PromotionServiceTest | 6 | 0 | 0 |
| com.cuncung.commerce.integration.OrderCancellationConcurrencyTest | 1 | 0 | 0 |
| com.cuncung.commerce.integration.StockConcurrencyTest | 1 | 0 | 0 |
| com.cuncung.commerce.presentation.admin.AdminPetListingControllerTest | 3 | 0 | 0 |
| com.cuncung.identity.AccountAccessIntegrationTest | 4 | 0 | 0 |
| com.cuncung.identity.infrastructure.security.SecurityAccessTest | 41 | 0 | 0 |
| com.cuncung.identity.infrastructure.sms.ProductionOtpTest | 1 | 0 | 0 |
| com.cuncung.scheduling.application.AppointmentServiceTest | 5 | 0 | 0 |
| com.cuncung.scheduling.application.ResourceCapacityPolicyTest | 4 | 0 | 0 |
| com.cuncung.scheduling.integration.BookingFlowIntegrationTest | 12 | 0 | 0 |
| com.cuncung.scheduling.integration.ConcurrentBookingTest | 2 | 0 | 0 |
| com.cuncung.scheduling.integration.RescheduleRollbackTest | 1 | 0 | 0 |
| com.cuncung.scheduling.presentation.api.BookingApiControllerTest | 6 | 0 | 0 |

Các bài kiểm tra gồm CSRF/role/sở hữu, hồ sơ guest, OTP production, nháp/chốt/điều chỉnh, phiên sau đổi mật khẩu, khóa đặt lịch, capacity Spa, hoàn kho đồng thời, rollback đổi lịch và thu/hoàn theo kỳ. Fixture dùng database riêng; đồng hồ nghiệp vụ cố định trong test.

## Chạy lại

```sh
./scripts/verify.sh
```

Kiểm tra Chrome: xem `docs/DEMO.md` và `tools/browser-check`. Tệp JSON trong `docs/evidence` lưu kết quả và môi trường.

## Phạm vi chưa nghiệm thu

SQL Server thực, Flyway trên database SQL Server, Docker build/runtime và HTTPS trên môi trường triển khai chưa được chạy trong phiên này. Docker daemon chưa hoạt động và chưa có SQL Server riêng để kiểm tra. Kết quả H2 không thay thế việc kiểm tra khóa, migration và chứng chỉ trên môi trường đó.

Chưa đo Core Web Vitals với dữ liệu người dùng thật hoặc kiểm thử xâm nhập độc lập. Không có thanh toán, SMS hay email bên ngoài được thực hiện.

## Định danh JAR

SHA-256 `release/cun-cung.jar`:

```text
b61acd58aa8d0fd475bc73a2b2472518f9326aa9622f1b66858aa1ff27caf7dd
```
