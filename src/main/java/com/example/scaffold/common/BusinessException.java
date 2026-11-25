package com.example.scaffold.common;

/**
 * 业务异常：Service 层做业务校验失败时抛出，
 * 由 GlobalExceptionHandler 统一转成 ApiResponse 返回给前端。
 */
public class BusinessException extends RuntimeException {

    /** HTTP 状态码，如 400、404 */
    private final int status;

    public BusinessException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
