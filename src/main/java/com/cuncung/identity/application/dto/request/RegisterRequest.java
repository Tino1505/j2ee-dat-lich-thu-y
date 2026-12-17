package com.cuncung.identity.application.dto.request;

import com.cuncung.customer.domain.Gender;
import com.cuncung.identity.application.validation.PasswordMatches;
import com.cuncung.identity.application.validation.PhoneNumber;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
@NoArgsConstructor
@PasswordMatches
public class RegisterRequest {

  @NotBlank(message = "Vui lòng nhập họ và tên")
  @Size(max = 100, message = "Họ và tên tối đa 100 ký tự")
  private String fullName;

  @NotNull(message = "Vui lòng chọn giới tính")
  private Gender gender;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  @Past(message = "Ngày sinh phải nhỏ hơn ngày hiện tại")
  private LocalDate dateOfBirth;

  @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
  private String address;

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
