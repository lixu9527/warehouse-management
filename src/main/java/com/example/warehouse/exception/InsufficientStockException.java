package com.example.warehouse.exception;

/**
 * 库存不足：出库数量大于当前库存时抛出。
 */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
