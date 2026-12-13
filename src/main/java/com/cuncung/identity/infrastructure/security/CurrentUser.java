package com.cuncung.identity.infrastructure.security;

import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.platform.error.ResourceNotFoundException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CurrentUser {

  private final UserRepository userRepository;

  public Optional<CustomUserDetails> getPrincipal() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.getPrincipal() instanceof CustomUserDetails details) {
      return Optional.of(details);
    }
    return Optional.empty();
  }

  public Long requireUserId() {
    Long id =
        getPrincipal()
            .map(CustomUserDetails::getId)
            .orElseThrow(() -> new ResourceNotFoundException("Vui lòng đăng nhập để tiếp tục."));
    User current =
        userRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
    if (!current.isEnabled()
        || !java.util.Objects.equals(
            current.getPasswordHash(), getPrincipal().orElseThrow().getPasswordHash())) {
      if (org.springframework.web.context.request.RequestContextHolder.getRequestAttributes()
          instanceof org.springframework.web.context.request.ServletRequestAttributes attributes) {
        var session = attributes.getRequest().getSession(false);
        if (session != null) session.invalidate();
      }
      SecurityContextHolder.clearContext();
      throw new com.cuncung.platform.error.AccessDeniedBusinessException(
          "Phiên đăng nhập đã kết thúc. Vui lòng đăng nhập lại.");
    }
    return id;
  }

  @Transactional(readOnly = true)
  public User requireUser() {
    Long userId = requireUserId();
    return userRepository
        .findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản hiện tại."));
  }
}
