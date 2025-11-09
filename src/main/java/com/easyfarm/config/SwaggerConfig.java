package com.easyfarm.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("助农电商系统")
                        .version("1.0")
                        .description("基于 Spring Boot 3 和 SpringDoc OpenAPI 的 REST API 文档"));
    }
}