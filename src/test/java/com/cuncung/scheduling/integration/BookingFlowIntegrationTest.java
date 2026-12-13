package com.cuncung.scheduling.integration;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.cuncung.billing.application.*;
import com.cuncung.billing.domain.*;
import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.application.*;
import com.cuncung.clinical.application.dto.request.*;
import com.cuncung.clinical.domain.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.application.*;
import com.cuncung.commerce.application.dto.request.*;
import com.cuncung.commerce.domain.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.application.*;
import com.cuncung.customer.application.dto.request.*;
import com.cuncung.customer.domain.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.application.*;
import com.cuncung.identity.application.dto.request.*;
import com.cuncung.identity.domain.*;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.identity.infrastructure.security.CustomUserDetails;
import com.cuncung.operations.application.*;
import com.cuncung.platform.application.*;
import com.cuncung.platform.domain.*;
import com.cuncung.platform.error.*;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.platform.presentation.error.*;
import com.cuncung.reporting.application.*;
import com.cuncung.scheduling.application.*;
import com.cuncung.scheduling.application.dto.request.*;
import com.cuncung.scheduling.domain.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookingFlowIntegrationTest {
  @Autowired UserRepository users;
  @Autowired PetRepository pets;
  @Autowired DoctorProfileRepository doctors;
  @Autowired ServiceItemRepository services;
  @Autowired AppointmentRepository appointments;
  @Autowired MedicalRecordRepository records;
  @Autowired AppointmentService booking;
  @Autowired MedicalRecordService clinical;
  @Autowired GuestBookingService guests;
  @Autowired ClinicBillingService billing;
  @Autowired MedicalRecordRevisionRepository revisions;
  @Autowired Clock clock;
  @Autowired PhoneVerificationService otp;
  @Autowired MockMvc mvc;
  User owner, other;
  Pet pet;
  DoctorProfile doctor;
  ServiceItem service;

  @BeforeEach
  void setup() {
    owner = users.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
    other = users.findByEmailIgnoreCase("khach2@cuncung.vn").orElseThrow();
    pet = pets.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(owner.getId()).getFirst();
    doctor = doctors.findAllByOrderByIdAsc().getFirst();
    service =
        services.findByServiceTypeAndActiveTrueOrderByPriceAsc(ServiceType.VET_EXAM).getFirst();
  }

  BookingRequest request(int day, int hour) {
    BookingRequest r = new BookingRequest();
    r.setPetId(pet.getId());
    r.setServiceId(service.getId());
    r.setDoctorId(doctor.getId());
    r.setBookingDate(LocalDate.now(clock).plusDays(day));
    r.setStartTime(LocalTime.of(hour, 0));
    return r;
  }

  Appointment historical() {
    Appointment a = new Appointment();
    a.setCode("APT-TEST-" + java.util.UUID.randomUUID().toString().substring(0, 12));
    a.setCustomer(owner);
    a.setPet(pet);
    a.setService(service);
    a.setDoctor(doctor);
    a.setCreatedBy(owner);
    a.setPrice(service.getPrice());
    a.setStartAt(LocalDateTime.now(clock).minusHours(2));
    a.setEndAt(a.getStartAt().plusMinutes(30));
    a.setStatus(AppointmentStatus.IN_PROGRESS);
    return appointments.saveAndFlush(a);
  }

  MedicalRecordRequest medical() {
    MedicalRecordRequest r = new MedicalRecordRequest();
    r.setSymptoms("Ho nhẹ");
    r.setDiagnosis("Theo dõi kích ứng");
    r.setWeightKg(new BigDecimal("4.8"));
    r.setTreatment("Theo dõi theo hướng dẫn của bác sĩ");
    return r;
  }

  @Test
  void bookingChecksPetDoctorAndCancellationOwnership() {
    Appointment a = booking.bookByCustomer(owner.getId(), request(5, 10));
    assertThat(a.getStatus()).isEqualTo(AppointmentStatus.PENDING);
    assertThatThrownBy(() -> booking.bookByCustomer(owner.getId(), request(5, 10)))
        .isInstanceOf(BookingConflictException.class);
    assertThatThrownBy(() -> booking.cancelByCustomer(a.getId(), other.getId(), "Bận"))
        .isInstanceOf(AccessDeniedBusinessException.class);
    booking.cancelByCustomer(a.getId(), owner.getId(), "Bận");
    assertThat(booking.bookByCustomer(owner.getId(), request(5, 10))).isNotNull();
  }

  @Test
  void rejectsUnownedPetAndOutsideHours() {
    assertThatThrownBy(() -> booking.bookByCustomer(other.getId(), request(6, 10)))
        .isInstanceOf(AccessDeniedBusinessException.class);
    assertThatThrownBy(() -> booking.bookByCustomer(owner.getId(), request(6, 23)))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void rescheduleCreatesReplacementAndRetiresOriginal() {
    Appointment original = booking.bookByCustomer(owner.getId(), request(8, 9));
    Appointment replacement =
        booking.rescheduleByCustomer(original.getId(), owner.getId(), request(8, 10));
    assertThat(original.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
    assertThat(replacement.getStartAt().getHour()).isEqualTo(10);
    assertThat(original.getCancelReason()).contains(replacement.getCode());
  }

  @Test
  void noShowCannotHappenBeforeAppointment() {
    Appointment a = booking.bookByCustomer(owner.getId(), request(9, 10));
    booking.confirmByDoctor(a.getId(), doctor.getId());
    assertThatThrownBy(() -> booking.markNoShowByDoctor(a.getId(), doctor.getId()))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void clinicalDraftFinalizationAndAmendmentAreSeparate() {
    Appointment a = historical();
    MedicalRecord draft = clinical.saveOrUpdateByDoctor(a.getId(), doctor.getId(), medical());
    assertThat(draft.isFinalized()).isFalse();
    assertThat(a.getStatus()).isEqualTo(AppointmentStatus.IN_PROGRESS);
    assertThat(pet.getWeightKg()).isEqualByComparingTo("4.2");
    clinical.finalizeByDoctor(a.getId(), doctor.getId());
    assertThat(a.getStatus()).isEqualTo(AppointmentStatus.COMPLETED);
    assertThat(pet.getWeightKg()).isEqualByComparingTo("4.8");
    assertThatThrownBy(() -> clinical.saveOrUpdateByDoctor(a.getId(), doctor.getId(), medical()))
        .isInstanceOf(BusinessException.class);
    clinical.openAmendment(a.getId(), doctor.getId(), "Bổ sung kết quả kiểm tra da");
    assertThat(revisions.findByRecordIdOrderByIdDesc(draft.getId())).hasSize(1);
    assertThat(draft.isFinalized()).isFalse();
  }

  @Test
  void paymentRequiresCompletionAndCannotRepeat() {
    Appointment a = historical();
    assertThatThrownBy(() -> billing.collect(a.getId(), owner.getId()))
        .isInstanceOf(BusinessException.class);
    clinical.saveOrUpdateByDoctor(a.getId(), doctor.getId(), medical());
    clinical.finalizeByDoctor(a.getId(), doctor.getId());
    assertThat(a.getPaidAt()).isNull();
    billing.collect(a.getId(), owner.getId());
    assertThat(a.getPaidAt()).isNotNull();
    assertThatThrownBy(() -> billing.collect(a.getId(), owner.getId()))
        .isInstanceOf(BusinessException.class);
    billing.refund(a.getId(), "Khách thanh toán nhầm dịch vụ");
    assertThat(a.getPaymentStatus()).isEqualTo(PaymentStatus.REFUNDED);
    assertThatThrownBy(() -> billing.refund(a.getId(), "Khách thanh toán nhầm dịch vụ"))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void guestCannotAttachToExistingCustomer() {
    GuestBookingRequest r = new GuestBookingRequest();
    r.setGuestEmail(owner.getEmail());
    r.setGuestPhone("0908887776");
    r.setGuestFullName("Người khác");
    r.setPetName("Milo");
    r.setPetSpecies(Species.DOG);
    assertThatThrownBy(() -> guests.bookByGuest(r))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("đăng nhập");
  }

  @Test
  void draftsAreNotVisibleToOwner() throws Exception {
    Appointment a = historical();
    MedicalRecord draft = clinical.saveOrUpdateByDoctor(a.getId(), doctor.getId(), medical());
    mvc.perform(
            get("/customer/medical-records/" + draft.getId())
                .with(user(new CustomUserDetails(owner))))
        .andExpect(status().isNotFound());
    mvc.perform(
            get("/customer/medical-records/" + draft.getId())
                .with(user(new CustomUserDetails(other))))
        .andExpect(status().isForbidden());
  }

  @Test
  void guestReceiptCannotBeViewedWithGuessableCode() throws Exception {
    Appointment a = historical();
    mvc.perform(get("/booking/success/" + a.getId()).param("code", a.getCode()))
        .andExpect(status().isForbidden());
  }

  @Test
  void requesterNeverReceivesDemoOtp() throws Exception {
    owner.setPhoneVerified(false);
    users.saveAndFlush(owner);
    var response =
        mvc.perform(
                post("/account/verify-phone/send")
                    .with(user(new CustomUserDetails(owner)))
                    .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andReturn();
    assertThat(response.getFlashMap().toString()).doesNotContainPattern("\\d{6}");
    mvc.perform(get("/account/verify-phone").with(user(new CustomUserDetails(owner))))
        .andExpect(status().isOk());
  }

  @Test
  void incompleteDraftCanBeSavedButCannotBeFinalized() {
    Appointment appointment = historical();
    MedicalRecordRequest draft = new MedicalRecordRequest();
    draft.setSymptoms("Đang kiểm tra thể trạng");
    var record = clinical.saveOrUpdateByDoctor(appointment.getId(), doctor.getId(), draft);
    assertThat(record.getDiagnosis()).isEmpty();
    assertThatThrownBy(() -> clinical.finalizeByDoctor(appointment.getId(), doctor.getId()))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("chẩn đoán");
    assertThat(record.isFinalized()).isFalse();
  }

  @Autowired com.cuncung.billing.infrastructure.persistence.ClinicReceiptRepository receipts;
  @Autowired com.cuncung.reporting.application.ReportService reports;

  @Test
  void refundBelongsToItsOwnPeriodWithoutRewritingTheOriginalReceipt() {
    Appointment appointment = historical();
    var day = java.time.LocalDate.now(clock);
    var receipt = new com.cuncung.billing.domain.ClinicReceipt();
    receipt.setAppointmentId(appointment.getId());
    receipt.setReceivedBy(owner.getId());
    receipt.setAmount(new java.math.BigDecimal("150000"));
    receipt.setCreatedAt(day.minusDays(2).atTime(10, 0));
    receipt.setRefundedAt(day.minusDays(1).atTime(10, 0));
    receipt.setRefundReason("Hoàn tiền theo yêu cầu tại quầy");
    receipts.saveAndFlush(receipt);
    assertThat(reports.getFinancialSummary(day.minusDays(2), day.minusDays(2)).serviceRevenue())
        .isEqualByComparingTo("150000");
    assertThat(reports.getFinancialSummary(day.minusDays(1), day.minusDays(1)).serviceRevenue())
        .isEqualByComparingTo("-150000");
  }
}
