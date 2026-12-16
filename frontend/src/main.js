// ============================================================================
// 应用入口（Vite 打包的起点）
// ----------------------------------------------------------------------------
// 这里做四件事：
//   1. 从 vue 引入 createApp（创建应用实例）
//   2. 引入根组件 App.vue
//   3. 引入路由实例 router（vue-router）
//   4. 引入全局样式 styles.css
// 最后把根组件挂载到 index.html 里的 <div id="app"> 上。
// ============================================================================

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import './assets/styles/index.css'

// createApp(App) 创建应用实例；
// .use(router) 注册路由插件（让 <RouterView/> / <RouterLink> 可用）；
// .mount('#app') 把它渲染到页面 #app 容器里。
// 注意：index.html 中 #app 上带有 v-cloak，样式里 [v-cloak]{display:none}
// 会在 Vue 挂载完成后自动移除该属性，避免首屏出现未编译的模板闪烁。
createApp(App).use(router).mount('#app')
