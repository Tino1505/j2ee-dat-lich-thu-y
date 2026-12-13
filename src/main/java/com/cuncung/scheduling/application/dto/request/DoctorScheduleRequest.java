package com.cuncung.scheduling.application.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
@NoArgsConstructor
public class DoctorScheduleRequest {

  @NotNull(message = "Vui lòng chọn thứ trong tuần.")
  @Min(value = 1, message = "Thứ trong tuần không hợp lệ (1-7).")
  @Max(value = 7, message = "Thứ trong tuần không hợp lệ (1-7).")
  private Integer dayOfWeek;

  @NotNull(message = "Vui lòng chọn giờ bắt đầu ca.")
  @DateTimeFormat(pattern = "HH:mm")
  private LocalTime startTime;

  @NotNull(message = "Vui lòng chọn giờ kết thúc ca.")
  @DateTimeFormat(pattern = "HH:mm")
  private LocalTime endTime;
}
