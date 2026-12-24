# Spring AI 全功能示例

基于 Spring Boot 3.5 + Spring AI 1.1（JDK 17）的完整示例，覆盖：

- 基础对话、流式输出（SSE）
- ChatOptions 参数控制（temperature / topP / maxTokens / 模型）
- 角色设定、Prompt 模板
- 结构化输出（POJO）
- Function Calling 工具调用
- 多轮对话记忆
- RAG（Markdown 解析 + Token 分块 + 向量库 + 检索增强问答）
- 模块化 RAG（Query 重写 / 检索 / 合并 / 上下文增强）与向量库持久化
- Embedding
- 多模态图片理解
- MCP Server（把工具暴露给 MCP 客户端）+ MCP Client（消费远端工具）
- 自定义 Advisor（日志 / Token 统计）
- 综合助手（记忆 + 工具 + RAG）与 Vue 3 聊天前端

## 1. 运行

项目默认使用七牛云 OpenAI 兼容接口。设置环境变量后启动：

> 首次构建会自动下载 Node 并构建前端（`frontend-maven-plugin`），需要网络；之后复用 `target/` 下的缓存。

```powershell
# PowerShell
$env:QINIU_API_KEY="你的七牛密钥"
mvn spring-boot:run
```

切换供应商（profile）：

```powershell
# DeepSeek
$env:DEEPSEEK_API_KEY="sk-xxx"
mvn spring-boot:run "-Dspring-boot.run.profiles=deepseek"

# 官方 OpenAI
$env:OPENAI_API_KEY="sk-xxx"
mvn spring-boot:run "-Dspring-boot.run.profiles=openai"
```

也可以不改代码直接指定模型（base-url 不要带 `/v1`）：

```powershell
$env:AI_BASE_URL="https://api.qnaigc.com"
$env:AI_MODEL="qiniu/conatus-free"
$env:QINIU_API_KEY="sk-xxx"
mvn spring-boot:run
```

启动后访问 `http://localhost:8080/` 为首页（Vue 3 + Vite 构建的 SPA），点「综合助手」进入聊天页（`/#/chat`）；接口清单在 `http://localhost:8080/api/endpoints`。

所有接口的在线文档与调试界面（Swagger UI）：`http://localhost:8080/swagger-ui.html`（OpenAPI JSON：`/v3/api-docs`）。

### 一键演示（不调用 HTTP）

```powershell
$env:QINIU_API_KEY="sk-xxx"
mvn spring-boot:run "-Dspring-boot.run.jvmArguments=-Ddemo.runner.enabled=true"
```

## 2. 常用接口测试

基础对话：

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"你好，介绍一下你自己\"}"
```

流式输出（SSE）：

```bash
curl -N -X POST http://localhost:8080/api/chat/stream \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"写一首关于春天的诗\"}"
```

角色设定：

```bash
curl -X POST http://localhost:8080/api/chat/role \
  -H "Content-Type: application/json" \
  -d "{\"role\":\"translator\",\"message\":\"Good morning\"}"
```

Prompt 模板翻译：

```bash
curl -X POST http://localhost:8080/api/chat/template/translate \
  -H "Content-Type: application/json" \
  -d "{\"topic\":\"Hello, Spring AI\",\"language\":\"中文\",\"style\":\"简洁\"}"
```

结构化输出：

```bash
curl -X POST http://localhost:8080/api/structured/movie \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"推荐一部适合周末看的科幻电影\"}"
```

工具调用：

```bash
curl -X POST http://localhost:8080/api/tools/auto \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"上海现在天气如何？另外帮我算 23 + 45\"}"
```

多轮记忆：

```bash
curl -X POST http://localhost:8080/api/memory \
  -H "Content-Type: application/json" \
  -d "{\"conversationId\":\"user-1\",\"message\":\"我叫张三\"}"
curl -X POST http://localhost:8080/api/memory \
  -H "Content-Type: application/json" \
  -d "{\"conversationId\":\"user-1\",\"message\":\"我叫什么名字？\"}"
```

RAG 问答：

```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d "{\"question\":\"Spring AI 的聊天记忆是什么？\"}"
```

RAG 导入自定义文档：

```bash
curl -X POST http://localhost:8080/api/rag/ingest \
  -H "Content-Type: application/json" \
  -d "{\"source\":\"company-faq\",\"content\":\"我们的退货政策是 30 天内无理由退换。\"}"
```

Embedding：

```bash
curl -X POST http://localhost:8080/api/embedding \
  -H "Content-Type: application/json" \
  -d "{\"text\":\"Spring AI\"}"
```

图片理解（需视觉模型，默认关闭）：

```bash
curl -X POST http://localhost:8080/api/vision/describe \
  -H "Content-Type: application/json" \
  -d "{\"prompt\":\"描述这张图片\",\"imageUrl\":\"https://example.com/cat.jpg\"}"
```

ChatOptions 参数控制：

```bash
curl -X POST http://localhost:8080/api/chat/options \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"用一句话介绍你自己\",\"temperature\":0.2,\"maxTokens\":200}"
```

模块化 RAG 问答：

```bash
curl -X POST http://localhost:8080/api/rag/ask-modular \
  -H "Content-Type: application/json" \
  -d "{\"question\":\"Spring AI 的聊天记忆是什么？\"}"
```

按 metadata 过滤检索，以及向量库持久化：

```bash
curl -X POST "http://localhost:8080/api/rag/search?source=Spring%20AI%20示例知识库" \
  -H "Content-Type: application/json" \
  -d "{\"question\":\"Embedding\"}"

curl -X POST http://localhost:8080/api/rag/store/save
curl -X POST http://localhost:8080/api/rag/store/load
```

综合助手（记忆 + 工具 + 可选 RAG）：

```bash
curl -X POST http://localhost:8080/api/assistant \
  -H "Content-Type: application/json" \
  -d "{\"conversationId\":\"user-1\",\"message\":\"上海天气如何？再算 23*45\",\"useRag\":false}"
```

MCP 信息：

```bash
curl http://localhost:8080/api/mcp/info
```

MCP Server 通过 `http://localhost:8080/sse` 对外提供 `currentWeather` / `calculate` / `now` 三个工具。

MCP Client 示例（默认连接本项目的 MCP Server，可传 `?url=` 连其它 Server）：

```bash
curl http://localhost:8080/api/mcp/client/tools

curl -X POST http://localhost:8080/api/mcp/client/call \
  -H "Content-Type: application/json" \
  -d "{\"tool\":\"calculate\",\"arguments\":{\"a\":12,\"operator\":\"*\",\"b\":3}}"

# 让模型调用远端 MCP 工具（需要模型支持 Function Calling）
curl -X POST "http://localhost:8080/api/mcp/client/chat?message=上海天气如何"
```

## 3. 能力说明与限制

- `qiniu/conatus-free` 是免费模型，**可能不支持 Function Calling、视觉、Embedding**。项目对这些能力做了保护：
  - 工具调用、图片理解接口在没有对应能力时，会返回提示而不是报错。
  - 向量库默认使用本地确定性哈希向量（`KeywordEmbeddingModel`），保证 RAG 示例不依赖 Embedding 接口也能跑通。
- 想体验完整能力，可切换到 DeepSeek（工具调用）或 GPT-4o（视觉 + 工具 + 结构化输出）。
- 生产环境建议：
  - 把 API Key 放到环境变量，不要写进代码。
  - 把 `MessageWindowChatMemory` 换成 JDBC / Redis 持久化。
  - 把 `SimpleVectorStore` 换成 pgvector / Redis / Qdrant 等持久化向量库。
  - 把 `KeywordEmbeddingModel` 换成真实 Embedding 模型（OpenAI、通义、Ollama 等）。

### 新增配置项（`demo.*`）

```yaml
demo:
  rag:
    top-k: 4
    similarity-threshold: 0.0
    chunk-size: 300                 # TokenTextSplitter 分块大小
    min-chunk-size-chars: 80
    rewrite-query-enabled: false    # 模块化 RAG 的 Query 重写，会多调一次模型
    enrich-keywords: false          # 用模型生成关键词 metadata
    store-file: data/vector-store.json
  mcp:
    default-base-url: http://localhost:8080
```

## 4. 目录结构

```
src/main/java/com/xue/demo
├── advisor/LoggingAdvisor.java        自定义 Advisor
├── config/
│   ├── AiConfig.java                  ChatClient / 记忆 / 工具回调
│   ├── VectorStoreConfig.java         Embedding / 向量库 / RAG Advisor
│   └── DemoProperties.java            自定义配置
├── controller/                        各功能 REST 接口
├── demo/AiExamplesRunner.java         启动时演示（可选）
├── dto/                               请求对象
├── model/                             结构化输出 POJO
├── rag/
│   ├── KeywordEmbeddingModel.java     本地降级 Embedding
│   └── RagService.java                Markdown 解析 / Token 分块 / 检索 / 持久化
├── service/
│   └── McpClientService.java          MCP Client：连接、列工具、调用工具
├── tool/                              @Tool 工具
└── SpringAiDemoApplication.java

src/main/resources
├── static/                            前端构建产物（由 frontend/ 通过 npm run build 生成，已 gitignore，不提交）
│   ├── index.html                     SPA 首页（访问 / 即加载）
│   └── assets/                        JS / CSS 打包产物
├── prompts/                           Prompt 模板
└── rag/spring-ai-faq.md               默认知识库

frontend/                              Vue 3 + Vite 前端工程（源码）
├── index.html / vite.config.js
└── src/
    ├── router/index.js                路由表（hash 模式，父路由挂布局）
    ├── layouts/DefaultLayout.vue      共享布局：顶部导航 + <RouterView/>
    ├── views/                         页面：HomeView（首页）/ ChatView（综合助手）
    ├── components/                    展示组件：Header / MessageList / Composer
    ├── composables/useChat.js         聊天业务逻辑（与 DOM 解耦）
    ├── api/assistant.js               接口层（SSE 流式 + 清空记忆）
    ├── assets/styles/                 全局样式（SCSS 分层：tokens/reset/base/utilities + _mixins）
    ├── App.vue                        根组件（仅 <RouterView/>）
    └── main.js                        入口（挂载路由）
```

> 前端采用 vue-router 的 **hash 模式**（`/#/chat`），无需后端为 SPA 配置回退规则，刷新与深链接都能正常工作。
> 若想改成 history 模式（`/chat`），把 `createWebHashHistory` 换成 `createWebHistory`，并在后端加一条「非 API 路径回退到 index.html」的转发即可。

> 前端为独立工程，源码在 `frontend/`。**`mvn package` / `mvn spring-boot:run` 会通过 `frontend-maven-plugin`
> 自动安装 Node、执行 `npm install` 与 `npm run build`**，产物写入 `src/main/resources/static/` 并打进 jar，无需手动构建。
> 如需跳过前端构建（例如已手动构建过），加 `-Dfrontend.skip=true`。
>
> 注意：`src/main/resources/static/` 是**构建产物，已加入 `.gitignore` 不提交仓库**。
> 单独调试前端时仍可 `cd frontend && npm run dev`（详见 `frontend/README.md`）。