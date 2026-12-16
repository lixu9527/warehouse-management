package com.example.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.warehouse.dto.ProductVO;
import com.example.warehouse.entity.Product;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 联表查询：商品 + 分类名称。
     * LEFT JOIN 保证没有分类的商品也能查出来（c.name 为 null）。
     * p.* 带出商品全部字段，c.name 起别名 category_name，
     * MyBatis-Plus 默认开启下划线转驼峰，自动映射到 ProductVO.categoryName。
     */
    @Select("SELECT p.*, c.name AS category_name " +
            "FROM product p " +
            "LEFT JOIN category c ON p.category_id = c.id " +
            "WHERE p.deleted = 0 AND (c.deleted = 0 OR c.deleted IS NULL) " +
            "ORDER BY p.id")
    List<ProductVO> selectWithCategory();
}
