<script setup lang="ts">
// ============================================================================
// 顶部工具条组件 ChatHeader
// ----------------------------------------------------------------------------
// 纯展示 + 交互组件：不持有业务状态，只通过 props 接收数据、通过 emit 上报事件。
// 具体逻辑（清空、切换 RAG、会话变更）由父组件 ChatView 处理。
//
// 说明：品牌标题与「API 文档」入口已上移到布局层 DefaultLayout 的导航栏，
//       这里只保留聊天页专属的控件（会话 ID / RAG / 清空）。
// ============================================================================

// 接收父组件传入的数据（用 TS 类型声明 props，比对象写法更直观、可检查）：
//   conversationId：当前会话 ID（配合 v-model:conversation-id 使用）
//   useRag：RAG 是否开启
// 【TS 说明】withDefaults 给可选 props 指定默认值（useRag 默认 false）。
withDefaults(
  defineProps<{
    conversationId: string
    useRag?: boolean
  }>(),
  { useRag: false }
)

// 声明本组件会抛出的事件（中括号里是「参数列表」的类型）：
//   update:conversationId → 配合 v-model:conversation-id，输入时同步给父组件
//   toggle-rag            → 点击 RAG 开关
//   clear                 → 点击清空
//   change                → 会话 ID 输入框失焦/回车（父组件据此清空消息）
const emit = defineEmits<{
  'update:conversationId': [value: string]
  'toggle-rag': []
  clear: []
  change: []
}>()

// 输入框输入时：把最新文字通过 update:conversationId 同步给父组件。
// 【TS 说明】e.target 类型是 EventTarget，需要断言成 HTMLInputElement 才能读 .value。
function onConversationInput(e: Event) {
  emit('update:conversationId', (e.target as HTMLInputElement).value)
}
</script>

<template>
  <!-- header：语义标签，表示「页头 / 工具条区域」 -->
  <header class="chat-header">
    <div class="controls">
      <!-- <label> 把「文字」和「输入框」包在一起，点文字也能聚焦输入框 -->
      <label
        >会话 ID
        <input
          type="text"
          :value="conversationId"
          @input="onConversationInput"
          @change="emit('change')"
        />
      </label>

      <!-- RAG 开关：点击切换，开启时加 .on 高亮 -->
      <!-- :class="{ on: useRag }" 是「按条件加类名」：useRag 为真时元素会带上 on 类 -->
      <span
        class="pill"
        :class="{ on: useRag }"
        title="开启后会把知识库检索结果拼进上下文"
        @click="emit('toggle-rag')"
        >{{ useRag ? '📚 RAG 开启' : '📚 RAG 关闭' }}</span
      >

      <!-- 清空：清空服务端记忆 + 界面消息 -->
      <button class="btn" title="清空服务端记忆与界面" @click="emit('clear')">清空</button>
    </div>
  </header>
</template>

<style scoped>
/* ==========================================================================
   顶部工具条样式（scoped：只作用于本组件）
   ========================================================================== */

/* 工具条容器：横向排列控件，窄屏自动换行 */
.chat-header {
  display: flex;
  align-items: center; /* 垂直居中 */
  gap: 14px; /* 子元素间距 */
  padding: 14px 22px;
  border-bottom: 1px solid var(--line);
  background: rgba(15, 17, 23, 0.75); /* 半透明深色背景 */
  backdrop-filter: blur(8px); /* 毛玻璃模糊效果 */
  flex-wrap: wrap; /* 窄屏换行 */
}

/* 控件组：靠右对齐 */
.controls {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: auto; /* 推到最右边 */
  flex-wrap: wrap;
}

/* 「会话 ID」标签（文字 + 输入框） */
.controls label {
  font-size: 12px;
  color: var(--muted);
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 会话 ID 输入框 */
.controls input[type='text'] {
  background: var(--panel2);
  border: 1px solid var(--line);
  color: var(--text);
  border-radius: 8px; /* 圆角 */
  padding: 6px 10px; /* 上下 6px、左右 10px 的内边距 */
  font-size: 12.5px;
  width: 150px;
  outline: none; /* 去掉浏览器默认的聚焦外框，下面自己写聚焦样式 */
}

/* 输入框获得焦点（正在输入）时，边框变亮 */
.controls input[type='text']:focus {
  border-color: var(--accent-strong);
}

/* 胶囊按钮（RAG 开关） */
.pill {
  border: 1px solid var(--line);
  background: var(--panel2);
  color: var(--muted);
  border-radius: 20px; /* 大圆角 = 胶囊形状 */
  padding: 5px 12px;
  font-size: 12px;
  cursor: pointer; /* 鼠标移上去变成「小手」，暗示可点击 */
  user-select: none; /* 禁止选中文字，点起来更像按钮 */
}

/* RAG 开启状态：绿色高亮 */
.pill.on {
  border-color: rgba(62, 207, 142, 0.5); /* 半透明绿色边框 */
  color: var(--green);
  background: rgba(62, 207, 142, 0.08); /* 很淡的绿色底色 */
}

/* 普通按钮（清空） */
.btn {
  border: 1px solid var(--line);
  background: var(--panel2);
  color: var(--text);
  border-radius: 8px;
  padding: 6px 12px;
  font-size: 12.5px;
  cursor: pointer;
}

/* 悬停时边框变亮 */
.btn:hover {
  border-color: var(--accent-strong);
}
</style>
