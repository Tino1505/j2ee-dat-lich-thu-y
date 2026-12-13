package com.cuncung.scheduling.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ServiceType {
  VET_EXAM("Khám bệnh thú y"),
  GROOMING("Dịch vụ tắm, cắt tỉa & spa");

  private final String displayName;
}
