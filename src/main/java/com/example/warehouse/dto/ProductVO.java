package com.example.warehouse.dto;

import com.example.warehouse.entity.Product;

/**
 * 商品视图对象：商品信息 + 所属分类名称。
 * 用于联表查询结果，避免改动 Product 实体（实体只映射单表）。
 */
public class ProductVO extends Product {

    /** 从 category 表联表带出的分类名称 */
    private String categoryName;

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}
