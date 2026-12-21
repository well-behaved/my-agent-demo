import { describe, it, expect } from 'vitest'
import { parseEvent } from './assistant'

describe('parseEvent（SSE 事件块解析）', () => {
  it('提取单行 data', () => {
    expect(parseEvent('data: 你好')).toBe('你好')
  })

  it('多行 data 用换行拼接', () => {
    expect(parseEvent('data: 你\ndata: 好')).toBe('你\n好')
  })

  it('去掉 data: 后可选的一个空格', () => {
    expect(parseEvent('data:abc')).toBe('abc')
    expect(parseEvent('data: abc')).toBe('abc')
  })

  it('忽略非 data 行（event / id / 注释）', () => {
    expect(parseEvent('event: message\ndata: hi\nid: 1')).toBe('hi')
  })

  it('没有 data 行时返回空串', () => {
    expect(parseEvent('event: ping')).toBe('')
  })
})
