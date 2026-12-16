package com.xue.demo.config;

import com.xue.demo.rag.KeywordEmbeddingModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.join.ConcatenationDocumentJoiner;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class VectorStoreConfig {

    /**
     * 演示用 Embedding：
     * 七牛 conatus-free 没有 embedding 接口，所以这里用本地确定性哈希向量，
     * 保证 RAG 示例不依赖额外服务也能跑通。
     * 生产环境请换成真正的 EmbeddingModel（OpenAI、通义、Ollama 等）。
     */
    @Bean
    @Primary
    public EmbeddingModel demoEmbeddingModel(DemoProperties properties) {
        return new KeywordEmbeddingModel(properties.getEmbedding().getDimensions());
    }

    @Bean
    public VectorStore vectorStore(@Qualifier("demoEmbeddingModel") EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    /**
     * 经典 RAG Advisor：检索 + 直接把文档拼进 Prompt（实现简单、开销低）。
     */
    @Bean
    public QuestionAnswerAdvisor questionAnswerAdvisor(VectorStore vectorStore, DemoProperties properties) {
        return QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .topK(properties.getRag().getTopK())
                        .similarityThreshold(properties.getRag().getSimilarityThreshold())
                        .build())
                .build();
    }

    /**
     * 模块化 RAG：Query 重写 → 向量检索 → 多路合并 → 上下文增强。
     * 与 QuestionAnswerAdvisor 相比，每一步都可以替换/组合。
     * Query 重写会额外调用一次模型，默认关闭（demo.rag.rewrite-query-enabled）。
     */
    @Bean
    public RetrievalAugmentationAdvisor modularRagAdvisor(VectorStore vectorStore,
                                                          ChatClient.Builder chatClientBuilder,
                                                          DemoProperties properties) {
        RetrievalAugmentationAdvisor.Builder builder = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .vectorStore(vectorStore)
                        .topK(properties.getRag().getTopK())
                        .similarityThreshold(properties.getRag().getSimilarityThreshold())
                        .build())
                .documentJoiner(new ConcatenationDocumentJoiner())
                .queryAugmenter(ContextualQueryAugmenter.builder()
                        .allowEmptyContext(true)
                        .build());

        if (properties.getRag().isRewriteQueryEnabled()) {
            builder.queryTransformers(RewriteQueryTransformer.builder()
                    .chatClientBuilder(chatClientBuilder.clone())
                    .build());
        }
        return builder.build();
    }
}
