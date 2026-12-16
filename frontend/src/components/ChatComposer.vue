<script setup>
// ============================================================================
// 输入区组件 ChatComposer
// ----------------------------------------------------------------------------
// 负责输入框 + 发送/停止按钮：
//   - v-model 双向绑定输入内容（modelValue / update:modelValue）
//   - 输入时自动增高（最多 160px）
//   - Enter 发送、Shift+Enter 换行
//   - 发送中按钮变「停止」
//   - 通过 defineExpose 暴露 focus()，供父组件在合适时机聚焦
// ============================================================================

import { ref } from 'vue'

// modelValue：输入内容（配合 v-model）
// sending：是否正在发送（决定按钮显示「发送」还是「停止」）
defineProps({
  modelValue: { type: String, default: '' },
  sending: { type: Boolean, default: false }
})

// update:modelValue → 输入时同步给父组件
// send / stop       → 点击按钮或回车时触发
const emit = defineEmits(['update:modelValue', 'send', 'stop'])

// 指向 textarea，用于自动增高和聚焦
const inputEl = ref(null)

/** 根据内容自动调整 textarea 高度（先重置再按 scrollHeight 设置，最高 160px）。 */
function resizeInput() {
  const el = inputEl.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 160) + 'px'
}

/** 输入事件：同步内容给父组件，并触发自动增高。 */
function onInput(e) {
  emit('update:modelValue', e.target.value)
  resizeInput()
}

/** 聚焦输入框（供父组件调用）。 */
function focus() {
  inputEl.value?.focus()
}

// 把 focus 暴露出去，父组件可通过 ref 调用：composerRef.value.focus()
defineExpose({ focus })
</script>

<template>
  <footer>
    <div class="inputbar">
      <!-- Enter 发送（.exact 表示不带 Shift 等修饰键），Shift+Enter 走默认换行 -->
      <textarea
        ref="inputEl"
        :value="modelValue"
        rows="1"
        placeholder="输入消息，Enter 发送，Shift+Enter 换行"
        @input="onInput"
        @keydown.enter.exact.prevent="emit('send')"
      ></textarea>

      <!-- 发送中显示「停止」（红色样式），否则显示「发送」 -->
      <button
        class="send"
        :class="{ stop: sending }"
        @click="sending ? emit('stop') : emit('send')"
      >{{ sending ? '停止' : '发送' }}</button>
    </div>
    <div class="hint">Vue 3 + SSE 流式 · 记忆按会话 ID 隔离 · 模型能力不足时工具/RAG 可能不可用</div>
  </footer>
</template>
