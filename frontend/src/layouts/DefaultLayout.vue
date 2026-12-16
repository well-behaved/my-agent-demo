<script setup>
// ============================================================================
// 布局层 DefaultLayout
// ----------------------------------------------------------------------------
// 所有页面共享的外壳：顶部导航栏 + 内容区（<RouterView/>）。
// 页面本身只关心自己的内容，导航、品牌、API 文档入口都放在这里。
// 新增页面时无需改动本文件，只要在 router 的 children 里加一条即可。
// ============================================================================

// RouterLink：站内跳转（不会整页刷新）
// RouterView：渲染当前路由匹配到的页面组件
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="layout">
    <!-- 顶部导航：品牌 + 站内链接 + API 文档（新标签打开 Swagger UI） -->
    <nav class="topnav">
      <RouterLink to="/" class="brand"> <span class="dot"></span>Spring AI Demo </RouterLink>

      <div class="navlinks">
        <!-- router-link-exact-active 会在精确匹配时高亮当前项（见样式） -->
        <RouterLink to="/">首页</RouterLink>
        <RouterLink to="/chat">综合助手</RouterLink>
        <!-- 非路由页面用普通 <a>，指向后端 springdoc 提供的 Swagger UI -->
        <a href="/swagger-ui.html" target="_blank" rel="noopener">API 文档</a>
      </div>
    </nav>

    <!-- 内容区：渲染子路由对应的页面（HomeView / ChatView） -->
    <RouterView />
  </div>
</template>

<style scoped>
/* 布局根容器：纵向铺满，min-height:0 让内部滚动生效 */
.layout {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
}

/* 顶部导航栏：吸顶，品牌 + 站内链接 + API 文档 */
.topnav {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 12px 22px;
  border-bottom: 1px solid var(--line);
  background: rgba(15, 17, 23, 0.75);
  backdrop-filter: blur(8px);
  position: sticky;
  top: 0;
  z-index: 6;
  flex-wrap: wrap;
}

/* 品牌：绿色小圆点 + 名称 */
.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text);
  text-decoration: none;
}

.brand .dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--green);
  box-shadow: 0 0 10px var(--green);
}

/* 导航链接组：靠右 */
.navlinks {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-left: auto;
  flex-wrap: wrap;
}

.navlinks a {
  color: var(--muted);
  text-decoration: none;
  font-size: 13px;
  padding: 6px 2px;
  border-bottom: 2px solid transparent;
  transition:
    color 0.15s,
    border-color 0.15s;
}

.navlinks a:hover {
  color: var(--text);
}

/* 当前路由高亮（vue-router 自动加的精确匹配类） */
.navlinks a.router-link-exact-active {
  color: var(--text);
  border-bottom-color: var(--accent);
}
</style>
