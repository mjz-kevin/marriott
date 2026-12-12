---
name: baseline-checkout
description: >-
  开发开始前，检出目标仓库的基线代码：从团队 profile 解析仓库与基线分支，通过 GitHub MCP
  读取基线分支的最新 commit 并锁定其 SHA，然后把本地工作区同步到该基线，并报告锁定的 base
  commit SHA。
  适用于开发步骤启动时、创建 Feature 分支或写代码之前；
  触发词：检出基线 / 检出代码 / 拉取基线 / 同步基线 / baseline checkout / checkout code。
metadata:
  agent: Dev Agent
---

# baseline-checkout — 锁定并检出基线代码

把目标仓库的基线分支检出到干净、最新的状态，作为 Feature 分支的起点。先通过 GitHub MCP 读取远端基线并锁定 commit SHA，再同步本地工作区；报告出的 base SHA 即 Feature 分支的 base。

| 维度 | 说明 |
|------|------|
| 定位 | 解析目标仓库+基线分支，同步到基线最新 commit，并锁定 base SHA |
| 输入 | 目标 Story（用于确定端/仓库）+团队 GitHub 配置 |
| 产出 | 位于基线分支上的干净本地工作区+锁定的 base commit SHA（交给建分支步骤） |
| 边界 | 只检出基线；不创建 Feature 分支、不写代码、不推送 |

## 0. 配置取值

`{profile}` 是当前 profile 的文件名（不含扩展名，例如 `app-prod` / `cms-test`），由调用方经 profile 选择步骤解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在→停止，不要猜。

| 定位 | 配置键 |
|------|----|
| GHES 主机 | `profiles/{profile}.yaml` → `mcp.github.host` |
| 仓库 owner/组织 | `profiles/{profile}.yaml` → `mcp.github.org` |
| 目标仓库（`owner/name`） | `profiles/{profile}.yaml` → `mcp.github.repos.*.repo` —— 按 Story 的端/仓库选取（APP：`ios` / `android`；CMS：`cncms` / `monorepo`） |
| 基线分支 | `profiles/{profile}.yaml` → `mcp.github.repos.*.base` —— 各仓库自己的基线分支（例如 ios=`develop`，android=`dev`，两个 cms 仓库均为 `main`） |

必需配置键缺失（TBD）→停止并索取；不要猜仓库或分支。

## 1. 前置

| # | 条件 |
|---|------|
| 1 | 目标 Story 已知，且能解析出端/仓库（多仓库团队必须解析到唯一一个仓库；双端 Story 跑两次，每端一次） |
| 2 | GitHub MCP 鉴权可用（若 `mcp_auth` 失败则停止） |
| 3 | 仓库的本地工作目录由调用方在运行时提供，且该目录已克隆 GHES 仓库并配置了正确的 remote；若未提供路径或本地仓库未克隆→停止并报告，请人工先克隆，不要自动克隆（本地 git 凭证与 MCP 的 PAT 来自不同来源） |

## 2. 工作流

```
- S1 解析仓库+基线分支（依据profile，按Story的端）
- S2 通过GitHub MCP读取远端基线分支的最新commit（锁定SHA）
- S3 先确认工作区干净，再把本地同步到该基线commit
- S4 校验HEAD等于锁定的base SHA
- S5 报告锁定的base commit SHA（交给建分支步骤）
```

> 双端 Story：一个 APP 功能可能同时改动 iOS 与 Android。本 Skill 每次运行只处理单端/单仓库；双端 Story 由开发步骤独立跑两次，每端一次（两个仓库、两个分支、两套验证），不是一次运行里混合两个仓库。

### S2 读取远端基线（GitHub MCP）

通过 GitHub MCP `get_branch`（`owner`、`repo`、`branch`=该仓库的 base）读取基线分支的 head commit；取返回的 `commit.sha` 作为锁定的**base SHA**。即便期间有人向基线推送，base 仍可复现。

> 通过 MCP 读取；不要猜 SHA。若 `get_branch` 失败，执行 `mcp_auth` 并重试一次；仍失败则报告并停止。

### S3 同步本地工作区

**先查干净，再动工作区**：在调用方提供的仓库本地工作目录内，先确认没有未提交改动，再执行 fetch/checkout/reset，避免覆盖他人的工作。

```bash
git status --porcelain     # 必须先执行：若非空（存在未提交改动），停止并报告，不要继续
git fetch origin {base}
git checkout {base}
git reset --hard {base_sha}
```

> 干净检查是硬性前置门禁：若 `git status --porcelain` 非空，停止；绝不在存在未提交改动时执行 checkout/reset，避免丢失他人的工作。

### S4 校验状态

交接前确认 HEAD 等于锁定的 base SHA：

```bash
git rev-parse HEAD         # 预期等于锁定的base SHA
```

HEAD 不匹配→停止并报告；不要进入建分支步骤。

## 3. 强制规则

| 规则 | 说明 |
|------|------|
| 远端只读 | 本步骤只读远端（`get_branch`）；不创建分支、不 commit、不推送 |
| 锁定 base SHA | 一律锁定明确的 commit SHA；不依赖「分支当前指向哪里」 |
| 不破坏本地工作 | 绝不对非本步骤产生的未提交改动执行 `reset --hard`——停止并报告 |
| 每次运行一个仓库 | 每次运行只解析到一个仓库/端；不要一次运行检出多个仓库 |
| 不要写死 | 仓库与基线分支来自团队配置；不要写死 |

## 4. 质量门禁

- 仓库与基线分支由配置解析得出（不是猜的）
- base commit SHA 已通过 MCP 读取远端锁定
- 本地工作区干净，且 HEAD 等于锁定的 base SHA
- 未丢弃任何未提交的本地工作

## 5. 输出

```markdown
基线已检出：{owner}/{repo} @ {base}

- **Base commit**：{base_sha}
- **本地状态**：干净，HEAD = {base_sha}
- **下一步**：从该base SHA创建唯一的AI Feature分支
```

## 6. 排障

| 现象 | 处理 |
|------|------|
| MCP 鉴权失败 | 执行 `mcp_auth` 并重试一次；仍失败则报告 |
| `get_branch` 未找到 | 检查配置中的仓库与基线分支；停止，不要猜 |
| 本地工作区存在外来的未提交改动 | 停止并报告；不要对其执行 `reset --hard` |
| 本地 remote 与解析出的仓库不一致 | 报告该不一致；不要检出错误的仓库 |
| 本地仓库未克隆或未提供工作目录 | 停止并报告，请人工先克隆并提供路径；不要自动克隆 |
| 团队常量缺失 | 停止；说明缺失的配置键与应提供者 |

## 7. 相关

- 上游：开发步骤启动（Story+已确认的 Story 级详细技术方案）
- 下游：feature-branch（从锁定的 base SHA 创建唯一的 AI Feature 分支）
