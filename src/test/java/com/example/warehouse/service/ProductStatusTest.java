package com.example.warehouse.service;

import com.example.warehouse.dto.ProductCreateRequest;
import com.example.warehouse.dto.StockChangeRequest;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.StockRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 第 4 周：商品上下架状态修改 + 下架商品禁止出库的业务校验。
 */
@SpringBootTest
class ProductStatusTest {

    @Autowired
    private ProductService productService;

    private Product newProduct(String sku) {
        ProductCreateRequest req = new ProductCreateRequest();
        req.setName("状态测试商品");
        req.setSku(sku);
        req.setPrice(new BigDecimal("10.00"));
        req.setStock(20);
        return productService.create(req);
    }

    private StockChangeRequest change(int qty) {
        StockChangeRequest r = new StockChangeRequest();
        r.setQuantity(qty);
        r.setOperator("tester");
        return r;
    }

    @Test
    @Transactional
    void changeStatusToOffShelf() {
        Product p = newProduct("STATUS-OFF-1");
        assertEquals(1, p.getStatus(), "新增商品默认上架");

        Product changed = productService.changeStatus(p.getId(), 0);
        assertEquals(0, changed.getStatus(), "应改为下架");
        assertEquals(0, productService.getById(p.getId()).getStatus(), "状态应已落库");
    }

    @Test
    @Transactional
    void invalidStatusRejected() {
        Product p = newProduct("STATUS-BAD-1");
        assertThrows(IllegalArgumentException.class,
                () -> productService.changeStatus(p.getId(), 9), "非 0/1 的状态应被拒绝");
        assertThrows(IllegalArgumentException.class,
                () -> productService.changeStatus(p.getId(), null), "空状态应被拒绝");
    }

    @Test
    @Transactional
    void offShelfProductCannotStockOut() {
        Product p = newProduct("STATUS-OUT-1");
        productService.changeStatus(p.getId(), 0); // 下架

        assertThrows(IllegalArgumentException.class,
                () -> productService.stockOut(p.getId(), change(5)), "下架商品禁止出库");
        assertEquals(20, productService.getById(p.getId()).getStock(), "库存不应变化");
    }

    @Test
    @Transactional
    void onShelfProductCanStockOut() {
        Product p = newProduct("STATUS-OUT-2");
        Product changed = productService.changeStatus(p.getId(), 1); // 重新上架
        assertEquals(1, changed.getStatus());

        StockRecord rec = productService.stockOut(p.getId(), change(3));
        assertEquals(17, rec.getAfterStock(), "上架商品可正常出库");
    }
}
