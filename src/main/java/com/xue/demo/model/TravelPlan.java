package com.xue.demo.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

/**
 * 结构化输出示例：旅行计划。
 */
public record TravelPlan(
        @JsonPropertyDescription("目的地名称") String destination,
        @JsonPropertyDescription("行程天数") int days,
        @JsonPropertyDescription("每天的安排，每天一行") List<String> dailyPlan,
        @JsonPropertyDescription("预算建议") String budget,
        @JsonPropertyDescription("注意事项") List<String> tips) {
}