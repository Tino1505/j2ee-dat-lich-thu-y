package com.cuncung.scheduling.integration;

import static org.assertj.core.api.Assertions.*;

import com.cuncung.billing.application.*;
import com.cuncung.billing.domain.*;
import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.application.*;
import com.cuncung.clinical.domain.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.application.*;
import com.cuncung.commerce.domain.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.application.*;
import com.cuncung.customer.domain.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.application.*;
import com.cuncung.identity.domain.*;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.operations.application.*;
import com.cuncung.platform.application.*;
import com.cuncung.platform.domain.*;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.reporting.application.*;
import com.cuncung.scheduling.application.*;
import com.cuncung.scheduling.application.dto.request.BookingRequest;
import com.cuncung.scheduling.domain.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.time.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RescheduleRollbackTest {
  @Autowired AppointmentService booking;
  @Autowired AppointmentRepository appointments;
  @Autowired UserRepository users;
  @Autowired PetRepository pets;
  @Autowired DoctorProfileRepository doctors;
  @Autowired ServiceItemRepository services;
  @Autowired Clock clock;

  @Test
  void failedReschedulePreservesOriginalCommittedAppointment() {
    var owner = users.findByEmailIgnoreCase("khach4@cuncung.vn").orElseThrow();
    var pet = pets.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(owner.getId()).getFirst();
    var doctor = doctors.findAllByOrderByIdAsc().getFirst();
    var service =
        services.findByServiceTypeAndActiveTrueOrderByPriceAsc(ServiceType.VET_EXAM).getFirst();
    BookingRequest r = new BookingRequest();
    r.setPetId(pet.getId());
    r.setServiceId(service.getId());
    r.setDoctorId(doctor.getId());
    r.setBookingDate(LocalDate.now(clock).plusDays(23));
    r.setStartTime(LocalTime.of(14, 0));
    Appointment original = booking.bookByCustomer(owner.getId(), r);
    try {
      r.setStartTime(LocalTime.of(23, 30));
      assertThatThrownBy(() -> booking.rescheduleByCustomer(original.getId(), owner.getId(), r))
          .isInstanceOf(BusinessException.class);
      Appointment after = appointments.findById(original.getId()).orElseThrow();
      assertThat(after.getStatus()).isEqualTo(AppointmentStatus.PENDING);
      assertThat(after.getStartAt().getHour()).isEqualTo(14);
    } finally {
      appointments.deleteById(original.getId());
    }
  }
}
