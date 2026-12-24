// ============================================================================
// commitlint 配置 —— 校验 git 提交信息是否符合「约定式提交」
// ----------------------------------------------------------------------------
// 允许的格式：type(scope): 描述
//   type：feat / fix / docs / style / refactor / perf / test / chore / ci / build / revert
//   例：feat(chat): 支持停止生成
// 由 .husky/commit-msg 钩子在提交时自动调用。
// ============================================================================
export default {
  extends: ['@commitlint/config-conventional']
}
