// 【TS】本文件是 .ts，被 tsconfig 纳入类型检查；【JS】改名为 useChat.test.js，去掉下面 vi.mocked 的 TS 用法即可。
import { describe, it, expect, vi, beforeEach } from 'vitest' // 【TS】【JS】一样
import { streamAssistant, clearConversation } from '../api/assistant' // 【TS】【JS】一样
import { useChat } from './useChat' // 【TS】【JS】一样

// 把接口层整体 mock 掉，测试只关注 useChat 的状态机与流程。
vi.mock('../api/assistant', () => ({
  streamAssistant: vi.fn(),
  clearConversation: vi.fn()
}))

// 【TS 说明】vi.mocked(...) 告诉 TypeScript「这其实是一个被 mock 的函数」，
// 这样才能在上面调用 .mockImplementation / .mockRejectedValue 等方法。
// 【JS】没有类型检查，直接写 `const mockedStreamAssistant = streamAssistant`（去掉了 vi.mocked 包裹）。
const mockedStreamAssistant = vi.mocked(streamAssistant)
const mockedClearConversation = vi.mocked(clearConversation)

describe('useChat', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('空输入不发送', async () => {
    const chat = useChat()
    chat.input.value = '   '
    await chat.send()
    expect(chat.messages.value).toHaveLength(0)
    expect(mockedStreamAssistant).not.toHaveBeenCalled()
  })

  it('发送后追加用户与机器人消息，并流式拼接内容', async () => {
    // 【TS】`(_payload, { onData } = {})` 里的参数类型由 vi.mocked 推断；【JS】写法相同，只是没有类型检查。
    mockedStreamAssistant.mockImplementation(async (_payload, { onData } = {}) => {
      onData?.('你好')
      onData?.('，世界')
    })
    const chat = useChat()
    chat.input.value = 'hi'
    await chat.send()

    expect(chat.messages.value).toHaveLength(2)
    expect(chat.messages.value[0]).toMatchObject({ role: 'user', content: 'hi' })
    expect(chat.messages.value[1].role).toBe('bot')
    expect(chat.messages.value[1].content).toBe('你好，世界')
    expect(chat.messages.value[1].streaming).toBe(false)
    expect(chat.sending.value).toBe(false)
    expect(chat.input.value).toBe('')
  })

  it('中止时保留内容并标注已停止', async () => {
    mockedStreamAssistant.mockImplementation(async () => {
      const err = new Error('aborted')
      err.name = 'AbortError'
      throw err
    })
    const chat = useChat()
    chat.input.value = 'hi'
    await chat.send()

    expect(chat.messages.value[1].content).toContain('[已停止生成]')
    expect(chat.sending.value).toBe(false)
  })

  it('请求失败时给出可读错误提示', async () => {
    mockedStreamAssistant.mockRejectedValue(new Error('HTTP 500'))
    const chat = useChat()
    chat.input.value = 'hi'
    await chat.send()

    expect(chat.messages.value[1].content).toContain('请求失败')
    expect(chat.sending.value).toBe(false)
  })

  it('clearChat 清空消息并调用后端', async () => {
    // 【TS】`mockResolvedValue(undefined)` 的 undefined 明确表示「无返回值」；【JS】写成 `mockResolvedValue()` 或 `mockResolvedValue(undefined)` 都行。
    mockedClearConversation.mockResolvedValue(undefined)
    const chat = useChat()
    chat.messages.value.push({ id: 1, role: 'user', content: 'x', streaming: false })
    await chat.clearChat()

    expect(chat.messages.value).toHaveLength(0)
    expect(mockedClearConversation).toHaveBeenCalled()
  })

  it('会话 ID 为空时归一化为 default 并清空消息', () => {
    const chat = useChat()
    chat.messages.value.push({ id: 1, role: 'user', content: 'x', streaming: false })
    chat.conversationId.value = '   '
    chat.onConversationChange()

    expect(chat.conversationId.value).toBe('default')
    expect(chat.messages.value).toHaveLength(0)
  })
})
