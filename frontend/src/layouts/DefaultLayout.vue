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
      <RouterLink to="/" class="brand">
        <span class="dot"></span>Spring AI Demo
      </RouterLink>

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
