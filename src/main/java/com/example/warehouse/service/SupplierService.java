package com.example.warehouse.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.warehouse.dto.SupplierCreateRequest;
import com.example.warehouse.entity.Supplier;
import com.example.warehouse.exception.ResourceNotFoundException;
import com.example.warehouse.mapper.SupplierMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierMapper supplierMapper;

    public SupplierService(SupplierMapper supplierMapper) {
        this.supplierMapper = supplierMapper;
    }

    public Supplier create(SupplierCreateRequest request) {
        Supplier supplier = new Supplier();
        supplier.setName(request.name());
        supplier.setContactName(request.contactName());
        supplier.setPhone(request.phone());
        supplierMapper.insert(supplier);
        return getById(supplier.getId());
    }

    public Supplier getById(Long id) {
        Supplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new ResourceNotFoundException("供应商不存在，ID：" + id);
        }
        return supplier;
    }

    public List<Supplier> list() {
        return supplierMapper.selectList(
                Wrappers.<Supplier>lambdaQuery().orderByAsc(Supplier::getId)
        );
    }

    public Supplier update(Long id, SupplierCreateRequest request) {
        int updated = supplierMapper.update(
                null,
                Wrappers.<Supplier>lambdaUpdate()
                        .eq(Supplier::getId, id)
                        .set(Supplier::getName, request.name())
                        .set(Supplier::getContactName, request.contactName())
                        .set(Supplier::getPhone, request.phone())
                        .set(Supplier::getUpdatedAt, java.time.LocalDateTime.now())
        );
        if (updated == 0) {
            throw new ResourceNotFoundException("供应商不存在，ID：" + id);
        }
        return getById(id);
    }

    public void delete(Long id) {
        if (supplierMapper.deleteById(id) == 0) {
            throw new ResourceNotFoundException("供应商不存在，ID：" + id);
        }
    }
}