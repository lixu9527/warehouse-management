# 完整项目演示记录（v1.0.0）

第 5 周周末验收要求：**从空数据库初始化并启动，演示 CRUD、分页、异常和 Skill 使用**。以下为实跑记录（2026-12-23，演示模式 H2 空库，无需本机 MySQL）。

## 一、从空库初始化并启动

```bash
mvn clean package -DskipTests
java -jar target/week3-warehouse-1.0-SNAPSHOT.jar --spring.profiles.active=demo
```

`demo-schema.sql` 自动建 7 张表，`demo-data.sql` 灌入示例数据（2 分类、3 商品、2 供应商、1 条初始流水、1 张出入库单含明细与评论）。服务就绪后 `/api/products?pageNo=1&pageSize=2` 返回：

```json
{"code":0,"message":"success","data":{"records":[{"id":1,"name":"无线鼠标","sku":"MOUSE-001","categoryId":1,"price":59.90,"stock":100,"status":1}, ...]}}
```

## 二、CRUD 与分页

| 操作 | 请求 | 结果 |
|---|---|---|
| 新增（C） | `POST /api/products` `{"name":"测试演示商品","sku":"DEMO-001","categoryId":1,"price":19.90,"stock":50}` | `201`，`data.id=4` |
| 查询（R） | `GET /api/products/4` | `200`，返回商品详情 |
| 分页（R） | `GET /api/products?pageNo=1&pageSize=2` | `200`，`data.records` 数组 + 分页信息 |
| 修改（U） | `PUT /api/products/4` 改名为「测试演示商品-改」、价格 25.50 | `200`，字段已更新 |
| 删除（D） | `DELETE /api/products/{id}` | `200`，逻辑删除（`deleted=1`） |

## 三、核心业务：事务、库存不足、状态与关联查询

| 场景 | 请求 | 实际输出 |
|---|---|---|
| 入库事务 | `POST /api/products/4/stock-in` `{"quantity":10,"operator":"demo","remark":"演示入库"}` | `recordType=IN, beforeStock=50, afterStock=60` |
| 出库事务 | `POST /api/products/4/stock-out` `{"quantity":30,"operator":"demo","remark":"演示出库"}` | `recordType=OUT, beforeStock=60, afterStock=30` |
| 流水分页 | `GET /api/stock-records?pageNo=1&pageSize=3` | 3 条流水，before/after 连续 |
| 库存不足 | 出库 999（当前 30） | `400 {"code":400,"message":"库存不足：当前 30，需要 999","data":null}`，事务回滚 |
| 下架禁出库 | `PATCH /api/products/4/status` 设 `status=0` 后出库 1 | `400 {"code":400,"message":"商品已下架，不能出库：id=4","data":null}` |
| 关联查询 | `GET /api/products/with-category` | 商品带出 `"categoryName":"电子"` |

## 四、统一异常演示（第 5 周补齐）

所有异常均由 `GlobalExceptionHandler` 返回 `{code, message, data}`：

| 异常类型 | 请求 | HTTP / code | message |
|---|---|---|---|
| 数据不存在 | `GET /api/products/999999` | 404 / 404 | `商品不存在，id=999999` |
| 路径参数类型错误 | `GET /api/products/abc` | 400 / 400 | `参数 id 类型不正确` |
| 请求体 JSON 非法 | `POST /api/products` 发 `{bad` | 400 / 400 | `请求体格式错误或缺少必填字段` |
| 方法不支持 | `PATCH /api/stock-records` | 405 / 405 | `不支持的请求方法: PATCH` |

## 五、多模块整合与 OpenAPI

- 单据与评论模块（组员 PR #5）：`GET /api/stock-orders/1` 返回 `order`（`IN / DRAFT`）、`items`（1 条明细）、`comments`（1 条评论），证明与第 4 周代码整合后无冲突。
- `GET /swagger-ui.html` → HTTP 302 跳转 Swagger UI；`GET /v3/api-docs` → `version: v1.0.0`，16 个路径模板（对应 27 个接口操作）。

## 六、Skill 使用与验证

项目专用 Skill `warehouse-sql-review`（`.workbuddy/skills/warehouse-sql-review/SKILL.md`）按 7 条规则审查 `init.sql` 与联表 SQL，人工核对后发现并采纳 1 条真实缺陷：联表查询原 SQL 只过滤 `p.deleted = 0`，未过滤分类的逻辑删除；修复为 `WHERE p.deleted = 0 AND (c.deleted = 0 OR c.deleted IS NULL)`，并通过 `ProductMapperJoinTest` 与全量测试验证。详见 `docs/SKILL-USAGE.md`。

## 七、验证汇总

- `mvn test`：**43 个测试全部通过**（Failures 0 / Errors 0）
- `mvn clean package`：构建成功，生成 35MB 可执行 jar
- 从空库启动 + 上述全部接口实跑通过

演示可照此脚本复现，预计 5–8 分钟。
