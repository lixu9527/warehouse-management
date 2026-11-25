package com.example.scaffold.common;

/**
 * 统一响应结构：所有接口都返回这个格式。
 *
 * @param code    业务状态码，0 表示成功，非 0 表示各类业务错误
 * @param message 提示信息
 * @param data    业务数据（可为 null）
 */
public record ApiResponse<T>(int code, String message, T data) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(0, "success", data);
    }

    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(0, "success", null);
    }

    public static <T> ApiResponse<T> fail(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
