package com.cuncung.service;

import com.cuncung.config.AppProperties;
import com.cuncung.entity.enums.FulfillmentMethod;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Tiện ích tính phí giao hàng (BR-ORD-14):
 * - IN_STORE (Đến shop nhận): miễn phí vận chuyển (0 đ).
 * - DELIVERY (Giao tận nơi) : phí cố định 30.000 đ ở bản MVP (đọc từ app.shipping.flat-fee),
 *   tách riêng hàm để sau này mở rộng tính phí theo số km.
 */
@Component
@RequiredArgsConstructor
public class ShippingFeeCalculator {

    private final AppProperties appProperties;

    public BigDecimal calculateShippingFee(FulfillmentMethod method, String shippingAddress) {
        if (method == FulfillmentMethod.IN_STORE) {
            return BigDecimal.ZERO;
        }
        return appProperties.getShipping().getFlatFee();
    }
}

