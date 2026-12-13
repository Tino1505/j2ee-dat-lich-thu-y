package com.cuncung.customer.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Gender {
  MALE("Nam"),
  FEMALE("Nữ"),
  OTHER("Khác");

  private final String displayName;
}
