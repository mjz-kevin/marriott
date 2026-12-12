---
name: create-pr
description: >-
  用团队 PR 模板生成高质量的 Pull Request 描述，并从真实 git diff 自动填满每一个
  章节。当用户要求创建 PR、发起 pull request、编写 PR 描述，或在本仓库执行
  `gh pr create` 时使用；
  触发词：创建 PR / 发起 pull request / 编写 PR 描述 / create a PR / open a pull request / gh pr create。
---

# 创建 Pull Request（团队模板）

选中正确的团队模板，并用真实改动填满每一个章节，产出可直接提交的 PR 描述，而不是一个空模板。

## 模板来源

模板位于本仓库的 `template/PR/` 下：

- 默认模板：`template/PR/pull_request_template.md`
- 场景模板：`template/PR/PULL_REQUEST_TEMPLATE/{feature,bugfix,hotfix,refactor,docs,release}.md`

务必先读取选中的模板文件，确保章节标题与检查项与团队当前版本一致。完整模板内容与选择规则见 [reference.md](reference.md)。

## 工作流

复制下面的检查清单并跟踪进度：

```
- [ ] 步骤 1：收集 diff 与分支上下文
- [ ] 步骤 2：只选定一个模板（场景可判定则用场景模板；否则由用户选；通用模板仅用于静默模式）
- [ ] 步骤 3：原文读取选中的模板文件
- [ ] 步骤 4：依据 diff 填满选中模板的每一个章节
- [ ] 步骤 5：把草稿交给用户评审
- [ ] 步骤 6：创建 PR（仅在用户要求时）
```

**步骤 1 — 收集上下文。** 确定基线分支并检视改动。**逐步执行，不要使用 `$(...)` 命令替换或 `2>/dev/null`（Windows 原生 shell 不支持）：**

```bash
# 1) 当前分支
git rev-parse --abbrev-ref HEAD
# 2) 找到与基线的 merge base（其 SHA 用于后续 diff；失败时回退到 HEAD~1）
git merge-base origin/HEAD HEAD
# 3) 用上一步的 SHA 检视改动（记作 <base_sha>）
git log --oneline <base_sha>..HEAD
git diff --stat <base_sha>..HEAD
git diff <base_sha>..HEAD
```

若 `git merge-base` 没有输出（没有 origin/HEAD 等），回退用 `HEAD~1` 作为 `<base_sha>`。这些 git 子命令本身跨平台表现一致；关键是把「找 SHA」和「用 SHA」拆成两步，不要内联命令替换。

从分支名中提取 Jira 工单号（命名约定：`[JIRA-TICKET]-[description]`，例如 `GTI-1234-config-data-new-arch`）。

**步骤 2 — 只选定一个模板。模板绝不混用** —— PR 正文只使用一个模板文件的章节。按以下顺序判定：

1. **可判定 -> 用场景模板。** 依据 [reference.md](reference.md) 中的表格，若 diff / 分支 / 工单特征明确指向 `PULL_REQUEST_TEMPLATE/` 中的某一个场景（feature/bugfix/hotfix/refactor/docs/release），直接选定该场景模板，并在草稿说明中给出选择依据。
2. **不可判定（混合类型、信号冲突或没有明确依据）-> 交给用户选。** 不要自行默认；用 `AskQuestion` 列出候选场景模板（最可能的放在最前，标注「(Recommended)」），并把通用模板 `pull_request_template.md` 也作为一个选项。按用户所选执行。
3. **静默模式且不可判定 -> 用通用模板。** 仅当用户明确要求静默执行 / 不要提问（例如「静默执行」、「don't ask me」、「run non-interactively」）**且**场景无法判定时，不再询问，回退到通用模板 `pull_request_template.md`，并在草稿中注明「使用通用模板：静默模式，场景不可判定」。静默模式绝不覆盖规则 1 —— 场景可判定时仍用其场景模板。

被 `dev-agent` 调用本身不等于静默模式；只有用户要求时才算静默。

**步骤 3 — 原文读取选中的模板文件。** 只读取选中的那一个文件（`PULL_REQUEST_TEMPLATE/{scenario}.md` 或 `pull_request_template.md`）。绝不凭记忆硬写模板文本，也绝不从另一个模板里引入章节；以文件为准。

**步骤 4 — 依据 diff 填满选中模板的每一个章节**（以下各项仅适用于选中模板实际具备的章节）：
- 写出具体的「What & Why」—— 引用实际改动的文件/模块。
- 勾选正确的「Type of change」。
- 列出真实、可复现的测试步骤。
- 按 diff 实际触及的范围填写「Impact」（是否需要 DB 迁移？配置/环境变量是否变更？是否向后兼容？）。
- 只有 diff 能证实时才勾选检查项；否则留空，并明确指出需要作者自行核实的条目。
- 「Screenshots」章节：若没有 UI/视觉相关的文件改动，勾选「no visual changes」；否则提示作者附上截图/录屏。
- 「AI Assistance」章节（AI 来源标记）：当 PR 由 `dev-agent` 发起（调用方如此声明），或分支以 profile 的 `code.branch.prefix` 开头（例如 `feat-ai/`），或 `<base_sha>..HEAD` 中的 commit 带有 `code.ai_provenance.commit_trailer`（用 `git log --format=%B <base_sha>..HEAD` 检查并查找该 trailer 行）时，勾选 **「AI-assisted」**。否则**两项都**留空由作者选择 —— 绝不代作者勾选「No AI assistance」。
- 绝不编造测试结果、工单号或审批记录。

**步骤 5 — 把草稿交给用户评审**，以代码块展示，在创建任何东西之前先与用户确认。

**步骤 6 — 仅在用户要求时创建 PR。** 把正文写入临时文件，然后使用：

```bash
gh pr create --base <base> --title "<title>" --body-file <tmpfile>
```

优先用 `--body-file` 而非 `--body`，以保留 markdown 格式与换行。这里不要用 `?template=` 传递场景模板 —— 该 URL 参数只在 GitHub 网页版「New PR」页面生效，对 `gh` 无效。

**AI 来源标签。** 当步骤 4 勾选了「AI-assisted」时，同时为 PR 打上当前 profile 中的 `code.ai_provenance.pr_label` 标签（经由 `profile-select` 获取；profile 中没有则回退为 `AIGenerated`）：

1. 先确认该标签在目标仓库中存在：`gh label list --search <label>`（或 GitHub MCP `list_labels`）。标签不存在时 `gh pr create --label` 会让整个创建失败，所以绝不传入未经检查的标签。
2. 存在 -> 在 `gh pr create` 上加 `--label <label>`（或者，若 PR 通过 GitHub MCP 创建，则随后对该 PR 号调用 `add_labels`）。
3. 不存在 -> **不带**标签创建 PR，并告知用户该标签尚不存在、需要仓库维护者创建（除用户明确要求，不要自行执行 `gh label create`）。正文中的「AI Assistance」勾选仍然记录了来源。

## 说明

- 本 Skill 负责填写正文内容。手工操作时 GitHub 网页版仍会自动加载 `.github/pull_request_template.md`；两套机制并存不冲突。
- 让作者对内容负责：未勾选的选项是有意保留，而非遗漏。未经核实，不要自动勾选安全相关选项（测试已通过、无敏感信息泄露）。
- 下游衔接：PR 创建后进入 code review 步骤 —— `diff-fetch` 拉取该 PR 的 diff，`code-review-rules` 按规范逐条审核，`review-comment` 组织审核意见，`merge-gate` 判定合并门禁并提交 review。
