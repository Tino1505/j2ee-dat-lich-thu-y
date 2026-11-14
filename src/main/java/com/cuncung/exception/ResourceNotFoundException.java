package com.cuncung.exception;

/**
 * Ngoại lệ ném ra khi không tìm thấy tài nguyên theo ID / mã / slug (HTTP 404).
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

