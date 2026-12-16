<script setup>
// ============================================================================
// 顶部工具条组件 ChatHeader
// ----------------------------------------------------------------------------
// 纯展示 + 交互组件：不持有业务状态，只通过 props 接收数据、通过 emit 上报事件。
// 具体逻辑（清空、切换 RAG、会话变更）由父组件 ChatView 处理。
//
// 说明：品牌标题与「API 文档」入口已上移到布局层 DefaultLayout 的导航栏，
//       这里只保留聊天页专属的控件（会话 ID / RAG / 清空）。
// ============================================================================

// 接收父组件传入的数据：
//   conversationId：当前会话 ID（配合 v-model:conversation-id 使用）
//   useRag：RAG 是否开启
defineProps({
  conversationId: { type: String, required: true },
  useRag: { type: Boolean, default: false }
})

// 声明本组件会抛出的事件：
//   update:conversationId → 配合 v-model:conversation-id，输入时同步给父组件
//   toggle-rag            → 点击 RAG 开关
//   clear                 → 点击清空
//   change                → 会话 ID 输入框失焦/回车（父组件据此清空消息）
const emit = defineEmits(['update:conversationId', 'toggle-rag', 'clear', 'change'])
</script>

<template>
  <header class="chat-header">
    <div class="controls">
      <!-- 会话 ID：输入时实时同步（update:conversationId），
           失焦/回车时抛 change，让父组件清空当前消息 -->
      <label
        >会话 ID
        <input
          type="text"
          :value="conversationId"
          @input="emit('update:conversationId', $event.target.value)"
          @change="emit('change')"
        />
      </label>

      <!-- RAG 开关：点击切换，开启时加 .on 高亮 -->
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
.chat-header {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 22px;
  border-bottom: 1px solid var(--line);
  background: rgba(15, 17, 23, 0.75);
  backdrop-filter: blur(8px);
  flex-wrap: wrap; /* 窄屏换行 */
}

/* 右侧控件组：靠右对齐 */
.controls {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: auto;
  flex-wrap: wrap;
}

.controls label {
  font-size: 12px;
  color: var(--muted);
  display: flex;
  align-items: center;
  gap: 6px;
}

.controls input[type='text'] {
  background: var(--panel2);
  border: 1px solid var(--line);
  color: var(--text);
  border-radius: 8px;
  padding: 6px 10px;
  font-size: 12.5px;
  width: 150px;
  outline: none;
}

.controls input[type='text']:focus {
  border-color: var(--accent-strong);
}

/* 胶囊按钮（RAG 开关） */
.pill {
  border: 1px solid var(--line);
  background: var(--panel2);
  color: var(--muted);
  border-radius: 20px;
  padding: 5px 12px;
  font-size: 12px;
  cursor: pointer;
  user-select: none;
}

/* RAG 开启态：绿色高亮 */
.pill.on {
  border-color: rgba(62, 207, 142, 0.5);
  color: var(--green);
  background: rgba(62, 207, 142, 0.08);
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

.btn:hover {
  border-color: var(--accent-strong);
}
</style>
