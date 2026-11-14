# 10. GIAI ĐOẠN 5 – ĐĂNG NHẬP, ĐĂNG KÝ, PHÂN QUYỀN 3 ROLE & XÁC THỰC OTP

> Mục tiêu: Tích hợp **Spring Security 6** + **BCrypt**, phân quyền URL theo 3 vai trò (`ROLE_ADMIN`, `ROLE_DOCTOR`, `ROLE_CUSTOMER`), xây dựng chức năng đăng ký tài khoản khách hàng (`BR-ACC-07`), đăng nhập tự động điều hướng theo vai trò, và xác thực số điện thoại bằng mã OTP 6 chữ số (`BR-ACC-03` → `BR-ACC-06`).

---

## 1. CÁC THÀNH PHẦN ĐÃ XÂY DỰNG TRONG GIAI ĐOẠN 5

### 1.1. Tầng bảo mật (`src/main/java/com/cuncung/security/`)
- [`CustomUserDetails.java`](../src/main/java/com/cuncung/security/CustomUserDetails.java): Bọc đối tượng `User` thành `UserDetails` của Spring Security, cung cấp `getDisplayName()` và `SimpleGrantedAuthority(roleName)`.
- [`CustomUserDetailsService.java`](../src/main/java/com/cuncung/security/CustomUserDetailsService.java): Tải tài khoản từ bảng `users` theo email (`findByEmailIgnoreCase`).
- [`RoleBasedSuccessHandler.java`](../src/main/java/com/cuncung/security/RoleBasedSuccessHandler.java): Sau khi đăng nhập thành công, cập nhật `last_login_at` và tự động điều hướng:
  - `ROLE_ADMIN` → `/admin/dashboard`
  - `ROLE_DOCTOR` → `/doctor/dashboard`
  - `ROLE_CUSTOMER` → `/` (hoặc trang đang truy cập dở trước khi đăng nhập)
- [`CurrentUser.java`](../src/main/java/com/cuncung/security/CurrentUser.java): Tiện ích lấy thông tin người dùng hiện tại từ `SecurityContextHolder`.
- [`SecurityConfig.java`](../src/main/java/com/cuncung/security/SecurityConfig.java): Cấu hình `BCryptPasswordEncoder(10)` và `SecurityFilterChain`:
  - `/admin/**` → `hasRole("ADMIN")`
  - `/doctor/**` → `hasRole("DOCTOR")`
  - `/customer/**`, `/account/**`, `/cart/**`, `/checkout/**` → `hasRole("CUSTOMER")`

### 1.2. Đăng ký Khách hàng & Kiểm tra dữ liệu (`validation/`, `dto/request/`, `service/`)
- [`PhoneNumber.java`](../src/main/java/com/cuncung/validation/PhoneNumber.java) & [`PhoneNumberValidator.java`](../src/main/java/com/cuncung/validation/PhoneNumberValidator.java): Kiểm tra SĐT di động Việt Nam 10 chữ số (`^0[35789][0-9]{8}$`).
- [`PasswordMatches.java`](../src/main/java/com/cuncung/validation/PasswordMatches.java) & [`PasswordMatchesValidator.java`](../src/main/java/com/cuncung/validation/PasswordMatchesValidator.java): Kiểm tra mật khẩu và xác nhận mật khẩu khớp nhau.
- [`RegisterRequest.java`](../src/main/java/com/cuncung/dto/request/RegisterRequest.java) & [`AuthService.java`](../src/main/java/com/cuncung/service/AuthService.java): Tạo tài khoản `ROLE_CUSTOMER`, khởi tạo `CustomerProfile` và `Cart` 1-1, mã hóa mật khẩu bằng BCrypt và chuyển về `/login?registered=true`.

### 1.3. Xác thực Số điện thoại bằng mã OTP 6 số
- [`SmsSender.java`](../src/main/java/com/cuncung/service/sms/SmsSender.java) & [`LogSmsSender.java`](../src/main/java/com/cuncung/service/sms/LogSmsSender.java): In mã OTP 6 số ra Console và hiển thị hộp gợi ý `[Chế độ Demo]` trên trang `/account/verify-phone`.
- [`PhoneVerificationService.java`](../src/main/java/com/cuncung/service/PhoneVerificationService.java):
  - Sinh OTP 6 chữ số ngẫu nhiên (`SecureRandom`), lưu bản băm BCrypt vào `phone_verification_codes`.
  - Hạn sử dụng **5 phút**, tối đa **5 lần nhập sai**, thời gian chờ gửi lại **60 giây**.

---

## 2. CHECKLIST HOÀN THÀNH GIAI ĐOẠN 5

- [x] Tích hợp `spring-boot-starter-security` và `thymeleaf-extras-springsecurity6`
- [x] Đăng nhập thành công 3 vai trò (`admin@cuncung.vn`, `bs.minh@cuncung.vn`, `khach1@cuncung.vn`) với mật khẩu `Test@123`
- [x] Tự động chuyển hướng đúng khu vực theo vai trò (`RoleBasedSuccessHandler`)
- [x] Chặn quyền truy cập trái phép (`ROLE_CUSTOMER` vào `/admin/dashboard` nhận trang `403`)
- [x] Đăng ký tài khoản khách hàng mới tại `/register`
- [x] Gửi và xác nhận mã OTP 6 chữ số tại `/account/verify-phone`
- [x] Kiểm thử tự động `SecurityAccessTest` chạy xanh (`mvn test`)

