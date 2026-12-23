package com.example.warehouse.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 第 5 周：验证统一异常与返回格式，补齐「参数错误 / 数据不存在」两类测试。
 * 所有错误都必须返回 {code, message, data} 结构，而不是 Spring 默认错误页。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiExceptionHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    // ---------- 参数错误（400） ----------

    @Test
    void malformedJsonReturnsUnified400() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message", containsString("请求体格式错误")));
    }

    @Test
    void invalidPathIdReturnsUnified400() throws Exception {
        mockMvc.perform(get("/api/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message", containsString("类型不正确")));
    }

    @Test
    void invalidPageParamReturnsUnified400() throws Exception {
        mockMvc.perform(get("/api/stock-records?pageNo=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message", containsString("类型不正确")));
    }

    @Test
    void beanValidationReturnsUnified400() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"sku\":\"SKU-X\",\"price\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message", containsString("商品名称不能为空")));
    }

    @Test
    void unsupportedMethodReturnsUnified405() throws Exception {
        mockMvc.perform(patch("/api/stock-records"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value(405))
                .andExpect(jsonPath("$.message", containsString("不支持的请求方法")));
    }

    // ---------- 数据不存在（404） ----------

    @Test
    void missingProductReturnsUnified404() throws Exception {
        mockMvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message", containsString("商品不存在")));
    }

    @Test
    void missingSupplierReturnsUnified404() throws Exception {
        mockMvc.perform(get("/api/suppliers/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    void missingOrderReturnsUnified404() throws Exception {
        mockMvc.perform(get("/api/stock-orders/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    void stockOutOnMissingProductReturnsUnified404() throws Exception {
        mockMvc.perform(post("/api/products/999999/stock-out")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":1,\"remark\":\"测试\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    // ---------- 正常响应（200） ----------

    @Test
    void successResponseKeepsUnifiedShape() throws Exception {
        mockMvc.perform(get("/api/products?pageNo=1&pageSize=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data.records").isArray());
    }
}
