---
name: diff-fetch
description: >-
  拉取目标 Pull Request 的代码 diff 与变更文件清单，构建可供逐条审核的结构化上下文：
  通过 GitHub MCP 读取 PR 基本信息、变更文件、逐文件 patch 与 commit 列表，按文件归类并
  标记新增 / 删除 / 重命名，过滤无需审核的生成物 / lock file。当 code review 环节开始、
  需要以 PR diff 作为审核输入时使用；
  触发词：拉取 diff / 获取 PR 差异 / 变更文件清单 / 审核上下文 / diff fetch / pr diff。
metadata:
  agent: Code Review Agent
---

# diff-fetch — 拉取 PR diff 与变更清单，构建审核上下文

针对待审核的 Pull Request，通过 GitHub MCP 拉取 diff 与变更文件清单，并整理成按文件组织、带 patch 的结构化上下文，作为后续规范审核的唯一输入。本环节只拉取、不判定 —— 是否存在问题由 code-review-rules 环节判定。

| 维度 | 说明 |
|------|------|
| 定位 | 通过 MCP 拉取 PR diff + 变更文件清单，构建结构化审核上下文 |
| 输入 | 目标 PR（owner/repo/pull_number 或 PR URL）+ 团队 GitHub 配置 |
| 产出 | 结构化审核上下文：PR 元数据 + 逐文件变更（含 patch / status / 增删行数）+ commit 列表 |
| 边界 | 只做拉取与整理；不判定问题、不写评论、不改代码 |

## 0. 配置取值

`{profile}` 是当前 profile 文件名（不含扩展名，如 `app-prod` / `cms-test`），由调用方经 profile 选择环节解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在 → 停止，不要猜。

| 定位 | 配置键 |
|------|----|
| GHES 主机 | `profiles/{profile}.yaml` → `mcp.github.host` |
| 仓库 owner/org | `profiles/{profile}.yaml` → `mcp.github.org` |
| 目标仓库（`owner/name`） | `profiles/{profile}.yaml` → `mcp.github.repos.*.repo` —— 按 PR 所在仓库选择 |
| 免审文件匹配模式（可选） | `profiles/{profile}.yaml` → `review.ignore_globs` —— 命中的生成物 / lock file 不纳入审核上下文；若缺失则使用内置兜底清单 |

必需配置键缺失（TBD）→ 停止并索要；不要猜仓库。

## 1. 前置

| # | 条件 |
|---|------|
| 1 | 目标 PR 已知（owner/repo/pull_number，或可从 PR URL 解析） |
| 2 | GitHub MCP 认证可用（若 `mcp_auth` 失败则停止） |
| 3 | PR 处于可审核状态（open）；已合并 / 已关闭的 PR 仅在明确要求复盘时拉取，并注明其状态 |

## 2. 工作流

```
- S1 解析目标 PR（owner/repo/pull_number）
- S2 通过 GitHub MCP 读取 PR 元数据（get_pull_request）
- S3 通过 MCP 读取变更文件清单与逐文件 patch（list_pull_request_files，翻完所有分页）
- S4 通过 MCP 读取 commit 列表（list_pull_request_commits）
- S5 过滤免审文件，按文件归类，构建结构化审核上下文
- S6 报告上下文（交给 code-review-rules 环节）
```

### S2 读取 PR 元数据（GitHub MCP）

通过 `get_pull_request`（`owner`、`repo`、`pull_number`）读取：标题、描述、base/head 分支与 SHA、作者、状态、变更文件数、总增删行数。base/head SHA 用于后续评论定位与幂等。

### S3 读取变更文件与 patch（GitHub MCP）

通过 `list_pull_request_files`（`owner`、`repo`、`pull_number`）读取每个变更文件：文件路径、状态（`added`/`modified`/`removed`/`renamed`）、增删行数、`patch`（unified-diff 片段）。

> `list_pull_request_files` 是分页接口，必须翻完所有分页（`per_page=100`，一直翻到最后一页）；漏翻一页会导致审核上下文不完整、漏掉文件。大 PR 中部分文件可能没有 `patch`（超出限制）；对这类文件标记「diff 过大，未内联，按需单独拉取」，不要静默丢弃。

### S4 读取 commit 列表（GitHub MCP）

通过 `list_pull_request_commits` 读取 commit 序列，以了解变更的演进过程、区分「本次新增」与「历史遗留」，辅助规范审核的上下文判断。

### S5 过滤与归类

- 过滤被 `review.ignore_globs` 命中的文件（如 `*.lock`、`dist/**`、`*.generated.*`、`pnpm-lock.yaml`、`Package.resolved`）；配置缺失时使用内置兜底清单并注明。
- 按目录 / 模块归类文件，标记每个文件的变更类型与规模，便于按模块推进审核。
- 原样保留每个受审文件的 `patch`（unified diff）；行号定位由下游 code-review-rules 从 patch 的 `@@` hunk 头解析，本环节不额外产出行号映射。

## 3. 强制规则

| 规则 | 说明 |
|------|------|
| 经 MCP 读取 | PR 信息、文件与 commit 一律经 GitHub MCP 读取；不要猜 diff 内容 |
| 翻完所有分页 | `list_pull_request_files` 必须遍历所有分页；漏翻一页会漏掉待审文件 |
| 只拉取不判定 | 本环节只做拉取与整理；不判定问题、不写评论 |
| 免审文件可追溯 | 被过滤的文件必须可列出（过滤了哪些、依据哪条规则），不要静默隐藏 |
| 不丢弃大 diff | 没有 patch 的超大文件标记为单独拉取，不要当作「无变更」处理 |
| 不要写死 | 仓库与免审匹配模式来自团队配置；不要写死 |

## 4. 质量门禁

- PR 元数据、变更文件清单与 commit 列表均经 MCP 读取（而非猜测）
- 变更文件清单已翻完所有分页，无遗漏
- 每个受审文件都带 status、增删行数与 patch（或「diff 过大」标注）
- 免审文件已明确列出并注明过滤依据
- 输出的审核上下文可直接被 code-review-rules 用于逐条审核

## 5. 输出

```markdown
审核上下文已就绪：{owner}/{repo} PR #{n} — {title}

- **分支**：{head} → {base}（head SHA {head_sha}）
- **规模**：{files} 个文件，+{add} / -{del} 行，{commits} 个 commit
- **受审文件**：{review count} 个（已过滤 {ignored} 个免审文件）

| 文件 | 状态 | +/- | 备注 |
|------|------|-----|------|
| {path} | added/modified/removed/renamed | +{a}/-{d} | {diff 过大，单独拉取 / —} |

- **下一步**：进入 code-review-rules，按编码规范与安全基线逐条审核
```

## 6. 排障

| 现象 | 处理 |
|------|------|
| MCP 认证失败 | 执行 `mcp_auth` 后重试一次；仍失败则报告 |
| PR 编号 / URL 无法解析 | 停止并索要完整的 owner/repo/pull_number |
| PR 已合并 / 已关闭 | 注明状态；仅在明确要求复盘时继续 |
| 变更文件很多 | 翻完所有分页后，按模块分批交给下游，不要截断清单 |
| 某个文件没有 patch（过大） | 标记「diff 过大，未内联」；需要时单独拉取该文件的 diff |

## 7. 相关

- 上游：开发 / 验证通过后创建的 PR（其描述可由 create-pr 生成）
- 下游：code-review-rules（按编码规范与安全基线逐条审核）
