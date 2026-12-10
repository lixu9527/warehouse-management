package com.example.warehouse.controller;

import com.example.warehouse.entity.Product;
import com.example.warehouse.mapper.ProductMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ProductMapper productMapper;

    private String createJson(String name, String sku, int stock) throws Exception {
        return objectMapper.writeValueAsString(java.util.Map.of(
                "name", name, "sku", sku,
                "price", new BigDecimal("10.00"), "stock", stock));
    }

    @Test
    @Order(1)
    @Transactional
    void createReturns201() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson("Web商品", "SKU-W1", 8)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sku").value("SKU-W1"));
    }

    @Test
    @Order(2)
    @Transactional
    void validationRejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson("", "SKU-BAD", 8)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(3)
    @Transactional
    void getByIdReturnsProduct() throws Exception {
        Product p = new Product();
        p.setName("查询商品"); p.setSku("SKU-G1"); p.setPrice(new BigDecimal("5")); p.setStock(2);
        productMapper.insert(p);

        mockMvc.perform(get("/api/products/{id}", p.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("查询商品"));
    }

    @Test
    @Order(4)
    @Transactional
    void pageReturnsRecords() throws Exception {
        mockMvc.perform(get("/api/products").param("pageNo", "1").param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    @Order(5)
    @Transactional
    void stockInEndpointWorks() throws Exception {
        Product p = new Product();
        p.setName("入库端点"); p.setSku("SKU-SI"); p.setPrice(new BigDecimal("5")); p.setStock(10);
        productMapper.insert(p);

        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "quantity", 5, "operator", "tester", "remark", "Web入库"));
        mockMvc.perform(post("/api/products/{id}/stock-in", p.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recordType").value("IN"))
                .andExpect(jsonPath("$.data.afterStock").value(15));
    }

    @Test
    @Order(6)
    @Transactional
    void stockOutInsufficientReturns400() throws Exception {
        Product p = new Product();
        p.setName("出库端点"); p.setSku("SKU-SO"); p.setPrice(new BigDecimal("5")); p.setStock(2);
        productMapper.insert(p);

        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "quantity", 99, "operator", "tester", "remark", "超量"));
        mockMvc.perform(post("/api/products/{id}/stock-out", p.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }
}
