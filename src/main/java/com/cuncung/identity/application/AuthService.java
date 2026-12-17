package com.cuncung.identity.application;

import com.cuncung.commerce.domain.Cart;
import com.cuncung.commerce.infrastructure.persistence.CartRepository;
import com.cuncung.customer.domain.CustomerProfile;
import com.cuncung.customer.infrastructure.persistence.CustomerProfileRepository;
import com.cuncung.identity.application.dto.request.RegisterRequest;
import com.cuncung.identity.domain.Role;
import com.cuncung.identity.domain.RoleName;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.RoleRepository;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.platform.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final CustomerProfileRepository customerProfileRepository;
  private final CartRepository cartRepository;
  private final PasswordEncoder passwordEncoder;

  @Transactional
  public User registerCustomer(RegisterRequest request) {
    String email = request.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
    String phone = request.getPhone().trim();

    if (userRepository.existsByEmailIgnoreCase(email)) {
      throw new BusinessException("Địa chỉ email '" + email + "' đã được đăng ký.");
    }
    if (userRepository.existsByPhone(phone)) {
      throw new BusinessException(
          "Số điện thoại '" + phone + "' đã được sử dụng bởi tài khoản khác.");
    }

    Role customerRole =
        roleRepository
            .findByName(RoleName.ROLE_CUSTOMER)
            .orElseThrow(
                () -> new BusinessException("Chưa khởi tạo vai trò ROLE_CUSTOMER trong database."));

    User user = new User();
    user.setRole(customerRole);
    user.setFullName(request.getFullName().trim());
    user.setEmail(email);
    user.setPhone(phone);
    user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
    user.setPhoneVerified(false);
    user.setEnabled(true);
    User savedUser = userRepository.save(user);

    CustomerProfile profile = new CustomerProfile();
    profile.setUser(savedUser);
    profile.setGender(request.getGender());
    profile.setDateOfBirth(request.getDateOfBirth());
    if (request.getAddress() != null && !request.getAddress().isBlank()) {
      profile.setAddress(request.getAddress().trim());
    }
    customerProfileRepository.save(profile);

    Cart cart = new Cart();
    cart.setUser(savedUser);
    cartRepository.save(cart);

    return savedUser;
  }

  @Transactional
  public void changePassword(Long userId, String currentPassword, String newPassword) {
    User user =
        userRepository
            .findByIdForUpdate(userId)
            .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản người dùng."));

    if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
      throw new BusinessException("Mật khẩu hiện tại không chính xác.");
    }

    user.setPasswordHash(passwordEncoder.encode(newPassword));
    userRepository.save(user);
  }
}
