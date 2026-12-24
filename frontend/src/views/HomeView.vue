<script setup lang="ts">
// ============================================================================
// 首页 HomeView
// ----------------------------------------------------------------------------
// 项目的入口概览页：展示简介 + 功能入口卡片。
// 卡片数据集中在 features 数组里，后续新增页面入口只需加一项。
// ============================================================================
// 【TS】lang="ts" 表示用 TS；【JS】去掉 lang="ts"。

import { RouterLink } from 'vue-router' // 【TS】【JS】一样

// 功能入口的类型：
//   to   → 站内路由（用 RouterLink），可选
//   href → 外部/后端页面（用普通 <a>，新标签打开），可选
// 【TS】interface 描述对象形状，`?` 表示可选字段；【JS】整段删除。
interface Feature {
  icon: string // 【TS】字符串；【JS】删除本行
  title: string // 【TS】字符串；【JS】删除本行
  desc: string // 【TS】字符串；【JS】删除本行
  to?: string // 【TS】可选字符串；【JS】删除本行
  href?: string // 【TS】可选字符串；【JS】删除本行
}

// 功能入口数据
// 【TS】`: Feature[]` 标注「features 是 Feature 数组」；【JS】删掉，写成 `const features = [`。
const features: Feature[] = [
  {
    icon: '💬',
    title: '综合助手',
    desc: '多轮记忆 · 工具调用 · RAG 的流式对话',
    to: '/chat'
  },
  {
    icon: '📚',
    title: '接口文档',
    desc: 'Swagger UI，查看并在线调试全部 30+ 接口',
    href: '/swagger-ui.html'
  }
]
</script>

<template>
  <!-- section：语义标签，表示「页面中的一个区块」 -->
  <section class="home-view">
    <!-- 顶部简介 -->
    <div class="hero">
      <h1>Spring AI 全功能示例</h1>
      <p>对话 · 流式 · 模板 · 结构化输出 · 工具调用 · 记忆 · RAG · 多模态 · MCP</p>
    </div>

    <!-- 功能入口卡片：有 to 用 RouterLink，否则用普通链接 -->
    <div class="cards">
      <!-- v-for：循环渲染 —— 把 features 数组每一项取出来叫它 f，重复生成卡片。
           :key="f.title" 给每项一个唯一标识，帮 Vue 高效更新（列表必须写）。
           <template> 本身不会渲染成标签，只是用来「包住」这组循环。 -->
      <template v-for="f in features" :key="f.title">
        <!-- v-if：条件为真才渲染；v-else：否则渲染下面那个。
             f.to! 的 ! 表示「这里 f.to 一定有值」：因为 v-if 已判断过 f.to 为真。
             【TS】末尾的 `!` 是「非空断言」，告诉 TS 这里 to 一定有值；【JS】模板里去掉 `!`，写成 :to="f.to"。 -->
        <RouterLink v-if="f.to" :to="f.to!" class="card">
          <span class="card-icon">{{ f.icon }}</span>
          <h3>{{ f.title }}</h3>
          <p>{{ f.desc }}</p>
        </RouterLink>

        <!-- 冒号 : 表示「绑定一个变量」，而不是写死字符串。
             若不加冒号写 href="f.href"，会被当成字面文字 f.href。 -->
        <a v-else :href="f.href" target="_blank" rel="noopener" class="card">
          <span class="card-icon">{{ f.icon }}</span>
          <h3>{{ f.title }}</h3>
          <p>{{ f.desc }}</p>
        </a>
      </template>
    </div>
  </section>
</template>

<style scoped lang="scss">
/* ==========================================================================
   首页样式（SCSS）
   --------------------------------------------------------------------------
   - scoped：这里的样式只作用于「当前这个组件」的元素，不会污染别的组件。
   - lang="scss"：让 Vite 用 Sass 编译本段样式，于是可以用嵌套、变量、mixin。
   - @use '../assets/styles/mixins' as *：引入公共变量与 mixin；
     as * 表示不用加命名空间前缀，可直接写 @include card-surface。
   ========================================================================== */
/* 【SCSS】`@use ... as *` 引入另一个 scss 文件里的变量/mixin，`as *` = 不加前缀直接调用。
   【CSS】没有 @use 共享变量/mixin 的能力，只能把 mixin 展开后的样式手写进来，或 @import 编译好的 CSS。 */
@use '../assets/styles/mixins' as *;

/* 首页容器：可滚动、水平居中、限制最大宽度 */
.home-view {
  flex: 1; /* 占满布局剩下的高度 【CSS】一样 */
  overflow-y: auto; /* 内容超出一屏时，出现「竖向」滚动条 【CSS】一样 */
  width: 100%;
  max-width: var(--content-max-width); /* 最宽 880px（--xxx 是原生 CSS 变量，不是 SCSS）【CSS】一样 */
  margin: 0 auto; /* 上下 0、左右 auto —— 左右 auto 就等于「水平居中」【CSS】一样 */
  padding: 40px 18px; /* 内边距：上下 40px、左右 18px 【CSS】一样 */
}

/* 首页顶部简介区
   【SCSS 嵌套】把 .hero 的子孙元素写进它的大括号里，编译后自动拼成 `.hero h1`、`.hero p`。 */
.hero {
  text-align: center; /* 文字水平居中 */
  margin-bottom: 34px; /* 和下方卡片之间留出距离 */

  /* 【SCSS】写在 .hero 里 → 编译成 `.hero h1`；【CSS】必须自己写完整选择器 `.hero h1`。 */
  h1 {
    font-size: 26px;
    margin: 0 0 10px; /* margin 简写=上 右 下 左，这里是「上 0、下 10px」 */
  }

  /* 【SCSS】编译成 `.hero p`；【CSS】写成 `.hero p`。 */
  p {
    color: var(--muted); /* 说明文字用偏灰色，弱化视觉 */
    font-size: 13.5px;
    margin: 0;
  }
}

/* 功能入口卡片：用「网格布局 grid」自动排成多列 */
.cards {
  display: grid;
  /* 每列最小 240px、最多平分剩余空间（1fr），屏幕能放下几列就自动排几列（响应式）。 */
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px; /* 卡片之间的间距 */
}

/* 单个卡片
   【SCSS mixin】@include card-surface → 「底色 + 边框 + 圆角」；
   @include interactive-lift → 「过渡 + 悬停上浮」，不必再手写一遍。 */
.card {
  display: block; /* 让 <a> 变成块级元素，能撑满整个格子 */
  /* 【SCSS】@include 把 mixin 的样式展开到这里（编译成 background/border/border-radius 三行）；
     【CSS】没有 mixin，得在这里手动写那三行。 */
  @include card-surface;
  /* 【SCSS】展开成 transition + :hover 规则；【CSS】需手动写 transition 与 .card:hover。 */
  @include interactive-lift;
  padding: 20px; /* 卡片内边距 */
  text-decoration: none; /* 去掉链接默认的下划线 */
  color: var(--text);

  /* 卡片内的子元素：嵌套后编译为 `.card .card-icon`、`.card h3`、`.card p` */
  .card-icon {
    font-size: 24px;
  }

  h3 {
    margin: 10px 0 6px;
    font-size: 15px;
  }

  p {
    margin: 0;
    color: var(--muted);
    font-size: 12.5px;
    line-height: 1.7; /* 行高 = 字号的 1.7 倍，多行文字读起来更舒展 */
  }
}
</style>
