# Báo cáo Kiểm thử Tích hợp Backend (`BE-18`)

- **Dự án**: Cún Cưng – Pet Care & Veterinary Booking System
- **Giai đoạn**: Backend Development (`BE-01` → `BE-18`)
- **Môi trường kiểm thử**: Java 21 · Spring Boot 3.5.16 · JUnit 5 · MockMvc · Microsoft SQL Server (`CunCungDB`)
- **Kết quả tổng quan**: **63/63 tests PASS** (`0 Failures`, `0 Errors`, `0 Skipped`, `BUILD SUCCESS`) — đã cập nhật sau vòng Audit toàn diện (`PHASE 0` → `PHASE 10`).

---

## 1. Kết quả 7 Kịch bản Kiểm thử Tích hợp (`BookingFlowIntegrationTest`)

| Scenario | Tên kịch bản | Phương thức kiểm thử | Kết quả |
|---|---|---|---|
| **Scenario 1** | Đặt lịch khám thành công (Customer login → chọn pet, service, doctor, slot trống → lưu DB & sinh mã `APT-...`) | `scenario1CustomerBooksAvailableSlotSuccessfully` | ✅ PASS |
| **Scenario 2** | Đặt trùng lịch cùng bác sĩ & khung giờ giao nhau → Backend từ chối (`BookingConflictException`) | `scenario2OverlappingDoctorBookingShouldBeRejected` | ✅ PASS |
| **Scenario 3** | Đặt lịch ngoài giờ làm việc của bác sĩ (22:00) → Backend từ chối (`BusinessException`) | `scenario3BookingOutsideWorkingHoursShouldBeRejected` | ✅ PASS |
| **Scenario 4** | Bác sĩ đăng ký nghỉ (`DoctorTimeOff`) → không cho khách đặt trong khoảng nghỉ (`BookingConflictException`) | `scenario4BookingDuringDoctorTimeOffShouldBeRejected` | ✅ PASS |
| **Scenario 5** | Bác sĩ xác nhận & lập `MedicalRecord` → lịch tự động chuyển `COMPLETED` & đồng bộ cân nặng thú cưng | `scenario5DoctorCompletesExamWithMedicalRecord` | ✅ PASS |
| **Scenario 6** | Khách hàng xem chi tiết lịch hẹn & hồ sơ khám của mình (`200`); khách khác truy cập bị chặn `403` | `scenario6CustomerViewsOwnMedicalRecordAndOtherCustomerIsForbidden` | ✅ PASS |
| **Scenario 7** | Phân quyền RBAC (`CUSTOMER`/`DOCTOR` vào `/admin/**` → `403`) & bộ lọc thời gian Admin Dashboard (`BE-17`) | `scenario7RbacAndAdminDashboardDateFilterShouldWork` | ✅ PASS |

> **Lỗi thực tế đã phát hiện & khắc phục nhờ kiểm thử tích hợp**: Trong quá trình chạy **Scenario 4**, phát hiện `DoctorScheduleService#addTimeOff` thiếu gán trường `createdBy` (`NOT NULL` trên bảng `dbo.doctor_time_offs`). Đã bổ sung `timeOff.setCreatedBy(doctor.getUser())` và xác minh PASS 100%.

---

## 2. Thống kê toàn bộ bộ kiểm thử `mvn test` (10 lớp test)

| Lớp kiểm thử | Số test | Kết quả | Phạm vi |
|---|---:|---|---|
| `BookingFlowIntegrationTest` | 14 | ✅ PASS | 7 kịch bản tích hợp (`BE-18`) + State Machine Admin, chặn thú cưng xóa mềm, bảo vệ lịch khi khóa BS, 4 test biên (`Phase 1 & 3`) |
| `SecurityAccessTest` | 23 | ✅ PASS | Đăng nhập/xuất, RBAC 3 role, quyền sở hữu thú cưng (`403`), CRUD ca trực, Modal sửa thú cưng, lịch trực BS, UI/UX (`BE-04..BE-10`, `Phase 0 & 2`) |
| `ConcurrentBookingTest` | 2 | ✅ PASS | Khóa bi quan (`PESSIMISTIC_WRITE`) chống double booking đồng thời (`BE-12`) |
| `StockConcurrencyTest` | 1 | ✅ PASS | Chống tranh chấp tồn kho đồng thời |
| `AppointmentServiceTest` | 5 | ✅ PASS | Unit Test nghiệp vụ đặt/hủy/duyệt lịch hẹn |
| `MedicalRecordServiceTest` | 3 | ✅ PASS | Unit Test nghiệp vụ lập hồ sơ bệnh án (`BE-15`) |
| `OrderServiceTest` | 5 | ✅ PASS | Unit Test nghiệp vụ đơn hàng |
| `PromotionServiceTest` | 6 | ✅ PASS | Unit Test mã khuyến mãi |
| `AdminPetListingControllerTest` | 3 | ✅ PASS | Kiểm thử Controller quản trị |
| `CunCungApplicationTests` | 1 | ✅ PASS | Khởi tạo Spring Context & Hibernate `ddl-auto=validate` (`BE-02`, `BE-03`) |
| **Tổng cộng** | **63** | **✅ 100% PASS** | **0 Failures · 0 Errors · 0 Skipped** |

