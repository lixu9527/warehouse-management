package com.example.warehouse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.warehouse.dto.ProductCreateRequest;
import com.example.warehouse.dto.ProductVO;
import com.example.warehouse.dto.StockChangeRequest;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.StockRecord;
import com.example.warehouse.exception.InsufficientStockException;
import com.example.warehouse.exception.ResourceNotFoundException;
import com.example.warehouse.mapper.ProductMapper;
import com.example.warehouse.mapper.StockRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductMapper productMapper;
    private final StockRecordMapper stockRecordMapper;

    public ProductService(ProductMapper productMapper, StockRecordMapper stockRecordMapper) {
        this.productMapper = productMapper;
        this.stockRecordMapper = stockRecordMapper;
    }

    /** 新增商品 */
    public Product create(ProductCreateRequest req) {
        Product p = new Product();
        p.setName(req.getName());
        p.setSku(req.getSku());
        p.setCategoryId(req.getCategoryId());
        p.setSpec(req.getSpec());
        p.setUnit(req.getUnit());
        p.setPrice(req.getPrice());
        p.setStock(req.getStock() == null ? 0 : req.getStock());
        p.setStatus(1); // 新增商品默认上架
        productMapper.insert(p);
        return p;
    }

    /** 按 ID 查询 */
    public Product getById(Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) {
            throw new ResourceNotFoundException("商品不存在，id=" + id);
        }
        return p;
    }

    /**
     * 联表查询：商品列表带出分类名称（第 4 周新增）。
     * 直接把 Mapper 的联表结果透出，Service 层不加额外业务逻辑。
     */
    public List<ProductVO> listWithCategory() {
        return productMapper.selectWithCategory();
    }

    /** 分页查询 */
    public IPage<Product> page(int pageNo, int pageSize, String name) {
        Page<Product> page = new Page<>(pageNo, pageSize);
        // 简单起见：name Keyword 查询放到 Controller 用 QueryWrapper，这里先给全量分页
        return productMapper.selectPage(page, null);
    }

    /** 修改商品基本信息 */
    public Product update(Long id, ProductCreateRequest req) {
        Product p = getById(id);
        p.setName(req.getName());
        p.setSku(req.getSku());
        p.setCategoryId(req.getCategoryId());
        p.setSpec(req.getSpec());
        p.setUnit(req.getUnit());
        p.setPrice(req.getPrice());
        productMapper.updateById(p);
        return p;
    }

    /**
     * 修改商品上下架状态（第 4 周新增）。
     * status 只允许 1（上架）或 0（下架）。
     */
    public Product changeStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new IllegalArgumentException("状态只能是 1(上架) 或 0(下架)");
        }
        Product p = getById(id);
        p.setStatus(status);
        productMapper.updateById(p);
        return p;
    }

    /** 删除（逻辑删除，因为 Product.deleted 标了 @TableLogic） */
    public void delete(Long id) {
        getById(id);
        productMapper.deleteById(id);
    }

    /**
     * 入库：库存增加 + 写流水。
     * @Transactional 保证两步要么都成，要么都回滚。
     */
    @Transactional(rollbackFor = Exception.class)
    public StockRecord stockIn(Long productId, StockChangeRequest req) {
        Product p = getById(productId);
        int before = p.getStock();
        int after = before + req.getQuantity();

        p.setStock(after);
        productMapper.updateById(p);

        StockRecord record = buildRecord(productId, "IN", req.getQuantity(), before, after, req);
        stockRecordMapper.insert(record);
        return record;
    }

    /**
     * 出库：校验库存 → 扣减 → 写流水。
     * 库存不足抛异常时，事务回滚（流水不会留下）。
     */
    @Transactional(rollbackFor = Exception.class)
    public StockRecord stockOut(Long productId, StockChangeRequest req) {
        Product p = getById(productId);
        // 业务校验：已下架的商品不允许出库
        if (Integer.valueOf(0).equals(p.getStatus())) {
            throw new IllegalArgumentException("商品已下架，不能出库：id=" + productId);
        }
        int before = p.getStock();
        if (before < req.getQuantity()) {
            throw new InsufficientStockException(
                    "库存不足：当前 " + before + "，需要 " + req.getQuantity());
        }
        int after = before - req.getQuantity();

        p.setStock(after);
        productMapper.updateById(p);

        StockRecord record = buildRecord(productId, "OUT", req.getQuantity(), before, after, req);
        stockRecordMapper.insert(record);
        return record;
    }

    private StockRecord buildRecord(Long productId, String type, int quantity,
                                    int before, int after, StockChangeRequest req) {
        StockRecord r = new StockRecord();
        r.setProductId(productId);
        r.setRecordType(type);
        r.setQuantity(quantity);
        r.setBeforeStock(before);
        r.setAfterStock(after);
        r.setOperator(req.getOperator());
        r.setRemark(req.getRemark());
        return r;
    }
}
