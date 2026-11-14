package com.cuncung.controller.publicsite;

import com.cuncung.dto.request.RegisterRequest;
import com.cuncung.exception.BusinessException;
import com.cuncung.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller phục vụ Đăng nhập (/login), Đăng ký Khách hàng (/register)
 * và trang Từ chối truy cập (/access-denied).
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerSubmit(
            @Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            authService.registerCustomer(registerRequest);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đăng ký tài khoản thành công! Vui lòng đăng nhập và xác thực số điện thoại bằng mã OTP.");
            return "redirect:/login?registered=true";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied(HttpServletResponse response, Model model) {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        model.addAttribute("statusCode", 403);
        model.addAttribute("errorTitle", "403 – Không có quyền truy cập");
        model.addAttribute(
                "errorMessage",
                "Tài khoản hiện tại của bạn không có quyền truy cập vào khu vực này.");
        return "error/403";
    }
}

