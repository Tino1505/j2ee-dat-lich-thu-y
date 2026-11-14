package com.cuncung.dto.request;

import com.cuncung.entity.enums.PetGender;
import com.cuncung.entity.enums.Species;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * DTO thêm / cập nhật thú cưng của Khách hàng (BR-PET-01, BR-PET-02).
 */
@Getter
@Setter
@NoArgsConstructor
public class PetRequest {

    @NotBlank(message = "Vui lòng nhập tên thú cưng")
    @Size(max = 50, message = "Tên thú cưng tối đa 50 ký tự")
    private String name;

    @NotNull(message = "Vui lòng chọn loài thú cưng")
    private Species species;

    @Size(max = 100, message = "Giống tối đa 100 ký tự")
    private String breed;

    @NotNull(message = "Vui lòng chọn giới tính thú cưng")
    private PetGender gender;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    @DecimalMin(value = "0.1", message = "Cân nặng phải lớn hơn 0")
    private BigDecimal weightKg;

    @Size(max = 50, message = "Màu lông tối đa 50 ký tự")
    private String color;

    private boolean neutered;

    @Size(max = 500, message = "Ghi chú sức khỏe tối đa 500 ký tự")
    private String notes;
}

