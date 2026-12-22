<script setup lang="ts">
// ============================================================================
// 首页 HomeView
// ----------------------------------------------------------------------------
// 项目的入口概览页：展示简介 + 功能入口卡片。
// 卡片数据集中在 features 数组里，后续新增页面入口只需加一项。
// ============================================================================

import { RouterLink } from 'vue-router'

// 功能入口的类型：
//   to   → 站内路由（用 RouterLink），可选
//   href → 外部/后端页面（用普通 <a>，新标签打开），可选
interface Feature {
  icon: string
  title: string
  desc: string
  to?: string
  href?: string
}

// 功能入口数据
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
             f.to! 的 ! 表示「这里 f.to 一定有值」：因为 v-if 已判断过 f.to 为真。 -->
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

<style scoped>
/* ==========================================================================
   首页样式
   scoped 的含义：这里的样式只作用于「当前这个组件」的元素，不会污染别的组件。
   ========================================================================== */

/* 首页容器：可滚动、水平居中、限制最大宽度 */
.home-view {
  flex: 1; /* 占满布局剩下的高度 */
  overflow-y: auto; /* 内容超出一屏时，出现「竖向」滚动条 */
  width: 100%;
  max-width: var(--content-max-width); /* 最宽 880px，屏幕再宽也不至于拉太长 */
  margin: 0 auto; /* 上下 0、左右 auto —— 左右 auto 就等于「水平居中」 */
  padding: 40px 18px; /* 内边距：上下 40px、左右 18px */
}

/* 首页顶部简介区 */
.hero {
  text-align: center; /* 文字水平居中 */
  margin-bottom: 34px; /* 和下方卡片之间留出距离 */
}

.hero h1 {
  font-size: 26px;
  margin: 0 0 10px; /* margin 简写=上 右 下 左，这里是「上 0、下 10px」 */
}

.hero p {
  color: var(--muted); /* 说明文字用偏灰色，弱化视觉 */
  font-size: 13.5px;
  margin: 0;
}

/* 功能入口卡片：用「网格布局 grid」自动排成多列 */
.cards {
  display: grid;
  /* 这一行的意思是：每列最小 240px、最多平分剩余空间（1fr），
     屏幕能放下几列就自动排几列 —— 这样在手机、电脑上都能自动适应（响应式）。 */
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px; /* 卡片之间的间距 */
}

/* 单个卡片 */
.card {
  display: block; /* 让 <a> 变成块级元素，能撑满整个格子 */
  background: var(--panel);
  border: 1px solid var(--line); /* 1px 实线边框 */
  border-radius: 14px; /* 圆角 */
  padding: 20px; /* 卡片内边距 */
  text-decoration: none; /* 去掉链接默认的下划线 */
  color: var(--text);
  /* 过渡动画：当下面列出的属性变化时，用 0.15 秒平滑过渡，而不是瞬间跳变 */
  transition:
    border-color 0.15s,
    transform 0.15s;
}

/* :hover = 鼠标悬停在卡片上时 */
.card:hover {
  border-color: var(--accent-strong); /* 边框变亮 */
  transform: translateY(-2px); /* 整体向上平移 2px，做出「浮起来」的感觉 */
}

.card-icon {
  font-size: 24px;
}

.card h3 {
  margin: 10px 0 6px;
  font-size: 15px;
}

.card p {
  margin: 0;
  color: var(--muted);
  font-size: 12.5px;
  line-height: 1.7; /* 行高 = 字号的 1.7 倍，多行文字读起来更舒展 */
}
</style>
