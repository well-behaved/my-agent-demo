package com.xue.demo.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

/**
 * MCP Client 调用请求。
 */
public record McpCallRequest(
        String url,
        @NotBlank String tool,
        Map<String, Object> arguments) {
}
