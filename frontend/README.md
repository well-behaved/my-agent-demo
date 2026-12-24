# 前端工程（Vue 3 + Vite + TypeScript）

综合助手 SPA。源码在本目录，构建产物直接输出到后端静态资源目录
`src/main/resources/static/`，由 Spring Boot 作为首页 `/` 提供。

## 目录结构

```
frontend/
├─ index.html              # Vite 入口（#app 挂载点）
├─ tsconfig.json           # TypeScript 编译配置
├─ vite.config.ts          # 构建输出到 ../src/main/resources/static
├─ vitest.config.ts        # 单元测试配置
├─ eslint.config.js        # ESLint（flat config + TypeScript）
├─ .prettierrc.json        # Prettier 格式化规则
├─ .editorconfig           # 编辑器统一缩进/换行
├─ package.json
└─ src/
   ├─ main.ts              # 创建应用、挂载、引入全局基础样式
   ├─ env.d.ts             # 类型声明入口（引入 Vite 全局类型）
   ├─ App.vue              # 根组件：仅渲染 <RouterView/>
   ├─ assets/
   │  └─ styles/           # 全局样式分层（tokens/reset/base/utilities + index 入口）
   ├─ api/
   │  ├─ assistant.ts      # 后端接口层（SSE 流式对话 / 清空记忆）
   │  └─ assistant.test.ts # parseEvent 单测
   ├─ composables/
   │  ├─ useChat.ts        # 聊天状态与业务逻辑（与 DOM 解耦）
   │  └─ useChat.test.ts   # 聊天状态机单测
   ├─ router/
   │  └─ index.ts          # 路由表（hash 模式）
   ├─ layouts/
   │  └─ DefaultLayout.vue # 共享布局：顶部导航 + <RouterView/>
   ├─ views/
   │  ├─ HomeView.vue      # 首页
   │  └─ ChatView.vue      # 综合助手页（接线逻辑层与组件层）
   └─ components/
      ├─ ChatHeader.vue    # 顶部：会话 ID / RAG 开关 / 清空
      ├─ ChatMessageList.vue # 消息列表 + 空状态推荐问题 + 自动滚动
      └─ ChatComposer.vue  # 底部输入框 + 发送/停止
```

## 分层约定

- **api/**：只负责 HTTP/SSE 通信，返回纯数据，不含 UI 状态。
- **composables/**：封装可复用业务逻辑（`useChat` 管理消息、发送、停止、清空）。
- **components/**：纯展示 + 交互，通过 props / emits 与逻辑层通信，不直接发请求。
- **views/**：页面级组件，负责把逻辑层与组件层接线（如 `ChatView`）。
- **layouts/**：跨页面共享的外壳（导航 + 内容区）。

## 样式约定

样式使用 **SCSS**（由 Vite 内置的 Sass 编译，无需额外插件）。全局样式按「分层」组织在
`assets/styles/`，由 `index.scss` 统一聚合（`main.ts` 只引入它）：

```
assets/styles/
├─ index.scss      # 入口：按顺序 @use 下面各层
├─ _mixins.scss    # SCSS 变量 + 混入（mixin），局部文件（下划线开头，不单独编译）
├─ tokens.scss     # 设计令牌（颜色 / 字体 / 内容宽度，用 CSS 变量承载）
├─ reset.scss      # 最小重置（box-sizing / 高度 / v-cloak）
├─ base.scss       # 全局基础（body 排版 / #app 布局）
└─ utilities.scss  # 少量全局工具类（如 .sr-only）
```

- 全局层只放令牌、重置、基础排版、工具类；**组件样式一律写在各自组件的 `<style scoped lang="scss">`**。
- 颜色 / 字体 / 内容宽度统一走 `tokens.scss` 的 **CSS 变量**（`var(--xxx)`，运行时可切主题），改主题只改一处。
- 复用样式片段（卡片、胶囊、毛玻璃、滚动容器等）放在 `_mixins.scss`，组件里用
  `@use '../assets/styles/mixins' as *;` 引入后 `@include card-surface;` 即可。
- 组件内优先用 **SCSS 嵌套**（`.card { h3 { … } &:hover { … } }`）替代重复的父选择器。
- 组件根元素使用语义类名（如 `.chat-header`），避免裸元素选择器（`header`/`main`）造成隐式全局耦合。

## 开发

```bash
npm install
npm run dev
```

开发服务器默认 `http://localhost:5173`，已配置 `/api` 代理到
`http://localhost:8080`（先启动后端）。

## 质量保障

```bash
npm run lint         # ESLint 检查（--max-warnings 0，CI 可用）
npm run lint:fix     # 自动修复
npm run format       # Prettier 格式化
npm run format:check # 仅检查格式（CI 可用）
npm run type-check   # TypeScript 类型检查（vue-tsc --noEmit）
npm run test         # Vitest 单元测试（run 模式）
npm run test:watch   # 监听模式
```

建议在提交前 / CI 中依次执行 `format:check` → `lint` → `type-check` → `test` → `build`。

## 构建

```bash
npm run build
```

构建产物写入 `../src/main/resources/static/`（`emptyOutDir` 会先清空旧文件），
随后重启 / 打包后端即可，访问 `/` 即为本 SPA。

> 该产物目录已在根 `.gitignore` 中忽略，**不提交仓库**。
> 后端 `pom.xml` 已集成 `frontend-maven-plugin`：`mvn package` / `mvn spring-boot:run` 会自动执行
> `npm install && npm run build`，无需手动构建；加 `-Dfrontend.skip=true` 可跳过。

## 后端对接的接口

| 用途                    | 方法   | 路径                           |
| ----------------------- | ------ | ------------------------------ |
| 综合助手流式对话（SSE） | POST   | `/api/assistant/stream`        |
| 清空会话记忆            | DELETE | `/api/memory/{conversationId}` |

接口清单 JSON 见 `/api/endpoints`。
