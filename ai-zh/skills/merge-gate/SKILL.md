---
name: merge-gate
description: >-
  依据 code review 结论判定 PR 合并门禁（存在阻塞级问题即「不建议合并」，否则「建议合并」），
  并作为 code review 链路的唯一写入点：以 review-comment 产出的正文与门禁对应的 event，
  经 GitHub MCP 一次性提交唯一的一条 PR review；默认不自动合并、不自动驳回，把决定权留给人工。
  当审核意见已组织完毕、需要给出门禁并落地到 PR 时使用；
  触发词：合并门禁 / merge 门禁 / 合并判定 / 提交审核 review / merge gate / merge decision。
metadata:
  agent: Code Review Agent
---

# merge-gate — 判定门禁并一次性提交 review

基于 code-review-rules 的问题级别给出「建议合并 / 不建议合并」的门禁结论，并作为整条 code review 链路的**唯一 PR 写入点**：把 review-comment 的正文与门禁对应的 event 合成一条 review，经 GitHub MCP 一次性提交。默认**不自动合并、不自动驳回** —— 最终是否合并由人工决定。

| 维度 | 说明 |
|------|------|
| 定位 | 判定合并门禁，并带正确的 event 一次性提交唯一的一条 PR review（不自动合并） |
| 输入 | code-review-rules 的问题清单（级别）+ review-comment 的脱敏 review 正文 + 团队合并策略 |
| 产出 | 已提交的唯一 PR review（正文 + event）+ 门禁结论 + 面向人工的提示 |
| 边界 | 判定门禁 + 提交 review event + 提示；默认不执行合并、不自动关闭 PR |

## 0. 配置取值

`{profile}` 是当前 profile 文件名（不含扩展名，如 `app-prod` / `cms-test`），由调用方经 profile 选择环节解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在 → 停止，不要猜。

| 定位 | 配置键 |
|------|----|
| GHES 主机 | `profiles/{profile}.yaml` → `mcp.github.host` |
| 仓库 owner/org | `profiles/{profile}.yaml` → `mcp.github.org` |
| 目标仓库（`owner/name`） | `profiles/{profile}.yaml` → `mcp.github.repos.*.repo` |
| 门禁策略 | `profiles/{profile}.yaml` → `review.merge_gate`（`on_block` / `auto_merge`；本周期约定 `auto_merge=false`，只给结论、交由人工） |

必需配置键缺失（TBD）→ 停止并索要。

## 1. 前置

| # | 条件 |
|---|------|
| 1 | code-review-rules 的问题清单（含级别）与 review-comment 的脱敏 review 正文均已存在 |
| 2 | 目标 PR 已知（owner/repo/pull_number）且处于 open 状态 |
| 3 | GitHub MCP 认证可用（若 `mcp_auth` 失败则停止） |

## 2. 工作流

```
- S1 汇总审核结论：是否存在阻塞级问题
- S2 按门禁策略判定：建议合并 / 不建议合并
- S3 依据判定 + 策略确定 review event
- S4 幂等检查：本 agent 是否已针对当前 head SHA 提交过 review
- S5 对 review 正文做兜底扫描（sensitive-data-guard），再经 MCP 以正文 + event 一次性提交唯一的 review
- S6 落地门禁结论并提示人工（合并需人工执行）
```

### S2 门禁判定

| 审核结论 | 门禁判定 |
|------|------|
| 存在阻塞级问题 | 不建议合并 —— 作者须修复阻塞项，然后重新审核 |
| 无阻塞，有建议 / 提示 | 可合并（建议项由作者自行取舍）—— 交由人工确认 |
| 完全无问题 | 建议合并 —— 交由人工确认 |

### S3 确定 review event（本周期策略）

本周期约定 `review.merge_gate.auto_merge=false`：**不自动合并、不自动驳回**，仅用 review event 表达结论，把合并的决定权留给人工。

| 门禁判定 | review event | 合并动作 |
|------|------|------|
| 不建议合并 | `REQUEST_CHANGES`（当 `on_block=request_changes`）或 `COMMENT`（当 `on_block=comment`） | 不合并；提示作者修复阻塞项 |
| 建议合并 | `COMMENT`（不自动 `APPROVE`，除非策略明确开启） | 不自动合并；提示人工确认后再合并 |

### S4 幂等

通过 `list_pull_request_reviews` 检查本 agent 是否已针对当前 head SHA 提交过 review：若已存在则不要重复提交（除非结论变化需要更新），以避免刷屏。head SHA 变化（作者推了新 commit）算作新一轮，需要重新审核并重新提交。

### S5 一次性提交唯一的 review（GitHub MCP）

这是 code review 链路的**唯一 PR 写入点**。提交前，对 review 正文再做一次 `sensitive-data-guard` 兜底扫描（即便 review-comment 已扫描过）；命中则阻断，并仅报告位置与类型。随后经 `create_pull_request_review`（`owner`、`repo`、`pull_number`、`body` = review-comment 产出的脱敏正文、`event` = S3 确定的 event、`commit_id` 可选 = head SHA）**一次性提交唯一的一条 review** —— 正文与 event 在同一次提交中，不要拆成两条 review。

> 默认不要调用 `merge_pull_request`。仅当团队策略明确开启 `auto_merge=true` 且无阻塞项时，才可执行自动合并 —— 本周期未开启，因此遇到该配置需二次确认。若提交失败，执行 `mcp_auth` 后重试一次；仍失败则报告并停止。

### S6 人工提示

明确告知人工：当前的阻塞项数量、是否满足合并前置条件，以及「合并动作需人工执行」。不要造成「已自动处理完毕」的错觉。

## 3. 强制规则

| 规则 | 说明 |
|------|------|
| 唯一写入点 | code review 链路仅在本环节提交一次 review（正文 + event 合并），不产生多条 review |
| 提交前兜底扫描 | 提交前把正文再过一遍 `sensitive-data-guard`；命中则阻断 |
| 不自动合并 | 本周期 `auto_merge=false`，默认不执行合并、不自动关闭 PR |
| 有阻塞即停 | 存在阻塞级问题时判定「不建议合并」，不要放行 |
| 按上游级别判定 | 门禁判定只依据 code-review-rules 的级别，不要自行重新判定 |
| 幂等、不刷屏 | 同一 head SHA 不要重复提交 review；仅在结论变化时更新 |
| 结论透明 | 明确说明「合并需人工执行」，不要造成已自动合并的错觉 |
| 仅策略明确时自动 | 仅当 `auto_merge=true` 且无阻塞时才可自动合并，且需二次确认 |

## 4. 质量门禁

- 门禁结论明确为「建议合并 / 不建议合并」，并以阻塞项数量为依据
- 提交前正文已通过 `sensitive-data-guard` 兜底扫描且无命中（或已脱敏）
- 已经 MCP 一次性提交唯一的一条 review（正文 + event 合并），未产生多条 review
- review event 与策略一致（本周期不自动 APPROVE / 合并）
- 已执行幂等检查；在 `auto_merge=false` 下未执行自动合并
- 已给出明确的人工提示（合并需人工执行），且结论可追溯到问题级别

## 5. 输出

```markdown
合并门禁：{owner}/{repo} PR #{n} — {建议合并 | 不建议合并}

- **阻塞项**：{b}{；须修复后重新审核 / 无}
- **建议 / 提示**：建议 {s} / 提示 {i}
- **已提交 review**：event={COMMENT / REQUEST_CHANGES}（唯一一条，正文+event 合并）
- **敏感信息兜底扫描**：通过（无命中 / 已脱敏）
- **合并动作**：未自动执行，需人工确认后再合并（本周期 auto_merge=false）
```

## 6. 排障

| 现象 | 处理 |
|------|------|
| 配置为 `auto_merge=true` | 本周期未开启自动合并；遇到时先向用户二次确认再决定 |
| 没有 code-review-rules 结论或 review 正文 | 先完成规范审核与意见组织；没有输入时不要猜门禁、不要提交 |
| 敏感信息兜底扫描命中 | 阻断提交，仅报告位置与类型，脱敏后再提交 |
| 同一轮已存在 review | 幂等处理，不要重复提交；仅当 head SHA 变化才算新一轮 |
| MCP 认证 / 提交失败 | 执行 `mcp_auth` 后重试一次；仍失败则报告 |
| 阻塞项已修复 | 作者须推送新 commit（head SHA 变化），然后重新审核并重新判定；不要沿用旧结论放行 |

## 7. 相关

- 上游：code-review-rules（问题级别）+ review-comment（提供脱敏的 review 正文）
- 依赖：sensitive-data-guard（提交前兜底扫描正文；命中则阻断）
- 下游：人工确认后合并 → CI/CD 环节（触发流水线构建与部署）
