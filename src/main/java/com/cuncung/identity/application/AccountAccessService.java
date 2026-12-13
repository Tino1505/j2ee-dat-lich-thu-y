package com.cuncung.identity.application;

import com.cuncung.identity.domain.RoleName;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.error.BusinessException;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountAccessService {
  private final UserRepository users;
  private final PasswordEncoder encoder;
  private final AuditService audit;

  @Transactional
  public void restoreAtDesk(
      Long userId, String email, String password, String confirmation, String reason) {
    var user =
        users
            .findByIdForUpdate(userId)
            .orElseThrow(() -> new BusinessException("Không tìm thấy hồ sơ khách hàng."));
    if (user.getRole().getName() != RoleName.ROLE_CUSTOMER || !user.isEnabled())
      throw new BusinessException("Chỉ cấp lại quyền đăng nhập cho khách hàng đang hoạt động.");
    if (!user.isPhoneVerified())
      throw new BusinessException("Xác nhận số liên hệ tại quầy trước khi cấp lại mật khẩu.");
    if (email == null || email.length() > 150 || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
      throw new BusinessException("Email đăng nhập không hợp lệ.");
    String normalized = email.trim().toLowerCase(Locale.ROOT);
    if (!normalized.equalsIgnoreCase(user.getEmail()) && users.existsByEmailIgnoreCase(normalized))
      throw new BusinessException("Email đăng nhập đã được sử dụng.");
    if (password == null
        || password.length() < 12
        || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
        || !password.equals(confirmation))
      throw new BusinessException("Mật khẩu cần từ 12 đến 72 ký tự và khớp với phần nhập lại.");
    if (reason == null || reason.trim().length() < 10 || reason.length() > 255)
      throw new BusinessException("Ghi căn cứ cấp lại quyền đăng nhập từ 10 đến 255 ký tự.");
    user.setEmail(normalized);
    user.setPasswordHash(encoder.encode(password));
    audit.record("ACCOUNT_ACCESS_RESTORED", "User", userId, reason.trim());
  }
}
