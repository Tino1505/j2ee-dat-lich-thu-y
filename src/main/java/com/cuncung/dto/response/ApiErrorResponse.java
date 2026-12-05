package com.cuncung.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Cấu trúc JSON chuẩn trả về khi RESTful API (/api/**) phát sinh lỗi.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiErrorResponse(
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors,
        LocalDateTime timestamp) {

    public static ApiErrorResponse of(int status, String error, String message, String path) {
        return new ApiErrorResponse(status, error, message, path, null, LocalDateTime.now());
    }

    public static ApiErrorResponse ofValidation(
            int status, String error, String message, String path, Map<String, String> fieldErrors) {
        return new ApiErrorResponse(status, error, message, path, fieldErrors, LocalDateTime.now());
    }
}
