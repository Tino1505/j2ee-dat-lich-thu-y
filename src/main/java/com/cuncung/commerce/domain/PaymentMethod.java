package com.cuncung.commerce.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PaymentMethod {
  COD("Thanh toán khi nhận hàng (COD)"),
  PAY_AT_STORE("Thanh toán tại cửa hàng");

  private final String displayName;
}
