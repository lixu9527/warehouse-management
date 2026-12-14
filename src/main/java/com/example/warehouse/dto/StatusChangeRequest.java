package com.example.warehouse.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 商品上下架状态修改请求。
 */
public class StatusChangeRequest {

    @NotNull(message = "状态不能为空")
    private Integer status;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
