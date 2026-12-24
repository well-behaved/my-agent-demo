// ============================================================================
// 接口层：综合助手相关请求
// ----------------------------------------------------------------------------
// 这一层只负责「和后端通信」，不碰任何 UI 状态。
// 好处：接口地址、SSE 解析逻辑集中在一处，组件/逻辑层只调用函数拿数据。
//
// 对应后端：
//   POST   /api/assistant/stream   → AssistantController（SSE 流式对话）
//   DELETE /api/memory/{id}        → MemoryController（清空会话记忆）
//
// 【TS 说明】下面用 interface 把「参数长什么样」写清楚。
//   这样调用时如果少传字段、字段类型写错，编辑器会立刻报错，不用等运行时才发现。
// ============================================================================

// 【小白速记（JS / TS 通用概念）】
//   export function 名字(参数): 返回类型 { ... }
//     → export 表示「这个函数能被别的文件 import 使用」
//     → async / await：写「异步」代码的方式。async 标记函数会返回一个 Promise（结果要等一下）；
//       await 表示「在这里暂停，等它完成再继续」，例如等网络请求返回后再往下走。
//   fetch(url, {...})：浏览器内置的「发网络请求」函数。
// ============================================================================

import { http } from './request' // 【TS】【JS】一样：引入统一请求层（axios 封装）

// 接口地址从环境变量读取（.env.development / .env.production 里的 VITE_API_BASE）
// 这样开发/生产/不同部署环境不用改代码。
const STREAM_URL = `${import.meta.env.VITE_API_BASE}/assistant/stream`

/** 流式对话的请求体。 */
// 【TS】interface 定义「一个对象包含哪些字段」；【JS】没有 interface，整段删掉，靠下方注释/约定说明结构。
export interface AssistantPayload {
  /** 会话 ID（用于隔离多轮记忆） */
  conversationId: string // 【TS】`: string` 表示字符串；【JS】删掉 `: string`，只留 `conversationId,`
  /** 用户这次发送的文本 */
  message: string // 【TS】字符串；【JS】`message,`
  /** 是否开启 RAG（把知识库检索结果拼进上下文） */
  useRag: boolean // 【TS】布尔（true/false）；【JS】`useRag`
}

/** streamAssistant 的可选参数。 */
// 【TS】interface 描述「可选参数对象」的形状；【JS】整段删除。
export interface StreamOptions {
  /** 用于「停止生成」的取消信号 */
  signal?: AbortSignal // 【TS】`?` 表示可选（可不传），AbortSignal 是浏览器内置类型；【JS】删除整行
  /** 每解析出一段文本就回调一次 */
  onData?: (text: string) => void // 【TS】`(text: string) => void` 表示「接收字符串、无返回值的函数」；【JS】删除整行
}

/** clearConversation 的可选参数。 */
// 【TS】interface；【JS】整段删除。
export interface ClearOptions {
  /** 请求超时毫秒数（默认 10s） */
  timeout?: number // 【TS】可选数字；【JS】删除整行
}

/**
 * 解析单个 SSE 事件块，提取所有 `data:` 行并拼接成文本。
 *
 * SSE（Server-Sent Events）格式长这样（一个事件块以空行 \n\n 分隔）：
 *   data: 你
 *   data: 好
 *   \n
 *
 * 后端用 Flux<String> + text/event-stream 输出，每个片段会被包成一行 `data:xxx`。
 * 这里把多行 data 拼起来，还原成这一小段文本。
 *
 * @param raw 一个完整事件块的原始文本（不含结尾的 \n\n）
 * @returns 拼接后的文本
 */
// 【TS】`(raw: string): string` = 参数是字符串、返回字符串；【JS】去掉 `: string` 与 `: string`，写成 `export function parseEvent(raw) {`。
export function parseEvent(raw: string): string {
  return raw
    .split('\n') // 按行拆开 【TS】【JS】一样
    .filter((line) => line.startsWith('data:')) // 只保留 data: 行（箭头函数参数 line 类型可自动推断，TS/JS 写法相同）
    .map((line) => line.slice(5).replace(/^ /, '')) // 去掉前缀 "data:" 和其后可选的一个空格
    .join('\n') // 多行 data 用换行拼回
}

/**
 * 流式请求综合助手（边收边回调）。
 *
 * 为什么不用 EventSource？
 *   EventSource 只支持 GET，而这里需要 POST 一段 JSON（会话ID/消息/是否RAG），
 *   所以用 fetch + ReadableStream 手动读取响应流，再自己按 SSE 规则切分。
 *
 * @param payload 请求体
 * @param options signal：用于「停止生成」（abort 会中断 fetch）
 *                onData：每解析出一段文本就回调一次，调用方据此增量追加到气泡里
 * @returns 流结束（或被中断）后 resolve
 */
// 【TS】`async` 函数自动返回 Promise；`payload: AssistantPayload` 标注参数类型；
//        `{ signal, onData }: StreamOptions = {}` 表示解构对象参数并给默认值 {}；
//        `: Promise<void>` 表示返回「异步、无返回值」。
// 【JS】去掉所有类型标注，写成 `export async function streamAssistant(payload, { signal, onData } = {}) {`。
export async function streamAssistant(
  payload: AssistantPayload,
  { signal, onData }: StreamOptions = {}
): Promise<void> {
  const resp = await fetch(STREAM_URL, {
    // 【TS】【JS】一样
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    signal, // 传入 AbortSignal，支持中途取消 【TS】【JS】一样
    body: JSON.stringify(payload)
  })

  // 非 2xx 或没有响应体（例如后端 429/500）直接抛错，交给调用方 catch 处理。
  if (!resp.ok || !resp.body) {
    throw new Error('HTTP ' + resp.status)
  }

  // 用流式读取器逐块读取响应体。
  const reader = resp.body.getReader() // 【TS】【JS】一样（reader 的类型由 TS 自动推断）
  const decoder = new TextDecoder('utf-8') // 把二进制块解码成字符串 【TS】【JS】一样
  let buffer = '' // 缓冲区：可能一个块只收到半个事件 【TS】【JS】一样

  while (true) {
    const { value, done } = await reader.read() // 【TS】【JS】一样（解构，非 TS 专属语法）
    if (done) break

    // 追加到缓冲区；去掉 \r，统一成 \n 方便按 \n\n 切分。
    buffer += decoder.decode(value, { stream: true }).replace(/\r/g, '')

    // 缓冲区里可能包含多个完整事件块（以 \n\n 分隔），逐个取出处理。
    let idx: number // 【TS】`: number` 标注数字；【JS】写成 `let idx`
    while ((idx = buffer.indexOf('\n\n')) >= 0) {
      const text = parseEvent(buffer.slice(0, idx))
      if (text) onData?.(text) // 有内容才回调（`?.` 是可选链，JS 也有，与 TS 无关）
      buffer = buffer.slice(idx + 2) // 移除已处理的事件块
    }
  }

  // 流结束时，缓冲区可能还剩最后一个没有以 \n\n 结尾的事件块，补处理一次。
  if (buffer.trim()) {
    const text = parseEvent(buffer)
    if (text) onData?.(text)
  }
}

/**
 * 清空指定会话在服务端的记忆。
 * 注意：即使这里失败，调用方通常也会照常清空本地界面（见 useChat.clearChat）。
 *
 * @param conversationId 会话 ID
 * @param options timeout：请求超时毫秒数（默认 10s），避免后端无响应时一直挂起
 */
// 【TS】`(conversationId: string, { timeout = 10000 }: ClearOptions = {}): Promise<void>`
//        参数是字符串 + 带默认值的解构对象，返回 Promise<void>。
// 【JS】去掉类型标注：`export async function clearConversation(conversationId, { timeout = 10000 } = {}) {`。
export async function clearConversation(
  conversationId: string,
  { timeout = 10000 }: ClearOptions = {}
): Promise<void> {
  // 走统一请求层（axios）：baseURL 已由 request.ts 从 VITE_API_BASE 设置，这里只写路径。
  // 超时交给 axios 的 timeout 配置（不再手写 AbortSignal.timeout）。
  await http.delete(`/memory/${encodeURIComponent(conversationId)}`, { timeout })
}
