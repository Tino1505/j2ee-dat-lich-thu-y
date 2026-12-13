package com.cuncung.identity.infrastructure.security;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAccessTest {
  @Autowired MockMvc mvc;
  @Autowired UserRepository users;

  CustomUserDetails principal(String email) {
    return new CustomUserDetails(users.findByEmailIgnoreCase(email).orElseThrow());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/",
        "/login",
        "/register",
        "/booking",
        "/services",
        "/products",
        "/pets",
        "/promotions"
      })
  void publicPagesRender(String path) throws Exception {
    mvc.perform(get(path)).andExpect(status().isOk());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/admin/dashboard",
        "/admin/operations",
        "/admin/activity",
        "/admin/appointments",
        "/admin/users",
        "/admin/doctors",
        "/admin/products",
        "/admin/categories",
        "/admin/pet-listings",
        "/admin/orders",
        "/admin/promotions",
        "/admin/reports",
        "/admin/expenses",
        "/admin/medical-records"
      })
  void adminPagesRender(String path) throws Exception {
    mvc.perform(get(path).with(user(principal("admin@cuncung.vn")))).andExpect(status().isOk());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/doctor/dashboard",
        "/doctor/operations",
        "/doctor/appointments",
        "/doctor/history",
        "/doctor/profile",
        "/doctor/schedule"
      })
  void doctorPagesRender(String path) throws Exception {
    mvc.perform(get(path).with(user(principal("bs.minh@cuncung.vn")))).andExpect(status().isOk());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/customer/appointments",
        "/customer/booking",
        "/customer/pets",
        "/customer/medical-records",
        "/customer/orders",
        "/account/profile",
        "/account/verify-phone",
        "/cart"
      })
  void customerPagesRender(String path) throws Exception {
    mvc.perform(get(path).with(user(principal("khach1@cuncung.vn")))).andExpect(status().isOk());
  }

  @Test
  void emptyCheckoutReturnsToCart() throws Exception {
    mvc.perform(get("/checkout").with(user(principal("khach1@cuncung.vn"))))
        .andExpect(redirectedUrl("/cart"));
  }

  @Test
  void rolesCannotCrossBoundaries() throws Exception {
    mvc.perform(get("/admin/operations").with(user(principal("khach1@cuncung.vn"))))
        .andExpect(status().isForbidden());
    mvc.perform(get("/doctor/operations").with(user(principal("khach1@cuncung.vn"))))
        .andExpect(status().isForbidden());
    mvc.perform(get("/admin/dashboard")).andExpect(status().is3xxRedirection());
  }

  @Test
  void sessionApiRequiresCsrf() throws Exception {
    mvc.perform(
            post("/api/v1/appointments")
                .with(user(principal("khach1@cuncung.vn")))
                .contentType("application/json")
                .content("{}"))
        .andExpect(status().isForbidden());
    mvc.perform(
            post("/api/v1/appointments")
                .with(user(principal("khach1@cuncung.vn")))
                .with(csrf())
                .contentType("application/json")
                .content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void homepageDoesNotExposeCredentialsOrImplementation() throws Exception {
    String html = mvc.perform(get("/")).andReturn().getResponse().getContentAsString();
    assertThat(html)
        .doesNotContain(
            "Test@123", "ROLE_ADMIN", "5 thực thể", "BR-ACC", "Spring Boot", "SQL Server");
    assertThat(html)
        .contains("Đặt lịch cho bé", "/vendor/bootstrap.min.css", "/css/experience.css");
  }

  @Test
  void actualLoginWorks() throws Exception {
    mvc.perform(
            post("/login")
                .with(csrf())
                .param("email", "khach1@cuncung.vn")
                .param("password", "Test@123"))
        .andExpect(status().is3xxRedirection());
    mvc.perform(
            post("/login")
                .with(csrf())
                .param("email", "khach1@cuncung.vn")
                .param("password", "wrong"))
        .andExpect(redirectedUrl("/login?error=true"));
  }
}
