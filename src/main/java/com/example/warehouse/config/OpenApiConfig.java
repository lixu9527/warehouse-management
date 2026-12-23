package com.example.warehouse.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI warehouseOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("库存出入库管理系统 API")
                .version("v1.0.0")
                .description("第 5 周 v1.0.0：商品/分类/供应商/库存流水/出入库单与评论；" +
                        "支持分页、条件查询、LEFT JOIN 关联查询、上下架状态、事务与库存不足校验。" +
                        "统一响应 {code, message, data}，code=0 表示成功。"));
    }
}
