package com.example.warehouse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.warehouse.dto.StockChangeRequest;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.StockOrder;
import com.example.warehouse.entity.StockOrderComment;
import com.example.warehouse.entity.StockOrderItem;
import com.example.warehouse.exception.ResourceNotFoundException;
import com.example.warehouse.mapper.ProductMapper;
import com.example.warehouse.mapper.StockOrderCommentMapper;
import com.example.warehouse.mapper.StockOrderItemMapper;
import com.example.warehouse.mapper.StockOrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StockOrderService {
    private final StockOrderMapper orders;
    private final StockOrderItemMapper items;
    private final StockOrderCommentMapper comments;
    private final ProductMapper products;
    private final ProductService productService;

    public StockOrderService(StockOrderMapper orders, StockOrderItemMapper items,
                             StockOrderCommentMapper comments, ProductMapper products,
                             ProductService productService) {
        this.orders = orders;
        this.items = items;
        this.comments = comments;
        this.products = products;
        this.productService = productService;
    }

    public StockOrder create(String type) {
        StockOrder order = new StockOrder();
        order.setOrderType(type);
        order.setStatus("DRAFT");
        orders.insert(order);
        return order;
    }

    public IPage<StockOrder> page(int pageNo, int pageSize, String type, String status) {
        if (pageNo < 1 || pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException("页码至少为 1，每页条数为 1 到 100");
        }
        return orders.selectPage(new Page<>(pageNo, pageSize), Wrappers.<StockOrder>lambdaQuery()
                .eq(type != null, StockOrder::getOrderType, type)
                .eq(status != null, StockOrder::getStatus, status)
                .orderByDesc(StockOrder::getId));
    }

    @Transactional(readOnly = true)
    public Detail detail(Long id) {
        StockOrder order = requireOrder(orders.selectById(id));
        return new Detail(order, orderItems(id), comments.selectList(Wrappers.<StockOrderComment>lambdaQuery()
                .eq(StockOrderComment::getOrderId, id).orderByAsc(StockOrderComment::getId)));
    }

    @Transactional
    public StockOrderItem addItem(Long id, Long productId, int quantity) {
        requireDraft(lockOrder(id));
        productService.getById(productId);
        StockOrderItem item = new StockOrderItem();
        item.setOrderId(id);
        item.setProductId(productId);
        item.setQuantity(quantity);
        items.insert(item);
        return item;
    }

    @Transactional
    public StockOrderItem updateItem(Long id, Long itemId, Long productId, int quantity) {
        requireDraft(lockOrder(id));
        StockOrderItem item = items.selectOne(Wrappers.<StockOrderItem>lambdaQuery()
                .eq(StockOrderItem::getOrderId, id).eq(StockOrderItem::getId, itemId));
        if (item == null) {
            throw new ResourceNotFoundException("单据明细不存在");
        }
        productService.getById(productId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        items.updateById(item);
        return item;
    }

    @Transactional
    public void deleteItem(Long id, Long itemId) {
        requireDraft(lockOrder(id));
        if (items.delete(Wrappers.<StockOrderItem>lambdaQuery()
                .eq(StockOrderItem::getOrderId, id).eq(StockOrderItem::getId, itemId)) == 0) {
            throw new ResourceNotFoundException("单据明细不存在");
        }
    }

    @Transactional
    public StockOrder changeType(Long id, String type) {
        StockOrder order = lockOrder(id);
        requireDraft(order);
        order.setOrderType(type);
        orders.updateById(order);
        return order;
    }

    @Transactional
    public void delete(Long id) {
        requireDraft(lockOrder(id));
        items.delete(Wrappers.<StockOrderItem>lambdaQuery().eq(StockOrderItem::getOrderId, id));
        // Physically remove child rows (including hidden comments) before deleting the parent.
        comments.deleteAllForOrder(id);
        orders.deleteById(id);
    }

    @Transactional
    public StockOrderComment addComment(Long id, String content) {
        lockOrder(id);
        StockOrderComment comment = new StockOrderComment();
        comment.setOrderId(id);
        comment.setContent(content);
        comments.insert(comment);
        return comments.selectById(comment.getId());
    }

    @Transactional
    public StockOrderComment updateComment(Long id, Long commentId, String content) {
        lockOrder(id);
        StockOrderComment comment = findComment(id, commentId);
        comment.setContent(content);
        comments.updateById(comment);
        return comment;
    }

    @Transactional
    public void deleteComment(Long id, Long commentId) {
        lockOrder(id);
        comments.deleteById(findComment(id, commentId).getId());
    }

    @Transactional
    public StockOrder confirm(Long id) {
        StockOrder order = lockOrder(id);
        requireDraft(order);
        List<StockOrderItem> lines = orderItems(id);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("空单据不能确认");
        }
        for (StockOrderItem line : lines) {
            Product product = products.selectOne(Wrappers.<Product>lambdaQuery()
                    .eq(Product::getId, line.getProductId()).last("FOR UPDATE"));
            if (product == null) {
                throw new ResourceNotFoundException("商品不存在，id=" + line.getProductId());
            }
            StockChangeRequest request = new StockChangeRequest();
            request.setQuantity(line.getQuantity());
            request.setRemark("单据 #" + id);
            if ("IN".equals(order.getOrderType())) {
                productService.stockIn(line.getProductId(), request);
            } else {
                productService.stockOut(line.getProductId(), request);
            }
        }
        order.setStatus("CONFIRMED");
        orders.updateById(order);
        return order;
    }

    private List<StockOrderItem> orderItems(Long id) {
        return items.selectList(Wrappers.<StockOrderItem>lambdaQuery()
                .eq(StockOrderItem::getOrderId, id)
                .orderByAsc(StockOrderItem::getProductId, StockOrderItem::getId));
    }

    private StockOrder lockOrder(Long id) {
        return requireOrder(orders.selectOne(Wrappers.<StockOrder>lambdaQuery()
                .eq(StockOrder::getId, id).last("FOR UPDATE")));
    }

    private StockOrder requireOrder(StockOrder order) {
        if (order == null) {
            throw new ResourceNotFoundException("出入库单不存在");
        }
        return order;
    }

    private void requireDraft(StockOrder order) {
        if (!"DRAFT".equals(order.getStatus())) {
            throw new IllegalArgumentException("只有草稿单据可以修改或确认");
        }
    }

    private StockOrderComment findComment(Long id, Long commentId) {
        StockOrderComment comment = comments.selectOne(Wrappers.<StockOrderComment>lambdaQuery()
                .eq(StockOrderComment::getOrderId, id).eq(StockOrderComment::getId, commentId));
        if (comment == null) {
            throw new ResourceNotFoundException("单据评论不存在");
        }
        return comment;
    }

    public record Detail(StockOrder order, List<StockOrderItem> items, List<StockOrderComment> comments) {}
}
