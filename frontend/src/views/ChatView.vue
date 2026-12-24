<script setup lang="ts">
// ============================================================================
// 综合助手页面 ChatView
// ----------------------------------------------------------------------------
// 由原来的 App.vue 抽出来的「聊天页」。职责：把业务逻辑层（useChat）和
// 展示组件层（Header / MessageList / Composer）连接起来，并处理少量与
// DOM 相关的交互（聚焦输入框）。
//
// 数据流：
//   useChat() 提供响应式状态（messages/input/sending/...）和方法（send/stop/...）
//        ↓ 通过 props 传给子组件
//   子组件只负责展示 + 触发事件（emit）
//        ↓ 事件回到这里，调用 useChat 的方法
//   逻辑层更新状态 → 视图自动刷新
// ============================================================================
// 【TS】`<script setup lang="ts">` 的 lang="ts" 表示用 TS 编译；【JS】去掉 lang="ts"，写成 `<script setup>`，下方去掉类型标注即可。

import { ref, watch, nextTick } from 'vue' // 【TS】【JS】一样
import { useChat } from '../composables/useChat' // 【TS】【JS】一样
import ChatHeader from '../components/ChatHeader.vue' // 【TS】【JS】一样
import ChatMessageList from '../components/ChatMessageList.vue' // 【TS】【JS】一样
import ChatComposer from '../components/ChatComposer.vue' // 【TS】【JS】一样

// 从组合式函数里取出所有状态和方法。
// 这些 ref 在模板中会自动解包（不用写 .value）。
const {
  // 【TS】【JS】一样（解构，非 TS 专属语法）
  messages, // 消息列表（ref 数组）
  input, // 输入框内容（ref 字符串）
  sending, // 是否正在发送/接收（ref 布尔）
  useRag, // 是否开启 RAG（ref 布尔）
  conversationId, // 会话 ID（ref 字符串）
  send, // 发送消息
  stop, // 停止生成
  clearChat, // 清空会话
  toggleRag, // 切换 RAG 开关
  onConversationChange // 会话 ID 变更后的处理（清空消息）
} = useChat()

// 拿到 ChatComposer 组件实例的引用，用于调用它暴露的 focus() 方法。
// 【TS 说明】InstanceType<typeof ChatComposer> 表示「ChatComposer 组件实例的类型」，
// 这样 composerRef.value 上才有 focus() 方法可供调用和类型检查。
// 【JS】删掉尖括号类型，写成 `const composerRef = ref(null)`。
const composerRef = ref<InstanceType<typeof ChatComposer> | null>(null)

// 点击「推荐问题」时：把问题填进输入框，并在 DOM 更新后聚焦输入框。
function applyTip(text: string) {
  // 【TS】`text: string` 标注参数；【JS】写成 `function applyTip(text) {`
  input.value = text
  // nextTick：等 Vue 把 input 的新值渲染到 textarea 之后再聚焦，
  // 否则可能聚焦到旧内容上。
  nextTick(() => composerRef.value?.focus()) // 【TS】【JS】一样（`?.` 可选链是 JS 语法）
}

// 会话 ID 输入框失焦/回车（change 事件）时触发：
// 交给逻辑层做「空值归一化 + 清空当前消息」。
function handleConversationChange() {
  onConversationChange()
}

// 清空会话：先调用逻辑层，再用 Element Plus 的 ElMessage 弹一条成功提示。
// ElMessage 由 unplugin-auto-import 自动引入，无需手写 import。
async function handleClear() {
  await clearChat()
  ElMessage.success('已清空当前会话')
}

// 监听 sending 从 true → false（一轮对话结束），让输入框重新获得焦点，
// 方便用户连续输入。prev && !now 保证只在「结束」这一刻触发，而不是开始。
watch(sending, (now, prev) => {
  // 【TS】【JS】一样（参数类型由 TS 自动推断）
  if (prev && !now) nextTick(() => composerRef.value?.focus())
})
</script>

<template>
  <!-- section.chat-view：聊天页的根容器（样式里用竖向 flex 分成上中下三段） -->
  <section class="chat-view">
    <!-- 顶部工具条：会话 ID、RAG 开关、清空（品牌/导航在布局层） -->
    <!-- v-model:conversation-id 是「自定义双向绑定」：
         等价于 :conversation-id="conversationId" + @update:conversation-id="conversationId = 值"
         即：把父组件的值传进去，子组件改了再自动同步回来。 -->
    <ChatHeader
      v-model:conversation-id="conversationId"
      :use-rag="useRag"
      @toggle-rag="toggleRag"
      @clear="handleClear"
      @change="handleConversationChange"
    />

    <!-- 中间消息区：只接收 messages，点击推荐问题时抛出 apply-tip 事件 -->
    <!-- :messages 是给子组件传数据（props）；@apply-tip 是监听子组件抛出的自定义事件 -->
    <ChatMessageList :messages="messages" @apply-tip="applyTip" />

    <!-- 底部输入区：v-model 双向绑定 input，sending 控制按钮显示「发送/停止」 -->
    <!-- ref="composerRef" 把子组件实例存起来，方便在 JS 里调用它的 focus() 方法 -->
    <ChatComposer ref="composerRef" v-model="input" :sending="sending" @send="send" @stop="stop" />
  </section>
</template>

<style scoped lang="scss">
/* 聊天页容器：用「竖向 flex」把页面分成上、中、下三段
   （顶部工具条 ChatHeader / 中间消息区 ChatMessageList / 底部输入区 ChatComposer）。
   每段自己再单独布局，互不干扰。 */
/* 【SCSS】`lang="scss"` 让 Vite 用 Sass 编译本段样式；【CSS】去掉 lang="scss"，并把下面注释里提到的嵌套/mixin 展开成纯 CSS。 */
.chat-view {
  display: flex; /* 弹性布局 【CSS】一样 */
  flex-direction: column; /* 竖向排列 【CSS】一样 */
  flex: 1; /* 占满布局剩下的高度 【CSS】一样 */
  min-height: 0; /* 允许中间消息区内部滚动（flex 的常见坑，必须写）【CSS】一样 */
}
</style>
