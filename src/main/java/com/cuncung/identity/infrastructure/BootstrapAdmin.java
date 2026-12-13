package com.cuncung.identity.infrastructure;

import com.cuncung.identity.domain.*;
import com.cuncung.identity.infrastructure.persistence.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!demo & !test")
@RequiredArgsConstructor
public class BootstrapAdmin implements CommandLineRunner {
  private final UserRepository users;
  private final RoleRepository roles;
  private final PasswordEncoder encoder;
  private final Environment environment;
  private final com.cuncung.scheduling.infrastructure.persistence.ServiceResourceRepository
      resources;

  @Override
  @Transactional
  public void run(String... args) {
    for (RoleName name : RoleName.values())
      if (roles.findByName(name).isEmpty()) {
        Role role = new Role();
        role.setName(name);
        roles.save(role);
      }
    if (resources.count() == 0) {
      var resource = new com.cuncung.scheduling.domain.ServiceResource();
      resource.setCode("SPA");
      resource.setName("Khu chăm sóc & làm đẹp");
      resource.setCapacity(2);
      resource.setOpenTime(java.time.LocalTime.of(8, 0));
      resource.setCloseTime(java.time.LocalTime.of(20, 0));
      resources.save(resource);
    }
    if (users.countByRole_Name(RoleName.ROLE_ADMIN) > 0) return;
    String email = environment.getRequiredProperty("APP_BOOTSTRAP_EMAIL");
    String password = environment.getRequiredProperty("APP_BOOTSTRAP_PASSWORD");
    String phone = environment.getRequiredProperty("APP_BOOTSTRAP_PHONE");
    if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
        || password.length() < 12
        || !phone.matches("0[0-9]{9}"))
      throw new IllegalStateException(
          "Kiểm tra email, mật khẩu quản trị tối thiểu 12 ký tự và số liên hệ 10 chữ số.");
    User admin = new User();
    admin.setEmail(email.trim().toLowerCase(java.util.Locale.ROOT));
    admin.setPhone(phone);
    admin.setFullName("Quản lý phòng khám");
    admin.setRole(roles.findByName(RoleName.ROLE_ADMIN).orElseThrow());
    admin.setPasswordHash(encoder.encode(password));
    admin.setPhoneVerified(true);
    users.save(admin);
  }
}
