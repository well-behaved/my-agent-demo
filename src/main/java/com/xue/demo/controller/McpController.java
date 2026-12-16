package com.xue.demo.controller;

import com.xue.demo.dto.McpCallRequest;
import com.xue.demo.service.McpClientService;
import io.modelcontextprotocol.client.McpSyncClient;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * MCP 示例：
 * 1) 本应用把 @Tool 暴露成 MCP Server（/sse）；
 * 2) 同时提供 MCP Client，可连接任意 MCP Server 列出/调用工具，甚至把远端工具挂到模型上。
 */
@RestController
@RequestMapping("/api/mcp")
public class McpController {

    private final ToolCallbackProvider toolCallbackProvider;
    private final McpClientService mcpClientService;
    private final ChatClient chatClient;

    public McpController(ToolCallbackProvider toolCallbackProvider,
                         McpClientService mcpClientService,
                         ChatClient chatClient) {
        this.toolCallbackProvider = toolCallbackProvider;
        this.mcpClientService = mcpClientService;
        this.chatClient = chatClient;
    }

    /** 本应用作为 MCP Server 暴露的工具信息 */
    @GetMapping("/info")
    public Map<String, Object> info() {
        ToolCallback[] callbacks = toolCallbackProvider.getToolCallbacks();
        Map<String, String> tools = new LinkedHashMap<>();
        for (ToolCallback callback : callbacks) {
            tools.put(callback.getToolDefinition().name(), callback.getToolDefinition().description());
        }
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("protocol", "MCP over SSE");
        info.put("sseEndpoint", "/sse");
        info.put("messageEndpoint", "/mcp/message");
        info.put("tools", tools);
        return info;
    }

    /** MCP Client：列出远端 MCP Server 的工具 */
    @GetMapping("/client/tools")
    public Map<String, Object> clientTools(@RequestParam(required = false) String url) {
        String baseUrl = mcpClientService.resolveBaseUrl(url);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("url", baseUrl);
        try {
            result.put("tools", mcpClientService.listTools(baseUrl));
        } catch (Exception e) {
            result.put("error", "连接 MCP Server 失败: " + e.getMessage());
        }
        return result;
    }

    /** MCP Client：直接调用远端工具 */
    @PostMapping("/client/call")
    public Map<String, Object> clientCall(@Valid @RequestBody McpCallRequest request) {
        String baseUrl = mcpClientService.resolveBaseUrl(request.url());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("url", baseUrl);
        result.put("tool", request.tool());
        try {
            result.put("result", mcpClientService.callTool(baseUrl, request.tool(), request.arguments()));
        } catch (Exception e) {
            result.put("error", "MCP 工具调用失败: " + e.getMessage());
        }
        return result;
    }

    /** MCP Client + Function Calling：把远端 MCP 工具挂到模型上 */
    @PostMapping("/client/chat")
    public String clientChat(@RequestParam String message,
                             @RequestParam(required = false) String url) {
        String baseUrl = mcpClientService.resolveBaseUrl(url);
        McpSyncClient client = null;
        try {
            client = mcpClientService.open(baseUrl);
            SyncMcpToolCallbackProvider remoteTools = new SyncMcpToolCallbackProvider(client);
            return chatClient.prompt()
                    .user(message)
                    .toolCallbacks(remoteTools)
                    .call()
                    .content();
        } catch (Exception e) {
            return "MCP 客户端对话失败: " + e.getMessage();
        } finally {
            mcpClientService.closeQuietly(client);
        }
    }

    /** 仅供文档/调试：列出客户端可用的工具名 */
    @GetMapping("/client/tool-names")
    public List<String> clientToolNames(@RequestParam(required = false) String url) {
        return mcpClientService.listTools(mcpClientService.resolveBaseUrl(url)).stream()
                .map(tool -> String.valueOf(tool.get("name")))
                .toList();
    }
}
