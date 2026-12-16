package com.example.warehouse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.warehouse.common.ApiResponse;
import com.example.warehouse.dto.ProductCreateRequest;
import com.example.warehouse.dto.ProductVO;
import com.example.warehouse.dto.StatusChangeRequest;
import com.example.warehouse.dto.StockChangeRequest;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.StockRecord;
import com.example.warehouse.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** 1. 新增商品 */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Product> create(@Valid @RequestBody ProductCreateRequest req) {
        return ApiResponse.ok(productService.create(req));
    }

    /** 2. 查询单个 */
    @GetMapping("/{id}")
    public ApiResponse<Product> get(@PathVariable Long id) {
        return ApiResponse.ok(productService.getById(id));
    }

    /** 9. 修改上下架状态（第 4 周新增） */
    @PatchMapping("/{id}/status")
    public ApiResponse<Product> changeStatus(@PathVariable Long id,
                                             @Valid @RequestBody StatusChangeRequest req) {
        return ApiResponse.ok(productService.changeStatus(id, req.getStatus()));
    }

    /** 8. 联表查询：商品列表带分类名称（第 4 周新增） */
    @GetMapping("/with-category")
    public ApiResponse<List<ProductVO>> listWithCategory() {
        return ApiResponse.ok(productService.listWithCategory());
    }

    /** 3. 分页列表 */
    @GetMapping
    public ApiResponse<IPage<Product>> page(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.ok(productService.page(pageNo, pageSize, null));
    }

    /** 4. 修改 */
    @PutMapping("/{id}")
    public ApiResponse<Product> update(@PathVariable Long id,
                                       @Valid @RequestBody ProductCreateRequest req) {
        return ApiResponse.ok(productService.update(id, req));
    }

    /** 5. 删除 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ApiResponse.ok(null);
    }

    /** 6. 入库 */
    @PostMapping("/{id}/stock-in")
    public ApiResponse<StockRecord> stockIn(@PathVariable Long id,
                                            @Valid @RequestBody StockChangeRequest req) {
        return ApiResponse.ok(productService.stockIn(id, req));
    }

    /** 7. 出库 */
    @PostMapping("/{id}/stock-out")
    public ApiResponse<StockRecord> stockOut(@PathVariable Long id,
                                             @Valid @RequestBody StockChangeRequest req) {
        return ApiResponse.ok(productService.stockOut(id, req));
    }
}
