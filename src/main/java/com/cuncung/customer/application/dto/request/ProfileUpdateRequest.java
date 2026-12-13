package com.cuncung.customer.application.dto.request;

import com.cuncung.customer.domain.Gender;
import com.cuncung.identity.application.validation.PhoneNumber;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
@NoArgsConstructor
public class ProfileUpdateRequest {

  @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
  private String fullName;

  @NotBlank(message = "Số điện thoại không được để trống")
  @PhoneNumber
  private String phone;

  private Gender gender;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate dateOfBirth;

  @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
  private String address;
}
