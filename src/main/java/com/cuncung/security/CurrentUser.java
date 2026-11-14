package com.cuncung.security;

import com.cuncung.entity.User;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tiện ích lấy thông tin người dùng hiện đang đăng nhập trong SecurityContext.
 */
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
        return getPrincipal()
                .map(CustomUserDetails::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Vui lòng đăng nhập để tiếp tục."));
    }

    @Transactional(readOnly = true)
    public User requireUser() {
        Long userId = requireUserId();
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản hiện tại."));
    }
}

