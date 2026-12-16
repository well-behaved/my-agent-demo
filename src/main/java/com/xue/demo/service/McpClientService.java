package com.xue.demo.service;

import com.xue.demo.config.DemoProperties;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.json.jackson2.JacksonMcpJsonMapperSupplier;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * MCP Client 示例：连接一个 MCP Server（默认连本项目的 /sse），列出并调用其工具。
 * 这样同一个应用既是 MCP Server，也能作为 MCP Client 消费外部工具。
 */
@Service
public class McpClientService {

    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    private final DemoProperties properties;

    public McpClientService(DemoProperties properties) {
        this.properties = properties;
    }

    public String resolveBaseUrl(String url) {
        return StringUtils.hasText(url) ? url : properties.getMcp().getDefaultBaseUrl();
    }

    /** 列出远端 MCP Server 暴露的工具。 */
    public List<Map<String, Object>> listTools(String baseUrl) {
        McpSyncClient client = null;
        try {
            client = open(baseUrl);
            List<Map<String, Object>> tools = new ArrayList<>();
            for (McpSchema.Tool tool : client.listTools().tools()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", tool.name());
                item.put("description", tool.description() == null ? "" : tool.description());
                item.put("inputSchema", tool.inputSchema());
                tools.add(item);
            }
            return tools;
        } finally {
            closeQuietly(client);
        }
    }

    /** 调用远端工具，返回文本结果。 */
    public String callTool(String baseUrl, String tool, Map<String, Object> arguments) {
        McpSyncClient client = null;
        try {
            client = open(baseUrl);
            McpSchema.CallToolResult result = client.callTool(
                    new McpSchema.CallToolRequest(tool, arguments == null ? Map.of() : arguments));
            StringBuilder text = new StringBuilder();
            if (result.content() != null) {
                for (McpSchema.Content content : result.content()) {
                    if (content instanceof McpSchema.TextContent textContent) {
                        text.append(textContent.text()).append('\n');
                    }
                }
            }
            if (Boolean.TRUE.equals(result.isError())) {
                return "工具返回错误: " + text;
            }
            return text.toString().trim();
        } finally {
            closeQuietly(client);
        }
    }

    /** 打开一个同步 MCP 客户端（调用方负责关闭）。 */
    public McpSyncClient open(String baseUrl) {
        HttpClientSseClientTransport transport = HttpClientSseClientTransport.builder(baseUrl)
                .jsonMapper(new JacksonMcpJsonMapperSupplier().get())
                .connectTimeout(TIMEOUT)
                .build();
        McpSyncClient client = McpClient.sync(transport)
                .requestTimeout(TIMEOUT)
                .initializationTimeout(TIMEOUT)
                .clientInfo(new McpSchema.Implementation("spring-ai-demo-client", "1.0.0"))
                .build();
        client.initialize();
        return client;
    }

    public void closeQuietly(McpSyncClient client) {
        if (client == null) {
            return;
        }
        try {
            client.closeGracefully();
        } catch (Exception ignored) {
            // 关闭失败不影响返回结果
        }
    }
}
