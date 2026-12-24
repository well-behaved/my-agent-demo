import { defineConfigWithVueTs, vueTsConfigs } from '@vue/eslint-config-typescript'
import pluginVue from 'eslint-plugin-vue'
import skipFormatting from '@vue/eslint-config-prettier/skip-formatting'
import globals from 'globals'

// ESLint 扁平配置（Flat Config）
// defineConfigWithVueTs：官方助手，帮你把「Vue 解析器 + TypeScript 解析器」正确接好，
// 这样 <script lang="ts"> 和 .ts 文件都能被正确检查。
export default defineConfigWithVueTs(
  {
    name: 'app/files-to-lint',
    // 现在要检查 .ts / .vue（去掉原来的 .js、.jsx）
    files: ['**/*.{ts,mts,tsx,vue}']
  },
  {
    name: 'app/files-to-ignore',
    ignores: [
      '**/dist/**',
      '**/node_modules/**',
      '**/coverage/**',
      '../src/main/resources/static/**',
      'src/types/auto-imports.d.ts',
      'src/types/components.d.ts'
    ]
  },
  // Vue 官方推荐规则
  pluginVue.configs['flat/essential'],
  // TypeScript 官方推荐规则
  vueTsConfigs.recommended,
  {
    name: 'app/language-options',
    languageOptions: {
      globals: {
        ...globals.browser,
        ...globals.node
      }
    }
  },
  {
    name: 'app/rules',
    rules: {
      // 允许 App.vue 这类单词组件名
      'vue/multi-word-component-names': 'off'
    }
  },
  // 关闭与 Prettier 冲突的格式类规则（必须放最后）
  skipFormatting
)
