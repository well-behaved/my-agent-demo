// ============================================================================
// 全局状态 stores/app.ts —— 基于 Pinia
// ----------------------------------------------------------------------------
// 适用：需要「跨页面共享、长期保存」的状态（如主题、用户信息、全局配置）。
// 与 useChat 的区别：
//   - useChat 是「一个页面内」的组合式函数，用完即弃；
//   - Pinia store 是「全局单例」，任何组件 import 后拿到的是同一份状态。
//
// 这里演示：主题模式（深色/浅色），并用 VueUse 的 useLocalStorage 持久化到浏览器。
// ============================================================================
import { computed, watch } from 'vue'
import { defineStore } from 'pinia'
import { useLocalStorage } from '@vueuse/core'

export type ThemeMode = 'dark' | 'light'

export const useAppStore = defineStore('app', () => {
  // useLocalStorage：读写 localStorage，并在多个标签页间同步（VueUse 提供）
  const theme = useLocalStorage<ThemeMode>('theme', 'dark')

  // 应用标题来自环境变量（.env 的 VITE_APP_TITLE）
  const title = import.meta.env.VITE_APP_TITLE

  const isDark = computed(() => theme.value === 'dark')

  // 把主题写回 <html data-theme="...">，tokens.scss 据此切换 CSS 变量
  function applyTheme() {
    document.documentElement.dataset.theme = theme.value
  }

  function toggleTheme() {
    theme.value = theme.value === 'dark' ? 'light' : 'dark'
  }

  // 初始化时立即应用一次；之后 theme 变化自动跟随
  watch(theme, applyTheme, { immediate: true })

  return { theme, title, isDark, toggleTheme, applyTheme }
})
