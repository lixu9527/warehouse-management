package com.example.warehouse.controller;

import com.example.warehouse.common.ApiResponse;
import com.example.warehouse.dto.SupplierCreateRequest;
import com.example.warehouse.entity.Supplier;
import com.example.warehouse.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Supplier> create(@Valid @RequestBody SupplierCreateRequest request) {
        return ApiResponse.ok(supplierService.create(request));
    }

    @GetMapping
    public ApiResponse<List<Supplier>> list() {
        return ApiResponse.ok(supplierService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<Supplier> get(@PathVariable("id") Long id) {
        return ApiResponse.ok(supplierService.getById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<Supplier> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody SupplierCreateRequest request) {
        return ApiResponse.ok(supplierService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        supplierService.delete(id);
        return ApiResponse.ok(null);
    }
}