/// <reference types="vite/client" />
// ============================================================================
// 类型声明入口 env.d.ts
// ----------------------------------------------------------------------------
// 1) 第一行让 TS 认识 Vite 的全局类型（如 import.meta.env）。
// 2) 下面给环境变量加上类型：这样 import.meta.env.VITE_XXX 才有代码提示、写错会报错。
// ============================================================================

interface ImportMetaEnv {
  /** 应用标题（见 .env） */
  readonly VITE_APP_TITLE: string
  /** 后端接口基础路径（见 .env.development / .env.production） */
  readonly VITE_API_BASE: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
