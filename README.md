# Spring Boot 3 基础脚手架（第 2 周个人脚手架）

统一响应、全局异常、参数校验、OpenAPI 接口文档、JUnit 5 / MockMvc 测试。

## 技术栈

- Java 17+、Spring Boot 3.3、Maven
- springdoc-openapi（Swagger UI）
- Bean Validation、JUnit 5 / MockMvc

## 快速开始

```bash
# 要求：JDK 17+、Maven 3.9+
mvn clean package
mvn spring-boot:run
```

启动后访问：

- Swagger 接口文档：<http://localhost:8080/swagger-ui.html>
- OpenAPI JSON：<http://localhost:8080/v3/api-docs>

## 接口示例

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/tasks` | 新增任务（title 必填，≤50 字） |
| GET | `/api/tasks` | 任务列表 |
| GET | `/api/tasks/{id}` | 任务详情（不存在返回 404） |
| PUT | `/api/tasks/{id}` | 修改任务 |
| DELETE | `/api/tasks/{id}` | 删除任务 |

新增任务示例：

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "学习Spring Boot", "description": "第2周任务"}'
```

统一响应格式：

```json
{"code": 0, "message": "success", "data": {...}}
```

## 目录结构

```
src/main/java/com/example/scaffold
├── ScaffoldApplication.java   # 启动类
├── common                     # 统一响应 / 业务异常 / 全局异常处理
│   ├── ApiResponse.java
│   ├── BusinessException.java
│   └── GlobalExceptionHandler.java
└── task                       # 任务模块（Controller / Service / DTO / Entity）
    ├── TaskController.java
    ├── TaskService.java
    ├── Task.java
    ├── TaskCreateRequest.java
    └── TaskUpdateRequest.java
```

## 运行测试

```bash
mvn test
```

测试覆盖：正常新增/修改/删除/列表、参数错误（400）、数据不存在（404）。
