# API 集合（v1.0.0）

27 个接口的可直接运行请求示例。基础地址 `http://localhost:8080`，所有接口返回统一格式 `{ "code": 0, "message": "success", "data": ... }`。

- 在线调试：启动后访问 `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`
- 本集合也可导入 Postman / Apifox：`docs/warehouse-api.postman_collection.json`

## 统一响应与错误码

| HTTP 状态 | `code` | 含义 |
|---|---|---|
| 200 / 201 | 0 | 成功 |
| 400 | 400 | 参数校验失败 / 业务校验失败（库存不足、商品下架、非法状态等） |
| 404 | 404 | 数据不存在（商品/供应商/单据/明细） |
| 405 | 405 | 请求方法不支持 |
| 500 | 500 | 服务器内部错误 |

---

## 一、商品与库存 `/api/products`（9）

### 1. 新增商品 `POST /api/products`
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"无线鼠标","sku":"MOUSE-001","categoryId":1,"spec":"2.4G","unit":"个","price":59.90,"stock":100}'
```
响应 `201`：`{"code":0,"message":"success","data":{"id":1,...}}`

### 2. 查询单个 `GET /api/products/{id}`
```bash
curl http://localhost:8080/api/products/1
```

### 3. 分页列表 `GET /api/products`
```bash
curl "http://localhost:8080/api/products?pageNo=1&pageSize=10"
```

### 4. 修改商品 `PUT /api/products/{id}`
```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"无线鼠标 Pro","sku":"MOUSE-001","categoryId":1,"price":69.90,"stock":100}'
```

### 5. 逻辑删除 `DELETE /api/products/{id}`
```bash
curl -X DELETE http://localhost:8080/api/products/1
```

### 6. 入库 `POST /api/products/{id}/stock-in`
```bash
curl -X POST http://localhost:8080/api/products/1/stock-in \
  -H "Content-Type: application/json" \
  -d '{"quantity":20,"operator":"admin","remark":"采购入库"}'
```
事务内完成库存增加与流水写入。

### 7. 出库 `POST /api/products/{id}/stock-out`
```bash
curl -X POST http://localhost:8080/api/products/1/stock-out \
  -H "Content-Type: application/json" \
  -d '{"quantity":30,"operator":"admin","remark":"销售出库"}'
```
校验顺序：商品存在 → 已上架（`status=1`）→ 库存充足；失败返回 `400` 且事务回滚。
`remark` 为必填字段。

### 8. 关联查询 `GET /api/products/with-category`
```bash
curl http://localhost:8080/api/products/with-category
```
`LEFT JOIN` 带出 `categoryName`，同时过滤商品与分类的逻辑删除。

### 9. 上下架状态 `PATCH /api/products/{id}/status`
```bash
curl -X PATCH http://localhost:8080/api/products/1/status \
  -H "Content-Type: application/json" -d '{"status":0}'
```
`status`：`1` 上架 / `0` 下架。下架后禁止出库。

## 二、库存流水 `/api/stock-records`（1）

### 10. 流水分页
```bash
curl "http://localhost:8080/api/stock-records?pageNo=1&pageSize=10"
```
每条流水含 `before_stock` / `after_stock`。

## 三、供应商 `/api/suppliers`（5）

### 11. 新增供应商
```bash
curl -X POST http://localhost:8080/api/suppliers \
  -H "Content-Type: application/json" \
  -d '{"name":"华强电子","contactName":"张伟","phone":"13800138000"}'
```

### 12. 供应商列表
```bash
curl http://localhost:8080/api/suppliers
```

### 13. 查询单个
```bash
curl http://localhost:8080/api/suppliers/1
```

### 14. 修改供应商
```bash
curl -X PUT http://localhost:8080/api/suppliers/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"华强电子科技","contactName":"张伟","phone":"13800138000"}'
```

### 15. 逻辑删除
```bash
curl -X DELETE http://localhost:8080/api/suppliers/1
```

## 四、出入库单、明细与评论 `/api/stock-orders`（12）

### 16. 创建单据
```bash
curl -X POST http://localhost:8080/api/stock-orders \
  -H "Content-Type: application/json" -d '{"orderType":"IN"}'
```
`orderType`：`IN` / `OUT`；新建单据状态为 `DRAFT`。

### 17. 分页 + 条件查询
```bash
curl "http://localhost:8080/api/stock-orders?pageNo=1&pageSize=10&orderType=IN&status=DRAFT"
```

### 18. 单据详情（含明细和有效评论）
```bash
curl http://localhost:8080/api/stock-orders/1
```

### 19. 修改单据类型
```bash
curl -X PUT http://localhost:8080/api/stock-orders/1 \
  -H "Content-Type: application/json" -d '{"orderType":"OUT"}'
```

### 20. 删除单据
```bash
curl -X DELETE http://localhost:8080/api/stock-orders/1
```

### 21. 新增明细
```bash
curl -X POST http://localhost:8080/api/stock-orders/1/items \
  -H "Content-Type: application/json" -d '{"productId":1,"quantity":10}'
```

### 22. 修改明细
```bash
curl -X PUT http://localhost:8080/api/stock-orders/1/items/1 \
  -H "Content-Type: application/json" -d '{"productId":2,"quantity":20}'
```

### 23. 删除明细
```bash
curl -X DELETE http://localhost:8080/api/stock-orders/1/items/1
```

### 24. 新增评论
```bash
curl -X POST http://localhost:8080/api/stock-orders/1/comments \
  -H "Content-Type: application/json" -d '{"content":"等待供应商确认发货"}'
```

### 25. 修改评论
```bash
curl -X PUT http://localhost:8080/api/stock-orders/1/comments/1 \
  -H "Content-Type: application/json" -d '{"content":"已确认发货"}'
```

### 26. 删除评论（逻辑删除）
```bash
curl -X DELETE http://localhost:8080/api/stock-orders/1/comments/1
```

### 27. 确认单据
```bash
curl -X POST http://localhost:8080/api/stock-orders/1/confirm
```
确认后状态变为 `CONFIRMED`，不可重复确认。

---

## 异常响应示例

参数错误（`400`）：
```json
{"code":400,"message":"name: 商品名称不能为空","data":null}
```

数据不存在（`404`）：
```json
{"code":404,"message":"商品不存在，id=999999","data":null}
```

库存不足（`400`）：
```json
{"code":400,"message":"库存不足：当前 20，需要 999","data":null}
```
