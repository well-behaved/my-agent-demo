package com.xue.demo.controller;

import com.xue.demo.dto.MemoryRequest;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 多轮对话记忆示例：按 conversationId 隔离上下文。
 */
@RestController
@RequestMapping("/api/memory")
public class MemoryController {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    public MemoryController(ChatClient chatClient, ChatMemory chatMemory) {
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
    }

    @PostMapping
    public String chat(@Valid @RequestBody MemoryRequest request) {
        String conversationId = request.conversationId() == null || request.conversationId().isBlank()
                ? "default"
                : request.conversationId();
        return chatClient.prompt()
                .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                .user(request.message())
                .call()
                .content();
    }

    @GetMapping("/{conversationId}")
    public List<Map<String, String>> history(@PathVariable String conversationId) {
        return chatMemory.get(conversationId).stream()
                .map(message -> Map.of("type", String.valueOf(message.getMessageType()), "content", message.getText()))
                .toList();
    }

    @DeleteMapping("/{conversationId}")
    public Map<String, String> clear(@PathVariable String conversationId) {
        chatMemory.clear(conversationId);
        return Map.of("status", "cleared", "conversationId", conversationId);
    }
}