package com.example.warehouse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StockOrderControllerTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;

    @Test
    void createsOrderAndReadsCommentThroughDetailEndpoint() throws Exception {
        String response = mvc.perform(post("/api/stock-orders").contentType(APPLICATION_JSON)
                        .content("{\"orderType\":\"OUT\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long orderId = json.readTree(response).path("data").path("id").asLong();
        mvc.perform(post("/api/stock-orders/{id}/comments", orderId).contentType(APPLICATION_JSON)
                        .content("{\"content\":\"checked\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/stock-orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.order.status").value("DRAFT"))
                .andExpect(jsonPath("$.data.items").isEmpty())
                .andExpect(jsonPath("$.data.comments[0].content").value("checked"));
    }
}
