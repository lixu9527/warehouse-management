# AI Skill 使用与验证记录（第 4 周）

## 一、使用的 Skill

- **名称**：`warehouse-sql-review`（本项目专用 Skill，第 4 周创建）
- **位置**：`.workbuddy/skills/warehouse-sql-review/SKILL.md`
- **类型**：SQL 审查（对应学习清单"使用一个现成 Skill 辅助审查 SQL 或测试"）
- **创建原因**：分组选题文档要求"每组创建一个项目专用 AI Skill，例如 CRUD 模块生成、SQL 检查或测试用例生成，并记录一次实际使用过程"。本 Skill 固化了本项目特有的表关系、逻辑删除约定和事务规则，避免每次审查重新描述背景。

## 二、输入（本次审查请求）

> 用 warehouse-sql-review 审查本仓库的 init.sql 和 ProductMapper 的联表 SQL，按 7 条检查项逐条给出结论，只列问题和建议，不要重写整个文件。

审查对象：
- `init.sql`（4 张表 + 测试数据）
- `src/test/resources/schema-test.sql`（H2 测试库 DDL）
- `src/main/java/com/example/warehouse/mapper/ProductMapper.java`（`@Select` 联表 SQL）

## 三、Skill 输出（审查意见摘要）

| # | 检查项 | Skill 结论 |
|---|--------|-----------|
| 1 | DDL 一致性 | `[通过]` 新增的 `status` 列在 init.sql 与 schema-test.sql 同时存在 |
| 2 | 逻辑删除一致性 | `[必须修]` `@Select` 联表只过滤了 `p.deleted = 0`，未过滤 `c.deleted` |
| 3 | 索引覆盖 | `[通过]` category_id / product_id / created_at 有索引，sku / code 有唯一约束 |
| 4 | 库存事务安全 | `[通过]` 出入库在同一 @Transactional 内完成校验→改库存→写流水 |
| 5 | 流水不可变 | `[通过]` stock_record 无 UPDATE/DELETE 路径 |
| 6 | 唯一性约束 | `[通过]` sku、code 均有 UNIQUE KEY |
| 7 | 命名规范 | `[通过]` 列名 snake_case、Java 字段 camelCase、别名 category_name 可自动映射 |

Skill 最终判定：修复第 2 项后可合并。

## 四、人工检查（只采用正确内容）

| Skill 建议 | 人工核对过程 | 结论 |
|-----------|-------------|------|
| 联表需过滤 `c.deleted = 0` | 查看 ProductMapper：`WHERE p.deleted = 0` 确实未约束分类表。Category 实体标了 `@TableLogic`，逻辑删除后 `deleted=1`，但手写 `@Select` 不会被 MyBatis-Plus 自动追加过滤——已删除分类的名称仍会被带出。问题属实。 | **采纳** |
| 其余 6 项"通过" | 逐项对照 init.sql、schema-test.sql、application.yml、ProductService 源码复核，与 Skill 结论一致。 | **采纳（无需改动）** |

实际改动一处（`ProductMapper.selectWithCategory`）：

```java
// 修改前
"WHERE p.deleted = 0 " +
// 修改后
"WHERE p.deleted = 0 AND (c.deleted = 0 OR c.deleted IS NULL) " +
```

`OR c.deleted IS NULL` 用于兼容无分类商品（LEFT JOIN 后该列为 NULL），保证这类商品不被过滤掉。

## 五、验证结果

- 修改后执行 `mvn test`：**25 个测试全部通过**（Failures 0 / Errors 0）。
- 其中 `ProductMapperJoinTest` 的 2 个用例分别验证"带出分类名"和"无分类商品保留"，确认修复未破坏原有行为。
- 提交：`test: 按 Skill 审查意见修复联表逻辑删除过滤`（见 git log）。

## 六、结论

本次实际使用项目专用 Skill 完成了一次 SQL 审查，产出 7 条检查结论；人工核对后采纳 1 条真实缺陷并修复，其余确认无误；修复后全量测试通过。符合学习清单第 4 周任务 3"使用一个现成 Skill 辅助审查 SQL 或测试，人工检查建议，只采用正确内容，并运行测试"的要求。
