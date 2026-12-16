package com.xue.demo.config;

import com.xue.demo.advisor.LoggingAdvisor;
import com.xue.demo.tool.CalculatorTools;
import com.xue.demo.tool.DateTimeTools;
import com.xue.demo.tool.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(DemoProperties.class)
public class AiConfig {

    /**
     * 全项目共用的 ChatClient：
     * - 默认系统提示词
     * - 默认挂载日志 Advisor，打印请求和 Token 用量
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel, LoggingAdvisor loggingAdvisor) {
        return ChatClient.builder(chatModel)
                .defaultSystem("你是 Spring AI 示例项目的助手。回答简洁、准确，优先使用中文。")
                .defaultAdvisors(loggingAdvisor)
                .build();
    }

    /**
     * 多轮对话记忆：内存实现，保留最近 20 条消息。
     * 生产环境可替换成 JDBC / Redis / MongoDB 等 ChatMemoryRepository。
     */
    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();
    }

    /**
     * 统一的工具回调集合：
     * - MCP Server 会自动把 ToolCallbackProvider 暴露成 MCP 工具
     * - 也可以在 Controller 里通过 chatClient.prompt().toolCallbacks(...) 手动挂载
     */
    @Bean
    public ToolCallbackProvider demoToolCallbacks(WeatherTools weatherTools,
                                                  CalculatorTools calculatorTools,
                                                  DateTimeTools dateTimeTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(weatherTools, calculatorTools, dateTimeTools)
                .build();
    }
}