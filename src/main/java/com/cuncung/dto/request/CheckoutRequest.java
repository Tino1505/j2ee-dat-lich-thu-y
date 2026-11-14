package com.cuncung.dto.request;

import com.cuncung.entity.enums.FulfillmentMethod;
import com.cuncung.validation.PhoneNumber;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * DTO nhận thông tin đặt hàng (Checkout) với 2 hình thức:
 * - DELIVERY : Giao hàng tận nơi (COD, bắt buộc nhập shippingAddress)
 * - IN_STORE : Hẹn đến shop nhận và thanh toán tại quầy (bắt buộc chọn pickupAt)
 */
@Getter
@Setter
@NoArgsConstructor
public class CheckoutRequest {

    @NotBlank(message = "Vui lòng nhập họ tên người nhận")
    @Size(max = 100, message = "Họ tên người nhận tối đa 100 ký tự")
    private String receiverName;

    @NotBlank(message = "Vui lòng nhập số điện thoại người nhận")
    @PhoneNumber
    private String receiverPhone;

    @NotNull(message = "Vui lòng chọn hình thức nhận hàng")
    private FulfillmentMethod fulfillmentMethod = FulfillmentMethod.DELIVERY;

    @Size(max = 255, message = "Địa chỉ giao hàng tối đa 255 ký tự")
    private String shippingAddress;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime pickupAt;

    @Size(max = 30, message = "Mã khuyến mãi tối đa 30 ký tự")
    private String promotionCode;

    @Size(max = 500, message = "Ghi chú đơn hàng tối đa 500 ký tự")
    private String note;
}

