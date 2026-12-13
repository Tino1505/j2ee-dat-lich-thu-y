package com.cuncung.commerce.application;

import com.cuncung.commerce.domain.FulfillmentMethod;
import com.cuncung.platform.infrastructure.config.AppProperties;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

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
