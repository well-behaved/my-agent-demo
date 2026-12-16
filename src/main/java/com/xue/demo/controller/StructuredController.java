package com.xue.demo.controller;

import com.xue.demo.dto.PromptRequest;
import com.xue.demo.model.MovieRecommendation;
import com.xue.demo.model.SentimentResult;
import com.xue.demo.model.TravelPlan;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

/**
 * 结构化输出示例：把模型回复转成 POJO。
 */
@RestController
@RequestMapping("/api/structured")
public class StructuredController {

    private final ChatClient chatClient;

    public StructuredController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("/movie")
    public MovieRecommendation movie(@Valid @RequestBody PromptRequest request) {
        return chatClient.prompt()
                .system("""
                        你是电影推荐助手。请只输出 JSON，不要包含 Markdown 代码块。
                        字段：title, year, genres, reason, rating。
                        """)
                .user(request.message())
                .call()
                .entity(MovieRecommendation.class);
    }

    @PostMapping("/sentiment")
    public SentimentResult sentiment(@Valid @RequestBody PromptRequest request) {
        return chatClient.prompt()
                .system("""
                        你是情感分析助手。请只输出 JSON，不要包含 Markdown 代码块。
                        字段：sentiment(positive/negative/neutral), confidence(0-1), evidence(数组)。
                        """)
                .user(request.message())
                .call()
                .entity(SentimentResult.class);
    }

    @PostMapping("/travel")
    public TravelPlan travel(@Valid @RequestBody PromptRequest request) {
        return chatClient.prompt()
                .system("""
                        你是旅行规划助手。请只输出 JSON，不要包含 Markdown 代码块。
                        字段：destination, days, dailyPlan(数组), budget, tips(数组)。
                        """)
                .user(request.message())
                .call()
                .entity(TravelPlan.class);
    }
}