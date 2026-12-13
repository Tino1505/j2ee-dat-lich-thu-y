package com.cuncung.identity.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RoleName {
  ROLE_ADMIN("Quản trị viên"),
  ROLE_DOCTOR("Bác sĩ thú y"),
  ROLE_CUSTOMER("Khách hàng");

  private final String displayName;
}
