package com.cuncung.customer.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PetGender {
  MALE("Đực"),
  FEMALE("Cái"),
  UNKNOWN("Chưa rõ");

  private final String displayName;
}
