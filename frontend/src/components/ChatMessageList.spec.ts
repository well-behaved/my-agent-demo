// @vitest-environment happy-dom
// 组件测试：需要浏览器 DOM，所以本文件顶部用注释指定 happy-dom 环境。
// 用 @vue/test-utils 的 mount() 把组件挂载成真实 DOM，再断言渲染结果。
import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import ChatMessageList from './ChatMessageList.vue'

describe('ChatMessageList', () => {
  it('没有消息时显示空状态与推荐问题', () => {
    const wrapper = mount(ChatMessageList, { props: { messages: [] } })
    expect(wrapper.find('.empty').exists()).toBe(true)
    expect(wrapper.findAll('.tip').length).toBeGreaterThan(0)
  })

  it('渲染消息并按角色加不同类名', () => {
    const wrapper = mount(ChatMessageList, {
      props: {
        messages: [
          { id: 1, role: 'user', content: '你好', streaming: false },
          { id: 2, role: 'bot', content: '在的', streaming: true }
        ]
      }
    })
    const msgs = wrapper.findAll('.msg')
    expect(msgs).toHaveLength(2)
    expect(msgs[0].classes()).toContain('user')
    expect(msgs[1].classes()).toContain('bot')
    // streaming=true 时应显示闪烁光标
    expect(msgs[1].find('.cursor').exists()).toBe(true)
  })

  it('点击推荐问题会 emit apply-tip', async () => {
    const wrapper = mount(ChatMessageList, { props: { messages: [] } })
    await wrapper.find('.tip').trigger('click')
    expect(wrapper.emitted('apply-tip')).toBeTruthy()
  })
})
