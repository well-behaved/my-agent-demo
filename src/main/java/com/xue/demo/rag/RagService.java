package com.xue.demo.rag;

import com.xue.demo.config.DemoProperties;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * RAG 文档导入与检索服务。
 *
 * <p>文档链路：MarkdownDocumentReader（解析）→ TokenTextSplitter（按 token 分块）
 * → 可选 KeywordMetadataEnricher（关键词 metadata）→ VectorStore.add（入库）。</p>
 */
@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);

    private static final String DEFAULT_DOCUMENT = "classpath:rag/spring-ai-faq.md";

    private final VectorStore vectorStore;
    private final ResourceLoader resourceLoader;
    private final ChatModel chatModel;
    private final DemoProperties properties;
    private final TokenTextSplitter textSplitter;

    public RagService(VectorStore vectorStore,
                      ResourceLoader resourceLoader,
                      ChatModel chatModel,
                      DemoProperties properties) {
        this.vectorStore = vectorStore;
        this.resourceLoader = resourceLoader;
        this.chatModel = chatModel;
        this.properties = properties;
        DemoProperties.Rag rag = properties.getRag();
        this.textSplitter = TokenTextSplitter.builder()
                .withChunkSize(rag.getChunkSize())
                .withMinChunkSizeChars(rag.getMinChunkSizeChars())
                .withMinChunkLengthToEmbed(5)
                .withMaxNumChunks(10_000)
                .withKeepSeparator(true)
                .build();
    }

    /** 启动时把示例知识库载入向量库。 */
    @PostConstruct
    public void loadDefaultDocuments() {
        try {
            ingest(DEFAULT_DOCUMENT, "Spring AI 示例知识库");
        } catch (Exception e) {
            log.warn("默认知识库加载失败（不影响启动）: {}", e.getMessage());
        }
    }

    /**
     * 读取文档 → 解析 → 切块 → 入库。
     * Markdown 走 MarkdownDocumentReader，其它格式按纯文本处理。
     */
    public int ingest(String location, String source) {
        String effectiveSource = StringUtils.hasText(source) ? source : "manual";
        Resource resource = resourceLoader.getResource(location);

        List<Document> parsed;
        if (isMarkdown(location)) {
            MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                    .withHorizontalRuleCreateDocument(true)
                    .withIncludeCodeBlock(true)
                    .withIncludeBlockquote(false)
                    .withAdditionalMetadata("source", effectiveSource)
                    .build();
            parsed = new MarkdownDocumentReader(resource, config).get();
        } else {
            parsed = List.of(new Document(readText(resource), Map.of("source", effectiveSource)));
        }

        List<Document> chunks = textSplitter.apply(parsed);
        if (chunks.isEmpty()) {
            return 0;
        }
        if (properties.getRag().isEnrichKeywords()) {
            chunks = new KeywordMetadataEnricher(chatModel, 5).apply(chunks);
        }
        vectorStore.add(chunks);
        log.info("RAG 入库完成: source={}, 原始片段={}, 切块={}", effectiveSource, parsed.size(), chunks.size());
        return chunks.size();
    }

    /** 直接导入一段文本（同样会切块）。 */
    public int ingestText(String source, String content) {
        String effectiveSource = StringUtils.hasText(source) ? source : "manual";
        Document document = new Document(content, Map.of("source", effectiveSource));
        List<Document> chunks = textSplitter.apply(List.of(document));
        if (chunks.isEmpty()) {
            return 0;
        }
        if (properties.getRag().isEnrichKeywords()) {
            chunks = new KeywordMetadataEnricher(chatModel, 5).apply(chunks);
        }
        vectorStore.add(chunks);
        return chunks.size();
    }

    public List<Document> search(String query, int topK) {
        return search(query, topK, null);
    }

    /** 相似度检索，可按 metadata.source 过滤。 */
    public List<Document> search(String query, int topK, String source) {
        SearchRequest.Builder builder = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(properties.getRag().getSimilarityThreshold());
        if (StringUtils.hasText(source)) {
            builder.filterExpression(new FilterExpressionBuilder().eq("source", source).build());
        }
        return vectorStore.similaritySearch(builder.build());
    }

    /** 把当前内存向量库落盘。 */
    public boolean save() {
        if (!(vectorStore instanceof SimpleVectorStore simpleVectorStore)) {
            return false;
        }
        File file = new File(properties.getRag().getStoreFile());
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IllegalStateException("无法创建向量库目录: " + parent.getAbsolutePath());
        }
        simpleVectorStore.save(file);
        return true;
    }

    /** 从磁盘恢复向量库（覆盖当前内存数据）。 */
    public boolean load() {
        if (!(vectorStore instanceof SimpleVectorStore simpleVectorStore)) {
            return false;
        }
        File file = new File(properties.getRag().getStoreFile());
        if (!file.exists()) {
            return false;
        }
        simpleVectorStore.load(file);
        return true;
    }

    private boolean isMarkdown(String location) {
        String lower = location == null ? "" : location.toLowerCase();
        return lower.endsWith(".md") || lower.endsWith(".markdown");
    }

    private String readText(Resource resource) {
        try (InputStream inputStream = resource.getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("无法读取文档: " + resource.getDescription(), e);
        }
    }
}
