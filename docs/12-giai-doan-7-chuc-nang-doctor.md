# GIAI ĐOẠN 7: XÂY DỰNG CHỨC NĂNG BÁC SĨ THÚ Y (DOCTOR)

## 1. Mục tiêu Giai đoạn 7
Hoàn thiện toàn bộ phân hệ dành cho **Bác sĩ thú y (`ROLE_DOCTOR`)** tại đường dẫn `/doctor/**`:
1. **Trang Tổng quan Bác sĩ (`/doctor/dashboard`)**:
   - Thống kê nhanh số ca khám trong ngày hôm nay, số lịch đang chờ xác nhận (`PENDING`), đã xác nhận (`CONFIRMED`), và tổng số hồ sơ bệnh án đã lập.
   - Bảng danh sách lịch khám được phân công gần đây kèm nút đi nhanh tới trang chi tiết ca khám.
2. **Ca trực cố định & Đăng ký nghỉ phép (`/doctor/schedule`)**:
   - Xem bảng ca trực cố định hàng tuần (`doctor_schedules`).
   - Đăng ký khoảng thời gian nghỉ phép / bận công tác (`doctor_time_offs`): kiểm tra không trùng với lịch hẹn `PENDING`/`CONFIRMED` hiện có của bác sĩ, tự động khóa các khung giờ 30 phút tương ứng trên hệ thống đặt lịch.
   - Nút bật/tắt nhanh trạng thái tiếp nhận lịch hẹn mới (`acceptingAppointments`).
3. **Quản lý Lịch khám được phân công & Lập Hồ sơ bệnh án (`/doctor/appointments`, `/doctor/appointments/{id}`)**:
   - Lọc lịch khám theo trạng thái (`PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED`, `NO_SHOW`) và theo ngày khám.
   - Duyệt xác nhận lịch khám (`PENDING -> CONFIRMED`), đánh dấu khách vắng mặt (`CONFIRMED -> NO_SHOW`), hoặc hủy lịch kèm lý do.
   - Xem thông tin chi tiết thú cưng và toàn bộ **tiền sử bệnh án** trước đây của thú cưng đó ngay trên màn hình khám.
   - **Lập hoặc cập nhật Hồ sơ bệnh án (`MedicalRecord`)**: nhập cân nặng, thân nhiệt, triệu chứng lâm sàng, chẩn đoán, phác đồ điều trị/đơn thuốc, lời dặn chủ nuôi và ngày hẹn tái khám (`BR-MR-01` .. `BR-MR-04`). Tự động đồng bộ cân nặng mới nhất vào hồ sơ thú cưng và chuyển lịch khám sang trạng thái `COMPLETED`.
4. **Đặt lịch khám giúp khách gọi điện thoại (`/doctor/bookings/new` – `BR-APT-20`)**:
   - Tìm kiếm khách hàng theo số điện thoại, họ tên hoặc email.
   - Hỗ trợ **thêm nhanh hồ sơ thú cưng mới** ngay trên màn hình nếu khách gọi điện có thú cưng lần đầu đến khám.
   - Chọn dịch vụ khám (`VET_EXAM`), ngày khám và khung giờ 30 phút còn trống trong ca trực của bác sĩ; lưu thẳng lịch hẹn ở trạng thái **Đã xác nhận (`CONFIRMED`)**.
5. **Tra cứu Lịch sử bệnh án (`/doctor/history`) & Hồ sơ chuyên môn (`/doctor/profile`)**:
   - Tìm kiếm lại các bệnh án đã lập theo mã `MR-`, tên thú cưng, SĐT khách hàng hoặc chẩn đoán.
   - Cập nhật thông tin chuyên khoa, số năm kinh nghiệm, giới thiệu chuyên môn (`bio`) và đổi mật khẩu tài khoản bác sĩ.

---

## 2. Danh sách các file đã tạo / cập nhật ở Giai đoạn 7

### 2.1. DTO & Service (`dto/request/`, `service/`)
- [MedicalRecordRequest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/dto/request/MedicalRecordRequest.java)
- [DoctorProfileUpdateRequest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/dto/request/DoctorProfileUpdateRequest.java)
- [TimeOffRequest.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/dto/request/TimeOffRequest.java)
- [AppointmentService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/AppointmentService.java) (bổ sung `confirmByDoctor`, `markNoShowByDoctor`, `cancelByDoctor`, `requireDoctorAppointment`)
- [MedicalRecordService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/MedicalRecordService.java)
- [DoctorScheduleService.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/service/DoctorScheduleService.java)

### 2.2. Controller (`controller/doctor/`)
- [DoctorDashboardController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/doctor/DoctorDashboardController.java)
- [DoctorScheduleController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/doctor/DoctorScheduleController.java)
- [DoctorAppointmentController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/doctor/DoctorAppointmentController.java)
- [DoctorBookingController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/doctor/DoctorBookingController.java)
- [MedicalRecordController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/doctor/MedicalRecordController.java)
- [DoctorProfileController.java](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/java/com/cuncung/controller/doctor/DoctorProfileController.java)

### 2.3. Giao diện Thymeleaf (`templates/doctor/`)
- [dashboard.html](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/resources/templates/doctor/dashboard.html)
- [schedule.html](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/resources/templates/doctor/schedule.html)
- [appointments.html](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/resources/templates/doctor/appointments.html)
- [appointment-detail.html](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/resources/templates/doctor/appointment-detail.html)
- [phone-booking.html](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/resources/templates/doctor/phone-booking.html)
- [history.html](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/resources/templates/doctor/history.html)
- [profile.html](file:///c:/Users/Admin/Documents/2.%20HUTECH/spring-e2e/2410060219-cun-cung/src/main/resources/templates/doctor/profile.html)

---

## 3. Hướng dẫn kiểm tra Giai đoạn 7
1. Đăng nhập tại `http://localhost:8080/login` bằng tài khoản Bác sĩ mẫu:
   - **BS. Nguyễn Quang Minh**: `bs.minh@cuncung.vn` / `Test@123`
   - Hoặc **BS. Trần Thu Lan**: `bs.lan@cuncung.vn` / `Test@123`
2. Trải nghiệm các chức năng trên thanh menu bên trái của Cổng Bác Sĩ:
   - **Tổng quan hôm nay** (`/doctor/dashboard`)
   - **Ca trực & Ngày nghỉ** (`/doctor/schedule`)
   - **Lịch khám phân công** (`/doctor/appointments`) -> bấm **Khám / Hồ sơ** để lập bệnh án
   - **Đặt lịch giúp khách** (`/doctor/bookings/new`)
   - **Lịch sử bệnh án** (`/doctor/history`)
   - **Hồ sơ chuyên môn** (`/doctor/profile`)

