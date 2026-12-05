package com.cuncung.dto.response;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * DTO JSON trả về danh sách khung giờ trống theo Dịch vụ, Bác sĩ & Ngày hẹn.
 * Dùng cho AJAX tải khung giờ mượt mà không reload trang trên /customer/booking.
 */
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
