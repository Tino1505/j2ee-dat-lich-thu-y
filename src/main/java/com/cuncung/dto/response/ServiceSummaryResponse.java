package com.cuncung.dto.response;

import com.cuncung.entity.ServiceItem;
import java.math.BigDecimal;

/**
 * DTO JSON tóm tắt Dịch vụ (Khám bệnh / Spa Grooming) cho RESTful API.
 */
public record ServiceSummaryResponse(
        Long id,
        String code,
        String name,
        String serviceType,
        String serviceTypeLabel,
        int durationMinutes,
        BigDecimal price,
        String description,
        String imageUrl,
        String resourceName,
        Integer resourceCapacity) {

    public static ServiceSummaryResponse from(ServiceItem s) {
        return new ServiceSummaryResponse(
                s.getId(),
                s.getCode(),
                s.getName(),
                s.getServiceType().name(),
                s.getServiceType().getDisplayName(),
                s.getDurationMinutes(),
                s.getPrice(),
                s.getDescription(),
                s.getImageUrl(),
                s.getResource() != null ? s.getResource().getName() : null,
                s.getResource() != null ? s.getResource().getCapacity() : null);
    }
}
