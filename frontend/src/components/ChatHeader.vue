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
  <header>
    <div class="controls">
      <!-- 会话 ID：输入时实时同步（update:conversationId），
           失焦/回车时抛 change，让父组件清空当前消息 -->
      <label>会话 ID
        <input
          type="text"
          :value="conversationId"
          @input="emit('update:conversationId', $event.target.value)"
          @change="emit('change')"
        >
      </label>

      <!-- RAG 开关：点击切换，开启时加 .on 高亮 -->
      <span
        class="pill"
        :class="{ on: useRag }"
        title="开启后会把知识库检索结果拼进上下文"
        @click="emit('toggle-rag')"
      >{{ useRag ? '📚 RAG 开启' : '📚 RAG 关闭' }}</span>

      <!-- 清空：清空服务端记忆 + 界面消息 -->
      <button class="btn" title="清空服务端记忆与界面" @click="emit('clear')">清空</button>
    </div>
  </header>
</template>
