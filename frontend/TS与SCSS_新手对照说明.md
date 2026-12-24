# TS 与 SCSS 对照说明（面向完全新手）

> 本文档把本项目里**每一处 TypeScript** 和 **每一处 SCSS** 用法拆成小知识点，
> 每个知识点都给你两栏：
> - **现在怎么写**（TS / SCSS 的写法）
> - **不用它怎么写**（纯 JS / 纯 CSS 的写法，以及代价）
>
> 结论先说：
> - **TypeScript = JavaScript + 类型标注 + 编译检查**。去掉类型标注后，代码几乎一样；区别只是「少了报错时的保护」。
> - **SCSS = CSS + 编程能力（变量、嵌套、复用片段）**。SCSS 在打包时会被编译成普通 CSS，浏览器只认识普通 CSS。

---

# 目录

- [第一部分：TypeScript](#第一部分typescript)
  - [1. 配置文件（不是页面代码）](#1-配置文件不是页面代码)
  - [2. 类型标注基础](#2-类型标注基础)
  - [3. interface / type（描述「数据长什么样」）](#3-interface--type描述数据长什么样)
  - [4. 函数签名：参数类型 + 返回类型](#4-函数签名参数类型--返回类型)
  - [5. ref<T>()：给响应式变量标注类型](#5-reft给响应式变量标注类型)
  - [6. import type（只引入类型）](#6-import-type只引入类型)
  - [7. 泛型尖括号 defineProps<{...}>()](#7-泛型尖括号-defineprops)
  - [8. withDefaults（给可选参数默认值）](#8-withdefaults给可选参数默认值)
  - [9. defineEmits<{...}>（声明事件）](#9-defineemits声明事件)
  - [10. as 类型断言 & unknown](#10-as-类型断言--unknown)
  - [11. instanceof（判断是不是某种对象）](#11-instanceof判断是不是某种对象)
  - [12. | null（联合类型：可有可无）](#12--null联合类型可有可无)
- [第二部分：SCSS](#第二部分scss)
  - [1. SCSS 变量（$ 开头）](#1-scss-变量--开头)
  - [2. CSS 变量（-- 开头，其实是原生 CSS）](#2-css-变量----开头其实是原生-css)
  - [3. @mixin / @include（可复用的样式块）](#3-mixin--include可复用的样式块)
  - [4. @use（引入其它 scss 文件）](#4-use引入其它-scss-文件)
  - [5. 嵌套（含 & 符号）](#5-嵌套含--符号)
  - [6. SCSS 嵌套 → 编译成纯 CSS 对比](#6-scss-嵌套--编译成纯-css-对比)
  - [7. 各 scss 文件整体作用](#7-各-scss-文件整体作用)

---

# 第一部分：TypeScript

## 0. 先理解一个大前提

TypeScript 和 JavaScript 的关系，就像「带标尺的图纸」和「盖出来的房子」。

- `.ts` 文件里写的代码，最后都会被一个叫 **tsc / esbuild** 的工具「翻译」成 `.js`，浏览器才能运行。
- TS 的核心动作：**在代码里多写一些「类型说明」，让编辑器在你写代码时就帮你检查有没有写错**。运行时这些类型会被**全部删掉**，浏览器里跑的纯是 JS。

下面所有知识点，本质都是「在 JS 基础上加了类型说明」。

---

## 1. 配置文件（不是页面代码）

### `tsconfig.json`

**它是什么：** 告诉 TypeScript「按什么规则检查代码、认哪些文件」。它不是前端页面，只是 TS 的「配置开关」。

```json
{
  "extends": "@vue/tsconfig/tsconfig.dom.json",
  "include": ["src/**/*.ts", "src/**/*.vue", "vite.config.ts"],
  "compilerOptions": {
    "types": ["node"]
  }
}
```

- `extends`：继承一套别人写好的推荐配置（不用自己从头设一堆选项）。
- `include`：只检查匹配到的这些文件（`*.ts` 所有 ts 文件、`*.vue` 组件、`vite.config.ts` 等）。
- `types: ["node"]`：让 TS 认识 Node 相关的全局类型（比如 `vite.config.ts` 里用到的 `path`、`process`）。

**不用 TS 会怎样：** 这个项目就没法用 TS 了。JS 项目可以没有这个文件（或只留一个 `jsconfig.json` 给编辑器看）。没有它 = 失去静态类型检查，写错代码只能等运行报错才发现。

### `env.d.ts`

**它是什么：** 一个空的类型声明文件（只有一行三斜线指令）。

```ts
/// <reference types="vite/client" />
```

意思是「让 TS 认识 Vite 提供的全局类型（比如 `import.meta.env`）」，并让 `.vue` 文件能被 vue-tsc 做类型检查。

**不用 TS 会怎样：** 删掉即可，JS 里也不需要这行。它的唯一作用就是「喂类型给 TS」，纯 JS 用不上。

---

## 2. 类型标注基础

最常见的就是给变量、参数、返回值标一个「类型」。写在名字后面，中间用 `:` 隔开。

### 字符串 / 数字 / 布尔

**TS 写法：**

```ts
const conversationId: string = 'default'
const timeout: number = 10000
const useRag: boolean = false
```

读法：`conversationId` 是一个 **string（字符串）**，初值是 `'default'`。

**不用 TS（纯 JS）：**

```js
const conversationId = 'default'
const timeout = 10000
const useRag = false
```

👉 注意：**纯 JS 里根本不用写 `: string` 这些**，值本身就能看出类型。TS 加类型标注的价值在于：如果你不小心写成 `conversationId = 123`（数字），TS 会立刻标红报错；JS 则不会发现，直到出问题。

---

## 3. interface / type（描述「数据长什么样」）

`interface` 和 `type` 用来给「一个对象的形状」起名字。这是 TS 最有用的功能之一。

### interface（对象结构）

**TS 写法（来自 `api/assistant.ts`）：**

```ts
export interface AssistantPayload {
  conversationId: string
  message: string
  useRag: boolean
}
```

读法：定义一个叫 `AssistantPayload` 的对象，**必须**有 `conversationId`(字符串)、`message`(字符串)、`useRag`(布尔) 三个字段。

`export` 表示「别的文件可以 `import` 它」。

**不用 TS（纯 JS）：** interface 在 JS 里**完全不存在**，直接删掉就行，JS 没这个概念：

```js
// 纯 JS 里，接口只是「约定」，靠注释说明，没有任何强制力
// 约定：payload 需要有 conversationId / message / useRag
function streamAssistant(payload, options) { /* ... */ }
```

👉 代价：JS 里没人检查 `payload` 到底有没有 `useRag` 这个字段。调用方写错字段名，JS 不会报错，运行时才炸。TS 会在写代码时就提示。

### type 联合类型（只能是这几个值之一）

**TS 写法（来自 `useChat.ts`）：**

```ts
export type ChatRole = 'user' | 'bot'
```

读法：`ChatRole` 这个类型，**要么是 `'user'`，要么是 `'bot'`**，不能是别的字符串。`|` 读作「或」（叫「联合类型 union」）。

**不用 TS（纯 JS）：** 同样没有这个概念，只能靠约定：

```js
// 纯 JS：role 只能是 'user' 或 'bot'，但没人强制
const role = 'user'
```

👉 代价：JS 里如果你不小心写 `role = 'useer'`（拼错），TS 会立刻报错，JS 不会发现，直到逻辑出错。

---

## 4. 函数签名：参数类型 + 返回类型

给函数标注「参数是什么类型、返回值是什么类型」，写在参数后面和函数名后面。

**TS 写法（来自 `api/assistant.ts`）：**

```ts
export function parseEvent(raw: string): string {
  return raw.split('\n').filter(/* ... */).join('\n')
}
```

拆开看：
- `raw: string` → 参数 `raw` 是字符串。
- `): string {` → 这个函数**返回一个字符串**。
- `export function` → 这个函数能被别的文件用。

另一个 `async` 函数：

```ts
export async function streamAssistant(
  payload: AssistantPayload,
  { signal, onData }: StreamOptions = {}
): Promise<void> { /* ... */ }
```

- `async` → 表示这是个异步函数（内部用 `await`）。
- `payload: AssistantPayload` → 参数 payload 要符合前面定义的那个 interface。
- `{ signal, onData }: StreamOptions` → 参数是**一个对象**，按 `StreamOptions` 结构来；`= {}` 是默认值（不传时就是空对象）。
- `Promise<void>` → 返回类型：一个「将来才有值」的异步结果，而且这个结果**没有实际返回值**（`void`）。可以理解成「干完活就完，不返回东西」。

**不用 TS（纯 JS）：**

```js
export function parseEvent(raw) {
  return raw.split('\n').filter(/* ... */).join('\n')
}

export async function streamAssistant(payload, { signal, onData } = {}) {
  /* ... */
}
```

👉 区别：**纯 JS 去掉所有 `: string`、`: AssistantPayload`、`: Promise<void>` 就行**。逻辑一模一样，只是丢了「类型保护」。这也是为什么很多人觉得「TS 就是 JS 到处冒冒号」。

---

## 5. ref<T>()：给响应式变量标注类型

Vue 的 `ref` 创建「响应式变量」。尖括号 `<T>` 是 TS 的**泛型语法**，用来告诉 TS「这个 ref 里装的是什么类型的数据」。

**TS 写法（来自 `useChat.ts`）：**

```ts
const messages = ref<ChatMessage[]>([]) // 装一个「ChatMessage 数组」
const input = ref('')                    // 初值是空字符串，TS 自动推断是 string
```

- `ref<ChatMessage[]>` → 这个 ref 里装的是 `ChatMessage[]`（ChatMessage 的数组，`[]` 表示数组）。
- 第二行没写 `<string>`，因为 TS 能从初值 `''` 自动推断出是字符串，**简单情况可以不标**。

**不用 TS（纯 JS）：** 尖括号及其里的类型全部删掉：

```js
const messages = ref([]) // 只是空数组，TS 不检查你往里塞什么
const input = ref('')
```

👉 代价：纯 JS 里你往 `messages` 里塞任何东西都不报错（比如塞个字符串），TS 会拦你。注意：`ref` 本身是 **Vue 的函数**，跟 TS 无关，JS 里照样能用。

---

## 6. import type（只引入类型）

**TS 写法（来自 `ChatMessageList.vue`）：**

```ts
import type { ChatMessage } from '../composables/useChat'
```

- `import { ... }` → 从别的文件「拿东西进来」。
- 关键是 **`type`** 这个关键字：表示「我只要 `ChatMessage` 这个**类型**，不要它的运行代码」。因为类型在编译后就没了，用 `import type` 能让打包工具把它彻底移除。

**不用 TS（纯 JS）：** 直接删掉这一行。因为纯 JS 里没有「类型」可导入：

```js
// 删掉 import type 那一行
// 如果你只是想让编辑器有提示，可以写成普通 import（但通常没必要）
```

---

## 7. 泛型尖括号 defineProps<{...}>()

Vue 3 里声明「这个组件接收哪些 props」的现代化写法，用 TS 的类型标注写。

**TS 写法（来自 `ChatMessageList.vue`）：**

```ts
const props = defineProps<{
  messages: ChatMessage[]
}>()
```

读法：这个组件接收一个叫 `messages` 的 prop，类型是 `ChatMessage 数组`。外面那对尖括号 `<{...}>` 是**内联地直接写类型结构**（没单独起 interface 名）。

**不用 TS（纯 JS）：** 换成**对象写法**，把类型信息改成运行时默认值：

```js
const props = defineProps({
  messages: { type: Array, required: true } // 用「类型 + 是否必填」描述
})
```

👉 区别：
- TS 版是**编译期类型标注**（运行时消失，不能设默认值）。
- JS 版是**运行时校验对象**（真的会检查传进来的值是不是数组）。两种写法目的不同，但都能「说明 props 长什么样」。

---

## 8. withDefaults（给可选参数默认值）

配合上面的写法，给**可选的** props 指定默认值。

**TS 写法（来自 `ChatComposer.vue`）：**

```ts
withDefaults(
  defineProps<{
    modelValue?: string   // ? 表示「可选，可不传」
    sending?: boolean
  }>(),
  { modelValue: '', sending: false } // 默认值：不传时 modelValue=''、sending=false
)
```

- `?` → 这个 prop 是可选的。
- 第二个参数 `{ modelValue: '', sending: false }` → 没传时的兜底默认值。

**不用 TS（纯 JS）：** 用 Vue 的**对象式 props**，把默认值用 `default` 字段写：

```js
defineProps({
  modelValue: { type: String, default: '' },
  sending: { type: Boolean, default: false }
})
```

👉 效果类似（都能设默认值），只是语法不同。JS 对象式还能顺带做运行时类型校验。

---

## 9. defineEmits<{...}>（声明事件）

声明「这个组件会向父组件抛出哪些事件」，括号里写事件名和参数类型。

**TS 写法（来自 `ChatHeader.vue`）：**

```ts
const emit = defineEmits<{
  'update:conversationId': [value: string]  // 事件名 + 参数类型
  'toggle-rag': []      // 不带参数，空方括号
  clear: []
  change: []
}>()
```

- `'update:conversationId': [value: string]` → 抛出一个叫 `update:conversationId` 的事件，**携带一个字符串参数** `value`。
- `[]` → 这个事件不带参数。

**不用 TS（纯 JS）：** 用对象 + 数组描述：

```js
const emit = defineEmits([
  'update:conversationId', // 直接列事件名
  'toggle-rag',
  'clear',
  'change'
])
```

👉 区别：TS 版还能标出事件**参数类型**；JS 版只能列事件名。事件本身（`emit('clear')`）的调用方式两种完全一样。

---

## 10. as 类型断言 & unknown

### `as`（类型断言）

当你比 TS 更清楚某个值是什么类型时，用它「强制告诉 TS」。

**TS 写法（来自 `router/index.ts`）：**

```ts
const title = to.meta.title as string | undefined
```

读法：`to.meta.title` 的默认类型是「未知」，我用 `as string | undefined` **断言**它是「字符串或没有」。`string | undefined` 就是「字符串或 undefined」。

**不用 TS（纯 JS）：** 删掉 `as ...`，直接取值：

```js
const title = to.meta.title
```

### `unknown`（未知类型）

**TS 里 `catch (err)` 捕获的 `err` 默认是 `unknown`（未知）**，TS 规定：不先确认它是什么，就不能随便读它的属性。这是防止你误用。

**TS 写法（来自 `useChat.ts`）：**

```ts
} catch (err) {
  if (err instanceof Error && err.name === 'AbortError') { /* ... */ }
  const message = err instanceof Error ? err.message : String(err)
}
```

- 先用 `err instanceof Error` 判断「err 是不是一个 Error 对象」，是的话才安全读 `err.message`。
- 如果不是 Error，就用 `String(err)` 兜底转成字符串。

**不用 TS（纯 JS）：** 直接读，不需要判断：

```js
} catch (err) {
  const message = err.message || String(err) // JS 里随便读，但不安全
}
```

👉 TS 强制你写 `instanceof` 判断，是为了防止 `err` 根本没有 `.message` 属性时崩掉。JS 里能少写，但风险自负。

---

## 11. instanceof（判断是不是某种对象）

`x instanceof Error` 读作「x 是不是一个 Error 类的实例」。用来在运行时判断对象的真实类型。这个 JS 里也有（不是 TS 专属），只是 TS 里配合 `unknown` 用得多。

**TS 写法：**

```ts
if (err instanceof Error) { /* err 此时被 TS 确认为 Error，可读 .message */ }
```

**不用 TS（纯 JS）：** 写法几乎一样：

```js
if (err instanceof Error) { /* ... */ }
```

👉 这行本身 JS/TS 通用，区别只在 TS 会帮你收窄类型。

---

## 12. | null（联合类型：可有可无）

类型后面加 `| null`，表示「这个值可能是 X，也可能是 null（空）」。

**TS 写法（来自 `useChat.ts`）：**

```ts
let controller: AbortController | null = null
```

读法：`controller` 要么是个 `AbortController`（取消请求用的控制器），要么是 `null`。初值是 `null`。

配套用到的可选链 `?.`（JS 也有）：

```ts
if (controller) controller.abort() // 先确认不是 null，再调用
```

**不用 TS（纯 JS）：**

```js
let controller = null
if (controller) controller.abort()
```

👉 `| null` 是纯 TS 的类型标注，JS 里删掉即可。`?.`（可选链）JS 里也有，不用改。

---

### 本部分小结：TS → JS 的「去 TS 化」套路

1. **删掉所有 `: 类型`**（变量、参数、返回值）。
2. **删掉 `interface` / `type` 定义整段**（JS 没这概念）。
3. **删掉 `import type`**。
4. **尖括号泛型 `<T>`** → 删掉尖括号（`ref<T>()` → `ref()`）。
5. **`as XXX`** → 删掉（`x as Foo` → `x`）。
6. **`defineProps<{...}>()`** → 换成 `defineProps({ ... })` 对象式。
7. **`withDefaults(..., {...})`** → 对象式里用 `default:` 字段。
8. **`defineEmits<{...}>()`** → 换成 `defineEmits(['a', 'b'])` 数组式。
9. `unknown` 相关的 `instanceof` 判断 → 可删，直接读（但不安全）。

> 一句话：**TS 的所有类型标注在编译后都会消失，剩下的就是纯 JS。** 所以「不用 TS」=「把上面这些类型说明删掉」。

---
---

# 第二部分：SCSS

## 0. 先理解一个大前提

SCSS 是「CSS 的增强版」，多了变量、嵌套、复用片段等**编程能力**。关键点：

- 你写的是 `.scss`，但**浏览器不认识 SCSS**，只认识 `.css`。
- 打包工具（Vite）会在构建时**把 SCSS 编译成普通 CSS**，再交给浏览器。

所以「不用 SCSS」=「直接写普通 CSS」= 放弃变量/嵌套/复用，全部手动展开。

下面每个 SCSS 特性，我都给出「SCSS 写法」和「编译后的纯 CSS 长什么样」，你能直观看到区别。

---

## 1. SCSS 变量（$ 开头）

SCSS 变量在**编译时**就被替换成具体值（写死的常量）。

**SCSS 写法（来自 `_mixins.scss`）：**

```scss
$radius-card: 14px;      // 卡片圆角
$radius-control: 8px;    // 输入框圆角
$transition-base: 0.2s;  // 常规过渡时长
```

使用：

```scss
.card {
  border-radius: $radius-card;
}
```

**不用 SCSS（纯 CSS）：** 没有变量，直接写死数字，哪里用到就在哪里复制一遍：

```css
.card {
  border-radius: 14px; /* 直接写死，想统一改圆角得一个个文件找 */
}
```

👉 代价：项目里几十处圆角，全都要手动改成 `14px`，很容易漏。SCSS 变量改一处，全站生效。

---

## 2. CSS 变量（-- 开头，其实是原生 CSS）

**注意：** `--xxx` 这种「CSS 自定义属性」不是 SCSS 的，它是**原生 CSS 就有的**！所以「不用 SCSS」也照样能用。

**写法（来自 `tokens.scss`）：**

```css
:root {
  --bg: #0f1117;        /* 页面背景色 */
  --text: #e6e9ef;      /* 主文字颜色 */
  --content-max-width: 880px;
}
```

- `:root` → 网页最外层（`<html>`），在这里定义的变量全站可用。
- 使用：`color: var(--text);` → 取出 `--text` 的值。

**不用 SCSS 也会这样写（因为本来就是原生 CSS）：**

```css
body {
  color: var(--text); /* 完全一样 */
}
```

👉 区别：
- **CSS 变量（`--`）**：能在**运行时**改（比如做深色/浅色主题切换）。纯 CSS 就有。
- **SCSS 变量（`$`）**：编译时就写死，不能运行时改。是 SCSS 独有的。

项目里颜色用 CSS 变量（为了以后能换主题），圆角/过渡时长用 SCSS 变量（构建时定死就行）。这是个很讲究的分工。

---

## 3. @mixin / @include（可复用的样式块）

- `@mixin 名字 { ... }` → **定义**一段可复用的样式。
- `@include 名字;` → **使用**这段样式（把它「塞进」当前位置）。

**SCSS 写法（来自 `_mixins.scss`）：**

```scss
@mixin card-surface($radius: $radius-card) {
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: $radius;
}
```

- 括号里的 `$radius: $radius-card` → 这是个**带默认值的参数**（默认用卡片圆角，调用时也能传别的）。

使用：

```scss
.card {
  @include card-surface;      // 用默认圆角
}
// 也能传参覆盖：
.tip {
  @include card-surface(20px); // 用 20px 圆角
}
```

**不用 SCSS（纯 CSS）：** 没有 mixin，只能**把这几行样式复制粘贴**到每个用到的地方：

```css
.card {
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: 14px;
}
.tip {
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: 20px; /* 又复制一遍，只是圆角不同 */
}
```

👉 代价：同样的 `background + border` 到处复制。以后想改边框颜色，得改几十处。用 mixin 只需改一处。

> 补充：CSS 现在有个新特性 `@apply`（实验性）想解决这个问题，但浏览器支持还不稳，所以项目用了 SCSS mixin。

---

## 4. @use（引入其它 scss 文件）

SCSS 用 `@use` 把别的 scss 文件「引入」当前文件，才能用里面的变量/mixin。

**SCSS 写法（来自组件 `<style>` 块，如 `ChatMessageList.vue`）：**

```scss
@use '../assets/styles/mixins' as *;
```

- `@use '路径'` → 引入那个文件。
- `as *` → 「不用加前缀，直接写 `card-surface` 就行」。如果不写 `as *`，就得写 `mixins.card-surface`。

**不用 SCSS（纯 CSS）：** CSS 也有自己的 `@import`，但用法和效果不同：

```css
@import '../assets/styles/mixins.css'; /* 但这样只能引入编译好的 CSS，用不了 $变量/mixin */
```

👉 因为 SCSS 的 `@use` 是「编译期合并」，能让当前文件**直接用**另一个文件的 `$变量` 和 `@mixin`。纯 CSS 的 `@import` 做不到「共享变量/mixin」，只能引入写好的样式。

---

## 5. 嵌套（含 & 符号）

SCSS 允许把**子元素的样式**写进父元素的大括号里，读起来更清楚。这是 SCSS 最好用的特性。

### 普通嵌套

**SCSS 写法：**

```scss
.hero {
  text-align: center;
  h1 {
    font-size: 26px;
  }
  p {
    color: var(--muted);
  }
}
```

**编译成纯 CSS：**

```css
.hero {
  text-align: center;
}
.hero h1 {
  font-size: 26px;
}
.hero p {
  color: var(--muted);
}
```

👉 看，SCSS 里缩进的 `h1`/`p` 被自动拼成了 `.hero h1`、`.hero p`。纯 CSS 得自己把完整选择器写一遍。

### `&` 符号（表示「当前选择器自己」）

`&` 代表「当前这个选择器」，常用来写**悬停**、**自身状态**。

**SCSS 写法：**

```scss
.send {
  background: blue;
  &:hover {
    background: red;
  }
  &.stop {
    background: green;
  }
}
```

**编译成纯 CSS：**

```css
.send {
  background: blue;
}
.send:hover {
  background: red;
}
.send.stop {
  background: green;
}
```

👉 `&:hover` → `.send:hover`；`&.stop` → `.send.stop`（同时有 `send` 和 `stop` 两个类）。

还有 `&` 写在最前面表示「父选择器」：

```scss
.tip {
  &:hover { color: red; }
}
/* 编译成 .tip:hover */
```

---

## 6. SCSS 嵌套 → 编译成纯 CSS 对比（综合示例）

拿 `HomeView.vue` 里的一段做完整对比。

**SCSS 原文：**

```scss
.card {
  display: block;
  @include card-surface;
  @include interactive-lift;
  padding: 20px;

  .card-icon {
    font-size: 24px;
  }
  h3 {
    margin: 10px 0 6px;
  }
  p {
    color: var(--muted);
  }
}
```

**编译后纯 CSS（浏览器实际收到的）：**

```css
.card {
  display: block;
  background: var(--panel);        /* 来自 @include card-surface */
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 20px;
  /* @include interactive-lift 展开的两行 transition + :hover 略 */
}
.card .card-icon {
  font-size: 24px;
}
.card h3 {
  margin: 10px 0 6px;
}
.card p {
  color: var(--muted);
}
```

👉 一目了然：SCSS 是「简写 + 复用」，编译后变成「全部展开的长 CSS」。

---

## 7. 各 scss 文件整体作用

本项目的全局样式拆成了好几个文件，各司其职。它们不是 TS，但你要求「scss 也搞一下」，所以一并说明：

| 文件 | 作用 | 关键内容 |
|---|---|---|
| `tokens.scss` | **设计令牌**（颜色/字体/尺寸的总控） | `:root { --bg, --text, --accent... }` 全是 **CSS 变量** |
| `reset.scss` | **重置**浏览器默认样式差异 | `*{box-sizing:border-box}`、`[v-cloak]{display:none}` |
| `base.scss` | **全局地基**：body、#app 布局 | 渐变背景、flex 纵向布局 |
| `_mixins.scss` | **零件箱**：SCSS 变量 + mixin | `$radius-card`、`@mixin card-surface` 等（`_` 开头表示局部文件，不单独编译） |
| `utilities.scss` | **工具类**（拿来即用的原子类） | `.sr-only`（无障碍隐藏文字） |
| `index.scss` | **总入口**：按顺序 `@use` 上面所有文件 | main.ts 只 import 它一个 |

### `index.scss` 的引入顺序（为什么不能乱）

```scss
@use './tokens';     /* 1. 先有变量 */
@use './reset';      /* 2. 再清零浏览器默认 */
@use './base';       /* 3. 再铺全局地基 */
@use './utilities';  /* 4. 最后放工具类 */
```

**不用 SCSS（纯 CSS）：** 对应的是在 `index.html` 里**按顺序 `<link>` 引入多个 CSS 文件**，或直接把多个 CSS 文件的内容**按顺序合并成一个**。顺序逻辑一样（先变量、后清零、再基础、最后工具）。

---

### 本部分小结：SCSS → 纯 CSS 的「去 SCSS 化」套路

1. **`$变量`** → 把每个 `$radius-card` 替换成实际值 `14px`（手动展开）。
2. **`@mixin 名 { ... }` 定义** → 整段删除定义，在使用处**手动粘贴**里面的样式。
3. **`@include 名;`** → 替换成那段样式的**实际 CSS 内容**（带参数就代入）。
4. **`@use '文件' as *;`** → 删掉，改为**手动把被引入文件的变量/mixin 内容贴过来**，或用 CSS `@import`（仅限编译好的 CSS）。
5. **嵌套（子元素缩进）** → 展开成完整选择器（`.hero h1`）。
6. **`&:hover` / `&.active`** → 展开成 `.xxx:hover` / `.xxx.active`。
7. **`--` CSS 变量、`var()`** → **不用改**，这是原生 CSS。

> 一句话：**SCSS 在打包时会变成纯 CSS。** 「不用 SCSS」= 自己把所有变量展开、把 mixin 复制粘贴、把嵌套拍平。

---

## 最后：两张「速查表」

### TypeScript → JavaScript 速查

| TS 写法 | 纯 JS 写法 |
|---|---|
| `let x: string = 'a'` | `let x = 'a'` |
| `function f(a: number): void {}` | `function f(a) {}` |
| `interface Foo { a: string }` | （删除，用注释代替） |
| `type R = 'a' \| 'b'` | （删除，靠约定） |
| `ref<T>()` | `ref()` |
| `import type { X }` | （删除） |
| `defineProps<{ a: T }>()` | `defineProps({ a: {...} })` |
| `withDefaults(P, { a: 1 })` | 对象式 props 的 `default: 1` |
| `defineEmits<{ e: [] }>()` | `defineEmits(['e'])` |
| `x as Foo` | `x` |
| `err: unknown` + `instanceof` | 直接读 `err`（不安全） |

### SCSS → 纯 CSS 速查

| SCSS 写法 | 纯 CSS 写法 |
|---|---|
| `$radius: 14px;` + `border-radius: $radius;` | `border-radius: 14px;` |
| `@mixin x { ... }` + `@include x;` | 把 `...` 复制粘贴到使用处 |
| `@use 'f' as *;` | 手动合并 / CSS `@import`（仅限编译后 CSS） |
| `.a { .b { color: red; } }` | `.a .b { color: red; }` |
| `&:hover { }` | `.xxx:hover { }` |
| `--x: 1;` + `var(--x)` | **不用改**（原生 CSS） |

---

> 记住这两个「一句话」就够了：
> - **TS = JS + 类型标注**（类型编译后消失）。
> - **SCSS = CSS + 变量/嵌套/复用**（编译后展开成纯 CSS）。
