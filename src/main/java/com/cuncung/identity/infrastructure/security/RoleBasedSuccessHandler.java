package com.cuncung.identity.infrastructure.security;

import com.cuncung.identity.domain.RoleName;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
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

@Component
@RequiredArgsConstructor
public class RoleBasedSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

  private final UserRepository userRepository;
  private final Clock clock;

  @Override
  @Transactional
  public void onAuthenticationSuccess(
      HttpServletRequest request, HttpServletResponse response, Authentication authentication)
      throws ServletException, IOException {

    if (authentication.getPrincipal() instanceof CustomUserDetails principal) {
      userRepository
          .findById(principal.getId())
          .ifPresent(
              user -> {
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
