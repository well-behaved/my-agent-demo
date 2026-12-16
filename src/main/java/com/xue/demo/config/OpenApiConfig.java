package com.xue.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 文档元信息。
 * 访问 /swagger-ui.html 查看所有接口并在线调试。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI springAiDemoOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Spring AI Demo API")
                .description("Spring AI 全功能示例：对话、流式、模板、结构化输出、工具调用、记忆、RAG、多模态、MCP")
                .version("1.0.0"));
    }
}
