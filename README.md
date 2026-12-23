# 库存出入库管理系统 v1.0.0

基于 Spring Boot 3 + MySQL 8 + MyBatis-Plus 的库存出入库管理后端，覆盖商品、分类、供应商、库存流水、出入库单与评论模块，支持分页/条件查询、LEFT JOIN 关联查询、上下架状态管理、事务与库存不足校验、统一响应与全局异常处理。

> 版本：`v1.0.0`（第 5 周收尾版） · 源码包：`com.example.warehouse`

## 技术栈

| 组件 | 版本 | 用途 |
|---|---|---|
| Java | 17 | 运行环境 |
| Spring Boot | 3.3.4 | Web / 事务 / 依赖管理 |
| MyBatis-Plus | 3.5.9 | ORM / 分页 / 逻辑删除 |
| MySQL | 8.0 | 正式数据库 |
| H2（MODE=MySQL） | runtime | 测试与免 MySQL 演示模式 |
| springdoc-openapi | 2.6.0 | OpenAPI / Swagger UI 文档 |
| JUnit 5 + MockMvc | — | 自动化测试（当前 43 个） |

## 一、快速开始（15 分钟内可启动）

### 方式 A：免 MySQL 演示模式（推荐用于演示与验收）

从空内存库自动建表并灌入示例数据，不需要配置 MySQL 密码：

```bash
mvn clean package -DskipTests
java -jar target/week3-warehouse-1.0-SNAPSHOT.jar --spring.profiles.active=demo
```

- Swagger UI：http://localhost:8080/swagger-ui.html
- OpenAPI JSON：http://localhost:8080/v3/api-docs
- H2 控制台：http://localhost:8080/h2-console（JDBC URL 填 `jdbc:h2:mem:warehouse_demo`，用户 `sa`，密码空）

### 方式 B：连接本机 MySQL（正式模式）

1. **建库建表**（`init.sql` 含 7 张表、约束、索引与示例数据，可重复执行）：

```bash
mysql -u root -p < init.sql
```

验证：

```bash
mysql -u root -p -e "SHOW TABLES FROM warehouse;"
```

应看到 7 张表：`category` / `product` / `stock_record` / `supplier` / `stock_order` / `stock_order_item` / `stock_order_comment`。

2. **配置数据库密码**（默认读环境变量 `DB_PASSWORD`，未设置时回退为 `root`）：

```bash
# Windows PowerShell
$env:DB_PASSWORD = "你的MySQL密码"
# Linux / macOS / Git Bash
export DB_PASSWORD="你的MySQL密码"
```

3. **启动与测试**：

```bash
mvn spring-boot:run
mvn test
```

> 不需要 MySQL 也能跑测试：`src/test/resources/application.yml` 使用 H2 内存库，`schema-test.sql` 自动建表。

## 二、数据库设计

7 张表，ER 图见 [`docs/er-diagram.mmd`](docs/er-diagram.mmd)：

| 表 | 说明 | 关键约束 |
|---|---|---|
| `category` | 商品分类 | `code` 唯一，`deleted` 逻辑删除 |
| `product` | 商品 | `sku` 唯一、`category_id` 索引、`status`（1 上架 / 0 下架）、`deleted` 逻辑删除 |
| `stock_record` | 出入库流水 | `product_id` 索引，记录 `record_type`、`before_stock`、`after_stock`，只增不改 |
| `supplier` | 供应商 | `deleted` 逻辑删除 |
| `stock_order` | 出入库单据 | `order_type` IN/OUT，`status` DRAFT/CONFIRMED |
| `stock_order_item` | 单据明细 | 外键关联 `stock_order` |
| `stock_order_comment` | 单据评论 | 外键关联 `stock_order`，支持逻辑删除 |

三处建表脚本保持一致：`init.sql`（MySQL）、`src/main/resources/demo-schema.sql`（演示 H2）、`src/test/resources/schema-test.sql`（测试 H2）。

## 三、项目结构

```text
warehouse-management/
├── init.sql                          # MySQL 建库建表与示例数据
├── pom.xml                           # 依赖与构建
├── README.md                         # 本文件（v1.0）
├── docs/
│   ├── API-COLLECTION.md             # API 集合：请求/响应示例
│   ├── DEMO.md                       # 完整演示记录
│   ├── SKILL-USAGE.md                # AI Skill 使用与人工核对记录
│   └── er-diagram.mmd                # ER 图（Mermaid）
├── .workbuddy/skills/
│   └── warehouse-sql-review/SKILL.md # 项目专用 SQL 审查 Skill
└── src/
    ├── main/java/com/example/warehouse/
    │   ├── WarehouseApplication.java
    │   ├── common/ApiResponse.java           # 统一响应 {code, message, data}
    │   ├── config/                           # 分页插件、OpenAPI、自动填充
    │   ├── controller/                       # 4 个 Controller，共 27 个接口
    │   ├── dto/                              # 请求 DTO 与 ProductVO
    │   ├── entity/                           # 7 个实体
    │   ├── exception/                        # 异常类与 GlobalExceptionHandler
    │   ├── mapper/                           # 4 个 Mapper（含联表 @Select）
    │   └── service/                          # 3 个 Service，业务逻辑与事务
    ├── main/resources/
    │   ├── application.yml                   # 正式配置（MySQL）
    │   ├── application-demo.yml              # 演示配置（H2 空库初始化）
    │   ├── demo-schema.sql / demo-data.sql   # 演示模式建表与示例数据
    └── test/
        ├── java/com/example/warehouse/       # 43 个自动化测试
        └── resources/                        # 测试库配置与建表脚本
```

一次典型请求的调用链：`浏览器 → Controller（参数校验）→ Service（业务规则 + @Transactional）→ Mapper（SQL）→ 数据库 → ApiResponse 统一封装 → GlobalExceptionHandler 统一兜底`。

## 四、接口清单（27 个）

完整请求/响应示例见 [`docs/API-COLLECTION.md`](docs/API-COLLECTION.md)；在线调试见 Swagger UI。

### 商品与库存 `/api/products`（9）

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/products` | 新增商品 |
| GET | `/api/products/{id}` | 查询单个 |
| GET | `/api/products?pageNo=1&pageSize=10` | 分页列表 |
| PUT | `/api/products/{id}` | 修改商品 |
| DELETE | `/api/products/{id}` | 逻辑删除 |
| POST | `/api/products/{id}/stock-in` | 入库（库存 + 流水，事务） |
| POST | `/api/products/{id}/stock-out` | 出库（库存不足/下架校验，事务） |
| GET | `/api/products/with-category` | 关联查询：商品 + 分类名（LEFT JOIN） |
| PATCH | `/api/products/{id}/status` | 上下架状态修改 |

### 库存流水 `/api/stock-records`（1）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/stock-records?pageNo=1&pageSize=10` | 流水分页查询 |

### 供应商 `/api/suppliers`（5）

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/suppliers` | 新增供应商 |
| GET | `/api/suppliers` | 列表 |
| GET | `/api/suppliers/{id}` | 查询单个 |
| PUT | `/api/suppliers/{id}` | 修改 |
| DELETE | `/api/suppliers/{id}` | 逻辑删除 |

### 出入库单、明细与评论 `/api/stock-orders`（12）

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/stock-orders` | 创建单据（IN/OUT） |
| GET | `/api/stock-orders?pageNo=1&pageSize=10&orderType=&status=` | 分页 + 条件查询 |
| GET | `/api/stock-orders/{id}` | 详情（含明细 + 有效评论） |
| PUT | `/api/stock-orders/{id}` | 修改单据类型 |
| DELETE | `/api/stock-orders/{id}` | 删除单据 |
| POST | `/api/stock-orders/{id}/items` | 新增明细 |
| PUT | `/api/stock-orders/{id}/items/{itemId}` | 修改明细 |
| DELETE | `/api/stock-orders/{id}/items/{itemId}` | 删除明细 |
| POST | `/api/stock-orders/{id}/comments` | 新增评论 |
| PUT | `/api/stock-orders/{id}/comments/{commentId}` | 修改评论 |
| DELETE | `/api/stock-orders/{id}/comments/{commentId}` | 删除评论（逻辑删除） |
| POST | `/api/stock-orders/{id}/confirm` | 确认单据 |

**统一响应格式**：`{ "code": 0, "message": "success", "data": ... }`（`code=0` 成功；`400` 参数/业务校验错误；`404` 数据不存在；`405` 方法不支持；`500` 内部错误）。所有错误均由 `GlobalExceptionHandler` 统一包装。

## 五、核心业务与事务

- **入库 / 出库事务**：`ProductService.stockIn` / `stockOut` 标注 `@Transactional`，同一事务内完成「库存变更 + 写流水」；任一步失败整体回滚，不会留下不一致数据。
- **出库业务校验**：依次校验商品存在、商品已上架（`status=1`）、库存充足；不足时抛 `InsufficientStockException` 并回滚。
- **关联查询**：`ProductMapper.selectWithCategory()` 用 `LEFT JOIN` 带出分类名，并同时过滤 `p.deleted = 0` 与 `c.deleted = 0`（该过滤由项目 Skill 审查发现并修复，见 `docs/SKILL-USAGE.md`）。
- **单据事务**：`StockOrderService` 对新增明细、确认单据等操作加 `@Transactional`，批量明细中途失败会整体回滚。

## 六、测试（43 个，全部通过）

```bash
mvn test
```

覆盖第 5 周要求的四类场景：

| 类别 | 代表测试 |
|---|---|
| 正常 | `ProductServiceTest.createAndGet`、`StockOrderControllerTest.createsOrderAndReadsCommentThroughDetailEndpoint` |
| 参数错误 | `ApiExceptionHandlingTest.malformedJsonReturnsUnified400`、`invalidPathIdReturnsUnified400`、`beanValidationReturnsUnified400` |
| 数据不存在 | `ApiExceptionHandlingTest.missingProductReturnsUnified404`、`missingOrderReturnsUnified404` |
| 事务回滚 | `ProductServiceTest.transactionRollbackWhenRecordFails`、`StockOrderServiceTest.rollsBackEarlierItemsWhenLaterItemFails` |

另有联表查询、上下架禁出库、评论逻辑删除、供应商 CRUD 等专项测试。

## 七、OpenAPI、AI Skill 与演示

- **OpenAPI 文档**：启动后访问 `/swagger-ui.html`，机器可读文档在 `/v3/api-docs`；静态接口集合见 `docs/API-COLLECTION.md`。
- **AI Skill 使用**：项目专用 Skill `warehouse-sql-review`（`.workbuddy/skills/`）用于审查 SQL 与逻辑删除一致性，人工核对后采纳 1 条真实缺陷并修复，完整记录见 `docs/SKILL-USAGE.md`。
- **完整演示记录**：从空库初始化、CRUD、分页、异常与 Skill 使用的实跑记录见 `docs/DEMO.md`。

## 八、Git 与成员贡献

遵循团队 Git 规范：所有功能从 `feature/*` 分支开发，经 Pull Request 与组员审查（Approve）后合并到 `main`；提交信息使用 `feat:` / `fix:` / `test:` / `docs:` 前缀。

- **李旭（lixu9527）**：商品与库存核心模块（CRUD、分页、出入库事务、库存不足校验）、联表查询、上下架状态、免 MySQL 演示模式、统一异常处理完善、README v1.0、API 集合、自动化测试；PR #3。
- **组员（wxj-123-wp）**：供应商 ER 图（PR #4）、出入库单/明细/评论模块与测试（PR #5）；参与 PR 审查并 Approve。

标签：`scaffold-v1` → `week-02` → `week-03` → `week-04` → `week-05` → `v1.0.0`。
