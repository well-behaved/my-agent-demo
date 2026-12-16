<script setup>
// ============================================================================
// 消息列表组件 ChatMessageList
// ----------------------------------------------------------------------------
// 负责渲染消息气泡、空状态推荐问题，以及「自动滚动到底部」。
// 只接收 messages，点击推荐问题时抛出 apply-tip 事件。
// ============================================================================

import { ref, watch, nextTick } from 'vue'

// messages：消息数组（来自父组件的 useChat）
const props = defineProps({
  messages: { type: Array, required: true }
})

// 点击推荐问题时通知父组件（父组件负责填入输入框并聚焦）
const emit = defineEmits(['apply-tip'])

// 空状态时展示的推荐问题（点击后填入输入框）
const tips = [
  '上海现在天气如何？',
  '帮我算 (23 + 45) * 2',
  '现在几点了？Asia/Shanghai',
  'Spring AI 的聊天记忆是什么？'
]

// 指向滚动容器，用于控制滚动位置
const chatEl = ref(null)

/** 滚动到底部（等 DOM 更新后再滚，保证拿到最新高度）。 */
function scrollBottom() {
  nextTick(() => {
    if (chatEl.value) chatEl.value.scrollTop = chatEl.value.scrollHeight
  })
}

// 监听「所有消息内容长度」的变化：
//   - 新增一条消息 → 长度数组变化 → 触发滚动
//   - 流式追加内容 → 某条长度变大 → 触发滚动
// 用长度拼接成字符串做依赖，避免深度监听整个数组带来的性能开销。
watch(() => props.messages.map((m) => m.content.length).join(','), scrollBottom)
</script>

<template>
  <main ref="chatEl" class="chat-messages">
    <!-- 空状态：没有任何消息时展示介绍 + 推荐问题 -->
    <div v-if="messages.length === 0" class="empty">
      这是一个同时具备 <b>多轮记忆</b>、<b>工具调用</b> 与 <b>RAG</b> 的助手。<br />
      试着问它天气、算术、时间，或者 Spring AI 相关问题。
      <div class="tips">
        <span v-for="tip in tips" :key="tip" class="tip" @click="emit('apply-tip', tip)">{{
          tip
        }}</span>
      </div>
    </div>

    <!-- 消息列表：role 决定样式（user/bot），streaming 时显示闪烁光标 -->
    <div v-for="msg in messages" :key="msg.id" class="msg" :class="msg.role">
      <div class="avatar">{{ msg.role === 'user' ? '🧑' : '🤖' }}</div>
      <div class="bubble">{{ msg.content }}<span v-if="msg.streaming" class="cursor"></span></div>
    </div>
  </main>
</template>

<style scoped>
.chat-messages {
  flex: 1;
  width: 100%;
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 26px 18px 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
  overflow-y: auto;
  min-height: 0; /* 让内部滚动在 flex 布局下生效 */
}

/* 单条消息：头像 + 气泡，带淡入动画 */
.msg {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  animation: fade 0.2s ease;
}

@keyframes fade {
  from {
    opacity: 0;
    transform: translateY(4px);
  }
  to {
    opacity: 1;
    transform: none;
  }
}

.avatar {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  flex: none;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
}

/* 用户 / 机器人头像用不同渐变区分 */
.msg.user .avatar {
  background: linear-gradient(135deg, #3b5bd0, #5b8cff);
}

.msg.bot .avatar {
  background: linear-gradient(135deg, #1f5c45, #3ecf8e);
}

/* 气泡：保留换行、长词换行 */
.bubble {
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 12px 15px;
  font-size: 14px;
  line-height: 1.75;
  white-space: pre-wrap;
  word-break: break-word;
  max-width: 100%;
}

.msg.user .bubble {
  background: #1b2237;
  border-color: #2b3350;
}

/* 流式生成时的闪烁光标 */
.cursor {
  display: inline-block;
  width: 7px;
  height: 15px;
  background: var(--accent);
  vertical-align: -2px;
  margin-left: 2px;
  animation: blink 1s steps(2) infinite;
}

@keyframes blink {
  50% {
    opacity: 0;
  }
}

/* 空状态 */
.empty {
  margin: auto;
  text-align: center;
  color: var(--muted);
  font-size: 13.5px;
  line-height: 2;
}

.empty b {
  color: var(--text);
}

/* 推荐问题 */
.tips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
  margin-top: 14px;
}

.tip {
  border: 1px solid var(--line);
  background: var(--panel);
  border-radius: 20px;
  padding: 6px 13px;
  font-size: 12.5px;
  cursor: pointer;
}

.tip:hover {
  border-color: var(--accent-strong);
  color: var(--accent);
}
</style>
