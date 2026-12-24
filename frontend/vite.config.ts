// ============================================================================
// 构建配置 vite.config.ts —— 告诉 Vite「怎么打包项目」
// ----------------------------------------------------------------------------
// 采用标准工程化配置：路径别名 @、Element Plus 按需自动导入、依赖分包。
// ============================================================================
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  plugins: [
    vue(),
    // AutoImport：自动引入 Vue/Router/Pinia 的 API（ref、computed、ElMessage...），
    // 少写一堆 import；生成的类型声明写到 src/types/auto-imports.d.ts。
    AutoImport({
      imports: ['vue', 'vue-router', 'pinia'],
      resolvers: [ElementPlusResolver()],
      dts: 'src/types/auto-imports.d.ts'
    }),
    // Components：自动注册组件（尤其是 Element Plus 的 <ElButton> 等），
    // 并按需加载对应样式；类型声明写到 src/types/components.d.ts。
    Components({
      resolvers: [ElementPlusResolver()],
      dts: 'src/types/components.d.ts'
    })
  ],
  resolve: {
    alias: {
      // 用 @ 指向 src，import 时写 '@/api/assistant' 更清爽，避免一堆 ../../
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  base: '/',
  build: {
    // 输出到后端的静态资源目录；emptyOutDir 会先清空旧产物
    outDir: '../src/main/resources/static',
    emptyOutDir: true,
    assetsDir: 'assets',
    // Element Plus 体积较大，适当放宽体积告警阈值
    chunkSizeWarningLimit: 1000,
    // 依赖分包：把第三方库拆成独立 chunk，利于浏览器缓存
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (id.includes('node_modules')) {
            if (id.includes('element-plus')) return 'element-plus'
            return 'vendor'
          }
        }
      }
    }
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
