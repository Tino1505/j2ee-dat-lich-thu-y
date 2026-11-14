package com.cuncung.service;

import com.cuncung.dto.request.RegisterRequest;
import com.cuncung.entity.Cart;
import com.cuncung.entity.CustomerProfile;
import com.cuncung.entity.Role;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.RoleName;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.CartRepository;
import com.cuncung.repository.CustomerProfileRepository;
import com.cuncung.repository.RoleRepository;
import com.cuncung.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Xử lý nghiệp vụ đăng ký tài khoản Khách hàng (BR-ACC-01, BR-ACC-02, BR-ACC-07).
 */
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
        String email = request.getEmail().trim().toLowerCase();
        String phone = request.getPhone().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Địa chỉ email '" + email + "' đã được đăng ký.");
        }
        if (userRepository.existsByPhone(phone)) {
            throw new BusinessException("Số điện thoại '" + phone + "' đã được sử dụng bởi tài khoản khác.");
        }

        Role customerRole = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseThrow(() -> new BusinessException("Chưa khởi tạo vai trò ROLE_CUSTOMER trong database."));

        User user = new User();
        user.setRole(customerRole);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhoneVerified(false);
        user.setEnabled(true);
        User savedUser = userRepository.save(user);

        CustomerProfile profile = new CustomerProfile();
        profile.setUser(savedUser);
        customerProfileRepository.save(profile);

        Cart cart = new Cart();
        cart.setUser(savedUser);
        cartRepository.save(cart);

        return savedUser;
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản người dùng."));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BusinessException("Mật khẩu hiện tại không chính xác.");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}

