package com.xue.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 接口清单。挂在 /api/endpoints，避免占用根路径。
 * 根路径 / 交给 Spring 静态首页（Vite 构建产物 index.html，即综合助手 SPA）。
 */
@RestController
public class HomeController {

    @GetMapping("/api/endpoints")
    public Map<String, Object> index() {
        List<Map<String, String>> endpoints = List.of(
                Map.of("method", "POST", "path", "/api/chat", "desc", "基础对话"),
                Map.of("method", "POST", "path", "/api/chat/stream", "desc", "流式对话（SSE）"),
                Map.of("method", "POST", "path", "/api/chat/options", "desc", "ChatOptions 参数控制"),
                Map.of("method", "POST", "path", "/api/chat/role", "desc", "角色设定对话"),
                Map.of("method", "POST", "path", "/api/chat/template/translate", "desc", "Prompt 模板-翻译"),
                Map.of("method", "POST", "path", "/api/chat/template/review", "desc", "Prompt 模板-代码审查"),
                Map.of("method", "POST", "path", "/api/assistant", "desc", "综合助手-记忆+工具+RAG"),
                Map.of("method", "POST", "path", "/api/assistant/stream", "desc", "综合助手-流式"),
                Map.of("method", "POST", "path", "/api/structured/movie", "desc", "结构化输出-电影推荐"),
                Map.of("method", "POST", "path", "/api/structured/sentiment", "desc", "结构化输出-情感分析"),
                Map.of("method", "POST", "path", "/api/structured/travel", "desc", "结构化输出-旅行计划"),
                Map.of("method", "POST", "path", "/api/tools/weather", "desc", "工具调用-天气"),
                Map.of("method", "POST", "path", "/api/tools/calc", "desc", "工具调用-计算器"),
                Map.of("method", "POST", "path", "/api/tools/time", "desc", "工具调用-时间"),
                Map.of("method", "POST", "path", "/api/tools/auto", "desc", "工具调用-自动选择"),
                Map.of("method", "POST", "path", "/api/memory", "desc", "多轮记忆对话"),
                Map.of("method", "GET", "path", "/api/memory/{conversationId}", "desc", "查看记忆"),
                Map.of("method", "DELETE", "path", "/api/memory/{conversationId}", "desc", "清空记忆"),
                Map.of("method", "POST", "path", "/api/rag/ingest", "desc", "RAG 导入文档"),
                Map.of("method", "POST", "path", "/api/rag/search", "desc", "RAG 相似度检索（可按 source 过滤）"),
                Map.of("method", "POST", "path", "/api/rag/ask", "desc", "RAG 知识库问答"),
                Map.of("method", "POST", "path", "/api/rag/ask-modular", "desc", "模块化 RAG 问答"),
                Map.of("method", "POST", "path", "/api/rag/store/save", "desc", "向量库落盘"),
                Map.of("method", "POST", "path", "/api/rag/store/load", "desc", "向量库恢复"),
                Map.of("method", "POST", "path", "/api/embedding", "desc", "文本向量化"),
                Map.of("method", "POST", "path", "/api/vision/describe", "desc", "图片理解（需模型支持）"),
                Map.of("method", "GET", "path", "/api/mcp/info", "desc", "MCP Server 工具信息"),
                Map.of("method", "GET", "path", "/api/mcp/client/tools", "desc", "MCP Client-列出远端工具"),
                Map.of("method", "POST", "path", "/api/mcp/client/call", "desc", "MCP Client-直接调用工具"),
                Map.of("method", "POST", "path", "/api/mcp/client/chat", "desc", "MCP Client-让模型调用远端工具"));

        Map<String, Object> response = new java.util.LinkedHashMap<>();
        response.put("name", "spring-ai-demo");
        response.put("ui", "/");
        response.put("endpoints", endpoints);
        return response;
    }
}
