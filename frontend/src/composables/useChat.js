// ============================================================================
// 业务逻辑层：useChat（组合式函数 / composable）
// ----------------------------------------------------------------------------
// 把「聊天相关的状态 + 操作」封装成一个可复用的函数。
// 特点：只管理数据和业务逻辑，不直接操作 DOM（滚动、聚焦交给组件）。
// 这样逻辑可以单独测试，也能被别的页面复用。
//
// 返回的 ref 在模板里会自动解包；在 JS 里要用 .value 读写。
// ============================================================================

import { ref, reactive } from 'vue'
import { streamAssistant, clearConversation } from '../api/assistant'

// 自增序号，给每条消息一个唯一 id（用作 v-for 的 key，避免复用错乱）。
let seq = 0

export function useChat() {
  // ---- 响应式状态 -----------------------------------------------------------
  const messages = ref([])          // 消息列表：[{ id, role, content, streaming }]
  const input = ref('')             // 输入框内容
  const sending = ref(false)        // 是否正在发送/接收（控制按钮「发送/停止」）
  const useRag = ref(false)         // 是否开启 RAG（把知识库检索结果拼进上下文）
  const conversationId = ref('default') // 会话 ID，用于隔离多轮记忆

  // 当前请求的取消控制器（非响应式，普通变量即可）。
  // 每次发送时新建一个 AbortController，stop() 时调用 abort() 中断请求。
  let controller = null

  // ---- 内部工具 -------------------------------------------------------------

  /**
   * 往列表里追加一条消息。
   * 用 reactive 包裹单条消息，是为了让「流式追加 content」时能触发视图更新
   * （如果只是普通对象，直接改 content 不会引起重新渲染）。
   *
   * @param {'user'|'bot'} role 角色
   * @param {string} content 初始内容
   * @returns 该消息的响应式对象（调用方可继续修改它的 content/streaming）
   */
  function addMessage(role, content) {
    const msg = reactive({ id: ++seq, role, content, streaming: false })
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
  async function send() {
    const text = input.value.trim()
    if (!text || sending.value) return // 空消息 / 正在发送 → 不处理

    addMessage('user', text)
    input.value = ''

    const bot = addMessage('bot', '')
    bot.streaming = true   // 显示闪烁光标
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
          onData: (data) => {
            bot.content += data
          }
        }
      )
      // 流正常结束但一个字都没有 → 给个占位提示
      if (!bot.content) {
        bot.content = '（无内容返回）'
      }
    } catch (err) {
      if (err.name === 'AbortError') {
        // 用户点了「停止」：保留已生成内容，并标注已停止
        bot.content = bot.content ? bot.content + '\n\n[已停止生成]' : '[已停止生成]'
      } else {
        // 其它错误（网络、429、500 等）：给出可读提示
        bot.content = '请求失败: ' + err.message + '\n请确认服务已启动，且模型密钥已配置。'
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
    } catch (e) {
      /* 忽略清空失败，本地照常清空 */
    }
    messages.value = []
  }

  // 把状态和方法暴露给调用方（App.vue 解构使用）。
  return {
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
