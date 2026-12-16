package com.xue.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 示例项目的自定义配置，统一放在 demo.* 下。
 */
@ConfigurationProperties(prefix = "demo")
public class DemoProperties {

    private final Embedding embedding = new Embedding();
    private final Vision vision = new Vision();
    private final Rag rag = new Rag();
    private final Mcp mcp = new Mcp();

    public Embedding getEmbedding() {
        return embedding;
    }

    public Vision getVision() {
        return vision;
    }

    public Rag getRag() {
        return rag;
    }

    public Mcp getMcp() {
        return mcp;
    }

    public static class Embedding {
        /** 关键词降级向量的维度，默认 512。 */
        private int dimensions = 512;

        public int getDimensions() {
            return dimensions;
        }

        public void setDimensions(int dimensions) {
            this.dimensions = dimensions;
        }
    }

    public static class Vision {
        /** 当前模型是否支持图片理解；默认关闭，避免误调用。 */
        private boolean enabled = false;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class Rag {
        /** 检索返回的文档数量。 */
        private int topK = 4;

        /** 相似度阈值，0 表示不过滤。 */
        private double similarityThreshold = 0.0;

        /** TokenTextSplitter 每块的目标 token 数。 */
        private int chunkSize = 300;

        /** 小于该字符数的块会被尽量合并。 */
        private int minChunkSizeChars = 80;

        /** 是否启用 Query 重写（会多调用一次模型，默认关闭）。 */
        private boolean rewriteQueryEnabled = false;

        /** 是否用模型自动生成关键词 metadata（会额外调用模型，默认关闭）。 */
        private boolean enrichKeywords = false;

        /** SimpleVectorStore 持久化文件路径。 */
        private String storeFile = "data/vector-store.json";

        public int getTopK() {
            return topK;
        }

        public void setTopK(int topK) {
            this.topK = topK;
        }

        public double getSimilarityThreshold() {
            return similarityThreshold;
        }

        public void setSimilarityThreshold(double similarityThreshold) {
            this.similarityThreshold = similarityThreshold;
        }

        public int getChunkSize() {
            return chunkSize;
        }

        public void setChunkSize(int chunkSize) {
            this.chunkSize = chunkSize;
        }

        public int getMinChunkSizeChars() {
            return minChunkSizeChars;
        }

        public void setMinChunkSizeChars(int minChunkSizeChars) {
            this.minChunkSizeChars = minChunkSizeChars;
        }

        public boolean isRewriteQueryEnabled() {
            return rewriteQueryEnabled;
        }

        public void setRewriteQueryEnabled(boolean rewriteQueryEnabled) {
            this.rewriteQueryEnabled = rewriteQueryEnabled;
        }

        public boolean isEnrichKeywords() {
            return enrichKeywords;
        }

        public void setEnrichKeywords(boolean enrichKeywords) {
            this.enrichKeywords = enrichKeywords;
        }

        public String getStoreFile() {
            return storeFile;
        }

        public void setStoreFile(String storeFile) {
            this.storeFile = storeFile;
        }
    }

    public static class Mcp {
        /** MCP Client 默认连接地址（默认连本项目的 MCP Server）。 */
        private String defaultBaseUrl = "http://localhost:8080";

        public String getDefaultBaseUrl() {
            return defaultBaseUrl;
        }

        public void setDefaultBaseUrl(String defaultBaseUrl) {
            this.defaultBaseUrl = defaultBaseUrl;
        }
    }
}
