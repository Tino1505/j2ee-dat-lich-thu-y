package com.cuncung.scheduling.application;

import com.cuncung.scheduling.domain.Appointment;
import java.time.LocalDateTime;
import java.util.List;
import java.util.TreeMap;
import org.springframework.stereotype.Component;

@Component
public class ResourceCapacityPolicy {
  public int remaining(
      List<Appointment> appointments,
      LocalDateTime start,
      LocalDateTime end,
      int capacity,
      Long excludeId) {
    TreeMap<LocalDateTime, Integer> changes = new TreeMap<>();
    for (Appointment appointment : appointments) {
      if (excludeId != null && excludeId.equals(appointment.getId())) continue;
      LocalDateTime from =
          appointment.getStartAt().isBefore(start) ? start : appointment.getStartAt();
      LocalDateTime to = appointment.getEndAt().isAfter(end) ? end : appointment.getEndAt();
      if (!from.isBefore(to)) continue;
      changes.merge(from, 1, Integer::sum);
      changes.merge(to, -1, Integer::sum);
    }
    int used = 0, peak = 0;
    for (int delta : changes.values()) {
      used += delta;
      peak = Math.max(peak, used);
    }
    return Math.max(0, capacity - peak);
  }
}
