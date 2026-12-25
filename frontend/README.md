# 前端工程（Vue 3 + Vite + TypeScript）

综合助手 SPA。源码在本目录，构建产物直接输出到后端静态资源目录
`src/main/resources/static/`，由 Spring Boot 作为首页 `/` 提供。

## 技术栈

| 分类 | 选型 |
| ---- | ---- |
| 框架 | Vue 3（`<script setup>` + Composition API） |
| 语言 | TypeScript（strict） |
| 构建 | Vite 6 |
| 路由 | vue-router 4（hash 模式） |
| 状态 | Pinia（全局状态，如主题） |
| UI | Element Plus（按需自动导入）+ 自研 SCSS 样式 |
| 样式 | SCSS（分层 + CSS 变量主题，支持深/浅色切换） |
| 工具 | VueUse（组合式工具，如 `useLocalStorage`） |
| 请求 | axios（统一封装/拦截器）+ fetch（SSE 流式） |
| 规范 | ESLint + Prettier + Stylelint + commitlint + husky + lint-staged |
| 测试 | Vitest + @vue/test-utils + happy-dom（覆盖率 v8） |
| CI | GitHub Actions（`.github/workflows/frontend-ci.yml`） |

## 目录结构

```
frontend/
├─ index.html              # Vite 入口（#app 挂载点）
├─ tsconfig.json           # TypeScript 编译配置（含 @ 别名）
├─ vite.config.ts          # 构建配置（别名 / Element Plus 自动导入 / 分包）
├─ vitest.config.ts        # 单元测试配置（含 vue 插件 / 覆盖率）
├─ stylelint.config.mjs    # Stylelint（SCSS / .vue 样式规范）
├─ commitlint.config.js    # 提交信息规范（约定式提交）
├─ eslint.config.js        # ESLint（flat config + TypeScript）
├─ .prettierrc.json        # Prettier 格式化规则
├─ .editorconfig           # 编辑器统一缩进/换行
├─ .env / .env.development / .env.production / .env.example  # 环境变量
├─ package.json
└─ src/
   ├─ main.ts              # 创建应用、注册 Pinia/路由、挂载
   ├─ env.d.ts             # 环境变量类型声明
   ├─ types/               # unplugin 自动生成的类型（auto-imports / components，不提交）
   ├─ App.vue              # 根组件：仅渲染 <RouterView/>
   ├─ assets/
   │  └─ styles/           # 全局样式分层（tokens/reset/base/utilities + _mixins + index）
   ├─ api/
   │  ├─ request.ts        # axios 统一封装（拦截器 / 错误处理）
   │  ├─ assistant.ts      # 后端接口层（SSE 流式对话 / 清空记忆）
   │  └─ assistant.test.ts # parseEvent 单测
   ├─ stores/
   │  └─ app.ts            # Pinia 全局状态（主题，持久化）
   ├─ composables/
   │  ├─ useChat.ts        # 聊天状态与业务逻辑（与 DOM 解耦）
   │  └─ useChat.test.ts   # 聊天状态机单测
   ├─ router/
   │  └─ index.ts          # 路由表（hash 模式）
   ├─ layouts/
   │  └─ DefaultLayout.vue # 共享布局：顶部导航 + 主题切换 + <RouterView/>
   ├─ views/
   │  ├─ HomeView.vue      # 首页
   │  └─ ChatView.vue      # 综合助手页（接线逻辑层与组件层）
   └─ components/
      ├─ ChatHeader.vue    # 顶部：会话 ID / RAG 开关 / 清空（ElPopconfirm 二次确认）
      ├─ ChatMessageList.vue # 消息列表 + 空状态推荐问题 + 自动滚动
      ├─ ChatComposer.vue  # 底部输入框 + 发送/停止
      └─ ChatMessageList.spec.ts # 组件测试示例
```

## 分层约定

- **api/**：只负责 HTTP/SSE 通信，返回纯数据，不含 UI 状态。普通请求走 `request.ts`（axios），SSE 流式走 `fetch`。
- **stores/**：跨页面共享的全局状态（Pinia），如主题、用户信息。
- **composables/**：封装可复用业务逻辑（`useChat` 管理消息、发送、停止、清空）。
- **components/**：纯展示 + 交互，通过 props / emits 与逻辑层通信，不直接发请求。
- **views/**：页面级组件，负责把逻辑层与组件层接线（如 `ChatView`）。
- **layouts/**：跨页面共享的外壳（导航 + 内容区）。

## 环境变量

变量必须以 `VITE_` 开头才会注入前端，通过 `import.meta.env.VITE_XXX` 读取，类型定义在 `src/env.d.ts`。

| 变量 | 说明 |
| ---- | ---- |
| `VITE_APP_TITLE` | 应用标题 |
| `VITE_API_BASE` | 后端接口基础路径（开发/生产均为 `/api`） |

本地覆盖写 `.env.local`（已在 `.gitignore` 忽略，可放密钥）；`.env.development` / `.env.production` 不含密钥，正常提交。

## 样式约定

样式使用 **SCSS**（由 Vite 内置的 Sass 编译，无需额外插件）。全局样式按「分层」组织在
`assets/styles/`，由 `index.scss` 统一聚合（`main.ts` 只引入它）：

```
assets/styles/
├─ index.scss      # 入口：按顺序 @use 下面各层
├─ _mixins.scss    # SCSS 变量 + 混入（mixin），局部文件（下划线开头，不单独编译）
├─ tokens.scss     # 设计令牌（颜色 / 字体 / 内容宽度）+ 深浅色主题变量
├─ reset.scss      # 最小重置（box-sizing / 高度 / v-cloak）
├─ base.scss       # 全局基础（body 排版 / #app 布局）
└─ utilities.scss  # 少量全局工具类（如 .sr-only）
```

- 全局层只放令牌、重置、基础排版、工具类；**组件样式一律写在各自组件的 `<style scoped lang="scss">`**。
- 颜色 / 字体 / 内容宽度统一走 `tokens.scss` 的 **CSS 变量**（`var(--xxx)`）。默认深色；
  `<html data-theme="light">` 时切换为浅色（由 Pinia 的 `useAppStore` 控制）。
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
npm run lint          # ESLint 检查（--max-warnings 0）
npm run lint:fix      # ESLint 自动修复
npm run lint:style    # Stylelint 检查 SCSS / .vue 样式
npm run lint:style:fix# Stylelint 自动修复
npm run format        # Prettier 格式化
npm run format:check  # 仅检查格式
npm run type-check    # TypeScript 类型检查（vue-tsc --noEmit）
npm run test          # Vitest 单元测试（run 模式）
npm run test:watch    # 监听模式
npm run test:coverage # 单元测试 + 覆盖率报告（coverage/）
```

建议在提交前 / CI 中依次执行 `lint` → `lint:style` → `type-check` → `test:coverage` → `build`。

> 说明：`src/types/auto-imports.d.ts`、`components.d.ts` 是 unplugin 自动生成的类型声明，
> **不提交仓库**（已在 `.gitignore` 忽略）。`npm install` 时由 `postinstall`（`vite build`）自动生成，
> 因此 clone 后务必先 `npm install`，`type-check` 才能通过。

### Git 钩子（husky + lint-staged + commitlint）

仓库根目录已配置：

- `.husky/pre-commit`：提交前对暂存文件跑 ESLint / Stylelint / Prettier（自动修复）。
- `.husky/commit-msg`：校验提交信息符合「约定式提交」，如 `feat(chat): 支持停止生成`。

钩子通过 `git config core.hooksPath .husky` 启用（`npm install` 时由 `prepare` 自动执行）。
如钩子未生效，手动执行一次：

```bash
git config core.hooksPath .husky
```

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
