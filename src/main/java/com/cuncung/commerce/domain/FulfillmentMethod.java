package com.cuncung.commerce.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FulfillmentMethod {
  DELIVERY("Giao hàng tận nơi"),
  IN_STORE("Hẹn đến shop nhận");

  private final String displayName;
}
