-- 演示模式示例数据：分类 + 商品 + 供应商 + 初始流水 + 出入库单/明细/评论。
INSERT INTO category (name, code) VALUES ('电子', 'ELEC'), ('办公', 'OFFICE');

INSERT INTO product (name, sku, category_id, spec, unit, price, stock, status) VALUES
    ('无线鼠标', 'MOUSE-001', 1, '2.4G 黑色', '个', 59.90, 100, 1),
    ('A4 复印纸', 'PAPER-A4', 2, '500张/包', '包', 22.50, 50, 1),
    ('机械键盘', 'KEYBOARD-001', 1, '87键 青轴', '个', 199.00, 20, 1);

INSERT INTO stock_record (product_id, record_type, quantity, before_stock, after_stock, operator, remark) VALUES
    (1, 'IN', 100, 0, 100, 'admin', '初始入库');

INSERT INTO supplier (name, contact_name, phone) VALUES
    ('华强电子', '张伟', '13800138000'),
    ('晨光办公', '李娜', '13900139000');

INSERT INTO stock_order (order_type, status) VALUES ('IN', 'DRAFT');
INSERT INTO stock_order_item (order_id, product_id, quantity) VALUES (1, 3, 10);
INSERT INTO stock_order_comment (order_id, content) VALUES (1, '等待供应商确认发货');
