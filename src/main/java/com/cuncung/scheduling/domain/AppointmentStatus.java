package com.cuncung.scheduling.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AppointmentStatus {
  PENDING("Chờ xác nhận"),
  CONFIRMED("Đã xác nhận"),
  CHECKED_IN("Đã tiếp nhận"),
  IN_PROGRESS("Đang thực hiện"),
  COMPLETED("Đã hoàn thành"),
  CANCELLED("Đã hủy"),
  NO_SHOW("Khách không đến");

  private final String displayName;
}
