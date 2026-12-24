// ============================================================================
// 应用入口（Vite 打包的起点）
// ----------------------------------------------------------------------------
// 这里做四件事：
//   1. 从 vue 引入 createApp（创建应用实例）
//   2. 引入根组件 App.vue
//   3. 引入路由实例 router（vue-router）
//   4. 引入全局样式 index.scss（SCSS 入口）
// 最后把根组件挂载到 index.html 里的 <div id="app"> 上。
//
// 【TS 说明】文件后缀从 .js 变成 .ts，其余写法完全一样。
// ============================================================================

// 【TS】本文件后缀是 .ts，只是让编辑器做类型检查；【JS】把文件名改成 main.js，下面代码一字不改即可。
// 下面 4 行是「引入（import）」：把要用的东西拿进来。
//   - 带大括号 {}：从库里挑某个导出，如 createApp（创建应用实例）
//   - 不带大括号：引入整个文件默认导出，如 App、router
//   - 以 './' 开头：相对当前文件所在目录的路径
//   - 最后一行：整个引入全局样式文件（只引入效果，不取名字）
import { createApp } from 'vue' // 【TS】【JS】这行两种写法完全一样，无类型标注
import App from './App.vue' // 【TS】【JS】一样
import router from './router' // 【TS】【JS】一样（实际找 router/index.ts 或 index.js）
import './assets/styles/index.scss' // 【TS】【JS】一样（.scss 由 Vite 编译，与 TS 无关）

// createApp(App) 创建应用实例；
// .use(router) 注册路由插件（让 <RouterView/> / <RouterLink> 可用）；
// .mount('#app') 把它渲染到页面 #app 容器里。
// 注意：index.html 中 #app 上带有 v-cloak，样式里 [v-cloak]{display:none}
// 会在 Vue 挂载完成后自动移除该属性，避免首屏出现未编译的模板闪烁。
createApp(App).use(router).mount('#app') // 【TS】【JS】这行一样，没有类型语法
