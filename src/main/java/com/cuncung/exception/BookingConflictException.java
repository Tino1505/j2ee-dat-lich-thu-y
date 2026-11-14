package com.cuncung.exception;

/**
 * Ngoại lệ ném ra khi khung giờ đặt lịch đã bị trùng bác sĩ, hết chỗ grooming hoặc trùng lịch thú cưng.
 */
public class BookingConflictException extends BusinessException {

    public BookingConflictException(String message) {
        super(message);
    }
}

