package com.xue.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * ChatOptions 示例请求：逐次覆盖温度、topP、maxTokens、模型与停止词。
 */
public record ChatOptionsRequest(
        @NotBlank String message,
        Double temperature,
        Double topP,
        @Min(1) @Max(32768) Integer maxTokens,
        String model,
        List<String> stop,
        String system) {
}
