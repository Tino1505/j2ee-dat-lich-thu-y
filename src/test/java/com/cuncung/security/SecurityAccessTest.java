package com.cuncung.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cuncung.entity.User;
import com.cuncung.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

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
}

