package com.example.warehouse.service;

import com.example.warehouse.dto.ProductCreateRequest;
import com.example.warehouse.exception.InsufficientStockException;
import com.example.warehouse.mapper.StockRecordMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class StockOrderServiceTest {
    @Autowired private StockOrderService orders;
    @Autowired private ProductService products;
    @Autowired private StockRecordMapper records;

    @Test
    @Transactional
    void detailContainsItemsAndActiveComments() {
        Long product = product(10);
        Long order = orders.create("IN").getId();
        orders.addItem(order, product, 2);
        Long comment = orders.addComment(order, "已核对").getId();
        assertEquals(1, orders.detail(order).items().size());
        assertEquals("已核对", orders.detail(order).comments().get(0).getContent());
        orders.deleteComment(order, comment);
        assertTrue(orders.detail(order).comments().isEmpty());
        orders.delete(order);
    }

    @Test
    @Transactional
    void pagesByTypeAndStatus() {
        Long draft = orders.create("OUT").getId();
        Long completed = orders.create("OUT").getId();
        orders.addItem(completed, product(10), 1);
        orders.confirm(completed);
        assertEquals(draft, orders.page(1, 1, "OUT", "DRAFT").getRecords().get(0).getId());
    }

    @Test
    @Transactional
    void confirmsOnlyOnce() {
        Long product = product(10);
        Long order = orders.create("OUT").getId();
        orders.addItem(order, product, 3);

        assertEquals("CONFIRMED", orders.confirm(order).getStatus());
        assertEquals(7, products.getById(product).getStock());
        assertThrows(IllegalArgumentException.class, () -> orders.confirm(order));
    }

    @Test
    void rollsBackEarlierItemsWhenLaterItemFails() {
        Long first = product(10);
        Long second = product(1);
        Long order = orders.create("OUT").getId();
        try {
            orders.addItem(order, first, 2);
            orders.addItem(order, second, 2);
            long previousRecords = records.selectCount(null);
            assertThrows(InsufficientStockException.class, () -> orders.confirm(order));
            assertEquals("DRAFT", orders.detail(order).order().getStatus());
            assertEquals(10, products.getById(first).getStock());
            assertEquals(1, products.getById(second).getStock());
            assertEquals(previousRecords, records.selectCount(null));
        } finally {
            orders.delete(order);
            products.delete(first);
            products.delete(second);
        }
    }

    private Long product(int stock) {
        ProductCreateRequest request = new ProductCreateRequest();
        request.setName("测试商品");
        request.setSku(UUID.randomUUID().toString());
        request.setPrice(BigDecimal.ONE);
        request.setStock(stock);
        return products.create(request).getId();
    }
}
