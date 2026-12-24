<script setup lang="ts">
// ============================================================================
// 布局层 DefaultLayout
// ----------------------------------------------------------------------------
// 所有页面共享的外壳：顶部导航栏 + 内容区（<RouterView/>）。
// 页面本身只关心自己的内容，导航、品牌、API 文档入口都放在这里。
// 新增页面时无需改动本文件，只要在 router 的 children 里加一条即可。
// ============================================================================
// 【TS】lang="ts" 表示用 TS；【JS】去掉 lang="ts"。

// 【小白速记】
// import：从别的文件/库里「拿东西进来用」。这里从 vue-router 拿两个组件：
//   RouterLink：站内跳转链接（点击只切页面内容，不会整页刷新）
//   RouterView：占位组件，把「当前地址对应的页面」渲染在这里
import { RouterLink, RouterView } from 'vue-router' // 【TS】【JS】一样
import { useAppStore } from '@/stores/app' // 全局状态（Pinia），这里用它的主题切换

// 在组件里调用 useAppStore()，拿到全局单例 store（同一个 store 在任意组件里都是同一份）
const appStore = useAppStore()
</script>

<template>
  <!-- <div class="layout">：class 是「样式类名」，样式在下面 <style> 里用 .layout 选中 -->
  <div class="layout">
    <!-- <nav>：语义标签，表示「导航区域」（浏览器不强制它的样子，只是表达含义） -->
    <nav class="topnav">
      <!-- RouterLink 的 to="/" 表示跳到首页 -->
      <RouterLink to="/" class="brand">
        <!-- <span class="dot"></span>：一个空的圆点（样式里做成绿色发光小点） -->
        <span class="dot"></span>Spring AI Demo
      </RouterLink>

      <div class="navlinks">
        <!-- router-link-exact-active 会在精确匹配时高亮当前项（见样式） -->
        <RouterLink to="/">首页</RouterLink>
        <RouterLink to="/chat">综合助手</RouterLink>
        <!-- 主题切换：点击调用 Pinia store 的 toggleTheme，深色/浅色来回切 -->
        <button
          class="theme-toggle"
          :title="appStore.isDark ? '切换到浅色' : '切换到深色'"
          @click="appStore.toggleTheme()"
        >
          {{ appStore.isDark ? '🌙 深色' : '☀️ 浅色' }}
        </button>
        <!-- 普通 <a>：跳转到「不是本应用页面」的地址（这里是后端 Swagger）。
             target="_blank" 表示在新标签页打开；rel="noopener" 是安全设置。 -->
        <a href="/swagger-ui.html" target="_blank" rel="noopener">API 文档</a>
      </div>
    </nav>

    <!-- 内容区：渲染子路由对应的页面（HomeView / ChatView） -->
    <RouterView />
  </div>
</template>

<style scoped lang="scss">
/* ==========================================================================
   布局层样式（SCSS + scoped：只作用于本组件）
   ========================================================================== */
/* 【SCSS】@use 引入 mixins 文件；【CSS】无此能力，需展开手写。 */
@use '../assets/styles/mixins' as *;

/* 布局根容器：整页竖向铺满 */
.layout {
  display: flex;
  flex-direction: column; /* 竖向：导航栏在上，内容区在下 */
  flex: 1; /* 占满整屏剩余高度 */
  min-height: 0; /* 让内部可滚动区域正常工作 */
}

/* 顶部导航栏：滚动时「吸附」在顶部 */
.topnav {
  display: flex; /* 横向弹性布局 */
  align-items: center; /* 子元素垂直居中 */
  gap: 20px; /* 子元素之间间隔 20px */
  padding: 12px 22px; /* 内边距：上下 12px、左右 22px */
  border-bottom: 1px solid var(--line); /* 底部一条分割线 */
  /* 【SCSS】@include frosted 展开成 半透明背景 + 毛玻璃；【CSS】手动写这两行。 */
  @include frosted; /* 半透明深色 + 毛玻璃（mixin） */
  position: sticky; /* 粘性定位：滚动到顶部时会固定住 */
  top: 0; /* 固定在距顶部 0 的位置 */
  z-index: 6; /* 层级调高，保证盖在下方内容之上 */
  flex-wrap: wrap; /* 窄屏放不下时，子元素自动换行 */
}

/* 品牌区：绿色小圆点 + 名称 */
.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600; /* 字重加粗 */
  color: var(--text);
  text-decoration: none; /* 去掉链接下划线 */

  /* 【SCSS 嵌套】写在 .brand 里，编译后自动成为 `.brand .dot`；【CSS】需写 `.brand .dot` */
  .dot {
    width: 8px;
    height: 8px;
    border-radius: 50%; /* 50% 圆角 = 把方块变成圆形 */
    background: var(--green);
    box-shadow: 0 0 10px var(--green); /* 外发光：0 0 10px 是模糊半径 */
  }
}

/* 导航链接组：靠右 */
.navlinks {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-left: auto; /* 左边设为 auto = 把整组推到最右边 */
  flex-wrap: wrap;

  /* 【SCSS】嵌套：编译为 `.navlinks a`；【CSS】需写 `.navlinks a` */
  a {
    color: var(--muted);
    text-decoration: none;
    font-size: 13px;
    padding: 6px 2px;
    border-bottom: 2px solid transparent; /* 先留一条「透明」下边框占位，避免高亮时高度跳动 */
    transition:
      color 0.15s,
      border-color 0.15s; /* 颜色变化带 0.15 秒过渡 */

    /* & = 当前选择器 `.navlinks a` 自身；&:hover 编译为 `.navlinks a:hover`【CSS】写完整选择器 */
    &:hover {
      color: var(--text);
    }

    /* 当前所在页面链接高亮：
       &.router-link-exact-active 编译为 `.navlinks a.router-link-exact-active`【CSS】写完整选择器 */
    &.router-link-exact-active {
      color: var(--text);
      border-bottom-color: var(--accent); /* 底部出现蓝色下划线 */
    }
  }
}

/* 主题切换按钮（与导航链接风格保持一致） */
.theme-toggle {
  border: 1px solid var(--line);
  background: var(--panel2);
  color: var(--muted);
  border-radius: $radius-control;
  padding: 6px 10px;
  font-size: 13px;
  cursor: pointer;

  &:hover {
    color: var(--text);
    border-color: var(--accent-strong);
  }
}
</style>
