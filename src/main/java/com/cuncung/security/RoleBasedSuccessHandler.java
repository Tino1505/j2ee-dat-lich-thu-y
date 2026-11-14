package com.cuncung.security;

import com.cuncung.entity.enums.RoleName;
import com.cuncung.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Xử lý sau khi đăng nhập thành công:
 * 1. Cập nhật thời điểm đăng nhập gần nhất (last_login_at).
 * 2. Điều hướng người dùng về đúng trang theo vai trò:
 *    - ROLE_ADMIN    -> /admin/dashboard
 *    - ROLE_DOCTOR   -> /doctor/dashboard
 *    - ROLE_CUSTOMER -> / (hoặc trang đang yêu cầu trước khi bị chuyển sang /login)
 */
@Component
@RequiredArgsConstructor
public class RoleBasedSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final Clock clock;

    @Override
    @Transactional
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws ServletException, IOException {

        if (authentication.getPrincipal() instanceof CustomUserDetails principal) {
            userRepository.findById(principal.getId()).ifPresent(user -> {
                user.setLastLoginAt(LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS));
                userRepository.save(user);
            });

            RoleName role = principal.getRoleName();
            if (role == RoleName.ROLE_ADMIN) {
                getRedirectStrategy().sendRedirect(request, response, "/admin/dashboard");
                return;
            }
            if (role == RoleName.ROLE_DOCTOR) {
                getRedirectStrategy().sendRedirect(request, response, "/doctor/dashboard");
                return;
            }
        }

        setDefaultTargetUrl("/");
        super.onAuthenticationSuccess(request, response, authentication);
    }
}

