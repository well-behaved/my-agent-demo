package com.xue.demo.controller;

import com.xue.demo.dto.ChatOptionsRequest;
import com.xue.demo.dto.PromptRequest;
import com.xue.demo.dto.RoleRequest;
import com.xue.demo.dto.TemplateRequest;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 基础对话、角色设定、Prompt 模板、流式输出。
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;
    private final PromptTemplate translateTemplate;
    private final PromptTemplate reviewerTemplate;

    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
        Resource translate = new ClassPathResource("prompts/translate.st");
        Resource reviewer = new ClassPathResource("prompts/reviewer.st");
        this.translateTemplate = new PromptTemplate(translate);
        this.reviewerTemplate = new PromptTemplate(reviewer);
    }

    /** 基础对话 */
    @PostMapping
    public String chat(@Valid @RequestBody PromptRequest request) {
        return chatClient.prompt()
                .user(request.message())
                .call()
                .content();
    }

    /** 流式输出（SSE） */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@Valid @RequestBody PromptRequest request) {
        return chatClient.prompt()
                .user(request.message())
                .stream()
                .content();
    }

    /**
     * ChatOptions：逐次控制 temperature / topP / maxTokens / model / stop。
     * 不传的字段沿用 application.yml 里的默认值。
     */
    @PostMapping("/options")
    public Map<String, Object> options(@Valid @RequestBody ChatOptionsRequest request) {
        OpenAiChatOptions.Builder builder = OpenAiChatOptions.builder();
        if (request.temperature() != null) {
            builder.temperature(request.temperature());
        }
        if (request.topP() != null) {
            builder.topP(request.topP());
        }
        if (request.maxTokens() != null) {
            builder.maxTokens(request.maxTokens());
        }
        if (request.model() != null && !request.model().isBlank()) {
            builder.model(request.model());
        }
        if (request.stop() != null && !request.stop().isEmpty()) {
            builder.stop(request.stop());
        }
        OpenAiChatOptions options = builder.build();

        ChatClient.ChatClientRequestSpec spec = chatClient.prompt();
        if (request.system() != null && !request.system().isBlank()) {
            spec = spec.system(request.system());
        }
        String answer = spec.user(request.message())
                .options(options)
                .call()
                .content();

        Map<String, Object> applied = new LinkedHashMap<>();
        applied.put("temperature", options.getTemperature());
        applied.put("topP", options.getTopP());
        applied.put("maxTokens", options.getMaxTokens());
        applied.put("model", options.getModel());
        applied.put("stop", options.getStop());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("answer", answer);
        result.put("options", applied);
        return result;
    }

    /** 角色设定：translator / interviewer / reviewer */
    @PostMapping("/role")
    public String role(@Valid @RequestBody RoleRequest request) {
        String system = switch (request.role()) {
            case "translator" -> "你是一名专业翻译，请翻译用户给出的内容，保持原意和语气。";
            case "interviewer" -> "你是一名资深技术面试官，请针对用户给出的问题追问 3 个问题并给出参考答案。";
            case "reviewer" -> "你是一名严格的代码审查员，请指出用户代码中的问题和改进建议。";
            default -> "你是一个乐于助人的助手。";
        };
        return chatClient.prompt()
                .system(system)
                .user(request.message())
                .call()
                .content();
    }

    /** Prompt 模板：翻译模板 */
    @PostMapping("/template/translate")
    public String translate(@Valid @RequestBody TemplateRequest request) {
        String prompt = translateTemplate.render(Map.of(
                "text", request.topic(),
                "targetLanguage", request.language(),
                "style", request.style() == null ? "自然" : request.style()));
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    /** Prompt 模板：代码审查模板 */
    @PostMapping("/template/review")
    public String review(@Valid @RequestBody TemplateRequest request) {
        String prompt = reviewerTemplate.render(Map.of(
                "code", request.topic(),
                "language", request.language(),
                "focus", request.style() == null ? "正确性和可维护性" : request.style()));
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}