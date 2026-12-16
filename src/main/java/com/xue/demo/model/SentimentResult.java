package com.xue.demo.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

/**
 * 结构化输出示例：一段文本的情感分析。
 */
public record SentimentResult(
        @JsonPropertyDescription("情感倾向：positive / negative / neutral") String sentiment,
        @JsonPropertyDescription("置信度，0 到 1 之间") double confidence,
        @JsonPropertyDescription("关键依据，列出 1 到 3 条") List<String> evidence) {
}