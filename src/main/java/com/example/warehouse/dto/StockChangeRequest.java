package com.example.warehouse.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 入库 / 出库共用：数量 + 操作人 + 备注。
 */
public class StockChangeRequest {
    @NotNull(message = "变动数量不能为空")
    @Min(value = 1, message = "变动数量必须大于 0")
    private Integer quantity;

    private String operator;

    @NotBlank(message = "备注不能为空")
    private String remark;

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
