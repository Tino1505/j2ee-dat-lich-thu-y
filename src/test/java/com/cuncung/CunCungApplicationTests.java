package com.cuncung;

import static org.assertj.core.api.Assertions.assertThat;

import com.cuncung.commerce.infrastructure.persistence.OrderRepository;
import com.cuncung.commerce.infrastructure.persistence.ProductRepository;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CunCungApplicationTests {

  @Autowired private UserRepository userRepository;

  @Autowired private ProductRepository productRepository;

  @Autowired private AppointmentRepository appointmentRepository;

  @Autowired private OrderRepository orderRepository;

  @Test
  @DisplayName("Khởi động Spring Boot & xác thực 23 bảng SQL Server (ddl-auto=validate) thành công")
  void contextStartsWithIsolatedTestDatabase() {
    assertThat(userRepository).isNotNull();
    assertThat(productRepository).isNotNull();
    assertThat(appointmentRepository).isNotNull();
    assertThat(orderRepository).isNotNull();
  }
}
