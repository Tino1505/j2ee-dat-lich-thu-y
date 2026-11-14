package com.cuncung;

import static org.assertj.core.api.Assertions.assertThat;

import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.OrderRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Kiểm tra khởi động Spring Context + Hibernate ddl-auto=validate
 * trên toàn bộ 23 Entity và 23 Repository.
 */
@SpringBootTest
class CunCungApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    @DisplayName("Khởi động Spring Boot & xác thực 23 bảng SQL Server (ddl-auto=validate) thành công")
    void contextLoadsAndSchemaValidates() {
        assertThat(userRepository).isNotNull();
        assertThat(productRepository).isNotNull();
        assertThat(appointmentRepository).isNotNull();
        assertThat(orderRepository).isNotNull();
    }
}

