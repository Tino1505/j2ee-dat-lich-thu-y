package com.cuncung.security;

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

import com.cuncung.entity.User;
import com.cuncung.entity.Product;
import com.cuncung.repository.ProductRepository;
import com.cuncung.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kiểm thử tự động phân quyền Spring Security cho 3 vai trò (ADMIN, DOCTOR, CUSTOMER).
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    @DisplayName("Trang công khai (/, /login, /register) cho phép truy cập không cần đăng nhập (200 OK)")
    void publicPagesShouldBeAccessible() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Chưa đăng nhập truy cập /admin/dashboard bị chuyển hướng về /login (302)")
    void anonymousAccessingAdminShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("Khách hàng (ROLE_CUSTOMER) truy cập /admin/dashboard bị chặn 403 Forbidden")
    void customerAccessingAdminShouldBeForbidden() throws Exception {
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        CustomUserDetails principal = new CustomUserDetails(customer);

        mockMvc.perform(get("/admin/dashboard").with(user(principal)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Admin (ROLE_ADMIN) truy cập /admin/dashboard thành công (200 OK)")
    void adminAccessingAdminDashboardShouldSucceed() throws Exception {
        User admin = userRepository.findByEmailIgnoreCase("admin@cuncung.vn").orElseThrow();
        CustomUserDetails principal = new CustomUserDetails(admin);

        mockMvc.perform(get("/admin/dashboard").with(user(principal)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Bác sĩ (ROLE_DOCTOR) truy cập /doctor/dashboard thành công (200 OK)")
    void doctorAccessingDoctorDashboardShouldSucceed() throws Exception {
        User doctor = userRepository.findByEmailIgnoreCase("bs.minh@cuncung.vn").orElseThrow();
        CustomUserDetails principal = new CustomUserDetails(doctor);

        mockMvc.perform(get("/doctor/dashboard").with(user(principal)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Khách hàng bị chặn truy cập /doctor/dashboard và Bác sĩ bị chặn truy cập /admin/dashboard (403 Forbidden)")
    void crossRoleAccessShouldBeForbidden() throws Exception {
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        User doctor = userRepository.findByEmailIgnoreCase("bs.minh@cuncung.vn").orElseThrow();

        mockMvc.perform(get("/doctor/dashboard").with(user(new CustomUserDetails(customer))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/dashboard").with(user(new CustomUserDetails(doctor))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/customer/booking").with(user(new CustomUserDetails(doctor))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Các trang Public Catalog (/pets, /products, /services, /promotions) truy cập tự do (200 OK)")
    void catalogPagesShouldBeAccessibleWithoutLogin() throws Exception {
        mockMvc.perform(get("/pets")).andExpect(status().isOk());
        mockMvc.perform(get("/products")).andExpect(status().isOk());
        mockMvc.perform(get("/services")).andExpect(status().isOk());
        mockMvc.perform(get("/promotions")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Ticket UI-01: Trang chủ (/) và Trang Khám & Spa (/services) hiển thị đầy đủ Hero Banner, danh sách dịch vụ Khám thú y (vetServices), Spa (groomingServices) và link đặt lịch")
    void homeAndServicesPagesShouldRenderModernPetCareUi() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không trùng lịch Bác sĩ")))
                .andExpect(content().string(containsString("Dịch vụ Khám bệnh Thú y")))
                .andExpect(content().string(containsString("Dịch vụ Spa &amp; Grooming Thú cưng")))
                .andExpect(content().string(containsString("Quy trình đặt lịch (4 bước)")))
                .andExpect(content().string(containsString("Vì sao chọn Cún Cưng?")))
                .andExpect(content().string(containsString("/booking?serviceId=")));

        mockMvc.perform(get("/services"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chăm sóc bé cưng")))
                .andExpect(content().string(containsString("Bạn đang tìm dịch vụ nào cho bé?")))
                .andExpect(content().string(containsString("Quy trình đặt lịch chăm sóc tại Cún Cưng")))
                .andExpect(content().string(containsString("/booking?serviceId=")));
    }

    @Test
    @DisplayName("Ticket UI-03 & UI-04: Màn hình Đặt lịch (/customer/booking) hiển thị Chủ nuôi, trường bắt buộc, khu vực lỗi validation (th:errors), thẻ chọn thú cưng và lưới khung giờ 30 phút")
    void customerBookingPageShouldRenderInteractiveSlotsAndPetCards() throws Exception {
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        CustomUserDetails principal = new CustomUserDetails(customer);

        mockMvc.perform(get("/customer/booking")
                        .param("serviceId", "1")
                        .param("doctorId", "1")
                        .param("bookingDate", java.time.LocalDate.now().plusDays(2).toString())
                        .with(user(principal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đặt lịch hẹn (Khám bệnh &amp; Spa Grooming)")))
                .andExpect(content().string(containsString("Nội dung chi tiết đặt hẹn")))
                .andExpect(content().string(containsString("Thông tin cơ sở")))
                .andExpect(content().string(containsString("tabBtnService")))
                .andExpect(content().string(containsString("tabBtnMedical")))
                .andExpect(content().string(containsString("Chủ nuôi đặt lịch")))
                .andExpect(content().string(containsString("js-pet-card")))
                .andExpect(content().string(containsString("js-slot-btn")))
                .andExpect(content().string(containsString("slot-available")))
                .andExpect(content().string(containsString("timeSlotGrid")))
                .andExpect(content().string(containsString("Phương thức thanh toán")))
                .andExpect(content().string(containsString("Tiền mặt")))
                .andExpect(content().string(containsString("bookingSummaryPanel")))
                .andExpect(content().string(containsString("Tổng quan đặt lịch")))
                .andExpect(content().string(containsString("XÁC NHẬN ĐẶT LỊCH")));

        // Kiểm thử gửi form thiếu trường bắt buộc (startTime) vẫn giữ nguyên trang form và hiển thị thông báo lỗi
        mockMvc.perform(post("/customer/booking")
                        .param("serviceId", "1")
                        .param("doctorId", "1")
                        .param("bookingDate", "2026-11-25")
                        .with(user(principal))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vui lòng kiểm tra lại thông tin đặt lịch")))
                .andExpect(content().string(containsString("Vui lòng chọn thú cưng")))
                .andExpect(content().string(containsString("Vui lòng chọn giờ bắt đầu")));
    }

    @Test
    @DisplayName("Ticket 3: Màn hình Lịch hẹn của tôi (/customer/appointments) và Hồ sơ bệnh án (/customer/medical-records) hiển thị đầy đủ tab lọc, nút xem bệnh án và chi tiết #MR")
    void customerAppointmentsAndMedicalRecordsShouldRenderProperly() throws Exception {
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        CustomUserDetails principal = new CustomUserDetails(customer);

        mockMvc.perform(get("/customer/appointments").with(user(principal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lịch hẹn Khám bệnh")))
                .andExpect(content().string(containsString("Tổng lịch hẹn")))
                .andExpect(content().string(containsString("filter=upcoming")))
                .andExpect(content().string(containsString("aptDetailModal-")))
                .andExpect(content().string(containsString("Xem bệnh án")));

        mockMvc.perform(get("/customer/medical-records").with(user(principal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("#MR-")))
                .andExpect(content().string(containsString("Chẩn đoán của Bác sĩ")))
                .andExpect(content().string(containsString("Phương pháp điều trị")))
                .andExpect(content().string(containsString("Đặt lịch tái khám")));
    }

    @Test
    @DisplayName("Ticket 4: Cổng Bác sĩ (/doctor/dashboard, /doctor/schedule, /doctor/bookings/new) hiển thị đầy đủ thống kê, ca trực và form đặt lịch hộ khách")
    void doctorPortalPagesShouldRenderProperly() throws Exception {
        User doctor = userRepository.findByEmailIgnoreCase("bs.minh@cuncung.vn").orElseThrow();
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        CustomUserDetails doctorPrincipal = new CustomUserDetails(doctor);

        mockMvc.perform(get("/doctor/dashboard").with(user(doctorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ca hôm nay")))
                .andExpect(content().string(containsString("Chờ xác nhận")))
                .andExpect(content().string(containsString("Sắp khám")))
                .andExpect(content().string(containsString("Lịch đã hoàn thành")));

        mockMvc.perform(get("/doctor/schedule").with(user(doctorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lịch ca trực cố định hàng tuần")))
                .andExpect(content().string(containsString("js-quick-timeoff")));

        mockMvc.perform(get("/doctor/appointments")
                        .param("openBookModal", "true")
                        .with(user(doctorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("doctorBookModal")))
                .andExpect(content().string(containsString("Từ ngày")))
                .andExpect(content().string(containsString("Đến ngày")));

        mockMvc.perform(get("/doctor/appointments/customers/search")
                        .param("q", customer.getFullName())
                        .with(user(doctorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(customer.getFullName())));
    }

    @Test
    @DisplayName("Ticket 5: Bác sĩ duyệt lịch khám (/doctor/appointments), lập bệnh án (/doctor/appointments/1) và xem lịch sử bệnh án (/doctor/history)")
    void doctorAppointmentsAndMedicalRecordPagesShouldRenderProperly() throws Exception {
        User doctor = userRepository.findByEmailIgnoreCase("bs.minh@cuncung.vn").orElseThrow();
        CustomUserDetails doctorPrincipal = new CustomUserDetails(doctor);

        mockMvc.perform(get("/doctor/appointments").with(user(doctorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hôm nay")))
                .andExpect(content().string(containsString("Ngày mai")))
                .andExpect(content().string(containsString("Tuần này")))
                .andExpect(content().string(containsString("Tháng này")))
                .andExpect(content().string(containsString("Chờ xác nhận")))
                .andExpect(content().string(containsString("Sắp khám")));

        mockMvc.perform(get("/doctor/appointments/1").with(user(doctorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hồ sơ bệnh án")))
                .andExpect(content().string(containsString("Đã lưu hồ sơ")))
                .andExpect(content().string(containsString("js-followup-days")));

        // Kiểm thử UI-11: Gửi form bệnh án thiếu triệu chứng & chẩn đoán hiển thị lỗi validation (th:errors)
        mockMvc.perform(post("/doctor/appointments/1/medical-record")
                        .param("symptoms", "")
                        .param("diagnosis", "")
                        .with(user(doctorPrincipal))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vui lòng kiểm tra lại thông tin hồ sơ bệnh án")));

        mockMvc.perform(get("/doctor/history").with(user(doctorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("#MR-")))
                .andExpect(content().string(containsString("Chẩn đoán:")));
    }

    @Test
    @DisplayName("Ticket 6: Trang Admin Quản lý Lịch hẹn (/admin/appointments), Bác sĩ (/admin/doctors) và Dịch vụ & Spa (/admin/services)")
    void adminClinicManagementPagesShouldRenderProperly() throws Exception {
        User admin = userRepository.findByEmailIgnoreCase("admin@cuncung.vn").orElseThrow();
        CustomUserDetails adminPrincipal = new CustomUserDetails(admin);

        mockMvc.perform(get("/admin/appointments").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tổng lịch hẹn")))
                .andExpect(content().string(containsString("Khám bệnh Thú y")))
                .andExpect(content().string(containsString("Spa &amp; Grooming")));

        mockMvc.perform(get("/admin/doctors").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ca trực đang áp dụng")))
                .andExpect(content().string(containsString("Đăng ký lịch")))
                .andExpect(content().string(containsString("BS. Nguyễn Quang Minh")));

        // Kiểm thử tìm kiếm, lọc chuyên khoa và phân trang biên trên /admin/doctors
        mockMvc.perform(get("/admin/doctors")
                        .param("keyword", "Lan")
                        .param("page", "-1")
                        .param("size", "6")
                        .with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("BS. Trần Phương Lan")));

        mockMvc.perform(get("/admin/doctors")
                        .param("specialization", "Nội khoa & Tiêm phòng chó mèo")
                        .param("page", "99")
                        .with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("BS. Nguyễn Quang Minh")));

        mockMvc.perform(get("/admin/appointments").param("tab", "services").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cấu hình Khu vực Spa Grooming")))
                .andExpect(content().string(containsString("GROOMING_AREA")));
    }

    @Test
    @DisplayName("Ticket 7: Trang Sản phẩm (/products), Chi tiết Sản phẩm (/products/{slug}) và Giỏ hàng (/cart) hiển thị hình ảnh, tồn kho và tóm tắt giỏ hàng")
    void shoppingAndCartPagesShouldRenderProperly() throws Exception {
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        CustomUserDetails customerPrincipal = new CustomUserDetails(customer);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Royal Canin")))
                .andExpect(content().string(containsString("/cart/add")));

        mockMvc.perform(get("/products/hat-royal-canin-mini-adult-2kg"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hỗ trợ 2 hình thức nhận hàng")))
                .andExpect(content().string(containsString("Thêm vào giỏ hàng")));

        mockMvc.perform(get("/cart").with(user(customerPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Giỏ hàng của bạn")));
    }

    @Test
    @DisplayName("Ticket 8: Trang Đặt hàng (/checkout) hiển thị 2 hình thức nhận hàng (IN_STORE / DELIVERY), khung giờ hẹn 30 phút và chọn nhanh mã giảm giá")
    void checkoutPageShouldRenderDeliveryAndInStoreOptions() throws Exception {
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        CustomUserDetails customerPrincipal = new CustomUserDetails(customer);

        Product inStockProduct = productRepository.findAll().stream()
                .filter(p -> p.isVisible() && p.getStockQuantity() != null && p.getStockQuantity() > 0)
                .findFirst()
                .orElseThrow();

        mockMvc.perform(post("/cart/add")
                        .param("productId", String.valueOf(inStockProduct.getId()))
                        .param("quantity", "1")
                        .with(user(customerPrincipal))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/checkout").with(user(customerPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Giao hàng tận nơi (COD)")))
                .andExpect(content().string(containsString("Hẹn đến shop nhận")))
                .andExpect(content().string(containsString("pickupAtSelect")))
                .andExpect(content().string(containsString("js-promo-chip")))
                .andExpect(content().string(containsString("totalAmountDisplay")));
    }

    @Test
    @DisplayName("Ticket 9: Trang Lịch sử & Chi tiết Đơn hàng của Khách (/customer/orders, /customer/orders/1) và Trang Admin Quản lý Đơn hàng (/admin/orders)")
    void customerAndAdminOrderManagementPagesShouldRenderProperly() throws Exception {
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        CustomUserDetails customerPrincipal = new CustomUserDetails(customer);

        mockMvc.perform(get("/customer/orders").with(user(customerPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lịch sử Đơn mua hàng")))
                .andExpect(content().string(containsString("ORD-20261110-0001")));

        mockMvc.perform(get("/customer/orders/1").with(user(customerPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ORD-20261110-0001")))
                .andExpect(content().string(containsString("Chi tiết sản phẩm")));

        User admin = userRepository.findByEmailIgnoreCase("admin@cuncung.vn").orElseThrow();
        CustomUserDetails adminPrincipal = new CustomUserDetails(admin);

        mockMvc.perform(get("/admin/orders")
                        .param("dateRange", "ALL")
                        .with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tổng đơn hàng")))
                .andExpect(content().string(containsString("Hẹn nhận")))
                .andExpect(content().string(containsString("Giao hàng")))
                .andExpect(content().string(containsString("Doanh thu")))
                .andExpect(content().string(containsString("ORD-20261110-0001")));
    }

    @Test
    @DisplayName("Phase UI/UX (UI-01..UI-17): Hộp xác nhận đặt lịch (UI-05), Sơ đồ khung giờ bác sĩ theo ngày (UI-08), Biểu đồ Admin Dashboard (UI-14) và Chi tiết lịch khám Admin (UI-17)")
    void phaseUiUxEnhancementsShouldRenderProperly() throws Exception {
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        CustomUserDetails customerPrincipal = new CustomUserDetails(customer);

        mockMvc.perform(get("/customer/booking").with(user(customerPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("bookingSummaryPanel")))
                .andExpect(content().string(containsString("Chủ nuôi đặt lịch")));

        User doctor = userRepository.findByEmailIgnoreCase("bs.minh@cuncung.vn").orElseThrow();
        CustomUserDetails doctorPrincipal = new CustomUserDetails(doctor);

        mockMvc.perform(get("/doctor/schedule").with(user(doctorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sơ đồ Khung giờ làm việc theo ngày")));

        mockMvc.perform(get("/doctor/appointments").param("keyword", "Milo").with(user(doctorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Milo")));

        User admin = userRepository.findByEmailIgnoreCase("admin@cuncung.vn").orElseThrow();
        CustomUserDetails adminPrincipal = new CustomUserDetails(admin);

        mockMvc.perform(get("/admin/dashboard").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tổng Thú cưng")))
                .andExpect(content().string(containsString("Biểu đồ thống kê trạng thái Lịch khám")));

        mockMvc.perform(get("/admin/appointments/1").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Thông tin Lịch hẹn &amp; Dịch vụ")))
                .andExpect(content().string(containsString("Thao tác Quản lý Trạng thái Lịch hẹn")));
    }

    @Test
    @DisplayName("BE-04: Đăng nhập sai chuyển hướng lỗi, đăng nhập đúng điều hướng theo vai trò và đăng xuất thành công")
    void be04LoginAndLogoutShouldWorkByRole() throws Exception {
        // Sai mật khẩu -> /login?error=true
        mockMvc.perform(post("/login")
                        .param("email", "admin@cuncung.vn")
                        .param("password", "SaiMatKhau@999")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));

        // Đăng nhập đúng ADMIN -> /admin/dashboard
        mockMvc.perform(post("/login")
                        .param("email", "admin@cuncung.vn")
                        .param("password", "Test@123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        // Đăng nhập đúng DOCTOR -> /doctor/dashboard
        mockMvc.perform(post("/login")
                        .param("email", "bs.minh@cuncung.vn")
                        .param("password", "Test@123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/doctor/dashboard"));

        // Đăng xuất -> /login?logout=true
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        mockMvc.perform(post("/logout")
                        .with(user(new CustomUserDetails(customer)))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
    }

    @Test
    @Transactional
    @DisplayName("BE-06: Khách hàng xem, cập nhật thông tin cá nhân hợp lệ và nhận lỗi validation khi nhập sai")
    void be06CustomerProfileUpdateAndValidationShouldWork() throws Exception {
        User customer = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        CustomUserDetails customerPrincipal = new CustomUserDetails(customer);

        mockMvc.perform(get("/account/profile").with(user(customerPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(customer.getEmail())));

        // Cập nhật hợp lệ (giữ nguyên SĐT để không reset OTP)
        mockMvc.perform(post("/account/profile")
                        .param("fullName", "Khách Hàng Kiểm Thử")
                        .param("phone", customer.getPhone())
                        .param("address", "123 Điện Biên Phủ, Bình Thạnh, TP.HCM")
                        .with(user(customerPrincipal))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account/profile"))
                .andExpect(flash().attributeExists("successMessage"));

        // Gửi dữ liệu sai validation (SĐT rỗng) -> trả về form kèm lỗi
        mockMvc.perform(post("/account/profile")
                        .param("fullName", "A")
                        .param("phone", "")
                        .with(user(customerPrincipal))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("is-invalid")));
    }

    @Test
    @DisplayName("BE-07: Khách hàng xem chi tiết thú cưng của mình (200) và bị chặn 403 khi xem thú cưng của khách khác")
    void be07PetDetailOwnershipShouldBeEnforced() throws Exception {
        User khach1 = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        User khach2 = userRepository.findByEmailIgnoreCase("khach2@cuncung.vn").orElseThrow();

        // Pet #1 thuộc khach1 -> khach1 xem được (200)
        mockMvc.perform(get("/customer/pets/1").with(user(new CustomUserDetails(khach1))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hồ sơ thú cưng")));

        // khach2 cố truy cập Pet #1 của khach1 -> 403 Forbidden
        mockMvc.perform(get("/customer/pets/1").with(user(new CustomUserDetails(khach2))))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    @DisplayName("BE-10: Bác sĩ đăng ký ca làm việc hợp lệ, bị từ chối khi trùng giờ hoặc giờ kết thúc <= giờ bắt đầu")
    void be10DoctorShiftManagementShouldValidateProperly() throws Exception {
        User doctor = userRepository.findByEmailIgnoreCase("bs.minh@cuncung.vn").orElseThrow();
        CustomUserDetails doctorPrincipal = new CustomUserDetails(doctor);

        // Đăng ký ca Chủ Nhật (dayOfWeek=7) buổi tối 18:00 - 20:00 (chưa có trong seed) -> thành công
        mockMvc.perform(post("/doctor/schedule/shifts")
                        .param("dayOfWeek", "7")
                        .param("startTime", "18:00")
                        .param("endTime", "20:00")
                        .with(user(doctorPrincipal))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/doctor/schedule"))
                .andExpect(flash().attributeExists("successMessage"));

        // Thử đăng ký trùng giờ Chủ Nhật 19:00 - 21:00 -> bị từ chối
        mockMvc.perform(post("/doctor/schedule/shifts")
                        .param("dayOfWeek", "7")
                        .param("startTime", "19:00")
                        .param("endTime", "21:00")
                        .with(user(doctorPrincipal))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/doctor/schedule"))
                .andExpect(flash().attributeExists("errorMessage"));

        // Giờ kết thúc <= giờ bắt đầu -> bị từ chối
        mockMvc.perform(post("/doctor/schedule/shifts")
                        .param("dayOfWeek", "7")
                        .param("startTime", "15:00")
                        .param("endTime", "14:00")
                        .with(user(doctorPrincipal))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/doctor/schedule"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    @Transactional
    @DisplayName("Phase 0 Audit: Admin thêm ca trực trùng giờ qua /admin/doctors/1/schedules bị từ chối an toàn (không lỗi 500)")
    void phase0AdminAddingOverlappingShiftShouldBeRejectedCleanly() throws Exception {
        User admin = userRepository.findByEmailIgnoreCase("admin@cuncung.vn").orElseThrow();
        CustomUserDetails adminPrincipal = new CustomUserDetails(admin);

        // Bác sĩ #1 đã có ca Thứ Hai (dayOfWeek=1) 08:00 - 12:00 trong seed -> thêm 09:00 - 11:00 phải báo errorMessage
        mockMvc.perform(post("/admin/doctors/1/schedules")
                        .param("dayOfWeek", "1")
                        .param("startTime", "09:00")
                        .param("endTime", "11:00")
                        .with(user(adminPrincipal))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/doctors"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    @Transactional
    @DisplayName("Phase 2 Audit: Modal sửa thú cưng (pets.html), cập nhật thú cưng + phân quyền, lịch trực BS (/services) và min/max date (/booking)")
    void phase2ModuleImprovementsShouldWorkProperly() throws Exception {
        User khach1 = userRepository.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
        User khach2 = userRepository.findByEmailIgnoreCase("khach2@cuncung.vn").orElseThrow();

        // Modal sửa thú cưng hiện diện trên /customer/pets
        mockMvc.perform(get("/customer/pets").with(user(new CustomUserDetails(khach1))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("editPetModal-")));

        // khach1 sửa Pet #1 thành công
        mockMvc.perform(post("/customer/pets/1/update")
                        .param("name", "Milo Updated")
                        .param("species", "DOG")
                        .param("gender", "MALE")
                        .param("weightKg", "4.8")
                        .with(user(new CustomUserDetails(khach1)))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customer/pets"))
                .andExpect(flash().attributeExists("successMessage"));

        // khach2 cố sửa Pet #1 của khach1 -> bị chặn (403)
        mockMvc.perform(post("/customer/pets/1/update")
                        .param("name", "Hack")
                        .param("species", "DOG")
                        .param("gender", "MALE")
                        .with(user(new CustomUserDetails(khach2)))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        // /services hiển thị tóm tắt lịch trực bác sĩ (VD: T2, T3...)
        mockMvc.perform(get("/services"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("T2, T3")));

        // /customer/booking có thuộc tính min= và max= trên input date
        mockMvc.perform(get("/customer/booking").with(user(new CustomUserDetails(khach1))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("min=\"")))
                .andExpect(content().string(containsString("max=\"")));
    }

    @Test
    @Transactional
    @DisplayName("Admin Categories: Popup thêm danh mục, Search/Filter, ẩn cột Slug, nhãn Thú cưng/Hàng hóa & Phụ kiện, Edit/Delete")
    void adminCategoriesEnhancementsShouldWorkProperly() throws Exception {
        User admin = userRepository.findByEmailIgnoreCase("admin@cuncung.vn").orElseThrow();
        CustomUserDetails adminPrincipal = new CustomUserDetails(admin);

        mockMvc.perform(get("/admin/categories")
                        .param("productType", "PET")
                        .with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("createCategoryModal")))
                .andExpect(content().string(containsString("Hành động")))
                .andExpect(content().string(containsString("Thú cưng")));

        // Chặn xóa danh mục #1 vì đang có sản phẩm liên kết -> errorMessage
        mockMvc.perform(post("/admin/categories/1/delete")
                        .with(user(adminPrincipal))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories"))
                .andExpect(flash().attributeExists("errorMessage"));
    }
}

