package com.cuncung.scheduling.application;

import static org.assertj.core.api.Assertions.*;

import com.cuncung.scheduling.domain.Appointment;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class ResourceCapacityPolicyTest {
  final ResourceCapacityPolicy policy = new ResourceCapacityPolicy();
  final LocalDate day = LocalDate.of(2026, 12, 12);

  Appointment interval(int h, int m, int minutes) {
    Appointment a = new Appointment();
    a.setStartAt(day.atTime(h, m));
    a.setEndAt(a.getStartAt().plusMinutes(minutes));
    return a;
  }

  @Test
  void adjacentBookingsLeaveOnePlaceAcrossWholeHour() {
    assertThat(
            policy.remaining(
                List.of(interval(9, 0, 30), interval(9, 30, 30)),
                day.atTime(9, 0),
                day.atTime(10, 0),
                2,
                null))
        .isEqualTo(1);
  }

  @Test
  void trulyConcurrentBookingsFillCapacity() {
    assertThat(
            policy.remaining(
                List.of(interval(9, 0, 60), interval(9, 30, 30)),
                day.atTime(9, 0),
                day.atTime(10, 0),
                2,
                null))
        .isZero();
  }

  @Test
  void endAndStartAtSameTimeDoNotOverlap() {
    assertThat(
            policy.remaining(
                List.of(interval(9, 0, 30)), day.atTime(9, 30), day.atTime(10, 0), 1, null))
        .isEqualTo(1);
  }

  @Test
  void excludesAppointmentBeingMoved() {
    Appointment a = interval(9, 0, 30);
    a.setId(12L);
    assertThat(policy.remaining(List.of(a), day.atTime(9, 0), day.atTime(9, 30), 1, 12L))
        .isEqualTo(1);
  }
}
