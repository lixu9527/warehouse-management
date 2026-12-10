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
                .version("1.0")
                .description("第 3 周：MySQL + MyBatis-Plus + 分页 + 事务"));
    }
}
