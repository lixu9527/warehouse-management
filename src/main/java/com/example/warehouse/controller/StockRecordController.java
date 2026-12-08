package com.example.warehouse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.warehouse.common.ApiResponse;
import com.example.warehouse.entity.StockRecord;
import com.example.warehouse.mapper.StockRecordMapper;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-records")
public class StockRecordController {

    private final StockRecordMapper stockRecordMapper;

    public StockRecordController(StockRecordMapper stockRecordMapper) {
        this.stockRecordMapper = stockRecordMapper;
    }

    /** 8. 出入库流水分页查询 */
    @GetMapping
    public ApiResponse<IPage<StockRecord>> records(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<StockRecord> page = new Page<>(pageNo, pageSize);
        return ApiResponse.ok(stockRecordMapper.selectPage(page, null));
    }
}
