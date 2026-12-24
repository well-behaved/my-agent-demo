<script setup lang="ts">
// ============================================================================
// 消息列表组件 ChatMessageList
// ----------------------------------------------------------------------------
// 负责渲染消息气泡、空状态推荐问题，以及「自动滚动到底部」。
// 只接收 messages，点击推荐问题时抛出 apply-tip 事件。
// ============================================================================
// 【TS】lang="ts" 表示用 TS；【JS】去掉 lang="ts"。

import { ref, watch, nextTick } from 'vue'
// 【TS 说明】import type 只引入「类型」，不会打包进最终代码。
// 【JS】没有类型可引入，直接删掉这一行。
import type { ChatMessage } from '../composables/useChat'

// messages：消息数组（来自父组件的 useChat）
// 【TS】`defineProps<{ messages: ChatMessage[] }>()` 用泛型声明 props 的类型；【JS】换成对象写法：
//   const props = defineProps({ messages: { type: Array, required: true } })
const props = defineProps<{
  messages: ChatMessage[] // 【TS】messages 是 ChatMessage 数组；【JS】对象式里用 `messages: { type: Array, required: true }`
}>()

// 点击推荐问题时通知父组件（父组件负责填入输入框并聚焦）
// 【TS】泛型里写「事件名: [参数类型列表]」；【JS】换成数组写法：`const emit = defineEmits(['apply-tip'])`
const emit = defineEmits<{
  'apply-tip': [tip: string] // 【TS】事件带一个 string 参数 tip；【JS】数组式只写事件名
}>()

// 空状态时展示的推荐问题（点击后填入输入框）
const tips = [
  // 【TS】【JS】一样（TS 自动推断为 string[]）
  '上海现在天气如何？',
  '帮我算 (23 + 45) * 2',
  '现在几点了？Asia/Shanghai',
  'Spring AI 的聊天记忆是什么？'
]

// 指向滚动容器，用于控制滚动位置。
// 【TS 说明】ref<HTMLElement | null> 表示它装的是「一个 DOM 元素或空」。
// 【JS】删掉尖括号，写成 `const chatEl = ref(null)`。
const chatEl = ref<HTMLElement | null>(null)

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
watch(() => props.messages.map((m) => m.content.length).join(','), scrollBottom) // 【TS】【JS】一样（参数类型自动推断）
</script>

<template>
  <!-- ref="chatEl"：给这个 <main> 打「引用名」，JS 里可用 chatEl.value 拿到它，控制滚动 -->
  <main ref="chatEl" class="chat-messages">
    <!-- 空状态：没有任何消息时展示介绍 + 推荐问题 -->
    <!-- v-if="messages.length === 0"：数组长度为 0（还没消息）时才显示 -->
    <div v-if="messages.length === 0" class="empty">
      这是一个同时具备 <b>多轮记忆</b>、<b>工具调用</b> 与 <b>RAG</b> 的助手。<br />
      试着问它天气、算术、时间，或者 Spring AI 相关问题。
      <div class="tips">
        <!-- v-for：循环 tips 数组，每项叫 tip，生成一个推荐问题胶囊；
             @click="emit('apply-tip', tip)"：点击时通知父组件「用户点了这条问题」。 -->
        <span v-for="tip in tips" :key="tip" class="tip" @click="emit('apply-tip', tip)">{{
          tip
        }}</span>
      </div>
    </div>

    <!-- 消息列表：role 决定样式（user/bot），streaming 时显示闪烁光标 -->
    <!-- :class="msg.role"：把消息角色（user/bot）作为类名，样式里据此区分头像颜色 -->
    <div v-for="msg in messages" :key="msg.id" class="msg" :class="msg.role">
      <!-- {{ msg.role === 'user' ? '🧑' : '🤖' }}：三元表达式，用户显示 🧑，机器人显示 🤖 -->
      <div class="avatar">{{ msg.role === 'user' ? '🧑' : '🤖' }}</div>
      <!-- {{ msg.content }} 显示文字；v-if="msg.streaming" 正在输出时才显示闪烁光标 -->
      <div class="bubble">{{ msg.content }}<span v-if="msg.streaming" class="cursor"></span></div>
    </div>
  </main>
</template>

<style scoped lang="scss">
/* ==========================================================================
   消息列表样式（SCSS + scoped：只作用于本组件）
   ========================================================================== */
/* 【SCSS】@use 引入 mixins 文件的变量/mixin；【CSS】无此能力，需展开手写。 */
@use '../assets/styles/mixins' as *;

/* 消息滚动区：占满中间区域，内容超出时可上下滚动 */
.chat-messages {
  /* 【SCSS】@include scroll-y 展开成 flex:1 + min-height:0 + overflow-y:auto 三行；【CSS】手动写这三行。 */
  @include scroll-y; /* flex:1 + min-height:0 + overflow-y:auto（mixin） */
  width: 100%;
  max-width: var(--content-max-width); /* 最宽 880px，居中（--xxx 是原生 CSS 变量）*/
  margin: 0 auto;
  padding: 26px 18px 0; /* 上 26、左右 18、下 0（底部由输入区负责留白） */
  display: flex;
  flex-direction: column; /* 消息竖着一条条往下排 */
  gap: 14px; /* 消息之间的间距 */
}

/* 单条消息：头像 + 气泡 */
.msg {
  display: flex; /* 头像和气泡横向排 */
  gap: 10px;
  align-items: flex-start; /* 顶部对齐 */
  animation: fade $transition-base ease; /* 【SCSS】$transition-base 是 SCSS 变量=0.2s，编译后写死；【CSS】这里直接写 0.2s */

  /* 头像方块（嵌套：编译为 `.msg .avatar`）【CSS】需写 `.msg .avatar` */
  .avatar {
    width: 30px;
    height: 30px;
    border-radius: 9px; /* 圆角 */
    flex: none; /* 固定大小，不参与伸缩 */
    display: flex;
    align-items: center; /* 让里面的 emoji 水平居中 */
    justify-content: center; /* 垂直居中 */
    font-size: 15px;
  }

  /* 消息气泡 */
  .bubble {
    background: var(--panel);
    border: 1px solid var(--line);
    border-radius: 12px;
    padding: 12px 15px;
    font-size: 14px;
    line-height: 1.75;
    white-space: pre-wrap; /* 保留文本里的换行，同时超长时自动换行 */
    word-break: break-word; /* 超长的英文/链接也会强制换行，不会撑破气泡 */
    max-width: 100%;
  }

  /* 用户消息：头像与气泡用不同的蓝调区分（&.user 编译为 `.msg.user`，
     其内的 .avatar / .bubble 编译为 `.msg.user .avatar` 等） */
  /* 【SCSS】`&` = 当前选择器 .msg 本身 → `.msg.user`；【CSS】写成 `.msg.user`。 */
  &.user {
    .avatar {
      background: linear-gradient(135deg, #3b5bd0, #5b8cff); /* 135° 方向的线性渐变（蓝） */
    }

    .bubble {
      background: var(--bubble-user-bg);
      border-color: var(--bubble-user-border);
    }
  }

  /* 机器人头像：绿色渐变（&.bot .avatar 编译为 `.msg.bot .avatar`） */
  &.bot .avatar {
    background: linear-gradient(135deg, #1f5c45, #3ecf8e);
  }
}

/* @keyframes 定义「淡入」动画：
   from（起始）半透明并略微下移 → to（结束）完全不透明、回到原位。 */
@keyframes fade {
  from {
    opacity: 0; /* 完全透明 */
    transform: translateY(4px); /* 向下偏 4px */
  }
  to {
    opacity: 1; /* 完全不透明 */
    transform: none; /* 回到正常位置 */
  }
}

/* 流式生成时的「闪烁光标」（消息还在一个字一个字输出时显示） */
.cursor {
  display: inline-block; /* 既能设置宽高，又能跟文字排在一行 */
  width: 7px;
  height: 15px;
  background: var(--accent);
  vertical-align: -2px; /* 微调竖直位置，和文字对齐 */
  margin-left: 2px;
  animation: blink 1s steps(2) infinite; /* 播放 blink 动画：每 1 秒循环一次 */
}

/* 闪烁动画：到一半时变透明，形成「一亮一灭」的光标效果 */
@keyframes blink {
  50% {
    opacity: 0;
  }
}

/* 空状态（一条消息都还没有时）：整体居中 */
.empty {
  margin: auto; /* 四周 auto，在 flex 容器里实现居中 */
  text-align: center;
  color: var(--muted);
  font-size: 13.5px;
  line-height: 2;

  /* 空状态里加粗的关键词，用更亮的颜色（编译为 `.empty b`）【CSS】写 `.empty b` */
  b {
    color: var(--text);
  }
}

/* 推荐问题：一组小胶囊，自动换行并居中 */
.tips {
  display: flex;
  flex-wrap: wrap; /* 放不下就换行 */
  gap: 8px;
  justify-content: center; /* 水平居中 */
  margin-top: 14px;
}

/* 单个推荐问题胶囊 */
.tip {
  /* 【SCSS】@include pill(...) 展开成 边框+底色+圆角+手型+不可选中；【CSS】手动写这 5 行。 */
  @include pill(var(--panel)); /* 胶囊外观（mixin），底色用 --panel */
  padding: 6px 13px;
  font-size: 12.5px;

  /* 悬停时边框和文字变蓝（&:hover 编译为 `.tip:hover`）【CSS】写 `.tip:hover` */
  &:hover {
    border-color: var(--accent-strong);
    color: var(--accent);
  }
}
</style>
