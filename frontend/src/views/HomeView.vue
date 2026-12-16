<script setup>
// ============================================================================
// 首页 HomeView
// ----------------------------------------------------------------------------
// 项目的入口概览页：展示简介 + 功能入口卡片。
// 卡片数据集中在 features 数组里，后续新增页面入口只需加一项。
// ============================================================================

import { RouterLink } from 'vue-router'

// 功能入口：
//   to   → 站内路由（用 RouterLink）
//   href → 外部/后端页面（用普通 <a>，新标签打开）
const features = [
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
  <section class="home-view">
    <!-- 顶部简介 -->
    <div class="hero">
      <h1>Spring AI 全功能示例</h1>
      <p>对话 · 流式 · 模板 · 结构化输出 · 工具调用 · 记忆 · RAG · 多模态 · MCP</p>
    </div>

    <!-- 功能入口卡片：有 to 用 RouterLink，否则用普通链接 -->
    <div class="cards">
      <template v-for="f in features" :key="f.title">
        <RouterLink v-if="f.to" :to="f.to" class="card">
          <span class="card-icon">{{ f.icon }}</span>
          <h3>{{ f.title }}</h3>
          <p>{{ f.desc }}</p>
        </RouterLink>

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
/* 首页容器：可滚动，居中限宽 */
.home-view {
  flex: 1;
  overflow-y: auto;
  width: 100%;
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 40px 18px;
}

/* 首页顶部简介 */
.hero {
  text-align: center;
  margin-bottom: 34px;
}

.hero h1 {
  font-size: 26px;
  margin: 0 0 10px;
}

.hero p {
  color: var(--muted);
  font-size: 13.5px;
  margin: 0;
}

/* 功能入口卡片网格：自适应列数 */
.cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px;
}

.card {
  display: block;
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 20px;
  text-decoration: none;
  color: var(--text);
  transition:
    border-color 0.15s,
    transform 0.15s;
}

.card:hover {
  border-color: var(--accent-strong);
  transform: translateY(-2px);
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
  line-height: 1.7;
}
</style>
