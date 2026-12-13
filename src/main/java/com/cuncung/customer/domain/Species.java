package com.cuncung.customer.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Species {
  DOG("Chó"),
  CAT("Mèo"),
  BIRD("Chim cảnh"),
  RABBIT("Thỏ"),
  HAMSTER("Hamster"),
  OTHER("Khác");

  private final String displayName;
}
