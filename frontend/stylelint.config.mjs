// ============================================================================
// Stylelint 配置 —— 检查 SCSS / CSS / .vue 里 <style> 的书写规范
// ----------------------------------------------------------------------------
// extends：官方推荐规则（含 SCSS 语法支持、.vue 单文件组件解析）
// rules：按项目实际情况放宽一些「风格类」规则，避免和 Prettier 打架
// ============================================================================
export default {
  extends: ['stylelint-config-standard-scss', 'stylelint-config-recommended-vue/scss'],
  rules: {
    // 以下多为「格式偏好」，交给 Prettier 统一处理，这里关掉避免重复报错
    'selector-class-pattern': null,
    'no-descending-specificity': null,
    'custom-property-pattern': null,
    'scss/dollar-variable-pattern': null,
    'scss/at-mixin-pattern': null,
    'scss/at-function-pattern': null,
    'scss/at-use-no-unnamespaced': null,
    'scss/no-global-function-names': null,
    'color-function-notation': null,
    'color-function-alias-notation': null,
    'alpha-value-notation': null,
    'color-hex-length': null,
    'value-keyword-case': null,
    'media-feature-range-notation': null,
    'declaration-property-value-no-unknown': null,
    // 教学注释较多，关闭「空行」类格式规则，避免与注释互相打架
    'comment-empty-line-before': null,
    'comment-whitespace-inside': null,
    'declaration-empty-line-before': null,
    'rule-empty-line-before': null,
    // 允许使用旧属性/关键字（如 clip、word-break: break-word），保持兼容
    'property-no-deprecated': null,
    'declaration-property-value-keyword-no-deprecated': null
  },
  ignoreFiles: ['dist/**', 'node_modules/**', 'coverage/**', 'src/main/resources/**']
}
