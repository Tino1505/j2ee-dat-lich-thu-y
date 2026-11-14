package com.cuncung.exception;

/**
 * Ngoại lệ cơ sở cho mọi vi phạm quy tắc nghiệp vụ (Business Rule) trong hệ thống.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}

