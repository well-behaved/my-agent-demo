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
// 【TS】`import type` 只引入「类型」，编译后会被删掉；【JS】没有类型可引入，直接删掉这一整行。
import type { RouteRecordRaw } from 'vue-router' // 路由配置的类型
import DefaultLayout from '../layouts/DefaultLayout.vue' // 【TS】【JS】一样
import HomeView from '../views/HomeView.vue' // 【TS】【JS】一样
import ChatView from '../views/ChatView.vue' // 【TS】【JS】一样

// routes 是一个数组，每一项代表一条「路由规则」：
//   path      → 浏览器地址（如 /chat）
//   component → 该地址对应要显示的页面组件
//   meta      → 额外信息（这里存页面标题），afterEach 时会用到
// 父路由 '/' 挂 DefaultLayout，页面写在它的 children 里，实现「共享布局」。
// 【TS】`: RouteRecordRaw[]` 表示「routes 是 RouteRecordRaw 类型的数组」；【JS】删掉 `: RouteRecordRaw[]`，写成 `const routes = [`。
const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: DefaultLayout, // 共享布局：导航栏 + 内容区
    children: [
      {
        path: '',
        name: 'home',
        component: HomeView,
        meta: { title: '首页' } // 【TS】【JS】一样，普通对象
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
  // history：路由模式。这里用「hash 模式」，地址形如 /#/chat，
  // 刷新不会 404（详见文件顶部的大段说明）。
  history: createWebHashHistory(),
  routes,
  // scrollBehavior：切换页面后的「滚动行为」回调。
  // 每次回到 { top: 0 }，也就是滚到页面最顶部，体验更像传统网站。
  scrollBehavior() {
    return { top: 0 }
  }
})

// 路由切换时同步浏览器标签页标题（便于辨识当前页面）
router.afterEach((to) => { // 【TS】【JS】一样（参数 to 的类型由 vue-router 提供，无需手写）
  const base = 'Spring AI Demo'
  // 【TS】to.meta 的字段默认是 unknown，这里断言成 string | undefined 才能安全使用。
  // 【JS】删掉 `as string | undefined`，直接写 `const title = to.meta.title`。
  const title = to.meta.title as string | undefined
  document.title = title ? `${title} · ${base}` : base
})

export default router // 【TS】【JS】一样
