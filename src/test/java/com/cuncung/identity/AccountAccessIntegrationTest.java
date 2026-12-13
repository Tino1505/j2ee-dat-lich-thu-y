package com.cuncung.identity;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.cuncung.identity.application.AccountAccessService;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.identity.infrastructure.security.CustomUserDetails;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.infrastructure.persistence.AuditEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccountAccessIntegrationTest {
  @Autowired AccountAccessService access;
  @Autowired UserRepository users;
  @Autowired PasswordEncoder encoder;
  @Autowired MockMvc mvc;
  @Autowired AuditEventRepository audit;

  @Test
  void restoredPasswordIsHashedAndOldSessionIsRejected() throws Exception {
    var owner = users.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
    var oldPrincipal = new CustomUserDetails(owner);
    String password = "MatKhauMoi@2026";
    access.restoreAtDesk(
        owner.getId(),
        owner.getEmail(),
        password,
        password,
        "Đã đối chiếu chủ hồ sơ trực tiếp tại quầy");
    users.flush();
    assertThat(encoder.matches(password, owner.getPasswordHash())).isTrue();
    assertThat(owner.getPasswordHash()).doesNotContain(password);
    mvc.perform(get("/customer/pets").with(user(oldPrincipal))).andExpect(status().isForbidden());
    mvc.perform(get("/customer/pets").with(user(new CustomUserDetails(owner))))
        .andExpect(status().isOk());
    assertThat(audit.findTop50ByOrderByIdDesc().getFirst().getDetail()).doesNotContain(password);
  }

  @Test
  void unverifiedContactCannotReceiveAReset() {
    var owner = users.findByEmailIgnoreCase("khach2@cuncung.vn").orElseThrow();
    owner.setPhoneVerified(false);
    users.saveAndFlush(owner);
    assertThatThrownBy(
            () ->
                access.restoreAtDesk(
                    owner.getId(),
                    owner.getEmail(),
                    "MatKhauMoi@2026",
                    "MatKhauMoi@2026",
                    "Đối chiếu tại quầy"))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("Xác nhận số liên hệ");
  }

  @Test
  void customerCannotOpenAdminRecoveryPage() throws Exception {
    var owner = users.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
    mvc.perform(
            get("/admin/users/" + owner.getId() + "/access")
                .with(user(new CustomUserDetails(owner))))
        .andExpect(status().isForbidden());
  }

  @Test
  void selfPasswordChangeEndsTheSessionAndReturnsToLogin() throws Exception {
    var owner = users.findByEmailIgnoreCase("khach1@cuncung.vn").orElseThrow();
    mvc.perform(
            post("/account/change-password")
                .with(user(new CustomUserDetails(owner)))
                .with(csrf())
                .param("currentPassword", "Test@123")
                .param("newPassword", "MatKhauMoi@2026")
                .param("confirmPassword", "MatKhauMoi@2026"))
        .andExpect(redirectedUrl("/login?passwordChanged"));
    assertThat(
            encoder.matches(
                "MatKhauMoi@2026", users.findById(owner.getId()).orElseThrow().getPasswordHash()))
        .isTrue();
  }
}
