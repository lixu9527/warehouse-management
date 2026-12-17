package com.example.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.warehouse.entity.StockOrderComment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

public interface StockOrderCommentMapper extends BaseMapper<StockOrderComment> {
    @Delete("DELETE FROM stock_order_comment WHERE order_id = #{orderId}")
    void deleteAllForOrder(@Param("orderId") Long orderId);
}
