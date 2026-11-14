package com.cuncung.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * DTO nhận thông tin đặt lịch hẹn Đến shop (Khám bệnh VET_EXAM hoặc Dịch vụ GROOMING).
 */
@Getter
@Setter
@NoArgsConstructor
public class BookingRequest {

    @NotNull(message = "Vui lòng chọn thú cưng")
    private Long petId;

    @NotNull(message = "Vui lòng chọn dịch vụ")
    private Long serviceId;

    /** Bắt buộc khi dịch vụ là Khám bệnh thú y (VET_EXAM); để trống khi là GROOMING. */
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

