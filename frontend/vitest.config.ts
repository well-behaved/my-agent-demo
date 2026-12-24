// ============================================================================
// 单元测试配置 vitest.config.ts —— 告诉 Vitest「怎么跑测试」
// ----------------------------------------------------------------------------
// 新增：vue 插件（这样才能测试 .vue 组件）、@ 别名、覆盖率报告。
// ============================================================================
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) }
  },
  test: {
    // 默认 node 环境（纯逻辑测试）；组件测试在文件顶部用 // @vitest-environment happy-dom 单独指定
    environment: 'node',
    include: ['src/**/*.{test,spec}.{js,ts}'],
    coverage: {
      provider: 'v8',
      include: ['src/api/**', 'src/composables/**', 'src/stores/**'],
      reporter: ['text', 'html', 'lcov']
    }
  }
})
