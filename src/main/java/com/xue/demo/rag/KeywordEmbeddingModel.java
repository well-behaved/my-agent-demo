package com.xue.demo.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.embedding.EmbeddingModel;

import java.util.ArrayList;
import java.util.List;

/**
 * 零依赖的本地 Embedding：把文本切成 token 后做哈希分桶，得到固定维度的向量。
 * 相似度是"词面重合"级别的，足以演示 RAG 流程；生产请换成真实 Embedding 模型。
 */
public class KeywordEmbeddingModel implements EmbeddingModel {

    private final int dimensions;

    public KeywordEmbeddingModel(int dimensions) {
        if (dimensions <= 0) {
            throw new IllegalArgumentException("dimensions must be positive");
        }
        this.dimensions = dimensions;
    }

    @Override
    public EmbeddingResponse call(EmbeddingRequest request) {
        List<String> inputs = request.getInstructions();
        List<Embedding> embeddings = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            embeddings.add(new Embedding(vectorize(inputs.get(i)), i));
        }
        return new EmbeddingResponse(embeddings);
    }

    @Override
    public float[] embed(Document document) {
        return vectorize(document == null ? "" : document.getText());
    }

    @Override
    public int dimensions() {
        return dimensions;
    }

    public float[] vectorize(String text) {
        float[] vector = new float[dimensions];
        if (text == null || text.isEmpty()) {
            return vector;
        }

        String normalized = text.toLowerCase();
        int length = normalized.length();
        for (int i = 0; i < length; ) {
            char c = normalized.charAt(i);

            if (isCjk(c)) {
                // CJK 按字 + 相邻字 bigram 切词
                int start = i;
                while (i < length && isCjk(normalized.charAt(i))) {
                    i++;
                }
                for (int j = start; j < i; j++) {
                    addToken(vector, String.valueOf(normalized.charAt(j)));
                    if (j + 1 < i) {
                        addToken(vector, normalized.substring(j, j + 2));
                    }
                }
            } else if (Character.isLetterOrDigit(c)) {
                int start = i;
                while (i < length && Character.isLetterOrDigit(normalized.charAt(i))) {
                    i++;
                }
                addToken(vector, normalized.substring(start, i));
            } else {
                i++;
            }
        }

        double norm = 0.0;
        for (float v : vector) {
            norm += (double) v * v;
        }
        norm = Math.sqrt(norm);
        if (norm > 0) {
            for (int k = 0; k < vector.length; k++) {
                vector[k] = (float) (vector[k] / norm);
            }
        }
        return vector;
    }

    private static boolean isCjk(char c) {
        Character.UnicodeScript script = Character.UnicodeScript.of(c);
        return script == Character.UnicodeScript.HAN;
    }

    private void addToken(float[] vector, String token) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < token.length(); i++) {
            hash ^= token.charAt(i);
            hash *= 0x100000001b3L;
        }
        int bucket = (int) Math.floorMod(hash, dimensions);
        float magnitude = (hash & 1L) == 0L ? 1f : -1f;
        vector[bucket] += magnitude;
    }
}