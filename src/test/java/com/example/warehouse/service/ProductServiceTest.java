package com.example.warehouse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.warehouse.dto.ProductCreateRequest;
import com.example.warehouse.dto.StockChangeRequest;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.StockRecord;
import com.example.warehouse.exception.InsufficientStockException;
import com.example.warehouse.exception.ResourceNotFoundException;
import com.example.warehouse.mapper.ProductMapper;
import com.example.warehouse.mapper.StockRecordMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductServiceTest {

    @Autowired
    private ProductService productService;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private StockRecordMapper stockRecordMapper;

    private ProductCreateRequest req(String name, String sku, int stock) {
        ProductCreateRequest r = new ProductCreateRequest();
        r.setName(name);
        r.setSku(sku);
        r.setPrice(new BigDecimal("10.00"));
        r.setStock(stock);
        return r;
    }

    private StockChangeRequest change(int qty, String remark) {
        StockChangeRequest r = new StockChangeRequest();
        r.setQuantity(qty);
        r.setOperator("tester");
        r.setRemark(remark);
        return r;
    }

    @Test
    @Order(1)
    @Transactional
    void createAndGet() {
        Product p = productService.create(req("测试商品A", "SKU-T1", 30));
        assertNotNull(p.getId(), "insert 后应生成主键");
        Product got = productService.getById(p.getId());
        assertEquals("测试商品A", got.getName());
        assertEquals(30, got.getStock());
    }

    @Test
    @Order(2)
    @Transactional
    void updateProduct() {
        Product p = productService.create(req("测试商品B", "SKU-T2", 5));
        ProductCreateRequest upd = req("测试商品B改名", "SKU-T2-NEW", 5);
        Product changed = productService.update(p.getId(), upd);
        assertEquals("测试商品B改名", changed.getName());
        assertEquals("SKU-T2-NEW", changed.getSku());
    }

    @Test
    @Order(3)
    @Transactional
    void deleteProduct() {
        Product p = productService.create(req("测试商品C", "SKU-T3", 5));
        productService.delete(p.getId());
        // 逻辑删除后 selectById 应查不到
        assertThrows(ResourceNotFoundException.class, () -> productService.getById(p.getId()));
    }

    @Test
    @Order(4)
    @Transactional
    void pageQuery() {
        productService.create(req("分页1", "SKU-P1", 1));
        productService.create(req("分页2", "SKU-P2", 2));
        IPage<Product> page = productService.page(1, 1, null);
        assertEquals(1, page.getRecords().size(), "每页 1 条");
        assertTrue(page.getTotal() >= 2, "总数至少 2");
    }

    @Test
    @Order(5)
    @Transactional
    void stockInIncreasesStockAndWritesRecord() {
        Product p = productService.create(req("入库测试", "SKU-IN", 10));
        StockRecord rec = productService.stockIn(p.getId(), change(5, "采购入库"));
        assertEquals("IN", rec.getRecordType());
        assertEquals(10, rec.getBeforeStock());
        assertEquals(15, rec.getAfterStock());
        Product after = productService.getById(p.getId());
        assertEquals(15, after.getStock(), "库存应增加");
        assertNotNull(rec.getId(), "流水应写入成功");
    }

    @Test
    @Order(6)
    @Transactional
    void stockOutDecreasesStockAndWritesRecord() {
        Product p = productService.create(req("出库测试", "SKU-OUT", 20));
        StockRecord rec = productService.stockOut(p.getId(), change(7, "销售出库"));
        assertEquals("OUT", rec.getRecordType());
        assertEquals(13, rec.getAfterStock());
        assertEquals(13, productService.getById(p.getId()).getStock());
    }

    @Test
    @Order(7)
    @Transactional
    void stockOutInsufficientThrows() {
        Product p = productService.create(req("库存不足测试", "SKU-LOW", 3));
        assertThrows(InsufficientStockException.class,
                () -> productService.stockOut(p.getId(), change(10, "超量出库")));
        assertEquals(3, productService.getById(p.getId()).getStock(), "库存不应被扣减");
    }

    /**
     * 事务回滚验证（本周核心）：
     * 故意让"写流水"在"改库存"之后失败，验证库存变更被回滚。
     * 做法：插入一条 remark 超长的流水，触发数据库字段长度限制异常，
     * 观察同一事务内已经 update 的库存是否回滚。
     */
    @Test
    @Order(8)
    void transactionRollbackWhenRecordFails() {
        // 这个测试不用 @Transactional，自己控制事务边界
        Product p = productService.create(req("事务回滚测试", "SKU-TX", 50));
        Long pid = p.getId();
        int stockBefore = productService.getById(pid).getStock();
        long recordsBefore = stockRecordMapper.selectCount(null);

        // remark 长度 255，插入 300 字符的备注 → H2/MySQL 会抛异常
        StockChangeRequest bad = change(5, "X".repeat(300));
        assertThrows(Exception.class, () -> productService.stockIn(pid, bad));

        // 回滚后：库存没变、流水没增加
        assertEquals(stockBefore, productService.getById(pid).getStock(),
                "异常后库存必须回滚");
        assertEquals(recordsBefore, stockRecordMapper.selectCount(null),
                "异常后流水必须回滚");
    }
}
