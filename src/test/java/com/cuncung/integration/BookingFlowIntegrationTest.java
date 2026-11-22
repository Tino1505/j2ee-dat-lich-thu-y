package com.cuncung.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cuncung.dto.request.BookingRequest;
import com.cuncung.dto.request.MedicalRecordRequest;
import com.cuncung.dto.request.TimeOffRequest;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.MedicalRecord;
import com.cuncung.entity.Pet;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.BookingConflictException;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.PetRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.security.CustomUserDetails;
import com.cuncung.service.AppointmentService;
import com.cuncung.service.DoctorScheduleService;
import com.cuncung.service.MedicalRecordService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ticket BE-18: Kiểm thử tích hợp toàn bộ luồng đặt lịch khám thú y (7 Scenarios).
 * Sử dụng @Transactional để tự động rollback sau mỗi kịch bản, không làm ảnh hưởng dữ liệu SQL Server.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookingFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    @Autowired
    private ServiceItemRepository serviceItemRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private DoctorScheduleService doctorScheduleService;

    @Autowired
    private MedicalRecordService medicalRecordService;

    @Autowired
    private Clock clock;

    private User khach1;
    private User khach2;
    private User doctorUser;
    private User adminUser;
    private DoctorProfile doctorMinh;
    private Pet petOfKhach1;
    private Pet petOfKhach2;
    private ServiceItem vetExamService;
    private LocalDate futureMonday;

    @BeforeEach
    void setUp() {
        khach1 = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        khach2 = userRepository.findByEmailIgnoreCase("khach2@cuncung.vn").orElseThrow();
        doctorUser = userRepository.findByEmailIgnoreCase("bs.minh@cuncung.vn").orElseThrow();
        adminUser = userRepository.findByEmailIgnoreCase("admin@cuncung.vn").orElseThrow();
        doctorMinh = doctorProfileRepository.findByUser_Id(doctorUser.getId()).orElseThrow();
        petOfKhach1 = petRepository.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(khach1.getId()).getFirst();
        petOfKhach2 = petRepository.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(khach2.getId()).getFirst();
        vetExamService = serviceItemRepository.findByActiveTrueOrderByServiceTypeAscPriceAsc().stream()
                .filter(s -> s.getServiceType() == ServiceType.VET_EXAM)
                .findFirst()
                .orElseThrow();
        futureMonday = LocalDate.now(clock)
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .plusWeeks(3);
    }

    @Test
    @DisplayName("BE-18 Scenario 1: Khách hàng đặt lịch khung giờ trống thành công và lưu DB với mã APT-...")
    void scenario1CustomerBooksAvailableSlotSuccessfully() throws Exception {
        mockMvc.perform(post("/customer/booking")
                        .param("petId", petOfKhach1.getId().toString())
                        .param("serviceId", vetExamService.getId().toString())
                        .param("doctorId", doctorMinh.getId().toString())
                        .param("bookingDate", futureMonday.toString())
                        .param("startTime", "10:00")
                        .param("customerNote", "Kiểm thử tích hợp Scenario 1")
                        .with(user(new CustomUserDetails(khach1)))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customer/appointments"))
                .andExpect(flash().attributeExists("successMessage"));

        Appointment saved = appointmentRepository.findByCustomer_IdOrderByStartAtDesc(khach1.getId()).stream()
                .filter(a -> a.getStartAt().equals(LocalDateTime.of(futureMonday, LocalTime.of(10, 0))))
                .findFirst()
                .orElseThrow();

        assertThat(saved.getCode()).startsWith("APT-");
        assertThat(saved.getStatus()).isEqualTo(AppointmentStatus.PENDING);
        assertThat(saved.getDoctor().getId()).isEqualTo(doctorMinh.getId());
    }

    @Test
    @DisplayName("BE-18 Scenario 2: Đặt trùng lịch cùng bác sĩ và khung giờ giao nhau bị Backend từ chối")
    void scenario2OverlappingDoctorBookingShouldBeRejected() {
        BookingRequest first = buildBooking(petOfKhach1.getId(), LocalTime.of(10, 0));
        Appointment created = appointmentService.bookByCustomer(khach1.getId(), first);
        assertThat(created.getId()).isNotNull();

        BookingRequest overlapping = buildBooking(petOfKhach2.getId(), LocalTime.of(10, 0));
        assertThatThrownBy(() -> appointmentService.bookByCustomer(khach2.getId(), overlapping))
                .isInstanceOf(BookingConflictException.class);
    }

    @Test
    @DisplayName("BE-18 Scenario 3: Đặt lịch ngoài giờ làm việc của bác sĩ bị Backend từ chối")
    void scenario3BookingOutsideWorkingHoursShouldBeRejected() {
        BookingRequest outsideShift = buildBooking(petOfKhach1.getId(), LocalTime.of(22, 0));
        assertThatThrownBy(() -> appointmentService.bookByCustomer(khach1.getId(), outsideShift))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("BE-18 Scenario 4: Bác sĩ đăng ký nghỉ phép (DoctorTimeOff) thì khách không thể đặt trong khoảng đó")
    void scenario4BookingDuringDoctorTimeOffShouldBeRejected() {
        TimeOffRequest timeOff = new TimeOffRequest();
        timeOff.setStartAt(LocalDateTime.of(futureMonday, LocalTime.of(8, 0)));
        timeOff.setEndAt(LocalDateTime.of(futureMonday, LocalTime.of(12, 0)));
        timeOff.setReason("Hội thảo thú y (Scenario 4)");
        doctorScheduleService.addTimeOff(doctorMinh.getId(), timeOff);

        BookingRequest duringLeave = buildBooking(petOfKhach1.getId(), LocalTime.of(9, 0));
        assertThatThrownBy(() -> appointmentService.bookByCustomer(khach1.getId(), duringLeave))
                .isInstanceOf(BookingConflictException.class);
    }

    @Test
    @DisplayName("BE-18 Scenario 5: Bác sĩ xác nhận lịch và lập hồ sơ khám tự động chuyển trạng thái lịch sang COMPLETED")
    void scenario5DoctorCompletesExamWithMedicalRecord() {
        Appointment apt = appointmentService.bookByCustomer(khach1.getId(), buildBooking(petOfKhach1.getId(), LocalTime.of(10, 30)));
        appointmentService.confirmByDoctor(apt.getId(), doctorMinh.getId());

        MedicalRecordRequest mrReq = new MedicalRecordRequest();
        mrReq.setWeightKg(new BigDecimal("5.40"));
        mrReq.setTemperatureC(new BigDecimal("38.6"));
        mrReq.setSymptoms("Ho nhẹ, ăn ít");
        mrReq.setDiagnosis("Viêm họng nhẹ");
        mrReq.setTreatment("Kháng sinh thú y 5 ngày");
        mrReq.setNotes("Giữ ấm và theo dõi thêm");
        mrReq.setFollowUpDate(futureMonday.plusDays(7));

        MedicalRecord record = medicalRecordService.saveOrUpdateByDoctor(apt.getId(), doctorMinh.getId(), mrReq);

        assertThat(record.getCode()).startsWith("MR-");
        Appointment refreshed = appointmentRepository.findWithDetailsById(apt.getId()).orElseThrow();
        assertThat(refreshed.getStatus()).isEqualTo(AppointmentStatus.COMPLETED);
        assertThat(refreshed.getPet().getWeightKg()).isEqualByComparingTo("5.40");
    }

    @Test
    @DisplayName("BE-18 Scenario 6: Khách hàng xem chi tiết hồ sơ khám & lịch hẹn của mình (200), khách khác bị chặn 403")
    void scenario6CustomerViewsOwnMedicalRecordAndOtherCustomerIsForbidden() throws Exception {
        Appointment apt = appointmentService.bookByCustomer(khach1.getId(), buildBooking(petOfKhach1.getId(), LocalTime.of(11, 0)));
        appointmentService.confirmByDoctor(apt.getId(), doctorMinh.getId());

        MedicalRecordRequest mrReq = new MedicalRecordRequest();
        mrReq.setSymptoms("Kiểm tra định kỳ");
        mrReq.setDiagnosis("Sức khỏe tốt");
        mrReq.setTreatment("Tẩy giun định kỳ");
        MedicalRecord record = medicalRecordService.saveOrUpdateByDoctor(apt.getId(), doctorMinh.getId(), mrReq);

        // Chủ sở hữu (khach1) xem được lịch hẹn & hồ sơ khám
        mockMvc.perform(get("/customer/appointments/" + apt.getId())
                        .with(user(new CustomUserDetails(khach1))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(apt.getCode())));

        mockMvc.perform(get("/customer/medical-records/" + record.getId())
                        .with(user(new CustomUserDetails(khach1))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sức khỏe tốt")));

        // Khách khác (khach2) bị chặn 403 Forbidden
        mockMvc.perform(get("/customer/appointments/" + apt.getId())
                        .with(user(new CustomUserDetails(khach2))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/customer/medical-records/" + record.getId())
                        .with(user(new CustomUserDetails(khach2))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("BE-18 Scenario 7 & BE-17: Phân quyền RBAC chặn truy cập trái phép (403) và Admin Dashboard lọc thời gian hoạt động")
    void scenario7RbacAndAdminDashboardDateFilterShouldWork() throws Exception {
        // CUSTOMER truy cập /admin/** và /doctor/** -> 403
        mockMvc.perform(get("/admin/dashboard").with(user(new CustomUserDetails(khach1))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/doctor/dashboard").with(user(new CustomUserDetails(khach1))))
                .andExpect(status().isForbidden());

        // DOCTOR truy cập /admin/** -> 403
        mockMvc.perform(get("/admin/dashboard").with(user(new CustomUserDetails(doctorUser))))
                .andExpect(status().isForbidden());

        // ADMIN truy cập /admin/dashboard kèm bộ lọc khoảng thời gian (BE-17) -> 200 OK
        mockMvc.perform(get("/admin/dashboard")
                        .param("fromDate", futureMonday.minusMonths(1).toString())
                        .param("toDate", futureMonday.toString())
                        .with(user(new CustomUserDetails(adminUser))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Biểu đồ thống kê trạng thái Lịch khám")));
    }

    private BookingRequest buildBooking(Long petId, LocalTime startTime) {
        BookingRequest req = new BookingRequest();
        req.setPetId(petId);
        req.setServiceId(vetExamService.getId());
        req.setDoctorId(doctorMinh.getId());
        req.setBookingDate(futureMonday);
        req.setStartTime(startTime);
        req.setCustomerNote("Integration test booking");
        return req;
    }
}

