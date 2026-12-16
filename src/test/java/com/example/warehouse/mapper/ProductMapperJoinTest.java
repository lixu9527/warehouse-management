package com.example.warehouse.mapper;

import com.example.warehouse.dto.ProductVO;
import com.example.warehouse.entity.Category;
import com.example.warehouse.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 第 4 周：验证商品与分类的联表查询。
 * 用 @Transactional 让每个测试的数据自动回滚，不污染其他测试。
 */
@SpringBootTest
class ProductMapperJoinTest {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private CategoryMapper categoryMapper;

    @Test
    @Transactional
    void selectWithCategoryBringsCategoryName() {
        // 1. 造一条分类
        Category cat = new Category();
        cat.setName("联表测试分类");
        cat.setCode("JOIN-TEST-CAT");
        categoryMapper.insert(cat);

        // 2. 造一条商品，指向上面的分类
        Product p = new Product();
        p.setName("联表测试商品");
        p.setSku("JOIN-TEST-SKU");
        p.setCategoryId(cat.getId());
        p.setPrice(new BigDecimal("9.99"));
        p.setStock(1);
        productMapper.insert(p);

        // 3. 调联表查询
        List<ProductVO> list = productMapper.selectWithCategory();

        // 4. 断言：能在结果里找到这条商品，且带出了分类名
        ProductVO found = list.stream()
                .filter(v -> "JOIN-TEST-SKU".equals(v.getSku()))
                .findFirst()
                .orElse(null);
        assertNotNull(found, "联表结果应包含刚插入的商品");
        assertEquals("联表测试分类", found.getCategoryName(), "应带出分类名称");
    }

    @Test
    @Transactional
    void selectWithCategoryKeepsProductWithoutCategory() {
        // 没有分类的商品也要查得出来（LEFT JOIN 的意义）
        Product p = new Product();
        p.setName("无分类商品");
        p.setSku("NO-CAT-SKU");
        p.setPrice(new BigDecimal("1.00"));
        p.setStock(0);
        productMapper.insert(p);

        List<ProductVO> list = productMapper.selectWithCategory();
        ProductVO found = list.stream()
                .filter(v -> "NO-CAT-SKU".equals(v.getSku()))
                .findFirst()
                .orElse(null);
        assertNotNull(found, "LEFT JOIN 应保留无分类商品");
        assertNull(found.getCategoryName(), "无分类时分类名应为 null");
    }
}
