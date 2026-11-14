package com.cuncung.dto.request;

import com.cuncung.validation.PasswordMatches;
import com.cuncung.validation.PhoneNumber;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO nhận dữ liệu form đăng ký tài khoản Khách hàng (BR-ACC-07):
 * Chỉ yêu cầu Email, Số điện thoại, Mật khẩu và Xác nhận mật khẩu.
 * Họ tên khách hàng có thể cập nhật bổ sung sau trong trang Hồ sơ cá nhân.
 */
@Getter
@Setter
@NoArgsConstructor
@PasswordMatches
public class RegisterRequest {

    @NotBlank(message = "Vui lòng nhập địa chỉ email")
    @Email(message = "Địa chỉ email không đúng định dạng")
    @Size(max = 150, message = "Email tối đa 150 ký tự")
    private String email;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @PhoneNumber
    private String phone;

    @NotBlank(message = "Vui lòng nhập mật khẩu")
    @Size(min = 6, max = 50, message = "Mật khẩu phải từ 6 đến 50 ký tự")
    private String password;

    @NotBlank(message = "Vui lòng nhập lại mật khẩu xác nhận")
    private String confirmPassword;
}

