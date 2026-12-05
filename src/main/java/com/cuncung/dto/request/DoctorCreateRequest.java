package com.cuncung.dto.request;

import com.cuncung.validation.PhoneNumber;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO nhận dữ liệu tạo mới Bác sĩ thú y từ trang Quản trị (/admin/doctors).
 */
@Getter
@Setter
public class DoctorCreateRequest {

    @NotBlank(message = "Họ và tên bác sĩ không được để trống.")
    @Size(min = 2, max = 100, message = "Họ và tên bác sĩ phải từ 2 đến 100 ký tự.")
    private String fullName;

    @NotBlank(message = "Email đăng nhập không được để trống.")
    @Email(message = "Email đăng nhập không đúng định dạng.")
    @Size(max = 150, message = "Email không được vượt quá 150 ký tự.")
    private String email;

    @NotBlank(message = "Số điện thoại không được để trống.")
    @PhoneNumber
    private String phone;

    @NotBlank(message = "Mật khẩu khởi tạo không được để trống.")
    @Size(min = 6, max = 100, message = "Mật khẩu khởi tạo phải có ít nhất 6 ký tự.")
    private String password = "Test@123";

    @NotBlank(message = "Chuyên khoa không được để trống.")
    @Size(max = 150, message = "Chuyên khoa không được vượt quá 150 ký tự.")
    private String specialization;

    @NotBlank(message = "Số chứng chỉ hành nghề không được để trống.")
    @Size(max = 80, message = "Số chứng chỉ hành nghề không được vượt quá 80 ký tự.")
    private String licenseNumber;

    @NotNull(message = "Số năm kinh nghiệm không được để trống.")
    @Min(value = 0, message = "Số năm kinh nghiệm phải từ 0 trở lên.")
    @Max(value = 50, message = "Số năm kinh nghiệm tối đa là 50 năm.")
    private Integer yearsOfExperience = 5;

    @Size(max = 1000, message = "Giới thiệu chuyên môn không được vượt quá 1000 ký tự.")
    private String bio;
}
