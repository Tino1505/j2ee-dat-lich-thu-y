package com.cuncung.commerce.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DiscountType {
  PERCENT("Giảm theo %"),
  FIXED("Giảm số tiền cố định");

  private final String displayName;
}
