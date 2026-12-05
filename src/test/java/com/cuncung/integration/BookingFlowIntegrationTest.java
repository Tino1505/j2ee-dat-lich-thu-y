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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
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
    @DisplayName("BE-18 Scenario 1: Khách hàng đặt lịch khung giờ trống thành công, lưu DB và chuyển sang trang Booking Success")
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
                .andExpect(redirectedUrlPattern("/customer/booking-success/*"));

        Appointment saved = appointmentRepository.findByCustomer_IdOrderByStartAtDesc(khach1.getId()).stream()
                .filter(a -> a.getStartAt().equals(LocalDateTime.of(futureMonday, LocalTime.of(10, 0))))
                .findFirst()
                .orElseThrow();

        assertThat(saved.getCode()).startsWith("APT-");
        assertThat(saved.getStatus()).isEqualTo(AppointmentStatus.PENDING);
        assertThat(saved.getDoctor().getId()).isEqualTo(doctorMinh.getId());

        // Chủ sở hữu xem trang xác nhận thành công (200 OK)
        mockMvc.perform(get("/customer/booking-success/" + saved.getId())
                        .with(user(new CustomUserDetails(khach1))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đặt lịch thành công!")))
                .andExpect(content().string(containsString("#" + saved.getCode())))
                .andExpect(content().string(containsString("Tiền mặt")));

        // Khách khác truy cập trang xác nhận của khach1 bị chặn 403 Forbidden
        mockMvc.perform(get("/customer/booking-success/" + saved.getId())
                        .with(user(new CustomUserDetails(khach2))))
                .andExpect(status().isForbidden());

        // Booking ID không tồn tại trả 404 Not Found
        mockMvc.perform(get("/customer/booking-success/999999")
                        .with(user(new CustomUserDetails(khach1))))
                .andExpect(status().isNotFound());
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

    @Test
    @DisplayName("Phase 1 Audit (CRITICAL): Admin không thể khôi phục lịch CANCELLED -> CONFIRMED hay chuyển VET_EXAM chưa có bệnh án sang COMPLETED")
    void phase1AdminStatusTransitionStateMachineShouldBeEnforced() {
        Appointment apt = appointmentService.bookByCustomer(khach1.getId(), buildBooking(petOfKhach1.getId(), LocalTime.of(9, 30)));

        // Hủy lịch -> CANCELLED
        appointmentService.cancelByCustomer(apt.getId(), khach1.getId(), "Khách bận");

        // Admin thử khôi phục CANCELLED -> CONFIRMED -> bị chặn tuyệt đối (tránh Double Booking)
        assertThatThrownBy(() -> appointmentService.updateStatusByAdmin(apt.getId(), AppointmentStatus.CONFIRMED, null))
                .isInstanceOf(BusinessException.class);

        // Đặt lịch mới CONFIRMED nhưng chưa có bệnh án -> Admin không thể tự chuyển VET_EXAM sang COMPLETED
        Appointment apt2 = appointmentService.bookByCustomer(khach1.getId(), buildBooking(petOfKhach1.getId(), LocalTime.of(9, 30)));
        appointmentService.updateStatusByAdmin(apt2.getId(), AppointmentStatus.CONFIRMED, null);
        assertThatThrownBy(() -> appointmentService.updateStatusByAdmin(apt2.getId(), AppointmentStatus.COMPLETED, null))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("Phase 1 Audit (HIGH): Không cho phép đặt lịch cho thú cưng đã bị xóa mềm (deleted = true)")
    void phase1BookingSoftDeletedPetShouldBeRejected() {
        petOfKhach1.setDeleted(true);
        petRepository.save(petOfKhach1);

        assertThatThrownBy(() -> appointmentService.bookByCustomer(
                khach1.getId(), buildBooking(petOfKhach1.getId(), LocalTime.of(10, 0))))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("Phase 1 Audit (HIGH): Admin bị chặn khóa tài khoản Bác sĩ đang còn lịch khám tương lai")
    void phase1AdminCannotDisableDoctorWithUpcomingAppointments() throws Exception {
        // Tạo 1 lịch tương lai cho BS Minh
        appointmentService.bookByCustomer(khach1.getId(), buildBooking(petOfKhach1.getId(), LocalTime.of(10, 0)));

        mockMvc.perform(post("/admin/users/" + doctorUser.getId() + "/toggle-enabled")
                        .with(user(new CustomUserDetails(adminUser)))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("errorMessage"));

        User refreshedDoctor = userRepository.findById(doctorUser.getId()).orElseThrow();
        assertThat(refreshedDoctor.isEnabled()).isTrue();
    }

    @Test
    @DisplayName("Phase 3 Audit (Biên): Hai khung giờ liền kề (08:00-08:30 và 08:30-09:00) cùng bác sĩ ĐƯỢC PHÉP đặt")
    void phase3AdjacentBackToBackSlotsShouldBeAllowed() {
        Appointment first = appointmentService.bookByCustomer(khach1.getId(), buildBooking(petOfKhach1.getId(), LocalTime.of(8, 0)));
        Appointment second = appointmentService.bookByCustomer(khach2.getId(), buildBooking(petOfKhach2.getId(), LocalTime.of(8, 30)));

        assertThat(first.getId()).isNotNull();
        assertThat(second.getId()).isNotNull();
        assertThat(first.getEndAt()).isEqualTo(second.getStartAt());
    }

    @Test
    @DisplayName("Phase 3 Audit (Biên): Cùng khung giờ 10:00-10:30 nhưng 2 Bác sĩ khác nhau ĐƯỢC PHÉP đặt")
    void phase3SameSlotDifferentDoctorsShouldBeAllowed() {
        User doctorLanUser = userRepository.findByEmailIgnoreCase("bs.lan@cuncung.vn").orElseThrow();
        DoctorProfile doctorLan = doctorProfileRepository.findByUser_Id(doctorLanUser.getId()).orElseThrow();

        Appointment withMinh = appointmentService.bookByCustomer(khach1.getId(), buildBooking(petOfKhach1.getId(), LocalTime.of(10, 0)));

        BookingRequest lanReq = buildBooking(petOfKhach2.getId(), LocalTime.of(10, 0));
        lanReq.setDoctorId(doctorLan.getId());
        Appointment withLan = appointmentService.bookByCustomer(khach2.getId(), lanReq);

        assertThat(withMinh.getDoctor().getId()).isNotEqualTo(withLan.getDoctor().getId());
        assertThat(withMinh.getStartAt()).isEqualTo(withLan.getStartAt());
    }

    @Test
    @DisplayName("Phase 3 Audit (Biên): Đặt vào khung giờ nghỉ trưa giữa ca (12:00-12:30) bị Backend từ chối")
    void phase3LunchBreakSlotShouldBeRejected() {
        assertThatThrownBy(() -> appointmentService.bookByCustomer(
                khach1.getId(), buildBooking(petOfKhach1.getId(), LocalTime.of(12, 0))))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("Phase 3 Audit: Hủy lịch giải phóng slot cho khách khác đặt lại & Đặt/Hủy bằng dữ liệu khách khác trả 403")
    void phase3CancelFreesSlotAndCrossCustomerReturns403() throws Exception {
        // Khách 1 đặt 10:30 -> Hủy -> Khách 2 đặt lại 10:30 thành công
        Appointment apt1 = appointmentService.bookByCustomer(khach1.getId(), buildBooking(petOfKhach1.getId(), LocalTime.of(10, 30)));
        appointmentService.cancelByCustomer(apt1.getId(), khach1.getId(), "Đổi kế hoạch");
        Appointment apt2 = appointmentService.bookByCustomer(khach2.getId(), buildBooking(petOfKhach2.getId(), LocalTime.of(10, 30)));
        assertThat(apt2.getId()).isNotNull();

        // Khách 2 cố đặt lịch bằng thú cưng của Khách 1 -> 403 Forbidden
        mockMvc.perform(post("/customer/booking")
                        .param("petId", petOfKhach1.getId().toString())
                        .param("serviceId", vetExamService.getId().toString())
                        .param("doctorId", doctorMinh.getId().toString())
                        .param("bookingDate", futureMonday.toString())
                        .param("startTime", "11:00")
                        .with(user(new CustomUserDetails(khach2)))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        // Khách 1 cố hủy lịch của Khách 2 -> 403 Forbidden
        mockMvc.perform(post("/customer/appointments/" + apt2.getId() + "/cancel")
                        .with(user(new CustomUserDetails(khach1)))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Guest Booking: Khách chưa đăng nhập mở /booking (200), đặt lịch thành công, xem trang xác nhận có code (200) và chặn sai code (403)")
    void guestUserCanBookWithoutLoginAndCannotDoubleBookDoctor() throws Exception {
        // 1. Guest chưa đăng nhập mở /booking -> 200 OK (không redirect /login)
        mockMvc.perform(get("/booking"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nội dung chi tiết đặt hẹn")))
                .andExpect(content().string(containsString("XÁC NHẬN ĐẶT LỊCH")));

        // 2. Khách đã đăng nhập mở /booking -> redirect mượt sang /customer/booking
        mockMvc.perform(get("/booking").with(user(new CustomUserDetails(khach1))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customer/booking"));

        // 3. Guest submit đặt lịch mới thành công -> redirect /booking/success/{id}?code=APT-...
        mockMvc.perform(post("/booking")
                        .param("serviceId", vetExamService.getId().toString())
                        .param("doctorId", doctorMinh.getId().toString())
                        .param("bookingDate", futureMonday.toString())
                        .param("startTime", "11:00")
                        .param("guestFullName", "Trần Quốc Bảo")
                        .param("guestPhone", "0908887766")
                        .param("guestEmail", "guest.bao@example.com")
                        .param("petName", "Bơ Nhỏ")
                        .param("petSpecies", "DOG")
                        .param("petBreed", "Poodle")
                        .param("petWeightKg", "3.8")
                        .param("customerNote", "Khách chưa login đặt thử")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/booking/success/*?code=APT-*"));

        User guestUser = userRepository.findByEmailIgnoreCase("guest.bao@example.com").orElseThrow();
        Appointment saved = appointmentRepository.findByCustomer_IdOrderByStartAtDesc(guestUser.getId()).getFirst();
        assertThat(saved.getCode()).startsWith("APT-");
        assertThat(saved.getStatus()).isEqualTo(AppointmentStatus.PENDING);

        // 4. Xem trang xác nhận đúng code -> 200 OK
        mockMvc.perform(get("/booking/success/" + saved.getId()).param("code", saved.getCode()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đặt lịch thành công!")))
                .andExpect(content().string(containsString("#" + saved.getCode())));

        // 5. Xem trang xác nhận sai code (chống IDOR) -> 403 Forbidden
        mockMvc.perform(get("/booking/success/" + saved.getId()).param("code", "APT-WRONG"))
                .andExpect(status().isForbidden());

        // 6. Đặt trùng đúng slot 11:00 cùng bác sĩ -> bị từ chối (redirect lại /booking kèm errorMessage)
        mockMvc.perform(post("/booking")
                        .param("serviceId", vetExamService.getId().toString())
                        .param("doctorId", doctorMinh.getId().toString())
                        .param("bookingDate", futureMonday.toString())
                        .param("startTime", "11:00")
                        .param("guestFullName", "Khách Khác")
                        .param("guestPhone", "0908887799")
                        .param("guestEmail", "guest.other@example.com")
                        .param("petName", "Miu")
                        .param("petSpecies", "CAT")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("errorMessage"));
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

