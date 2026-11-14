package com.cuncung.dto.response;

import java.time.LocalTime;

/**
 * DTO hiển thị trạng thái một khung giờ đặt lịch hẹn (bước 30 phút).
 *
 * @param startTime         giờ bắt đầu (VD: 09:00)
 * @param endTime           giờ kết thúc dự kiến (= startTime + durationMinutes)
 * @param available         còn trống để đặt hay không
 * @param remainingCapacity số chỗ còn trống (1 với bác sĩ, 1..capacity với khu Grooming)
 * @param reason            lý do nếu không khả dụng (Đã kín lịch / Bác sĩ nghỉ / Quá giờ...)
 */
public record TimeSlotView(
        LocalTime startTime,
        LocalTime endTime,
        boolean available,
        int remainingCapacity,
        String reason) {
}

