package com.cuncung.commerce.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProductType {
  GOODS("Hàng hóa & Phụ kiện"),
  PET("Thú cưng đang bán");

  private final String displayName;
}
