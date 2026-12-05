package com.cuncung.security;

import com.cuncung.dto.response.ApiErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Cấu hình bảo mật Spring Security 6:
 * - Mã hóa mật khẩu và OTP bằng BCrypt (strength 10).
 * - Phân quyền truy cập theo URL cho 3 vai trò: ADMIN, DOCTOR, CUSTOMER và cụm REST API (/api/v1/**).
 * - Trả JSON 401/403 cho các request /api/**; giữ nguyên redirect form login & /access-denied cho MVC web.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final RoleBasedSuccessHandler roleBasedSuccessHandler;
    private final ObjectMapper objectMapper;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        RequestMatcher apiMatcher = (HttpServletRequest request) ->
                request.getRequestURI() != null && request.getRequestURI().startsWith("/api/");

        LoginUrlAuthenticationEntryPoint mvcEntryPoint = new LoginUrlAuthenticationEntryPoint("/login");
        AccessDeniedHandlerImpl mvcAccessDeniedHandler = new AccessDeniedHandlerImpl();
        mvcAccessDeniedHandler.setErrorPage("/access-denied");

        http
                // Bỏ kiểm tra CSRF riêng cho /api/** để hỗ trợ test RESTful API qua Postman;
                // mọi form MVC vẫn được bảo vệ CSRF 100%.
                .csrf(csrf -> csrf.ignoringRequestMatchers(apiMatcher))
                .authorizeHttpRequests(auth -> auth
                        // Tài nguyên tĩnh (CSS, JS, ảnh)
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/uploads/**", "/favicon.ico").permitAll()
                        // Các trang công khai ai cũng xem được (bao gồm Đặt lịch không cần đăng nhập /booking)
                        .requestMatchers(
                                "/",
                                "/about",
                                "/products/**",
                                "/pets/**",
                                "/services/**",
                                "/promotions/**",
                                "/booking",
                                "/booking/**",
                                "/login",
                                "/register",
                                "/access-denied",
                                "/error/**"
                        ).permitAll()
                        // RESTful API công khai (tra cứu dịch vụ, bác sĩ, khung giờ trống)
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/services/**",
                                "/api/v1/doctors/**",
                                "/api/v1/availability/**"
                        ).permitAll()
                        // RESTful API đặt/hủy lịch yêu cầu đăng nhập tài khoản Khách hàng
                        .requestMatchers("/api/v1/appointments/**").hasRole("CUSTOMER")
                        // Phân quyền theo 3 vai trò MVC
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/doctor/**").hasRole("DOCTOR")
                        .requestMatchers("/customer/**", "/account/**", "/cart/**", "/checkout/**").hasRole("CUSTOMER")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(roleBasedSuccessHandler)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            if (apiMatcher.matches(request)) {
                                writeJsonError(
                                        response,
                                        HttpStatus.UNAUTHORIZED,
                                        "UNAUTHORIZED",
                                        "Vui lòng đăng nhập để sử dụng API này.",
                                        request.getRequestURI());
                            } else {
                                mvcEntryPoint.commence(request, response, authException);
                            }
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            if (apiMatcher.matches(request)) {
                                writeJsonError(
                                        response,
                                        HttpStatus.FORBIDDEN,
                                        "FORBIDDEN",
                                        "Bạn không có quyền thực hiện thao tác này.",
                                        request.getRequestURI());
                            } else {
                                mvcAccessDeniedHandler.handle(request, response, accessDeniedException);
                            }
                        })
                );

        return http.build();
    }

    private void writeJsonError(
            HttpServletResponse response,
            HttpStatus status,
            String errorCode,
            String message,
            String path) throws IOException {
        response.setStatus(status.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiErrorResponse body = ApiErrorResponse.of(status.value(), errorCode, message, path);
        objectMapper.writeValue(response.getWriter(), body);
    }
}
