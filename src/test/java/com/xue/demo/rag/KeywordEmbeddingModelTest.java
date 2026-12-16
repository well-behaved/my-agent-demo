package com.xue.demo.rag;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordEmbeddingModelTest {

    @Test
    void producesNormalizedVectors() {
        KeywordEmbeddingModel model = new KeywordEmbeddingModel(64);

        float[] vector = model.vectorize("Spring AI 示例");
        assertThat(vector).hasSize(64);

        double norm = 0.0;
        for (float value : vector) {
            norm += (double) value * value;
        }
        assertThat(norm).isCloseTo(1.0, org.assertj.core.data.Offset.offset(1e-6));
    }

    @Test
    void similarTextHasHigherCosineSimilarity() {
        KeywordEmbeddingModel model = new KeywordEmbeddingModel(128);
        float[] a = model.vectorize("Spring AI 向量数据库 RAG");
        float[] b = model.vectorize("Spring AI RAG 向量");
        float[] c = model.vectorize("今天中午吃什么");

        double ab = cosine(a, b);
        double ac = cosine(a, c);
        assertThat(ab).isGreaterThan(ac);
    }

    private static double cosine(float[] a, float[] b) {
        double dot = 0.0;
        double na = 0.0;
        double nb = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += (double) a[i] * a[i];
            nb += (double) b[i] * b[i];
        }
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }
}