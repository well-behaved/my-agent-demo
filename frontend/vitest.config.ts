// ============================================================================
// 单元测试配置 vitest.config.ts —— 告诉 Vitest「怎么跑测试」
// ----------------------------------------------------------------------------
// 【小白速记】
//   - environment: 'node'：测试在 Node 环境跑（不涉及浏览器 DOM）
//   - include：哪些文件算测试文件（文件名含 test/spec）
//   - coverage：跑测试时统计「代码覆盖率」（哪些代码被测到）
// ============================================================================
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
