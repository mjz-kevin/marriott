---
name: feature-branch
description: >-
  从锁定的基线 commit 创建并检出唯一的 AI Feature 分支：按团队 Branching Strategy 构造短名
  （prefix/Story-key-Xxx-Xxx），每个 Story 只维护一个（幂等）。从锁定的 SHA 在本地建好分支后，
  询问用户是否执行 git push -u；未经同意不推送。若远端已存在则复用。
  适用于基线已检出、
  开始写代码之前；
  触发词：创建分支 / 建 Feature 分支 / 新建分支 / AI 分支 / 多人分支 / feature branch / create branch。
metadata:
  agent: Dev Agent
---

# feature-branch — 唯一的 AI Feature 分支

针对一个 Story，从锁定的 base commit 创建其唯一的 AI 专用 Feature 分支，在本地检出，并记录它与详细技术方案及任务清单的关联。「唯一」意味着一个 Story 只有一个 AI 分支——再次进入时复用它，而不是再建第二个。

| 维度 | 说明 |
|------|------|
| 定位 | 创建+检出唯一的 AI Feature 分支（幂等），并关联技术方案+任务清单 |
| 输入 | 锁定的 base commit SHA（来自 baseline-checkout 步骤）+Story+已确认的详细技术方案 |
| 产出 | 已检出的 AI Feature 分支（新建/复用）+已记录的技术方案与任务清单关联 |
| 边界 | 只创建/检出分支并记录关联；不写功能代码、不开 PR、不强制推送、不在未获用户同意时推送 |

## 0. 配置取值

`{profile}` 是当前 profile 的文件名（不含扩展名，例如 `app-prod` / `cms-test`），由调用方经 profile 选择步骤解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在→停止，不要猜。

| 定位 | 配置键 |
|------|----|
| GHES 主机 | `profiles/{profile}.yaml` → `mcp.github.host` |
| 目标仓库（`owner/name`） | `profiles/{profile}.yaml` → `mcp.github.repos.*.repo` —— 按 Story 的端/仓库选取 |
| 基线分支（base 兜底） | `profiles/{profile}.yaml` → `mcp.github.repos.*.base` —— 该仓库的基线分支 |
| 分支前缀 | `profiles/{profile}.yaml` → `code.branch.prefix` |
| 分支名模板 | `profiles/{profile}.yaml` → `code.branch.template`（占位符 `{story_key}` / `{slug}`） |

必需配置键缺失（TBD）→停止并索取。

## 1. 前置

| # | 条件 |
|---|------|
| 1 | 锁定的 base commit SHA 存在（来自 baseline-checkout 步骤）；若缺失，先做基线检出 |
| 2 | Story key 已知，且详细技术方案+任务清单已确认 |
| 3 | GitHub MCP 鉴权可用（唯一性扫描依赖它；若 `mcp_auth` 失败则停止） |
| 4 | 仓库的本地工作目录由调用方在运行时提供，且本地 git 能访问 `origin` |

## 2. 工作流

```
- S1 按模板构造分支名（prefix+Story key+slug）
- S2 唯一性检查：远端+本地是否已存在该Story的AI分支（幂等）
- S3 从锁定的SHA在本地创建分支，或检出已存在的分支
- S4 创建后询问用户是否推送到远端；仅在同意后校验并执行git push -u
- S5 记录关联：详细技术方案+其任务清单
- S6 报告
```

> 双端 Story：一个 APP 功能可能同时改动 iOS 与 Android。本 Skill 每次运行只为单端/单仓库创建一个分支；双端 Story 跑两次，每端一次，各有自己的 base SHA、分支与验证。

### S1 构造分支名

用以下取值渲染 `code.branch.template`（细节见[branch-naming.md](references/branch-naming.md)）：

- `{prefix}`：`code.branch.prefix`（AI 命名空间，与人工 Feature 隔离）。
- `{story_key}`：Jira Story key（例如 `GCD-404`），保持原有大小写；仅当模板要求小写时才转小写。
- `{slug}`：**2~3 个首字母大写的单词**（`Xxx-Xxx`），取自 summary 中的产品/功能主题，**不是**整句 summary 的 kebab-case。示例：summary「Deliver CMS content model … for MBY Audio page」→`Mby-Audio`，全名 `feat-ai/GCD-404-Mby-Audio`。

不要把整句 summary 拼进分支名。唯一性依赖 `{story_key}`；slug 只为可读性。

### S1b 多人协作（不要再建第二个 Story 级 AI 分支）

不同 Story 并行→各自开自己的 AI 分支。同一 Story 多人协作→**共享**本 Skill 维护的那一个（pull / rebase）。短期子任务分支不由本 Skill 创建。见[branch-naming.md](references/branch-naming.md)中的规则表。

### S2 唯一性检查（幂等）

先扫远端，再扫本地（当用户上次选择「暂不推送」时，远端没有但本地已有一个）：

1. **远端精确名**：GitHub MCP `get_branch`（`owner`、`repo`、`branch`=分支名）。命中计为远端匹配；404 不计。
2. **远端兜底**：`list_branches` 遍历所有分页（`per_page=100`，翻到最后一页，**不要只看第 1 页**），匹配所有以 `code.branch.prefix` 开头且包含该 `{story_key}` 的分支。
3. **本地**：`git for-each-ref --format='%(refname:short)' refs/heads/`，同样按前缀+`{story_key}` 匹配。

按远端匹配数 `R` 与本地匹配数 `L` 判定动作（同名的远端+本地一对计为一个）：

| R | L | 动作 |
|---|---|------|
| 0 | 0 | 创建（S3 创建→S4 询问是否推送） |
| 0 | 1 | 复用该本地分支（S3 检出；S4 询问是否推送） |
| 1 | 0 或 1（同名） | 复用远端——走 S3 复用路径，**跳过 S4**（远端已存在，无需再问） |
| ≥2（任一侧）或两侧名称不同 | 停止并交给用户——一个 Story 存在多个 AI 分支违反唯一性 |

> 唯一性键是 Story key（不是 slug）。`list_branches` 必须翻完所有分页；漏页会误判为 0 匹配并创建重复分支。

### S3 在本地创建或检出

**创建（R=0 且 L=0）：** 从锁定的 base SHA 创建本地分支。若已存在同名本地分支且指向别处→停止并交给用户，不要 `reset`。

```bash
git checkout -b {branch_name} {base_sha}
```

仅当未传入锁定的 SHA 时，才兜底使用仓库的 `base` 分支并注明。

**复用远端（R=1）：** 检出已存在的远端分支，不要再建第二个。

```bash
git fetch origin {existing_branch}
git checkout {existing_branch}
```

**复用本地（R=0 且 L=1）：** `git checkout {existing_local}`。不要从锁定的 SHA 重建；已有的本地 commit 必须保留。

交接给编码之前，确认 HEAD 位于该 Feature 分支上。

### S4 询问后再发布到远端

仅当「远端还没有正式 ref」时执行（新建的，或复用未推送的本地分支）。若远端已存在，跳过且不再询问。

1. **推送前先询问。** 本地就绪后，询问用户是否推送到远端。本轮未获明确同意→**不推送**，进入 S5，并在输出中标记「仅本地」。上一轮的「创建分支」不等于同意推送。
2. **仅在用户同意后校验并推送**：`git rev-parse HEAD` 必须等于锁定的 base SHA（复用已有本地 commit 时，与用户确认即将推送的 SHA）。不相等且用户未确认→停止，不要推送。

```bash
git push -u origin {branch_name}
```

3. **绝不**强制推送，**绝不**把未经校验、未获同意的本地分支提升为正式远端分支。
4. **本地 `git push` 失败**（凭证/网络与 MCP 来源不同）：兜底使用 GitHub MCP `create_branch`（`from`=当前已确认的 SHA），然后 `git fetch` 并设置 upstream。若仍失败，报告并停止。
5. **远端报告 ref 已存在**（竞态）：按「复用」处理——fetch+checkout，不要报错，不要覆盖。

渠道细节见[branch-naming.md](references/branch-naming.md)。

### S5 记录关联

记录该分支与以下两者的关联（供开发/验证步骤消费）：
- **详细技术方案**（Story 级详细设计，实现基线）。
- 其**任务清单**（详细方案中的任务拆解——任务验收的比对基线）。

这是交给下游的关联记录，不是写入 Jira/Confluence（本步骤没有该写权限）。

## 3. 强制规则

| 规则 | 说明 |
|------|------|
| 一个 Story 一个 AI 分支 | 绝不为同一 Story 创建第二个 Story 级 AI 分支——再次进入时复用；同一 Story 多人协作共享这一个 |
| 短名 Xxx-Xxx | `{slug}` 是 2~3 个首字母大写的单词；禁止整句 summary 的 kebab-case |
| 唯一性键=Story key | 按前缀+Story key 匹配，而非按 slug；summary 变更不得派生出重复分支 |
| 唯一性检查必须翻完所有分页 | 远端 `list_branches` 必须遍历所有分页；同时扫描本地 ref，避免把「未推送」的分支当成 0 匹配 |
| 正式 ref 钉住锁定的 SHA | 用户同意推送后，远端 ref 必须等于已确认的 SHA（创建时默认为锁定的 base SHA） |
| 推送前先询问 | 本地创建后必须询问；本轮未获明确同意不推送。禁止强制推送 |
| 用 git 发布，MCP 兜底 | 通过 GitHub MCP 查询远端；用户同意后优先 `git push -u`；仅当本地无法推送时才用 MCP `create_branch` |
| AI 专用命名空间 | 分支保持在 `code.branch.prefix` 之下，与人工的 `{story_key}-Xxx-Xxx` 隔离 |
| 不要写死 | 仓库、前缀与模板来自团队配置 |

## 4. 质量门禁

- 分支名由配置模板渲染得出，且 `{slug}` 是 2~3 个首字母大写的单词（不是整句 summary）
- 该 Story 恰好存在一个 AI 分支（远端与/或本地合计一个；绝不允许重复）
- 创建时本地 HEAD 等于锁定的 base SHA（或已注明的基线分支兜底）
- 本地 HEAD 位于该 Feature 分支上；仅在用户同意且推送成功后才跟踪 `origin/{branch_name}`
- 未同意推送时，远端可能没有该分支，输出必须标记「仅本地」
- 详细技术方案+任务清单的关联已记录

## 5. 输出

```markdown
Feature分支就绪：{branch_name}  （{新建 | 复用本地 | 复用远端}）

- **仓库**：{owner}/{repo}
- **Base**：{base_sha或base分支}
- **远端**：{仅本地，待用户确认 | 已通过git push -u发布 | 已存在，复用 | 已通过MCP兜底发布}
- **关联技术方案**：{详细方案标题 / URL}
- **关联任务清单**：{任务数}项（验收基线）
- **本地HEAD**：位于{branch_name}
- **下一步**：若未推送，等待用户确认后再推送；若已推送，在该分支上实现代码+单元测试
```

## 6. 排障

| 现象 | 处理 |
|------|------|
| MCP 鉴权失败 | 执行 `mcp_auth` 并重试一次；仍失败则报告（唯一性扫描无法进行） |
| 一个 Story 出现多个 AI 分支 | 停止并交给用户选择/清理；不要猜用哪一个；不要创建第三个 |
| 用户要求把整句 summary 放进分支名 | 拒绝，改用 2~3 个单词的首字母大写 slug，并说明与团队 Feature 命名的一致性 |
| 存在同名本地分支且 SHA 不同 | 停止并交给用户；不要 `reset` 或强制推送 |
| `HEAD` ≠ 锁定的 SHA | 停止，不要推送（除非用户确认推送当前 SHA） |
| 用户暂不推送 | 保持仅本地；在报告中注明远端未发布。他人或其他机器扫描不到这一个 |
| `git push` 凭证或网络失败 | 兜底使用 MCP `create_branch`（`from`=已确认的 SHA）；随后 fetch 并设置 upstream |
| 远端报告 ref 已存在 | 按「复用」处理——fetch+checkout，不要强制推送 |
| 未传入锁定的 base SHA | 先做基线检出，或兜底使用基线分支并注明 |
| 团队常量缺失 | 停止；说明缺失的配置键与应提供者 |

## 7. 相关

- references/branch-naming.md
- 上游：baseline-checkout（提供锁定的 base commit SHA）
- 下游：在该分支上实现代码+单元测试，随后进入验证步骤（编译/契约/单元测试/验收）
