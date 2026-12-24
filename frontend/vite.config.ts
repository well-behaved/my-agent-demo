// ============================================================================
// 构建配置 vite.config.ts —— 告诉 Vite「怎么打包项目」
// ----------------------------------------------------------------------------
// 【小白速记】这个文件不打包出页面，只是「配置」。主要两件事：
//   - plugins: [vue()]：启用 Vue 插件，否则 .vue 文件无法处理
//   - build.outDir：打包产物输出到哪里（这里直接写进后端 static 目录）
// ============================================================================
// 【TS】这个文件名以 .ts 结尾，只是被 tsconfig 纳入类型检查；【JS】改名为 vite.config.js，代码同样可运行。
import { defineConfig } from 'vite' // 【TS】【JS】一样，defineConfig 是 Vite 的函数，本身与 TS 无关
import vue from '@vitejs/plugin-vue' // 【TS】【JS】一样

// 前端工程：源码在 frontend/，构建产物直接输出到 Spring Boot 的静态目录。
// 这样后端打包时无需额外拷贝，static/index.html 即应用首页。
export default defineConfig({ // 【TS】【JS】一样；这里没有写任何类型标注
  plugins: [vue()],
  base: '/',
  build: {
    // 输出到后端的静态资源目录；emptyOutDir 会先清空旧 demo 页（chat.html / vendor）
    outDir: '../src/main/resources/static',
    emptyOutDir: true,
    assetsDir: 'assets'
  },
  server: {
    // 开发模式：把 /api 代理到正在运行的 Spring Boot，避免跨域
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
