package com.example.warehouse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.warehouse.common.ApiResponse;
import com.example.warehouse.dto.StockOrderCommentRequest;
import com.example.warehouse.entity.StockOrder;
import com.example.warehouse.entity.StockOrderComment;
import com.example.warehouse.entity.StockOrderItem;
import com.example.warehouse.service.StockOrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-orders")
public class StockOrderController {
    private final StockOrderService service;

    public StockOrderController(StockOrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<StockOrder> create(@Valid @RequestBody OrderRequest request) {
        return ApiResponse.ok(service.create(request.orderType()));
    }

    @GetMapping
    public ApiResponse<IPage<StockOrder>> page(@RequestParam(defaultValue = "1") int pageNo,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              @RequestParam(required = false) String orderType,
                                              @RequestParam(required = false) String status) {
        return ApiResponse.ok(service.page(pageNo, pageSize, orderType, status));
    }

    @GetMapping("/{id}")
    public ApiResponse<StockOrderService.Detail> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<StockOrder> update(@PathVariable Long id, @Valid @RequestBody OrderRequest request) {
        return ApiResponse.ok(service.changeType(id, request.orderType()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<StockOrderItem> addItem(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return ApiResponse.ok(service.addItem(id, request.productId(), request.quantity()));
    }

    @PutMapping("/{id}/items/{itemId}")
    public ApiResponse<StockOrderItem> updateItem(@PathVariable Long id, @PathVariable Long itemId,
                                                 @Valid @RequestBody ItemRequest request) {
        return ApiResponse.ok(service.updateItem(id, itemId, request.productId(), request.quantity()));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ApiResponse<Void> deleteItem(@PathVariable Long id, @PathVariable Long itemId) {
        service.deleteItem(id, itemId);
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<StockOrderComment> addComment(@PathVariable Long id,
                                                    @Valid @RequestBody StockOrderCommentRequest request) {
        return ApiResponse.ok(service.addComment(id, request.content()));
    }

    @PutMapping("/{id}/comments/{commentId}")
    public ApiResponse<StockOrderComment> updateComment(@PathVariable Long id, @PathVariable Long commentId,
                                                       @Valid @RequestBody StockOrderCommentRequest request) {
        return ApiResponse.ok(service.updateComment(id, commentId, request.content()));
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    public ApiResponse<Void> deleteComment(@PathVariable Long id, @PathVariable Long commentId) {
        service.deleteComment(id, commentId);
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/confirm")
    public ApiResponse<StockOrder> confirm(@PathVariable Long id) {
        return ApiResponse.ok(service.confirm(id));
    }

    public record OrderRequest(@NotNull @Pattern(regexp = "IN|OUT") String orderType) {}

    public record ItemRequest(@NotNull @Positive Long productId, @NotNull @Positive Integer quantity) {}
}
