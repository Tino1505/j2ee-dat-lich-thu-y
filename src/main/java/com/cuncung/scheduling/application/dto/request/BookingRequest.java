package com.cuncung.scheduling.application.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
@NoArgsConstructor
public class BookingRequest {

  @NotNull(message = "Vui lòng chọn thú cưng")
  private Long petId;

  @NotNull(message = "Vui lòng chọn dịch vụ")
  private Long serviceId;

  private Long doctorId;

  @NotNull(message = "Vui lòng chọn ngày hẹn")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate bookingDate;

  @NotNull(message = "Vui lòng chọn giờ bắt đầu")
  @DateTimeFormat(pattern = "HH:mm")
  private LocalTime startTime;

  @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
  private String customerNote;
}
