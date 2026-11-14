package com.cuncung.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * DTO lập hoặc cập nhật Hồ sơ bệnh án (MedicalRecord) cho lịch khám VET_EXAM.
 */
@Getter
@Setter
@NoArgsConstructor
public class MedicalRecordRequest {

    @DecimalMin(value = "0.1", message = "Cân nặng phải từ 0.1 kg trở lên.")
    @DecimalMax(value = "120.0", message = "Cân nặng không vượt quá 120 kg.")
    private BigDecimal weightKg;

    @DecimalMin(value = "35.0", message = "Nhiệt độ cơ thể hợp lệ từ 35.0 °C.")
    @DecimalMax(value = "43.0", message = "Nhiệt độ cơ thể hợp lệ tối đa 43.0 °C.")
    private BigDecimal temperatureC;

    @NotBlank(message = "Vui lòng nhập triệu chứng lâm sàng.")
    @Size(max = 1000, message = "Triệu chứng tối đa 1000 ký tự.")
    private String symptoms;

    @NotBlank(message = "Vui lòng nhập chẩn đoán của bác sĩ.")
    @Size(max = 1000, message = "Chẩn đoán tối đa 1000 ký tự.")
    private String diagnosis;

    @Size(max = 2000, message = "Phác đồ điều trị / đơn thuốc tối đa 2000 ký tự.")
    private String treatment;

    @Size(max = 1000, message = "Ghi chú dặn dò chủ nuôi tối đa 1000 ký tự.")
    private String notes;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate followUpDate;
}

