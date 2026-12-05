package com.cuncung.dto.response;

import com.cuncung.entity.Appointment;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO JSON tóm tắt Lịch hẹn khám trả về từ RESTful API (/api/v1/appointments).
 */
public record AppointmentSummaryResponse(
        Long id,
        String code,
        String status,
        String statusLabel,
        Long petId,
        String petName,
        Long serviceId,
        String serviceName,
        Long doctorId,
        String doctorName,
        String resourceName,
        LocalDateTime startAt,
        LocalDateTime endAt,
        BigDecimal price,
        String customerNote,
        String cancelReason) {

    public static AppointmentSummaryResponse from(Appointment apt) {
        return new AppointmentSummaryResponse(
                apt.getId(),
                apt.getCode(),
                apt.getStatus().name(),
                apt.getStatus().getDisplayName(),
                apt.getPet() != null ? apt.getPet().getId() : null,
                apt.getPet() != null ? apt.getPet().getName() : null,
                apt.getService() != null ? apt.getService().getId() : null,
                apt.getService() != null ? apt.getService().getName() : null,
                apt.getDoctor() != null ? apt.getDoctor().getId() : null,
                apt.getDoctor() != null && apt.getDoctor().getUser() != null
                        ? apt.getDoctor().getUser().getFullName() : null,
                apt.getResource() != null ? apt.getResource().getName() : null,
                apt.getStartAt(),
                apt.getEndAt(),
                apt.getPrice(),
                apt.getCustomerNote(),
                apt.getCancelReason());
    }
}
