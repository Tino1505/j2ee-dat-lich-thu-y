package com.cuncung.scheduling.application.dto.response;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record SlotAvailabilityResponse(
    ServiceSummaryResponse service,
    DoctorSummaryResponse doctor,
    LocalDate bookingDate,
    long availableCount,
    List<SlotItem> slots) {

  private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

  public record SlotItem(
      String startTime,
      String endTime,
      boolean available,
      int remainingCapacity,
      String state,
      String reason) {

    public static SlotItem from(TimeSlotView view) {
      String reason = view.reason() != null ? view.reason() : "";
      String state;
      if (view.available()) {
        state = "AVAILABLE";
      } else if (reason.contains("Đã có lịch") || reason.contains("Đã kín")) {
        state = "BOOKED";
      } else {
        state = "UNAVAILABLE";
      }
      return new SlotItem(
          view.startTime().format(HH_MM),
          view.endTime().format(HH_MM),
          view.available(),
          view.remainingCapacity(),
          state,
          reason);
    }
  }
}
