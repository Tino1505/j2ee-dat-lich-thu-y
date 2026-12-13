package com.cuncung.scheduling.application;

import com.cuncung.billing.domain.*;
import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.domain.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.domain.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.domain.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.domain.*;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.domain.*;
import com.cuncung.platform.error.*;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.platform.presentation.error.*;
import com.cuncung.scheduling.domain.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ServiceCatalogManagementService {
  private final ServiceItemRepository services;
  private final ServiceResourceRepository resources;
  private final AppointmentRepository appointments;
  private final ResourceCapacityPolicy capacityPolicy;
  private final Clock clock;
  private final AuditService audit;

  @Transactional
  public void create(
      String code,
      String name,
      ServiceType type,
      BigDecimal price,
      Integer duration,
      String description,
      String image) {
    if (code == null
        || !code.matches("[A-Za-z0-9_-]{1,30}")
        || name == null
        || name.isBlank()
        || name.length() > 100
        || price == null
        || price.signum() < 0
        || duration == null
        || duration <= 0
        || duration > 600
        || duration % 30 != 0)
      throw new BusinessException(
          "Kiểm tra mã, tên, giá và thời lượng dịch vụ. Thời lượng từ 30 đến 600 phút, theo bước 30 phút.");
    if (services.existsByCodeIgnoreCase(code))
      throw new BusinessException("Mã dịch vụ đã tồn tại.");
    if (image != null
        && !image.isBlank()
        && !image.startsWith("/images/")
        && !image.startsWith("/uploads/"))
      throw new BusinessException("Chọn ảnh đã lưu trong hệ thống.");
    ServiceItem service = new ServiceItem();
    service.setCode(code.toUpperCase(java.util.Locale.ROOT));
    service.setName(name.trim());
    service.setServiceType(type);
    service.setPrice(price);
    service.setDurationMinutes(duration);
    service.setDescription(description);
    service.setImageUrl(image);
    if (type == ServiceType.GROOMING)
      service.setResource(
          resources.findAll().stream()
              .filter(ServiceResource::isActive)
              .findFirst()
              .orElseThrow(() -> new BusinessException("Chưa có khu Spa hoạt động.")));
    services.save(service);
    audit.record("SERVICE_CREATED", "ServiceItem", service.getId(), code);
  }

  @Transactional
  public void toggle(Long id) {
    var service = services.findById(id).orElseThrow();
    service.setActive(!service.isActive());
    audit.record("SERVICE_STATUS_CHANGED", "ServiceItem", id, null);
  }

  @Transactional
  public void resource(Long id, Integer capacity, LocalTime open, LocalTime close) {
    if (capacity == null
        || capacity < 1
        || capacity > 100
        || open == null
        || close == null
        || !close.isAfter(open)
        || open.getMinute() % 30 != 0
        || close.getMinute() % 30 != 0)
      throw new BusinessException("Kiểm tra số chỗ và giờ hoạt động theo bước 30 phút.");
    var resource = resources.findByIdForUpdate(id).orElseThrow();
    var now = LocalDateTime.now(clock);
    var active =
        appointments.findActiveByResourceAndRange(
            id, now, now.plusDays(31), AvailabilityService.ACTIVE_APPOINTMENT_STATUSES);
    if (active.stream()
        .anyMatch(
            a ->
                a.getStartAt().toLocalTime().isBefore(open)
                    || a.getEndAt().toLocalTime().isAfter(close)))
      throw new BusinessException(
          "Giờ mới ảnh hưởng lịch đã đặt. Điều phối lịch trước khi thay đổi.");
    for (var appointment : active) {
      if (capacityPolicy.remaining(
              active, appointment.getStartAt(), appointment.getEndAt(), capacity, null)
          == 0) {
        int used = 0;
        java.util.TreeMap<LocalDateTime, Integer> changes = new java.util.TreeMap<>();
        for (var a : active) {
          changes.merge(a.getStartAt(), 1, Integer::sum);
          changes.merge(a.getEndAt(), -1, Integer::sum);
        }
        for (int delta : changes.values()) {
          used += delta;
          if (used > capacity) throw new BusinessException("Số chỗ mới thấp hơn số lịch đã nhận.");
        }
        break;
      }
    }
    resource.setCapacity(capacity);
    resource.setOpenTime(open);
    resource.setCloseTime(close);
    audit.record("RESOURCE_UPDATED", "ServiceResource", id, "Số chỗ: " + capacity);
  }
}
