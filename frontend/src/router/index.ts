// ============================================================================
// 路由表（vue-router 4）
// ----------------------------------------------------------------------------
// 采用「父路由 + 子路由」的布局模式：
//   父路由 '/' 挂载 DefaultLayout（顶部导航 + <RouterView/>），
//   子路由才是真正的页面（首页 / 综合助手）。
// 这样所有页面天然共享同一套布局，新增页面只需往 children 里加一条。
//
// 为什么用 hash 模式（createWebHashHistory）？
//   本项目前端产物由 Spring Boot 静态资源直接托管，没有为 SPA 配置
//   「任意路径都回退到 index.html」的后端规则。用 history 模式时，
//   直接刷新 /chat 会 404；hash 模式（/#/chat）路径始终是 /，
//   刷新、深链接都能正常工作，无需改后端。
//   以后若要改成 history 模式，只需换成 createWebHistory 并在后端加一条
//   SPA 回退转发即可。
//
// 【TS 说明】import type 表示「只引入类型、不引入运行时代码」，
//   因为开启了 verbatimModuleSyntax，纯类型必须用 import type 引入。
// ============================================================================

import { createRouter, createWebHashHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router' // 路由配置的类型
import DefaultLayout from '../layouts/DefaultLayout.vue'
import HomeView from '../views/HomeView.vue'
import ChatView from '../views/ChatView.vue'

// routes 声明为 RouteRecordRaw[]，TS 会帮我们检查每个路由字段是否写对。
const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: DefaultLayout, // 共享布局：导航栏 + 内容区
    children: [
      {
        path: '',
        name: 'home',
        component: HomeView,
        meta: { title: '首页' }
      },
      {
        path: 'chat',
        name: 'chat',
        component: ChatView,
        meta: { title: '综合助手' }
      }
    ]
  },
  // 兜底：未匹配的路径统一回到首页
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  // 切换页面时回到顶部
  scrollBehavior() {
    return { top: 0 }
  }
})

// 路由切换时同步浏览器标签页标题（便于辨识当前页面）
router.afterEach((to) => {
  const base = 'Spring AI Demo'
  // 【TS 说明】to.meta 的字段默认是 unknown，这里断言成 string | undefined 才能安全使用。
  const title = to.meta.title as string | undefined
  document.title = title ? `${title} · ${base}` : base
})

export default router
