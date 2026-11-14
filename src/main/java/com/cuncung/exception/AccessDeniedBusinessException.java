package com.cuncung.exception;

/**
 * Ngoại lệ ném ra khi người dùng cố truy cập hoặc sửa dữ liệu không thuộc quyền sở hữu (HTTP 403).
 */
public class AccessDeniedBusinessException extends BusinessException {

    public AccessDeniedBusinessException(String message) {
        super(message);
    }
}

