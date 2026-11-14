# GIAI ĐOẠN 9: KIỂM THỬ VÀ HOÀN THIỆN HỆ THỐNG

## 1. Mục tiêu Giai đoạn 9
Kiểm chứng toàn diện tính đúng đắn của các quy tắc nghiệp vụ (Business Rules), bảo mật phân quyền 3 vai trò (RBAC), tính toàn vẹn ánh xạ Entity – Database (`ddl-auto=validate`), và đặc biệt là khả năng xử lý **đồng thời đa luồng (Concurrency)** trên Microsoft SQL Server thực tế bằng bộ kiểm thử tự động JUnit 5 + Mockito + Spring Boot Test.

---

## 2. Danh sách các bộ kiểm thử tự động (8 Test Suites – 30 Test Cases)

| STT | Lớp kiểm thử | Số Test Case | Loại kiểm thử | Nội dung kiểm chứng chính | Kết quả |
|---|---|---|---|---|---|
| 1 | [CunCungApplicationTests.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/test/java/com/cuncung/CunCungApplicationTests.java) | 1 | Context & Schema | Khởi động Spring Context & kiểm tra `ddl-auto=validate` trên toàn bộ 23 bảng & 23 Repository | ✅ Pass (1/1) |
| 2 | [SecurityAccessTest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/test/java/com/cuncung/security/SecurityAccessTest.java) | 7 | Security MockMvc | Truy cập tự do trang Public/Catalog, chặn chưa đăng nhập (`302 -> /login`), chặn truy cập chéo role (`403 Forbidden`) | ✅ Pass (7/7) |
| 3 | [PromotionServiceTest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/test/java/com/cuncung/service/PromotionServiceTest.java) | 6 | Unit Test (Mockito) | Tính giảm giá `PERCENT` (có trần tối đa), `FIXED`, đơn tối thiểu (`BR-PRO-03`), giới hạn lượt/user, voucher hết hạn | ✅ Pass (6/6) |
| 4 | [OrderServiceTest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/test/java/com/cuncung/service/OrderServiceTest.java) | 5 | Unit Test (Mockito) | Đặt đơn `DELIVERY` (ship `30.000đ`), `IN_STORE` (`0đ`), `OutOfStockException`, quy tắc hủy đơn `BR-ORD-05` & `BR-ORD-13` | ✅ Pass (5/5) |
| 5 | [AppointmentServiceTest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/test/java/com/cuncung/service/AppointmentServiceTest.java) | 5 | Unit Test (Mockito) | Đặt lịch `VET_EXAM`, đặt qua điện thoại tự `CONFIRMED` (`BR-APT-20`), kiểm tra bội số 30 phút, kiểm tra chủ sở hữu Pet, giới hạn Spa (`BR-GRM-03`) | ✅ Pass (5/5) |
| 6 | [MedicalRecordServiceTest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/test/java/com/cuncung/service/MedicalRecordServiceTest.java) | 3 | Unit Test (Mockito) | Lưu bệnh án tự chuyển `COMPLETED` & cập nhật cân nặng thú cưng; chặn lập bệnh án cho `GROOMING` (`BR-MR-01`) & `PENDING` (`BR-MR-02`) | ✅ Pass (3/3) |
| 7 | [ConcurrentBookingTest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/test/java/com/cuncung/integration/ConcurrentBookingTest.java) | 2 | Concurrency IT (SQL Server) | Khóa bi quan `PESSIMISTIC_WRITE`: 4 luồng cùng đặt 1 bác sĩ/khung giờ -> chỉ 1 thành công; 4 luồng đặt Spa (`capacity=2`) -> đúng 2 thành công | ✅ Pass (2/2) |
| 8 | [StockConcurrencyTest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/test/java/com/cuncung/integration/StockConcurrencyTest.java) | 1 | Concurrency IT (SQL Server) | Trừ tồn kho nguyên tử (`UPDATE ... WHERE stock_quantity >= qty`): 5 luồng mua sản phẩm tồn kho `= 2` -> đúng 2 thành công, tồn kho còn `0` | ✅ Pass (1/1) |

**Tổng kết chạy lệnh `mvn test`**:
- **Tests run**: `30`
- **Failures**: `0`
- **Errors**: `0`
- **Skipped**: `0`
- **Status**: `BUILD SUCCESS`

---

## 3. Lệnh chạy kiểm thử lại bất kỳ lúc nào
Trong terminal tại thư mục dự án `2410060219-cun-cung`:
```powershell
mvn test
```
*(Nếu chạy ở shell mới chưa có sẵn biến môi trường trong phiên, đảm bảo đã thiết lập `DB_USERNAME` và `DB_PASSWORD` như Giai đoạn 3).*

