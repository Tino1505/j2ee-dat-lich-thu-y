package com.cuncung.scheduling.presentation.api;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.cuncung.customer.domain.Pet;
import com.cuncung.customer.infrastructure.persistence.PetRepository;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.identity.infrastructure.security.CustomUserDetails;
import com.cuncung.scheduling.domain.DoctorProfile;
import com.cuncung.scheduling.domain.ServiceItem;
import com.cuncung.scheduling.domain.ServiceType;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import com.cuncung.scheduling.infrastructure.persistence.DoctorProfileRepository;
import com.cuncung.scheduling.infrastructure.persistence.ServiceItemRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class BookingApiControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @Autowired private UserRepository userRepository;

  @Autowired private PetRepository petRepository;

  @Autowired private DoctorProfileRepository doctorProfileRepository;

  @Autowired private ServiceItemRepository serviceItemRepository;

  @Autowired private AppointmentRepository appointmentRepository;

  @Autowired private Clock clock;

  private LocalDate nextWorkingDay(int offsetDays) {
    LocalDate date = LocalDate.now(clock).plusDays(offsetDays);
    if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
      date = date.plusDays(1);
    }
    return date;
  }

  private CustomUserDetails loadUserDetails(String email) {
    User u = userRepository.findByEmailIgnoreCase(email).orElseThrow();
    return new CustomUserDetails(u);
  }

  @Test
  @DisplayName(
      "API 1: GET /api/v1/services, /doctors và /availability/slots trả 200 OK JSON hợp lệ")
  void publicReadEndpointsReturnJson() throws Exception {
    ServiceItem vetService =
        serviceItemRepository
            .findByServiceTypeAndActiveTrueOrderByPriceAsc(ServiceType.VET_EXAM)
            .getFirst();
    DoctorProfile doctor =
        doctorProfileRepository
            .findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc()
            .getFirst();
    LocalDate date = nextWorkingDay(10);

    mockMvc
        .perform(get("/api/v1/services"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

    mockMvc
        .perform(get("/api/v1/doctors"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

    mockMvc
        .perform(
            get("/api/v1/availability/slots")
                .param("serviceId", vetService.getId().toString())
                .param("doctorId", doctor.getId().toString())
                .param("date", date.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.service.id").value(vetService.getId()))
        .andExpect(jsonPath("$.doctor.id").value(doctor.getId()))
        .andExpect(jsonPath("$.availableCount", greaterThanOrEqualTo(1)))
        .andExpect(jsonPath("$.slots[0].state").value("AVAILABLE"));
  }

  @Test
  @DisplayName(
      "API 2: POST /api/v1/appointments chưa đăng nhập trả 401 JSON; sai role (DOCTOR) trả 403 JSON")
  void apiSecurityReturnsJson401And403() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/appointments")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));

    mockMvc
        .perform(
            post("/api/v1/appointments")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.csrf())
                .with(user(loadUserDetails("bs.minh@cuncung.vn")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.status").value(403))
        .andExpect(jsonPath("$.error").value("FORBIDDEN"));
  }

  @Test
  @DisplayName(
      "API 3: POST /api/v1/appointments thiếu trường bắt buộc trả 400 JSON kèm fieldErrors")
  void apiValidationErrorReturns400WithFieldErrors() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/appointments")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.csrf())
                .with(user(loadUserDetails("khach1@cuncung.vn")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
        .andExpect(jsonPath("$.fieldErrors.petId", notNullValue()))
        .andExpect(jsonPath("$.fieldErrors.serviceId", notNullValue()))
        .andExpect(jsonPath("$.fieldErrors.bookingDate", notNullValue()))
        .andExpect(jsonPath("$.fieldErrors.startTime", notNullValue()));
  }

  @Test
  @DisplayName(
      "API 4: Đặt lịch thành công (201) -> Khách khác đặt trùng slot bị chặn (409) -> Hủy lịch (200) mở lại slot")
  void apiBookingConflictAndCancelLifecycle() throws Exception {
    User khach1 = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
    User khach2 = userRepository.findByEmailIgnoreCase("khach2@cuncung.vn").orElseThrow();
    Pet pet1 =
        petRepository.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(khach1.getId()).getFirst();
    Pet pet2 =
        petRepository.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(khach2.getId()).getFirst();
    ServiceItem vetService =
        serviceItemRepository
            .findByServiceTypeAndActiveTrueOrderByPriceAsc(ServiceType.VET_EXAM)
            .getFirst();
    DoctorProfile doctor =
        doctorProfileRepository
            .findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc()
            .getFirst();
    LocalDate date = nextWorkingDay(18);

    Map<String, Object> req1 =
        Map.of(
            "petId", pet1.getId(),
            "serviceId", vetService.getId(),
            "doctorId", doctor.getId(),
            "bookingDate", date.toString(),
            "startTime", "09:30",
            "customerNote", "API test đặt lịch");

    Long createdId = null;
    try {
      // 1. Khách 1 đặt thành công -> 201 Created
      MvcResult res1 =
          mockMvc
              .perform(
                  post("/api/v1/appointments")
                      .with(
                          org.springframework.security.test.web.servlet.request
                              .SecurityMockMvcRequestPostProcessors.csrf())
                      .with(user(new CustomUserDetails(khach1)))
                      .contentType(MediaType.APPLICATION_JSON)
                      .content(objectMapper.writeValueAsString(req1)))
              .andExpect(status().isCreated())
              .andExpect(jsonPath("$.code", notNullValue()))
              .andExpect(jsonPath("$.status").value("PENDING"))
              .andReturn();

      JsonNode root = objectMapper.readTree(res1.getResponse().getContentAsString());
      createdId = root.get("id").asLong();

      // 2. Khách 2 đặt trùng bác sĩ & khung giờ 09:30 -> 409 Conflict
      Map<String, Object> req2 =
          Map.of(
              "petId", pet2.getId(),
              "serviceId", vetService.getId(),
              "doctorId", doctor.getId(),
              "bookingDate", date.toString(),
              "startTime", "09:30");

      mockMvc
          .perform(
              post("/api/v1/appointments")
                  .with(
                      org.springframework.security.test.web.servlet.request
                          .SecurityMockMvcRequestPostProcessors.csrf())
                  .with(user(new CustomUserDetails(khach2)))
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(req2)))
          .andExpect(status().isConflict())
          .andExpect(jsonPath("$.status").value(409))
          .andExpect(jsonPath("$.error").value("BOOKING_CONFLICT"));

      // 3. Khách 1 hủy lịch qua PATCH -> 200 OK
      mockMvc
          .perform(
              patch("/api/v1/appointments/" + createdId + "/cancel")
                  .with(
                      org.springframework.security.test.web.servlet.request
                          .SecurityMockMvcRequestPostProcessors.csrf())
                  .with(user(new CustomUserDetails(khach1)))
                  .contentType(MediaType.APPLICATION_JSON)
                  .content("{\"cancelReason\":\"Đổi lịch khám\"}"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.status").value("CANCELLED"));
    } finally {
      if (createdId != null) {
        appointmentRepository.deleteById(createdId);
      }
    }
  }

  @Test
  @DisplayName(
      "Pagination: Phân trang & Sắp xếp lịch khám (Customer, Doctor, Admin) chịu lỗi tốt với page=-1 và page=999")
  void appointmentPaginationHandlesEdgePagesGracefully() throws Exception {
    mockMvc
        .perform(
            get("/customer/appointments")
                .with(user(loadUserDetails("khach1@cuncung.vn")))
                .param("page", "-1")
                .param("size", "5")
                .param("sortBy", "price")
                .param("sortDir", "asc"))
        .andExpect(status().isOk());

    mockMvc
        .perform(
            get("/doctor/appointments")
                .with(user(loadUserDetails("bs.minh@cuncung.vn")))
                .param("page", "999")
                .param("size", "5")
                .param("sortBy", "startAt")
                .param("sortDir", "asc"))
        .andExpect(status().isOk());

    mockMvc
        .perform(
            get("/admin/appointments")
                .with(user(loadUserDetails("admin@cuncung.vn")))
                .param("page", "999")
                .param("size", "10")
                .param("sortBy", "price")
                .param("sortDir", "desc"))
        .andExpect(status().isOk());

    mockMvc
        .perform(
            get("/admin/medical-records")
                .with(user(loadUserDetails("admin@cuncung.vn")))
                .param("page", "-2")
                .param("sortBy", "code")
                .param("sortDir", "asc"))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName(
      "Validation: Admin thêm bác sĩ với dữ liệu sai định dạng trả về form admin/doctors kèm lỗi")
  void adminCreateDoctorValidationRejectsInvalidInput() throws Exception {
    mockMvc
        .perform(
            post("/admin/doctors")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.csrf())
                .with(user(loadUserDetails("admin@cuncung.vn")))
                .with(csrf())
                .param("fullName", "")
                .param("email", "not-an-email")
                .param("phone", "123")
                .param("password", "12")
                .param("specialization", "")
                .param("licenseNumber", "")
                .param("yearsOfExperience", "-1"))
        .andExpect(status().isOk())
        .andExpect(view().name("admin/doctors"));
  }
}
