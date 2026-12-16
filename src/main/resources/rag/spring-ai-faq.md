# Spring AI 示例知识库

## Spring AI 是什么
Spring AI 是 Spring 生态下的 AI 应用开发框架，目标是把大模型能力以统一、可移植的方式接入 Java 业务代码。它提供 ChatClient、ChatModel、Advisor、Tool、向量库、RAG、结构化输出等能力。

## 基础对话
使用 ChatClient 可以同步调用模型：
```java
String answer = chatClient.prompt().user("你好").call().content();
```
流式调用返回 Flux：
```java
Flux<String> flux = chatClient.prompt().user("讲个故事").stream().content();
```

## 角色与系统提示
通过 system 消息设定助手人设，例如翻译、面试官、代码审查员等。系统提示会在多轮对话中始终生效。

## Prompt 模板
使用 PromptTemplate 把占位符渲染成最终 Prompt，支持从 classpath 加载 .st 文件：
```java
PromptTemplate template = new PromptTemplate(resource);
String prompt = template.render(Map.of("text", "...", "targetLanguage", "中文"));
```

## 结构化输出
使用 entity 方法可以把模型输出直接转成 POJO，字段说明通过 Jackson 注解传递给模型，适合生成电影推荐、情感分析、旅行计划等结构化结果。

## Function Calling 工具
用 @Tool 标注本地方法，通过 ChatClient 的 tools 方法挂载，模型会自行决定何时调用，适合天气查询、计算器、数据库查询等。

## 聊天记忆
MessageWindowChatMemory 按 conversationId 保存最近 N 条消息，配合 MessageChatMemoryAdvisor 实现多轮对话上下文。生产环境可以换成 JDBC、Redis 或 MongoDB 持久化。

## RAG 检索增强
RAG 把文档切块、向量化后存入向量库，问答时先检索相关片段再交给模型，适合知识库问答。Spring AI 内置 SimpleVectorStore，也可对接 pgvector、Redis、Qdrant 等向量库。

## 向量与 Embedding
Embedding 把文本转成向量，SimpleVectorStore 默认用余弦相似度。如果模型不支持 Embedding，可以先用本地降级向量跑通流程，再接入真实 Embedding 服务。

## MCP
MCP（Model Context Protocol）让工具调用标准化。Spring AI 可以把 @Tool 方法暴露成 MCP Server，任何 MCP 客户端都能连接调用。