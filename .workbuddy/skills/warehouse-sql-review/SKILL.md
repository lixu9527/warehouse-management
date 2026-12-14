---
name: warehouse-sql-review
description: This skill should be used when reviewing MySQL DDL/DML in the warehouse-management inventory project (init.sql, schema-test.sql, mapper SQL). It checks table relations, indexes, logical-delete consistency, stock transaction safety and naming against the project's MyBatis-Plus conventions. Use it when asked to review this project's SQL or to verify a schema change before merging.
agent_created: true
---

# Warehouse SQL Review

## Purpose

Review SQL for the `warehouse-management` Spring Boot 3 + MyBatis-Plus inventory project. Produce a short, actionable list of findings — never rewrite the whole file. Each finding must state the reason and the risk.

## When to use

- Reviewing `init.sql` or `src/test/resources/schema-test.sql` before a PR.
- Checking a new `@Select` / mapper SQL in this project.
- Verifying that a schema change keeps production DDL and test DDL consistent.

## Project facts (do not re-derive)

- Database `warehouse`, charset `utf8mb4`; MySQL 8.0.
- Tables: `category`, `product`, `stock_record`, `supplier`.
- `product.category_id` → `category.id` (logical relation, no FK declared).
- `stock_record.product_id` → `product.id` (append-only ledger).
- `product.status`: 1 on-shelf, 0 off-shelf. Off-shelf products must not be stocked out.
- Logical delete column `deleted` (0 normal / 1 deleted) on category, product, supplier. MyBatis-Plus is configured with `logic-delete-field: deleted`.
- `stock_record` has no `deleted` column — it is never deleted.
- JSqlParser + MyBatis-Plus pagination plugin is enabled.

## Review checklist

1. **DDL parity** — every column added to `init.sql` must also exist in `schema-test.sql`, otherwise `@SpringBootTest` fails with "unknown column". Flag any mismatch first.
2. **Logical delete consistency** — any hand-written `@Select` JOIN must filter `deleted = 0` on every table that has that column. MyBatis-Plus auto-fills it for BaseMapper methods but NOT for raw SQL.
3. **Index coverage** — foreign-key-like columns (`category_id`, `product_id`) and frequently filtered columns (`sku`, `code`, `created_at`) should have indexes. Flag a missing index only if the column appears in a WHERE/JOIN.
4. **Stock transaction safety** — stock changes must happen inside one `@Transactional`: read stock → validate enough stock → update stock → insert `stock_record`. Flag any path that writes a record without updating stock, or vice versa.
5. **Ledger immutability** — `stock_record` must never be UPDATEd or DELETEd. Only INSERT and SELECT are valid.
6. **Uniqueness** — `sku` (product) and `code` (category) must have UNIQUE constraints; duplicates would corrupt lookup-by-code logic.
7. **Naming** — snake_case columns, camelCase Java fields, `@Select` aliases in snake_case so MyBatis-Plus map-underscore-to-camel-case can map them.

## Output format

Return a numbered list. For each item:

- `[必须修]` / `[建议]` / `[通过]` tag
- one-sentence finding
- one-sentence reason / risk

End with a one-line verdict: whether the SQL is safe to merge. Keep the whole review under 400 words. Never output a full rewritten SQL file unless explicitly asked.

## Human-check requirement

Every finding is a suggestion, not a fact. Before applying, verify against actual code (entity annotations, application.yml, mapper). Record which suggestions were adopted and which were rejected, with reasons.
