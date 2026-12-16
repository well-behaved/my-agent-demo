package com.xue.demo.controller;

import com.xue.demo.config.DemoProperties;
import com.xue.demo.dto.AskRequest;
import com.xue.demo.dto.IngestRequest;
import com.xue.demo.rag.RagService;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RAG 示例：文档导入、相似度检索、基于知识库的问答、向量库持久化。
 */
@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final ChatClient chatClient;
    private final QuestionAnswerAdvisor questionAnswerAdvisor;
    private final RetrievalAugmentationAdvisor modularRagAdvisor;
    private final RagService ragService;
    private final DemoProperties properties;

    public RagController(ChatClient chatClient,
                         QuestionAnswerAdvisor questionAnswerAdvisor,
                         RetrievalAugmentationAdvisor modularRagAdvisor,
                         RagService ragService,
                         DemoProperties properties) {
        this.chatClient = chatClient;
        this.questionAnswerAdvisor = questionAnswerAdvisor;
        this.modularRagAdvisor = modularRagAdvisor;
        this.ragService = ragService;
        this.properties = properties;
    }

    /** 手动导入一段文本 */
    @PostMapping("/ingest")
    public Map<String, Object> ingest(@RequestBody(required = false) IngestRequest request) {
        IngestRequest body = request == null
                ? new IngestRequest("manual", "Spring AI 是 Spring 官方提供的 AI 应用框架。")
                : request;
        String source = body.source() == null || body.source().isBlank() ? "manual" : body.source();
        String content = body.content() == null ? "" : body.content();
        int chunks = ragService.ingestText(source, content);
        return Map.of("chunks", chunks, "source", source);
    }

    /**
     * 相似度检索。
     * 可选 ?source=xxx 按 metadata 过滤（演示 FilterExpression）。
     */
    @PostMapping("/search")
    public List<Map<String, Object>> search(@RequestBody AskRequest request,
                                            @RequestParam(required = false) String source) {
        List<Document> documents = ragService.search(request.question(), 5, source);
        return documents.stream()
                .map(document -> Map.<String, Object>of(
                        "text", document.getText(),
                        "score", document.getScore() == null ? 0.0 : document.getScore(),
                        "metadata", document.getMetadata()))
                .toList();
    }

    /** 经典 RAG 问答：QuestionAnswerAdvisor 自动检索并注入上下文 */
    @PostMapping("/ask")
    public String ask(@Valid @RequestBody AskRequest request) {
        return chatClient.prompt()
                .advisors(questionAnswerAdvisor)
                .user(request.question())
                .call()
                .content();
    }

    /** 模块化 RAG：Query 重写（可选）→ 检索 → 合并 → 上下文增强 */
    @PostMapping("/ask-modular")
    public String askModular(@Valid @RequestBody AskRequest request) {
        try {
            return chatClient.prompt()
                    .advisors(modularRagAdvisor)
                    .user(request.question())
                    .call()
                    .content();
        } catch (Exception e) {
            return "模块化 RAG 调用失败（可检查 demo.rag.rewrite-query-enabled 与模型能力）: " + e.getMessage();
        }
    }

    /** 把内存向量库保存到文件 */
    @PostMapping("/store/save")
    public Map<String, Object> saveStore() {
        boolean saved = ragService.save();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("saved", saved);
        result.put("file", properties.getRag().getStoreFile());
        return result;
    }

    /** 从文件恢复向量库 */
    @PostMapping("/store/load")
    public Map<String, Object> loadStore() {
        boolean loaded = ragService.load();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("loaded", loaded);
        result.put("file", properties.getRag().getStoreFile());
        return result;
    }
}
