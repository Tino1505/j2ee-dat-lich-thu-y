package com.cuncung.platform.presentation.error;

import com.cuncung.platform.error.AccessDeniedBusinessException;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.error.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(org.springframework.dao.OptimisticLockingFailureException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public String handleConcurrentUpdate(Exception ex, Model model) {
    model.addAttribute("errorTitle", "Dữ liệu vừa thay đổi");
    model.addAttribute(
        "errorMessage", "Một người khác vừa cập nhật thông tin này. Tải lại trang trước khi lưu.");
    return "error/500";
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public String handleNotFound(
      ResourceNotFoundException ex, HttpServletRequest request, Model model) {
    log.warn(
        "Không tìm thấy tài nguyên tại {}: {}",
        request.getRequestURI(),
        ex.getClass().getSimpleName());
    model.addAttribute("statusCode", 404);
    model.addAttribute("errorTitle", "Không tìm thấy nội dung");
    model.addAttribute("errorMessage", ex.getMessage());
    model.addAttribute("requestUri", request.getRequestURI());
    return "error/404";
  }

  @ExceptionHandler(AccessDeniedBusinessException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public String handleAccessDeniedBusiness(
      AccessDeniedBusinessException ex, HttpServletRequest request, Model model) {
    log.warn(
        "Từ chối truy cập nghiệp vụ tại {}: {}",
        request.getRequestURI(),
        ex.getClass().getSimpleName());
    model.addAttribute("statusCode", 403);
    model.addAttribute("errorTitle", "Không có quyền truy cập");
    model.addAttribute("errorMessage", ex.getMessage());
    model.addAttribute("requestUri", request.getRequestURI());
    return "error/403";
  }

  @ExceptionHandler(BusinessException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public String handleBusinessException(
      BusinessException ex, HttpServletRequest request, Model model) {
    log.warn("Lỗi nghiệp vụ tại {}: {}", request.getRequestURI(), ex.getClass().getSimpleName());
    model.addAttribute("statusCode", 400);
    model.addAttribute("errorTitle", "Không thể thực hiện yêu cầu");
    model.addAttribute("errorMessage", ex.getMessage());
    model.addAttribute("requestUri", request.getRequestURI());
    return "error/500";
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public String handleDataIntegrityViolation(
      DataIntegrityViolationException ex, HttpServletRequest request, Model model) {
    log.warn(
        "Xung đột ràng buộc dữ liệu tại {}: {}",
        request.getRequestURI(),
        ex.getClass().getSimpleName());
    model.addAttribute("statusCode", 409);
    model.addAttribute("errorTitle", "Xung đột dữ liệu");
    model.addAttribute(
        "errorMessage",
        "Dữ liệu gửi lên bị trùng lặp hoặc vi phạm ràng buộc hệ thống. Vui lòng kiểm tra lại.");
    model.addAttribute("requestUri", request.getRequestURI());
    return "error/500";
  }
}
