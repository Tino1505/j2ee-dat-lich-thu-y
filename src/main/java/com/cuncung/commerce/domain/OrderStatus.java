package com.cuncung.commerce.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderStatus {
  PENDING("Chờ xác nhận"),
  CONFIRMED("Đã xác nhận"),
  SHIPPING("Đang giao hàng"),
  DELIVERED("Đã giao hàng"),
  COMPLETED("Đã nhận tại shop"),
  CANCELLED("Đã hủy");

  private final String displayName;
}
