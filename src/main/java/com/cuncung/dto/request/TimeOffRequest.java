package com.cuncung.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * DTO đăng ký khoảng thời gian nghỉ phép / bận đột xuất của Bác sĩ (doctor_time_offs).
 */
@Getter
@Setter
@NoArgsConstructor
public class TimeOffRequest {

    @NotNull(message = "Vui lòng chọn thời điểm bắt đầu nghỉ.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startAt;

    @NotNull(message = "Vui lòng chọn thời điểm kết thúc nghỉ.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endAt;

    @NotBlank(message = "Vui lòng nhập lý do nghỉ / bận công tác.")
    @Size(max = 255, message = "Lý do tối đa 255 ký tự.")
    private String reason;
}

