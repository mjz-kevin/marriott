---
name: code-review-rules
description: >-
  按团队编码规范与安全基线（命名 / 分层 / 异常处理 / 日志 / 性能 / 安全）逐条审核 PR 审核上下文，
  为每个问题标记级别（阻塞 / 建议 / 提示）、所在文件与行号、依据的规则条目与修复建议；
  架构与业务合理性交由人工判断，不越权。
  当 code review 环节需要按规范逐条审核代码时使用；
  触发词：代码规范审核 / 规范检查 / 安全基线审核 / 编码规范核验 / code review rules。
metadata:
  agent: Code Review Agent
---

# code-review-rules — 按编码规范与安全基线逐条审核

以团队编码规范与安全基线为基准，对 diff-fetch 产出的审核上下文逐文件、逐变更块审核，输出带级别与定位的问题清单。规范即基准；实现偏离规范就是问题。架构与业务合理性不在此判定，交由人工审核。

| 维度 | 说明 |
|------|------|
| 定位 | 按编码规范 + 安全基线逐条审核 PR 变更，输出带级别与定位的问题清单 |
| 输入 | diff-fetch 的审核上下文（逐文件 patch）+ 团队编码规范来源（可能为空，走兜底）+（可选）Story 的详细技术方案 |
| 产出 | 问题清单：每条含级别 / 文件 + 行号 / 命中规则 / 根因 / 修复建议 |
| 边界 | 只按规范与安全基线判定；不改代码、不写 PR 评论（评论由 review-comment 落地）、不判定架构 / 业务合理性 |

## 0. 配置取值

`{profile}` 是当前 profile 文件名（不含扩展名，如 `app-prod` / `cms-test`），由调用方经 profile 选择环节解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在 → 停止，不要猜。

| 定位 | 配置键 |
|------|----|
| 编码规范来源 | `profiles/{profile}.yaml` → `review.rules_source`（APP / CMS 各有自己的编码规范；每个条目通过 `kind` 或最近的字段声明其来源：`confluence`（团队 / 官方规范页，经 Atlassian MCP 读取）/ `repo_file`（仓库内的规范文件，经 GitHub MCP 读取）。`common` 子键是跨语言规范（适用于所有语言）；其余按语言栈子键给出各自的规范名称 / 来源 / 覆盖维度。可以为空 —— 团队规范尚未就绪时就留空） |
| 语言栈 | `profiles/{profile}.yaml` → `code.languages`（决定读取 `rules_source` 下哪个语言子键，如 swift/kotlin/typescript；`common` 子键始终适用，与语言栈无关） |
| Confluence 站点 | `profiles/{profile}.yaml` → `mcp.confluence.base_url`（`confluence` 条目经 Atlassian MCP 读取；cloudId 由 `getAccessibleAtlassianResources` 针对该站点解析） |
| 安全基线 | 内置的通用安全基线（硬编码密钥 / 密码、注入、未校验的外部输入、不安全依赖等），审核「安全」维度时始终使用 |

当 `rules_source` 已配置时，按语言栈取对应规范的来源与覆盖维度作为审核基准；若规范来源不可读或未覆盖某个维度，则将该维度视为「规范未覆盖」，不要编造标准。当 `rules_source` 整体为空 / 未配置 / TBD → 走兜底：仅按内置通用六维度（命名 / 分层 / 异常 / 日志 / 性能 / 安全）审核，不引用具体规则条目，仍输出级别 / 文件:行号 / 根因 / 建议，并在输出中注明「团队规范未配置，按通用维度审核」。「安全」维度始终按内置通用安全基线审核。

## 1. 前置

| # | 条件 |
|---|------|
| 1 | diff-fetch 的审核上下文（逐文件 patch）存在；否则先执行 diff-fetch |
| 2 | 可按语言栈解析出适用的规范维度（`rules_source` 为空时兜底为内置通用六维度） |
| 3 | `confluence` 条目需要 Atlassian MCP 认证，`repo_file` 条目需要 GitHub MCP 认证；若 `mcp_auth` 失败，将**该条目**视为规范未覆盖，不要中止整轮审核 |

## 2. 工作流

```
- S1 读取团队编码规范与安全基线（按语言栈确定维度集合）
- S2 逐文件、逐变更块按规范审核
- S3 为每个问题判定级别、定位，并附上命中规则与修复建议
- S4 汇总问题清单，区分「规范问题」与「安全问题」
- S5 报告清单（交给 review-comment 落地 PR 评论）
```

### S1 读取规范基准

从 `review.rules_source` 读取团队编码规范。先取 `common` 子键（跨语言规范，对所有语言始终适用），再按 `code.languages` 定位对应语言子键（swift/kotlin/typescript）取该语言适用的规范。各条目覆盖的维度以其 `dimensions` 为准；「安全」维度按内置通用安全基线审核。当 `rules_source` 整体为空 / 未配置时，兜底为按内置通用六维度审核，不引用具体规则条目。不要为规范未覆盖的维度编造标准；只按已声明的规范或内置通用维度判定。

**规范正文必须按条目字段对应的方式读取；禁止 WebFetch `git.marriott.com/pages/...`（GHES Pages 需要 SSO，Agent 只能拿到登录页）：**

| 条目字段 | 读取方式 |
|------|------|
| `kind: confluence`（`confluence.page_id` / `confluence.url`） | 经 Atlassian MCP `getConfluencePage` 读取正文（`cloudId` = 针对该站点解析所得，`pageId` = `confluence.page_id`，`contentFormat: markdown`） |
| `repo`（profile 键）+ `path` | 经 `mcp.github.repos.{repo}` 解析出 `owner/name`，再经 GitHub MCP `get_file_contents` 读取（`ref` 可选） |
| 只有 `url` 且为 GHES Pages（`/pages/`） | 视为不可读：该条目为「规范未覆盖」；不要 WebFetch，不要编造 |

若 `getConfluencePage` / `get_file_contents` 失败，执行 `mcp_auth` 后重试一次；仍失败则将该条目视为「规范未覆盖」并注明，不要中止整轮审核。

### S2 逐维度审核

对每个变更块按以下维度检查（只审核本次 diff 触及的代码；不要发散去审核历史代码）：

| 维度 | 审核点 |
|------|------|
| 命名 | 命名符合规范、语义清晰，无拼写错误 / 误导性命名 |
| 分层 / 职责 | 层级边界清晰，无跨层调用，无职责混淆 |
| 异常处理 | 异常被恰当捕获 / 传播，无吞异常，无裸 catch |
| 日志 | 关键路径有日志、级别恰当，不打印敏感信息 |
| 性能 | 无明显低效（循环内 IO、N+1、不必要的重复计算） |
| 安全基线 | 无硬编码密钥 / 密码，无注入风险，无未校验的外部输入，无不安全依赖 |

### S3 判定级别与定位

为每个问题标记：

| 字段 | 内容 |
|------|------|
| 级别 | 阻塞（必须修，否则不应合并）/ 建议（应当修）/ 提示（可选改进） |
| 定位 | 文件路径 + 行号（diff 中的新行号） |
| 命中规则 | 依据的规则条目（引用规则条目 / 编号或规范名称 + 章节，来自 rules_source；规范未配置时注明「通用维度」） |
| 根因 | 一句话说明为何违规 |
| 修复建议 | 可供作者执行的建议 |

安全问题默认为「阻塞」（除非规范另有规定）。

## 3. 强制规则

| 规则 | 说明 |
|------|------|
| 规范即基准 | 审核依据来自 `review.rules_source`；规范未配置时按内置通用六维度审核，不要编造具体规则条目 |
| 按来源读取规范正文 | `confluence` 走 Atlassian MCP `getConfluencePage`；`repo_file` 走 GitHub MCP `get_file_contents`；禁止 WebFetch GHES Pages |
| 规范为空走兜底 | 当 `rules_source` 为空 / 未配置时，兜底为通用维度审核并在输出中注明，不要停止；「安全」维度始终按内置通用安全基线审核 |
| 只审本次 diff | 只审核本次 PR 触及的变更；不要发散去审核历史代码 |
| 每条可追溯 | 每个问题都引用命中的规则条目（或注明「通用维度」）与文件:行号，而非主观判断 |
| 安全默认阻塞 | 硬编码密钥 / 注入 / 未校验输入等安全问题默认为「阻塞」 |
| 架构不越权 | 架构与业务合理性交由人工，不在此判定 |
| 只判定不修改不评论 | 只输出问题清单；不改代码，不直接写 PR 评论 |

## 4. 质量门禁

- 规范来源已按配置读取（`confluence` 走 Atlassian MCP；`repo_file` 走 GitHub MCP；若为空则已兜底为通用维度审核并注明；未 WebFetch GHES Pages）
- 每个受审文件的每个变更块都过了命名 / 分层 / 异常 / 日志 / 性能 / 安全六个维度
- 每个问题都有级别 / 文件:行号 / 命中规则（或「通用维度」）/ 根因 / 修复建议
- 安全问题已标记为阻塞级别（除非规范另有规定）
- 已区分「规范问题」与「安全问题」，交给下游按级别驱动门禁

## 5. 输出

```markdown
规范审核：{owner}/{repo} PR #{n} — {阻塞 {b} / 建议 {s} / 提示 {i}}

| 级别 | 文件:行号 | 命中规则 | 根因 | 修复建议 |
|------|------|------|------|------|
| 阻塞/建议/提示 | {file:line} | {rule item} | {root cause} | {suggestion} |

- **安全问题**：{数量与摘要 / 无}
- **下一步**：交给 review-comment 落地 PR 评论，并由 merge-gate 按级别给出门禁结论
```

## 6. 排障

| 现象 | 处理 |
|------|------|
| `review.rules_source` 整体为空 / 未配置 / TBD | 兜底为按内置通用六维度审核，在输出中注明「团队规范未配置，按通用维度审核」，不要停止 |
| 某条目是 GHES Pages URL（`/pages/`） | 不要 WebFetch；改用同一条目的 `confluence.page_id` 从 Confluence 读取规范正文；若没有 Confluence 来源，该条目为「规范未覆盖」 |
| `getConfluencePage` 失败 | 检查 `confluence.page_id` 与站点 cloudId；执行 `mcp_auth` 后重试一次；仍失败则该条目为「规范未覆盖」，不要编造 |
| `get_file_contents` 404 / 失败 | 检查 `owner`/`repo`/`path`/`ref`；执行 `mcp_auth` 后重试一次；仍失败则该条目为「规范未覆盖」，不要编造 |
| 规范页未覆盖某个维度 | 不要判定该维度，注明「规范未覆盖」，不要编造标准 |
| 规范未覆盖某个维度 | 不要判定该维度，注明「规范未覆盖」，不要编造标准 |
| diff 中某文件因过大而没有 patch | 请 diff-fetch 单独拉取该文件后再审核；不要跳过 |
| 疑似但不确定的安全问题 | 标记为「建议」并注明需人工确认；既不要误判为阻塞，也不要漏掉 |

## 7. 相关

- 上游：diff-fetch（提供逐文件 patch 的审核上下文）
- 下游：review-comment（把问题清单落地为 PR 评论）→ merge-gate（按级别给出门禁结论）
