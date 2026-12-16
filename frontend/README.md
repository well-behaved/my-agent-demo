# 前端工程（Vue 3 + Vite）

综合助手 SPA。源码在本目录，构建产物直接输出到后端静态资源目录
`src/main/resources/static/`，由 Spring Boot 作为首页 `/` 提供。

## 目录结构

```
frontend/
├─ index.html              # Vite 入口（#app 挂载点）
├─ vite.config.js          # 构建输出到 ../src/main/resources/static
├─ package.json
└─ src/
   ├─ main.js              # 创建应用、挂载、引入全局样式
   ├─ App.vue              # 根组件：组织布局 + 事件接线
   ├─ assets/
   │  └─ styles.css        # 全局主题与布局样式
   ├─ api/
   │  └─ assistant.js      # 后端接口层（SSE 流式对话 / 清空记忆）
   ├─ composables/
   │  └─ useChat.js        # 聊天状态与业务逻辑（与 DOM 解耦）
   └─ components/
      ├─ ChatHeader.vue    # 顶部：会话 ID / RAG 开关 / 清空
      ├─ ChatMessageList.vue # 消息列表 + 空状态推荐问题 + 自动滚动
      └─ ChatComposer.vue  # 底部输入框 + 发送/停止
```

## 分层约定

- **api/**：只负责 HTTP/SSE 通信，返回纯数据，不含 UI 状态。
- **composables/**：封装可复用业务逻辑（`useChat` 管理消息、发送、停止、清空）。
- **components/**：纯展示 + 交互，通过 props / emits 与逻辑层通信，不直接发请求。
- **App.vue**：唯一负责把逻辑层与组件层接线的地方。

## 开发

```bash
npm install
npm run dev
```

开发服务器默认 `http://localhost:5173`，已配置 `/api` 代理到
`http://localhost:8080`（先启动后端）。

## 构建

```bash
npm run build
```

构建产物写入 `../src/main/resources/static/`（`emptyOutDir` 会先清空旧文件），
随后重启 / 打包后端即可，访问 `/` 即为本 SPA。

## 后端对接的接口

| 用途 | 方法 | 路径 |
| --- | --- | --- |
| 综合助手流式对话（SSE） | POST | `/api/assistant/stream` |
| 清空会话记忆 | DELETE | `/api/memory/{conversationId}` |

接口清单 JSON 见 `/api/endpoints`。
