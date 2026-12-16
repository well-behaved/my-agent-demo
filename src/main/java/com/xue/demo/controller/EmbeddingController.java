package com.xue.demo.controller;

import com.xue.demo.dto.EmbeddingRequest;
import jakarta.validation.Valid;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Embedding 示例：查看向量维度与前几个分量。
 */
@RestController
@RequestMapping("/api/embedding")
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;

    public EmbeddingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @PostMapping
    public Map<String, Object> embed(@Valid @RequestBody EmbeddingRequest request) {
        float[] vector = embeddingModel.embed(request.text());
        List<Double> preview = new java.util.ArrayList<>();
        for (int i = 0; i < Math.min(8, vector.length); i++) {
            preview.add(Math.round(vector[i] * 10_000d) / 10_000d);
        }
        return Map.of(
                "dimensions", embeddingModel.dimensions(),
                "length", vector.length,
                "preview", preview);
    }
}