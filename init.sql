-- ============================================================
-- 库存出入库管理系统 - 初始化脚本
-- 数据库：warehouse  字符集：utf8mb4
-- 运行：mysql -u root -p < init.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS warehouse
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE warehouse;

-- ------------------------------------------------------------
-- 1. 商品分类表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS category (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(64)  NOT NULL                COMMENT '分类名称',
    code        VARCHAR(32)  NOT NULL                COMMENT '分类编码',
    deleted     TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除：0正常 1删除',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- ------------------------------------------------------------
-- 2. 商品表（含当前库存数量）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS product (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(128) NOT NULL                COMMENT '商品名称',
    sku         VARCHAR(64)  NOT NULL                COMMENT '商品编码（唯一）',
    category_id BIGINT       DEFAULT NULL            COMMENT '分类ID',
    spec        VARCHAR(128) DEFAULT NULL            COMMENT '规格型号',
    unit        VARCHAR(16)  DEFAULT NULL            COMMENT '单位：个/箱/件',
    price       DECIMAL(10,2) NOT NULL DEFAULT 0.00  COMMENT '单价',
    stock       INT          NOT NULL DEFAULT 0      COMMENT '当前库存数量',
    status      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：1上架 0下架',
    deleted     TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除：0正常 1删除',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_sku (sku),
    KEY idx_product_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ------------------------------------------------------------
-- 3. 出入库流水表（记录每一次库存变动，只增不改）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS stock_record (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    product_id   BIGINT       NOT NULL                COMMENT '商品ID',
    record_type  VARCHAR(8)   NOT NULL                COMMENT '类型：IN入库 OUT出库',
    quantity     INT          NOT NULL                COMMENT '变动数量（正数）',
    before_stock INT          NOT NULL                COMMENT '变动前库存',
    after_stock  INT          NOT NULL                COMMENT '变动后库存',
    operator     VARCHAR(64)  DEFAULT NULL            COMMENT '操作人',
    remark       VARCHAR(255) DEFAULT NULL            COMMENT '备注',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_record_product (product_id),
    KEY idx_record_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出入库流水表';
-- 4. 供应商表
CREATE TABLE IF NOT EXISTS supplier (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name         VARCHAR(128) NOT NULL COMMENT '供应商名称',
    contact_name VARCHAR(64)  DEFAULT NULL COMMENT '联系人',
    phone        VARCHAR(32)  DEFAULT NULL COMMENT '联系电话',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1删除',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- ------------------------------------------------------------
-- 测试数据
-- ------------------------------------------------------------
INSERT INTO category (name, code) VALUES
    ('电子', 'ELEC'),
    ('办公', 'OFFICE');

INSERT INTO product (name, sku, category_id, spec, unit, price, stock) VALUES
    ('无线鼠标', 'MOUSE-001', 1, '2.4G 黑色', '个', 59.90, 100),
    ('A4 复印纸', 'PAPER-A4', 2, '500张/包', '包', 22.50, 50),
    ('机械键盘', 'KEYBOARD-001', 1, '87键 青轴', '个', 199.00, 20);

INSERT INTO stock_record (product_id, record_type, quantity, before_stock, after_stock, operator, remark) VALUES
    (1, 'IN', 100, 0, 100, 'admin', '初始入库');

CREATE TABLE IF NOT EXISTS stock_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_type VARCHAR(8) NOT NULL,
    status VARCHAR(16) NOT NULL
);

CREATE TABLE IF NOT EXISTS stock_order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT fk_stock_order_item_order FOREIGN KEY (order_id) REFERENCES stock_order(id)
);

CREATE TABLE IF NOT EXISTS stock_order_comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    content VARCHAR(500) NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_stock_order_comment_order FOREIGN KEY (order_id) REFERENCES stock_order(id)
);
