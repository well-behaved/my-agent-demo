<script setup lang="ts">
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
// 【TS】lang="ts" 表示用 TS；【JS】去掉 lang="ts"。

import { ref } from 'vue' // 【TS】【JS】一样

// modelValue：输入内容（配合 v-model）
// sending：是否正在发送（决定按钮显示「发送」还是「停止」）
// 【TS 说明】withDefaults 用来给可选 props 指定默认值，
// 等价于原来对象写法里的 default（modelValue 默认空串、sending 默认 false）。
// 【JS】整体换成对象写法：
//   defineProps({
//     modelValue: { type: String, default: '' },
//     sending: { type: Boolean, default: false }
//   })
withDefaults(
  defineProps<{
    modelValue?: string // 【TS】`?` 可选字符串；【JS】对象式 `{ type: String, default: '' }`
    sending?: boolean // 【TS】可选布尔；【JS】对象式 `{ type: Boolean, default: false }`
  }>(),
  { modelValue: '', sending: false } // 【TS】这里给可选 props 默认值；【JS】改为上面的 default 字段
)

// update:modelValue → 输入时同步给父组件
// send / stop       → 点击按钮或回车时触发
// 【TS】泛型声明事件及参数类型；【JS】换成数组：`const emit = defineEmits(['update:modelValue', 'send', 'stop'])`
const emit = defineEmits<{
  'update:modelValue': [value: string] // 【TS】带 string 参数；【JS】数组式只写事件名
  send: []
  stop: []
}>()

// 指向 textarea，用于自动增高和聚焦。
// 【TS 说明】明确告诉 TS 这是「一个 textarea 元素或空」。
// 【JS】删掉尖括号，写成 `const inputEl = ref(null)`。
const inputEl = ref<HTMLTextAreaElement | null>(null)

/** 根据内容自动调整 textarea 高度（先重置再按 scrollHeight 设置，最高 160px）。 */
function resizeInput() {
  const el = inputEl.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 160) + 'px'
}

/** 输入事件：同步内容给父组件，并触发自动增高。 */
function onInput(e: Event) { // 【TS】`e: Event` 标注事件类型；【JS】写成 `function onInput(e) {`
  // 【TS 说明】e.target 是 EventTarget，断言成 HTMLTextAreaElement 才能读 .value。
  // 【JS】去掉 `as HTMLTextAreaElement`，直接写 `emit('update:modelValue', e.target.value)`。
  emit('update:modelValue', (e.target as HTMLTextAreaElement).value)
  resizeInput()
}

/** 聚焦输入框（供父组件调用）。 */
function focus() {
  inputEl.value?.focus()
}

// 把 focus 暴露出去，父组件可通过 ref 调用：composerRef.value.focus()
defineExpose({ focus }) // 【TS】【JS】一样
</script>

<template>
  <footer class="chat-composer">
    <div class="inputbar">
      <!-- textarea：多行输入框。
           :value="modelValue"：把内容显示成父组件传进来的值；
           @input="onInput"：每次输入触发 onInput，把新内容同步回父组件。
           @keydown.enter.exact.prevent：按下 Enter（且不按 Shift 等）时触发 send；
             .exact 表示必须「只有 Enter」，.prevent 表示阻止默认的换行行为。 -->
      <textarea
        ref="inputEl"
        :value="modelValue"
        rows="1"
        placeholder="输入消息，Enter 发送，Shift+Enter 换行"
        @input="onInput"
        @keydown.enter.exact.prevent="emit('send')"
      ></textarea>

      <!-- 发送中显示「停止」（红色样式），否则显示「发送」 -->
      <!-- :class="{ stop: sending }"：sending 为真时加 stop 类（红色样式）；
           @click 用三元表达式：发送中就「停止」，否则「发送」。 -->
      <button
        class="send"
        :class="{ stop: sending }"
        @click="sending ? emit('stop') : emit('send')"
      >
        {{ sending ? '停止' : '发送' }}
      </button>
    </div>
    <div class="hint">
      Vue 3 + SSE 流式 · 记忆按会话 ID 隔离 · 模型能力不足时工具/RAG 可能不可用
    </div>
  </footer>
</template>

<style scoped lang="scss">
/* ==========================================================================
   输入区样式（SCSS + scoped：只作用于本组件）
   ========================================================================== */
/* 【SCSS】@use 引入 mixins 文件；【CSS】无此能力，需展开手写。 */
@use '../assets/styles/mixins' as *;

/* 底部输入区整体：居中、限制最大宽度 */
.chat-composer {
  padding: 14px 18px 22px; /* 上 14、左右 18、下 22 */
  width: 100%;
  max-width: var(--content-max-width); /* --xxx 是原生 CSS 变量 */
  margin: 0 auto; /* 水平居中 */
}

/* 输入条：一个圆角盒子，里面装着输入框 + 发送按钮 */
.inputbar {
  display: flex;
  gap: 10px;
  align-items: flex-end; /* 底部对齐（输入框变高时按钮仍贴底） */
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: $radius-card; /* 【SCSS】$radius-card 变量=14px，编译后写死；【CSS】这里直接写 14px */
  padding: 10px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.35); /* 投影：向下 8px、模糊 30px，做出浮起感 */

  /* 多行输入框（嵌套：编译成 `.inputbar textarea`）【CSS】写 `.inputbar textarea` */
  textarea {
    flex: 1; /* 占满按钮左边的剩余空间 */
    resize: none; /* 禁止用户手动拖动改变大小（由脚本自动增高） */
    border: none; /* 去掉默认边框，融入外面的圆角盒子 */
    background: transparent; /* 背景透明 */
    color: var(--text);
    font: inherit; /* 继承全局字体设置 */
    font-size: 14px;
    line-height: 1.6;
    outline: none; /* 去掉默认聚焦外框 */
    max-height: 160px; /* 最高 160px，超过就内部滚动 */
    min-height: 24px;
    padding: 6px 8px;

    /* &::placeholder 编译成 `.inputbar textarea::placeholder`：占位提示文字样式
       【SCSS】`&` = 当前选择器；【CSS】写 `.inputbar textarea::placeholder`。 */
    &::placeholder {
      color: #6b7385;
    }
  }
}

/* 发送按钮：渐变色背景 */
.send {
  background: linear-gradient(135deg, #4b7bff, #7c5cff); /* 蓝到紫的线性渐变 */
  border: none;
  color: #fff; /* 白字 */
  font-weight: 600; /* 加粗 */
  border-radius: 10px;
  padding: 10px 18px;
  font-size: 13.5px;
  cursor: pointer;

  /* 发送中状态：按钮变成「停止」，换成红色渐变（&.stop 编译为 `.send.stop`）
     【SCSS】`&.stop` = `.send.stop`；【CSS】写 `.send.stop`。 */
  &.stop {
    background: linear-gradient(135deg, #9a3b5a, #c2557a);
  }
}

/* 底部一行小提示文字 */
.hint {
  color: #6b7385;
  font-size: 11.5px;
  text-align: center; /* 居中 */
  margin-top: 8px;
}
</style>
