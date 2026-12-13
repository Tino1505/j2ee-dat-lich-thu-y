package com.cuncung.operations.application;

import com.cuncung.platform.infrastructure.persistence.AuditEventRepository;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityService {
  private final AuditEventRepository events;

  public record Activity(
      LocalDateTime at, String action, String target, Long actorId, String detail) {}

  @Transactional(readOnly = true)
  public List<Activity> recent() {
    return events.findTop50ByOrderByIdDesc().stream()
        .map(
            event ->
                new Activity(
                    event.getCreatedAt(),
                    label(event.getAction()),
                    target(event.getTargetType(), event.getTargetId()),
                    event.getActorId(),
                    event.getDetail()))
        .toList();
  }

  private String target(String type, Long id) {
    String label =
        switch (type) {
          case "Appointment" -> "Lịch hẹn";
          case "MedicalRecord" -> "Bệnh án";
          case "User" -> "Tài khoản";
          case "Product" -> "Sản phẩm";
          case "Order" -> "Đơn hàng";
          case "Expense" -> "Khoản chi";
          case "ServiceItem" -> "Dịch vụ";
          case "Category" -> "Danh mục";
          default -> "Thông tin";
        };
    return label + (id == null ? "" : " #" + id);
  }

  private String label(String action) {
    return switch (action) {
      case "APPOINTMENT_BOOKED" -> "Đặt lịch";
      case "APPOINTMENT_RESCHEDULED" -> "Đổi lịch";
      case "APPOINTMENT_CONFIRMED" -> "Xác nhận lịch";
      case "APPOINTMENT_CHECKED_IN" -> "Tiếp nhận khách";
      case "APPOINTMENT_IN_PROGRESS" -> "Bắt đầu dịch vụ";
      case "APPOINTMENT_COMPLETED" -> "Hoàn tất dịch vụ";
      case "APPOINTMENT_NO_SHOW" -> "Đánh dấu vắng mặt";
      case "APPOINTMENT_CANCELLED" -> "Hủy lịch";
      case "MEDICAL_DRAFT_SAVED" -> "Lưu bản nháp bệnh án";
      case "MEDICAL_FINALIZED" -> "Chốt bệnh án";
      case "MEDICAL_AMENDMENT_OPENED" -> "Mở bản điều chỉnh bệnh án";
      case "CLINIC_PAYMENT_RECEIVED", "ORDER_PAYMENT_RECEIVED" -> "Ghi nhận thu tiền";
      case "CLINIC_PAYMENT_REFUNDED", "ORDER_PAYMENT_REFUNDED" -> "Ghi nhận hoàn tiền";
      case "ACCOUNT_ACCESS_RESTORED" -> "Cấp lại quyền đăng nhập";
      case "CONTACT_VERIFIED_AT_DESK" -> "Xác nhận liên hệ tại quầy";
      case "USER_ACCESS_CHANGED" -> "Thay đổi quyền truy cập";
      case "PROFILE_UPDATED", "DOCTOR_PROFILE_UPDATED" -> "Cập nhật hồ sơ";
      default -> "Cập nhật thông tin";
    };
  }
}
