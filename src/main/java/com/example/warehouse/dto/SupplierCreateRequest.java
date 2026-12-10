package com.example.warehouse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupplierCreateRequest(
        @NotBlank(message = "供应商名称不能为空")
        @Size(max = 128, message = "供应商名称不能超过128个字符")
        String name,

        @Size(max = 64, message = "联系人不能超过64个字符")
        String contactName,

        @Size(max = 32, message = "联系电话不能超过32个字符")
        String phone
) {
}