package com.example.warehouse.service;

import com.example.warehouse.dto.SupplierCreateRequest;
import com.example.warehouse.entity.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import com.example.warehouse.exception.ResourceNotFoundException;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
@SpringBootTest
@Transactional
class SupplierServiceTest {

    @Autowired
    private SupplierService supplierService;

    @Test
    void createsSupplierAndFindsItById() {
        Supplier created = supplierService.create(
                new SupplierCreateRequest("测试供应商", "张三", "020-12345678")
        );

        assertNotNull(created.getId());

        Supplier found = supplierService.getById(created.getId());
        assertEquals("测试供应商", found.getName());
        assertEquals("张三", found.getContactName());
        assertEquals("020-12345678", found.getPhone());
    }
    @Test
    void updatesNameAndClearsOptionalFields() {
        Supplier created = supplierService.create(
                new SupplierCreateRequest("原供应商", "张三", "020-12345678")
        );

        supplierService.update(
                created.getId(),
                new SupplierCreateRequest("新供应商", null, null)
        );

        Supplier found = supplierService.getById(created.getId());
        assertEquals("新供应商", found.getName());
        assertNull(found.getContactName());
        assertNull(found.getPhone());
    }

    @Test
    void hidesSupplierAfterDeletion() {
        Supplier created = supplierService.create(
                new SupplierCreateRequest("待删除供应商", null, null)
        );

        supplierService.delete(created.getId());

        assertThrows(
                ResourceNotFoundException.class,
                () -> supplierService.getById(created.getId())
        );
    }
}