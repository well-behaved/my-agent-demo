// ============================================================================
// 业务逻辑层：useChat（组合式函数 / composable）
// ----------------------------------------------------------------------------
// 把「聊天相关的状态 + 操作」封装成一个可复用的函数。
// 特点：只管理数据和业务逻辑，不直接操作 DOM（滚动、聚焦交给组件）。
// 这样逻辑可以单独测试，也能被别的页面复用。
//
// 返回的 ref 在模板里会自动解包；在 TS / JS 里要用 .value 读写。
//
// 【TS 说明】
//   - 用 type 定义「角色只能是 user 或 bot」，写错字符串会立刻报错。
//   - 用 interface 定义「一条消息」包含哪些字段。
//   - ref<T>() 尖括号里的 T 就是这个 ref 里装的数据类型。
// ============================================================================

// 【小白速记（Vue 核心概念）】
//   ref(初始值)：创建一个「响应式变量」。改它的 .value 时，用到它的界面会自动更新。
//     · 在 <script> 里读写要写 .value（如 input.value = 'hi'）
//     · 在 <template> 里不用写 .value，直接写变量名
//   reactive(对象)：把整个对象变响应式，改对象的属性也会自动更新界面。
//   composable（本文件 useChat）：把「状态 + 操作」打包成一个可复用函数，
//     页面里调用 useChat() 就能拿到这些状态和方法，逻辑还能单独测试。
// ============================================================================

import { ref, reactive } from 'vue' // 【TS】【JS】一样（ref/reactive 是 Vue 函数，与 TS 无关）
import { streamAssistant, clearConversation } from '../api/assistant' // 【TS】【JS】一样

/** 消息角色：只允许 'user'（用户）或 'bot'（机器人）。 */
// 【TS】`type` + `|` 联合类型：值只能是 'user' 或 'bot'；【JS】没有 type，整段删掉，靠注释约定。
export type ChatRole = 'user' | 'bot'

/** 一条聊天消息。 */
// 【TS】interface 描述消息对象字段；【JS】整段删除，结构靠注释说明。
export interface ChatMessage {
  /** 唯一 id（用作列表渲染的 key） */
  id: number // 【TS】数字；【JS】删除本行
  /** 角色 */
  role: ChatRole // 【TS】前面定义的 'user' | 'bot'；【JS】删除本行
  /** 文本内容 */
  content: string // 【TS】字符串；【JS】删除本行
  /** 是否正在流式输出（true 时显示闪烁光标） */
  streaming: boolean // 【TS】布尔；【JS】删除本行
}

// 自增序号，给每条消息一个唯一 id（用作 v-for 的 key，避免复用错乱）。
let seq = 0 // 【TS】【JS】一样

export function useChat() { // 【TS】【JS】一样（返回类型由 TS 自动推断）
  // ---- 响应式状态 -----------------------------------------------------------
  // 【TS】`ref<ChatMessage[]>([])` 尖括号标注「装的是 ChatMessage 数组」；
  // 【JS】删掉尖括号，写成 `const messages = ref([])`。
  const messages = ref<ChatMessage[]>([]) // 消息列表
  const input = ref('') // 输入框内容 【TS】【JS】一样（TS 从 '' 自动推断 string）
  const sending = ref(false) // 是否正在发送/接收（控制按钮「发送/停止」）
  const useRag = ref(false) // 是否开启 RAG（把知识库检索结果拼进上下文）
  const conversationId = ref('default') // 会话 ID，用于隔离多轮记忆

  // 当前请求的取消控制器（非响应式，普通变量即可）。
  // 每次发送时新建一个 AbortController，stop() 时调用 abort() 中断请求。
  // 【TS】`AbortController | null` 表示「要么是控制器，要么是空」；【JS】删掉 `: AbortController | null`，写成 `let controller = null`。
  let controller: AbortController | null = null

  // ---- 内部工具 -------------------------------------------------------------

  /**
   * 往列表里追加一条消息。
   * 用 reactive 包裹单条消息，是为了让「流式追加 content」时能触发视图更新
   * （如果只是普通对象，直接改 content 不会引起重新渲染）。
   *
   * @param role 角色
   * @param content 初始内容
   * @returns 该消息的响应式对象（调用方可继续修改它的 content/streaming）
   */
  // 【TS】`(role: ChatRole, content: string): ChatMessage` 标注参数与返回类型；
  // 【JS】去掉标注：`function addMessage(role, content) {`。
  function addMessage(role: ChatRole, content: string): ChatMessage {
    // 【TS】`reactive<ChatMessage>({...})` 尖括号标注对象类型；【JS】删掉 `<ChatMessage>`。
    const msg = reactive<ChatMessage>({ id: ++seq, role, content, streaming: false })
    messages.value.push(msg)
    return msg
  }

  // ---- 对外操作 -------------------------------------------------------------

  /** 切换 RAG 开关。 */
  function toggleRag() {
    useRag.value = !useRag.value
  }

  /**
   * 会话 ID 变更后的处理：
   *   - 空值归一化为 'default'
   *   - 清空当前界面消息（不同会话不混在一起显示）
   */
  function onConversationChange() {
    if (!conversationId.value.trim()) {
      conversationId.value = 'default'
    }
    messages.value = []
  }

  /**
   * 发送一条消息（核心流程）：
   *   1. 校验：空内容或正在发送则忽略
   *   2. 追加用户消息、清空输入框
   *   3. 追加一个空的机器人消息（streaming=true，显示光标）
   *   4. 调用流式接口，边收边把文本追加到机器人消息
   *   5. 处理「停止」和「出错」两种情况
   *   6. finally 里统一复位状态
   */
  async function send() { // 【TS】【JS】一样
    const text = input.value.trim()
    if (!text || sending.value) return // 空消息 / 正在发送 → 不处理

    addMessage('user', text)
    input.value = ''

    const bot = addMessage('bot', '')
    bot.streaming = true // 显示闪烁光标
    sending.value = true
    controller = new AbortController()

    try {
      await streamAssistant(
        {
          conversationId: conversationId.value.trim() || 'default',
          message: text,
          useRag: useRag.value
        },
        {
          signal: controller.signal,
          // 每收到一段文本就追加到机器人消息上（响应式，界面自动刷新）
          onData: (data) => { // 【TS】data 的类型由 StreamOptions 自动推断为 string；【JS】写法相同
            bot.content += data
          }
        }
      )
      // 流正常结束但一个字都没有 → 给个占位提示
      if (!bot.content) {
        bot.content = '（无内容返回）'
      }
    } catch (err) {
      // 【TS 说明】catch 到的 err 类型是 unknown（未知），
      // 必须先判断它是不是 Error，才能安全读取 .name / .message。
      // 【JS】可以把 `err instanceof Error &&` 判断简化掉，直接读 err.message（但不安全，可能读到 undefined）。
      if (err instanceof Error && err.name === 'AbortError') {
        // 用户点了「停止」：保留已生成内容，并标注已停止
        bot.content = bot.content ? bot.content + '\n\n[已停止生成]' : '[已停止生成]'
      } else {
        // 其它错误（网络、429、500 等）：给出可读提示
        // 【TS】三元 `err instanceof Error ? err.message : String(err)` 保证安全取值；【JS】可写成 `err.message || String(err)`。
        const message = err instanceof Error ? err.message : String(err)
        bot.content = '请求失败: ' + message + '\n请确认服务已启动，且模型密钥已配置。'
      }
    } finally {
      // 无论成功/失败/中断，都复位状态
      bot.streaming = false
      sending.value = false
      controller = null
    }
  }

  /** 停止生成：中断当前请求（会触发上面的 AbortError 分支）。 */
  function stop() {
    if (controller) controller.abort()
  }

  /**
   * 清空会话：
   *   - 先请求后端删除该会话记忆
   *   - 即使后端失败，也照常清空本地界面（保证用户操作有反馈）
   */
  async function clearChat() {
    const cid = conversationId.value.trim() || 'default'
    try {
      await clearConversation(cid)
    } catch {
      /* 忽略清空失败，本地照常清空 */
    }
    messages.value = []
  }

  // 把状态和方法暴露给调用方（ChatView.vue 解构使用）。
  return { // 【TS】【JS】一样
    messages,
    input,
    sending,
    useRag,
    conversationId,
    send,
    stop,
    clearChat,
    toggleRag,
    onConversationChange
  }
}
