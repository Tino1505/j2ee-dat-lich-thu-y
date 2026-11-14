package com.cuncung.dto.request;

import com.cuncung.validation.PhoneNumber;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO cập nhật hồ sơ chuyên môn của Bác sĩ thú y (/doctor/profile).
 */
@Getter
@Setter
@NoArgsConstructor
public class DoctorProfileUpdateRequest {

    @NotBlank(message = "Vui lòng nhập họ và tên bác sĩ.")
    @Size(max = 100, message = "Họ và tên tối đa 100 ký tự.")
    private String fullName;

    @NotBlank(message = "Vui lòng nhập số điện thoại liên hệ.")
    @PhoneNumber
    private String phone;

    @NotBlank(message = "Vui lòng nhập chuyên khoa.")
    @Size(max = 100, message = "Chuyên khoa tối đa 100 ký tự.")
    private String specialization;

    @NotNull(message = "Vui lòng nhập số năm kinh nghiệm.")
    @Min(value = 0, message = "Số năm kinh nghiệm không được âm.")
    @Max(value = 60, message = "Số năm kinh nghiệm tối đa 60 năm.")
    private Integer yearsOfExperience;

    @Size(max = 1000, message = "Giới thiệu chuyên môn tối đa 1000 ký tự.")
    private String bio;

    private boolean acceptingAppointments = true;
}

