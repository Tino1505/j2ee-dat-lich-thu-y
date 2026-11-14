package com.cuncung.exception;

/**
 * Ngoại lệ ném ra khi sản phẩm hoặc thú cưng đang bán không đủ số lượng tồn kho.
 */
public class OutOfStockException extends BusinessException {

    public OutOfStockException(String message) {
        super(message);
    }
}

