import { defineConfig } from 'vitest/config'

// 单元测试配置：纯逻辑测试（api / composables），无需 DOM 环境。
// 组件测试如需挂载，可把 environment 改为 'jsdom' 并安装 @vue/test-utils。
export default defineConfig({
  test: {
    environment: 'node',
    include: ['src/**/*.{test,spec}.{js,ts}'],
    coverage: {
      provider: 'v8',
      include: ['src/api/**', 'src/composables/**']
    }
  }
})
