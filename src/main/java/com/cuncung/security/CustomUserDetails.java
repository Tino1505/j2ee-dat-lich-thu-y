package com.cuncung.security;

import com.cuncung.entity.User;
import com.cuncung.entity.enums.RoleName;
import java.util.Collection;
import java.util.List;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Đối tượng lưu thông tin người dùng đã xác thực trong phiên đăng nhập (Spring Security Session).
 * Triển khai interface UserDetails chuẩn của Spring Security.
 */
@Getter
public class CustomUserDetails implements UserDetails {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final String fullName;
    private final String phone;
    private final boolean phoneVerified;
    private final boolean enabled;
    private final RoleName roleName;
    private final List<GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.passwordHash = user.getPasswordHash();
        this.fullName = user.getFullName();
        this.phone = user.getPhone();
        this.phoneVerified = user.isPhoneVerified();
        this.enabled = user.isEnabled();
        this.roleName = user.getRole().getName();
        this.authorities = List.of(new SimpleGrantedAuthority(this.roleName.name()));
    }

    /**
     * Tên hiển thị trên thanh điều hướng: ưu tiên Họ tên, nếu chưa nhập thì hiển thị Email.
     */
    public String getDisplayName() {
        if (this.fullName != null && !this.fullName.isBlank()) {
            return this.fullName;
        }
        return this.email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public String getPassword() {
        return this.passwordHash;
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return this.enabled;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }
}

