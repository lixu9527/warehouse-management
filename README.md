# 库存出入库管理系统（第 4 周）

Spring Boot 3 + MySQL + MyBatis-Plus，含分页、事务、统一响应、参数校验、OpenAPI、联表查询与状态管理。

## 技术栈
- Java 17 / Spring Boot 3.3.4
- MySQL 8.0 + MyBatis-Plus 3.5.9
- H2 内存库（MODE=MySQL）：测试用 + 演示模式，不污染本机 MySQL

## 快速开始

### 方式 A：免 MySQL 演示模式（推荐用于演示）
从空库自动建表并灌入示例数据，不用配置 MySQL 密码：

```bash
mvn package -DskipTests
java -jar target/week3-warehouse-1.0-SNAPSHOT.jar --spring.profiles.active=demo
```
启动后访问 Swagger：http://localhost:8080/swagger-ui.html，H2 控制台：http://localhost:8080/h2-console

### 方式 B：连接本机 MySQL（正式模式）

#### 1. 建库建表
```bash
"C:/Mysql/mysql-8.0.21-winx64/bin/mysql.exe" -u root -p < init.sql
```
验证：
```bash
"C:/Mysql/mysql-8.0.21-winx64/bin/mysql.exe" -u root -p -e "SHOW TABLES FROM warehouse;"
```
应看到 category / product / stock_record / supplier 四张表。

#### 2. 启动
```bash
# 把你的 MySQL root 密码放进环境变量（Windows PowerShell）
$env:DB_PASSWORD = "你的密码"
mvn spring-boot:run
```
启动后：Swagger UI 在 http://localhost:8080/swagger-ui.html

#### 3. 跑测试（不需要 MySQL，用 H2）
```bash
mvn test
```
当前共 25 个测试，全部通过。

## 第 4 周新增内容
- **联表查询**：`GET /api/products/with-category`，商品带出分类名称（LEFT JOIN，兼顾无分类商品与逻辑删除）。
- **状态管理**：`PATCH /api/products/{id}/status`，1 上架 / 0 下架；下架商品禁止出库（业务校验）。
- **项目专用 AI Skill**：`.workbuddy/skills/warehouse-sql-review/`，审查 SQL 的记录见 `docs/SKILL-USAGE.md`。
- **Git 标签**：`week-04`。

## 接口清单（10 个）

| # | 方法 | 路径 | 说明 |
|---|------|------|------|
| 1 | POST | /api/products | 新增商品 |
| 2 | GET | /api/products/{id} | 查询单个 |
| 3 | GET | /api/products?pageNo=1&pageSize=10 | 分页列表 |
| 4 | PUT | /api/products/{id} | 修改商品 |
| 5 | DELETE | /api/products/{id} | 逻辑删除 |
| 6 | POST | /api/products/{id}/stock-in | 入库 |
| 7 | POST | /api/products/{id}/stock-out | 出库（库存不足校验） |
| 8 | GET | /api/stock-records?pageNo=1&pageSize=10 | 流水分页查询 |
| 9 | GET | /api/products/with-category | 联表查询：商品 + 分类名称（第 4 周） |
| 10 | PATCH | /api/products/{id}/status | 上下架状态修改（第 4 周，下架商品禁止出库） |

统一响应格式：`{ "code": 0, "message": "success", "data": ... }`

## 表结构
- `category`：商品分类
- `product`：商品，stock 字段存当前库存
- `stock_record`：出入库流水，只增不改，记录 before/after 库存

ER 图见 `docs/er-diagram.mmd`。

## 事务说明
入库 / 出库在 `ProductService` 上标了 `@Transactional`：改库存和写流水两步要么都成功，要么都回滚。
出库时若库存不足抛 `InsufficientStockException`，事务回滚，不会留下流水。

## 测试
`ProductServiceTest` 共 8 个测试，覆盖增删改查、分页、入库、出库、库存不足、事务回滚。
