package com.xue.demo.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 综合助手请求：记忆 + 工具 + 可选 RAG 一起工作。
 */
public record AssistantRequest(
        String conversationId,
        @NotBlank String message,
        Boolean useRag) {
}
