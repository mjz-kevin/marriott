---
name: review-comment
description: >-
  把规范审核环节的问题清单组织成结构化的审核意见正文：按级别（阻塞 / 建议 / 提示）分组，
  每条带文件行号与修复建议，组装成 PR review 正文，并经 sensitive-data-guard 扫描以确保
  不含敏感信息。产出交给 merge-gate 一次性提交（本环节不提交 review，以避免重复 review）。
  当 code review 环节需要把问题清单转化为可落地到 PR 的审核意见时使用；
  触发词：pr 评论正文 / 写审核评论 / 组织审核意见 / 审核意见正文 / review comment。
metadata:
  agent: Code Review Agent
---

# review-comment — 组织结构化的审核意见正文（不提交）

把 code-review-rules 的问题清单组织成结构化、可读、带定位的 PR review 正文，并过一遍敏感信息扫描。本环节**只产出脱敏后的 review 正文**；不调用提交 API —— 实际的 review 提交（带正确的 event）由 merge-gate 在判定门禁后一次性完成，以避免向同一个 PR 提交多个 review。

| 维度 | 说明 |
|------|------|
| 定位 | 把问题清单组织成结构化 review 正文，并通过敏感信息扫描 |
| 输入 | code-review-rules 的问题清单（级别 / 文件:行号 / 命中规则 / 建议）+ 目标 PR |
| 产出 | 通过 sensitive-data-guard 的 review 正文文本（交给 merge-gate 提交） |
| 边界 | 只做正文组织与扫描；不提交 review、不判定合并门禁、不改代码 |

## 0. 配置取值

`{profile}` 是当前 profile 文件名（不含扩展名，如 `app-prod` / `cms-test`），由调用方经 profile 选择环节解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在 → 停止，不要猜。

| 定位 | 配置键 |
|------|----|
| 仓库 owner/org | `profiles/{profile}.yaml` → `mcp.github.org`（用于在正文头部注明 PR 的归属；本环节不发起 MCP 写入） |

> 本环节不提交 review，因此不直接依赖 GitHub 写权限；MCP 提交在 merge-gate 完成。

## 1. 前置

| # | 条件 |
|---|------|
| 1 | code-review-rules 的问题清单存在（含级别 / 文件:行号 / 建议） |
| 2 | 目标 PR 已知（owner/repo/pull_number）且处于 open 状态 |

## 2. 工作流

```
- S1 按级别组织问题清单（阻塞 → 建议 → 提示）
- S2 组装 PR review 正文（整体结论 + 每条问题带文件:行号）
- S3 经 sensitive-data-guard 扫描正文（命中则阻断；脱敏后再交付）
- S4 报告脱敏后的 review 正文（交给 merge-gate 提交）
```

### S1 组织意见

按级别分组（阻塞 → 建议 → 提示）；每条保留 code-review-rules 给出的文件:行号、命中规则、根因与修复建议。不要改动问题级别；忠实落地上游结论。

### S2 组装 review 正文

> **MCP 能力边界**：本 GitHub MCP 的 `create_pull_request_review` 仅支持 PR 级 review 的 `body` + `event`，**不支持逐行内联评论**（没有 comments/line/position 参数）。因此把所有问题汇总到一个正文里，每条前缀 `` `file:line` `` 以明确定位，等效于内联评论的可读性。file:line 中的行号来自 code-review-rules（它从 diff patch 的 `@@` hunk 头解析出的新行号）。若将来 MCP 支持内联评论，可平滑升级为逐行挂载。

正文结构：顶部为整体结论（阻塞/建议/提示数量）+ 按级别分组的问题清单（每条含 `` `file:line` `` + 命中规则 + 建议）。

### S3 敏感信息扫描（强制前置）

交付前，调用 `sensitive-data-guard` skill 扫描 review 正文；命中密钥 / token / 私钥 / 真实个人信息则**阻断交付**，仅报告命中位置与类型（不泄露真实值），脱敏后才交付。这是「内容将被写出到 PR」之前的强制前置步骤 —— 即便实际提交在 merge-gate，本环节产出的正文也必须已经脱敏。

## 3. 强制规则

| 规则 | 说明 |
|------|------|
| 交付前必须扫描 | 交出正文之前，先过一遍 `sensitive-data-guard`；命中则阻断，仅报告位置与类型 |
| 忠实于上游级别 | 不要自行升级 / 降级问题级别；忠实落地 code-review-rules 的结论 |
| 每条带定位 | 每个问题都带 `file:line`，使其在 PR 级 review 的限制下依然可定位 |
| 本环节不提交 | 不要调用 `create_pull_request_review`；提交由 merge-gate 带正确 event 一次性完成 |
| 只组织不判门禁 | 不要决定 APPROVE/REQUEST_CHANGES；门禁由 merge-gate 判定 |

## 4. 质量门禁

- review 正文包含整体结论 + 按级别分组的逐条问题（带文件:行号）
- 交付前已通过 `sensitive-data-guard` 且无命中（或命中项已脱敏）
- 未自行改动上游的问题级别
- 未提交 review（提交交给 merge-gate）；产出是可直接提交的脱敏正文

## 5. 输出

```markdown
审核意见正文已就绪：{owner}/{repo} PR #{n}

- **整体结论**：阻塞 {b} / 建议 {s} / 提示 {i}
- **敏感信息扫描**：通过（无命中 / 已脱敏）
- **review 正文**：（已组装、已脱敏，交给 merge-gate 提交）
- **下一步**：交给 merge-gate 判定门禁，并带正确的 event 一次性提交该正文
```

## 6. 排障

| 现象 | 处理 |
|------|------|
| 敏感信息扫描命中 | 阻断交付，仅报告位置与类型，脱敏后再交付 |
| 问题清单为空 | 产出「无问题」结论正文，仍交给 merge-gate 决定是否 APPROVE |
| 需要逐行内联评论 | 当前 MCP 不支持内联评论；汇总到正文并用 file:line 定位；待 MCP 支持后升级 |

## 7. 相关

- 上游：code-review-rules（提供带级别与定位的问题清单）
- 依赖：sensitive-data-guard（交付前强制扫描 review 正文；命中则阻断）
- 下游：merge-gate（判定门禁，并带正确的 event 一次性提交本环节的 review 正文）
