package com.cuncung.dto.request;

import com.cuncung.entity.enums.Species;
import com.cuncung.validation.PhoneNumber;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * DTO nhận thông tin đặt lịch hẹn từ Khách vãng lai (chưa đăng nhập - Guest Booking).
 */
@Getter
@Setter
@NoArgsConstructor
public class GuestBookingRequest {

    @NotNull(message = "Vui lòng chọn dịch vụ")
    private Long serviceId;

    /** Bắt buộc khi dịch vụ là Khám bệnh thú y (VET_EXAM); để trống khi là GROOMING. */
    private Long doctorId;

    @NotNull(message = "Vui lòng chọn ngày hẹn")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate bookingDate;

    @NotNull(message = "Vui lòng chọn khung giờ")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @NotBlank(message = "Vui lòng nhập họ tên chủ nuôi")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String guestFullName;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @PhoneNumber(message = "Số điện thoại Việt Nam phải gồm 10 chữ số, bắt đầu bằng 0")
    private String guestPhone;

    @NotBlank(message = "Vui lòng nhập email")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 150, message = "Email tối đa 150 ký tự")
    private String guestEmail;

    @NotBlank(message = "Vui lòng nhập tên thú cưng")
    @Size(max = 50, message = "Tên thú cưng tối đa 50 ký tự")
    private String petName;

    @NotNull(message = "Vui lòng chọn loài thú cưng")
    private Species petSpecies;

    @Size(max = 100, message = "Giống thú cưng tối đa 100 ký tự")
    private String petBreed;

    @DecimalMin(value = "0.1", message = "Cân nặng tối thiểu 0.1 kg")
    @DecimalMax(value = "150.0", message = "Cân nặng tối đa 150 kg")
    private BigDecimal petWeightKg;

    @Size(max = 300, message = "Danh sách thú cưng đi cùng tối đa 300 ký tự")
    private String extraPetNames;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
    private String customerNote;
}
