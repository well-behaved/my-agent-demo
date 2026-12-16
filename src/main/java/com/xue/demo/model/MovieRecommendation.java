package com.xue.demo.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

/**
 * 结构化输出示例：电影推荐。
 * Spring AI 会把模型返回的 JSON 自动转成这个记录类型。
 */
public record MovieRecommendation(
        @JsonPropertyDescription("电影名称") String title,
        @JsonPropertyDescription("上映年份") int year,
        @JsonPropertyDescription("电影类型列表") List<String> genres,
        @JsonPropertyDescription("推荐理由，50 字以内") String reason,
        @JsonPropertyDescription("综合评分，1 到 10 之间") double rating) {
}