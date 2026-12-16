-- 演示模式示例数据：分类 + 商品 + 一条初始入库流水。
INSERT INTO category (name, code) VALUES ('电子', 'ELEC'), ('办公', 'OFFICE');

INSERT INTO product (name, sku, category_id, spec, unit, price, stock, status) VALUES
    ('无线鼠标', 'MOUSE-001', 1, '2.4G 黑色', '个', 59.90, 100, 1),
    ('A4 复印纸', 'PAPER-A4', 2, '500张/包', '包', 22.50, 50, 1),
    ('机械键盘', 'KEYBOARD-001', 1, '87键 青轴', '个', 199.00, 20, 1);

INSERT INTO stock_record (product_id, record_type, quantity, before_stock, after_stock, operator, remark) VALUES
    (1, 'IN', 100, 0, 100, 'admin', '初始入库');
