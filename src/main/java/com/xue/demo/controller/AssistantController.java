package com.xue.demo.controller;

import com.xue.demo.dto.AssistantRequest;
import com.xue.demo.tool.CalculatorTools;
import com.xue.demo.tool.DateTimeTools;
import com.xue.demo.tool.WeatherTools;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 综合助手：一次请求同时挂载 记忆 + 工具 + 可选 RAG。
 * 演示多个 Advisor / 工具在同一个 ChatClient 请求中的协作。
 */
@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private static final String SYSTEM = """
            你是 Spring AI 示例项目的综合助手。
            - 需要实时信息（天气、时间、计算）时调用工具。
            - 回答简洁、准确，优先使用中文。
            """;

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private final QuestionAnswerAdvisor questionAnswerAdvisor;
    private final WeatherTools weatherTools;
    private final CalculatorTools calculatorTools;
    private final DateTimeTools dateTimeTools;

    public AssistantController(ChatClient chatClient,
                               ChatMemory chatMemory,
                               QuestionAnswerAdvisor questionAnswerAdvisor,
                               WeatherTools weatherTools,
                               CalculatorTools calculatorTools,
                               DateTimeTools dateTimeTools) {
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
        this.questionAnswerAdvisor = questionAnswerAdvisor;
        this.weatherTools = weatherTools;
        this.calculatorTools = calculatorTools;
        this.dateTimeTools = dateTimeTools;
    }

    /** 同步调用：记忆 + 工具（+ 可选 RAG） */
    @PostMapping
    public String chat(@Valid @RequestBody AssistantRequest request) {
        return buildRequest(request).call().content();
    }

    /** 流式调用（SSE）：前端聊天页使用 */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@Valid @RequestBody AssistantRequest request) {
        return buildRequest(request).stream().content();
    }

    private ChatClient.ChatClientRequestSpec buildRequest(AssistantRequest request) {
        String conversationId = request.conversationId() == null || request.conversationId().isBlank()
                ? "default"
                : request.conversationId();

        ChatClient.ChatClientRequestSpec spec = chatClient.prompt()
                .system(SYSTEM)
                .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .tools(weatherTools, calculatorTools, dateTimeTools)
                .user(request.message());

        if (Boolean.TRUE.equals(request.useRag())) {
            spec = spec.advisors(questionAnswerAdvisor);
        }
        return spec;
    }
}
