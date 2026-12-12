---
name: user-story-authoring
description: >-
  把 PRD 拆成标准 User Story，带可测试的验收标准（前置条件 / 动作 / 可观测结果
  三要素），通过 INVEST 校验，并准备好建单所需的 Jira 字段取值。字段集、链接集、描述是否
  必须自包含、是否允许自动估点，全部遵循团队配置。当用户要求拆 Story、写 User Story、
  起草 AC，或从 PRD 准备 Jira 工单时使用；
  触发词：拆 Story / 写 User Story / 用户故事 / 拆分需求 / 写 AC /
  user story authoring。
metadata:
  agent: UserStory Agent
---

# User Story Authoring — 编写 User Story

把需求文档拆成可交付、可验收、可估点的 Story 清单，用于在建单前逐项填好字段。

| 维度 | 说明 |
| ---- | ------------------------------------------------------ |
| 定位 | 基于澄清结论与技术方案，把 PRD 拆成标准化的 User Story，并写全 AC 与 Jira 字段取值 |
| 输入 | PRD（含 Figma 链接）；PRD 级或更高层技术方案（可选，作为拆分粒度与依赖的参考） |
| 产出 | 会话内的 Story 清单（含句式、描述、AC、字段取值、回链），不落盘；经 PO 确认后由建单步骤消费 |
| 边界 | 只写做什么，不写怎么做；AI 不估点；不建单（那是发布步骤的事） |
| 核心检验 | 拆分质量的唯一标准：DEV 不读 PRD 就能动工，QA 不读 PRD 就能写用例 |

## 0. 配置取值

`{profile}` 是当前 profile 文件名（不含扩展名，如 `app-prod` / `cms-test`），由调用方通过 `profile-select` skill 解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在 -> 阻塞，不要猜。

| 定位 | Key |
| -------------- | ------------------------------------------------------------------------------- |
| 需要回链的资产集 | `profiles/{profile}.yaml` → `mcp.jira.links` |
| Agile Team 默认值 | `profiles/{profile}.yaml` → `mcp.jira.agile_team`（为空表示无默认值，需人工填写） |
| Label 枚举与自动填充策略 | `profiles/{profile}.yaml` → `mcp.jira.labels`（含合法枚举、大小写敏感性，以及允许自动填充的 `auto_fill` 类别） |
| Story 模板 | `references/user-story.md`（单一模板；团队差异由 `mcp.jira.labels`、`mcp.jira.links` 等 profile 键驱动） |

## 1. 前置

| #   | 条件 |
| --- | ------------------------- |
| 1   | 已有需求文档（PRD） |
| 2   | 技术方案是推荐输入，不强制：存在 PRD 级或更高层技术方案时，用它决定拆分粒度与依赖；缺失时不阻塞——按 PRD 拆分，并把受技术方案影响的粒度 / 依赖记为待定项 |

## 2. 拆分原则

### 按角色 + 场景 + 验收标准拆分

按用户可感知的能力拆分，而不是按功能模块或技术分层拆分。

| 反模式 | 正确做法 |
| ------------------- | --------------------- |
| 前端 Story / 后端 Story | 一个用户可感知的端到端能力 |
| 「订单模块开发」 | 「会员查看订单列表」「会员取消未支付订单」 |

### 垂直切片

每个 Story 应贯穿 UI -> 逻辑 -> 数据，并具备用户可感知的价值。当无法做成垂直切片时（无直接用户价值的工作），不要把 Story Type 标为 `Functional`，改标 `Technical` 或 `Enabler`，并在描述里说明价值（支撑什么、不做会怎样），以此弥补 INVEST 的 V（Valuable）：

| Story Type | 适用场景 | 示例 |
| ----------- | ----------------- | ----------------------- |
| `Technical` | 无直接用户价值的纯技术工作 | 重构、技术债清理、性能优化、埋点接入 |
| `Enabler` | 为后续功能铺路的基础设施 / 技术准备 | 搭建 mock 数据层、引入播放内核、搭建 CI |

### 粒度

- 单个 Story 应能在 1 个 Sprint 内交付；太粗 -> 继续拆
- 没有独立价值的过小条目 -> 合并
- 点数由 DEV / QA 估，不在此处写死

### 常见拆分维度

通用：CRUD 拆分 / 角色拆分 / 状态拆分 / 异常流拆分 / 灰度拆分

- 按团队约定的拆分维度补充团队约定的范围拆分维度（如端拆分、站点拆分、语言拆分）

## 3. 工作流

```
- S1 加载 PRD（+ 技术方案，若有）
- S2 梳理用户旅程，标出拆分点
- S3 生成 Story 清单（标题 + 句式 + 描述）
- S4 逐条编写 AC
- S5 INVEST 自检
- S6 填写 Jira 字段取值
- S7 建立 Story 间依赖与优先级
- S8 门禁检查 + 交 PO 确认
```

### S3 句式与摘要

```text
As a {role}, for {scenario}, I want to {action}, so that {value}.
```

单独写摘要（Jira Summary），<= 80 字符，以动词开头。

描述是否必须自包含由团队配置决定：
要求自包含时，描述必须脱离 PRD 也能读懂，包含背景 + 用户故事 + 详细需求说明 + 领域影响 + 设计 + 技术方案。

描述与 AC 只用 Markdown（标题 `##`、反引号行内代码、链接 `[text](url)`）；绝不用 Wiki（`h2.`、`{{code}}`、`*bold*`、`[url|url|smart-link]`）。带花括号的代码片段放进一对反引号内、花括号保持字面量（`` `swazzler { }` ``），绝不嵌套成 `{{swazzler { }}}`（会渲染出多余的 `}` / `{}}`）。`{{x}}` 是 Wiki 等宽代码，不是 `{guidance}` 占位符。

### S4 AC 规范

一条 AC 必须表达三要素：**前置条件**（身份 / 数据状态 / 环境）、**动作**（用户做了什么）、**可观测结果**（可断言的预期）。三要素齐备即可，不强制使用 `GIVEN/WHEN/THEN` 之类特定关键字——关键字风格或自然语句均可，只要三要素清晰、可测试。

关键字风格（参考，非强制）：

```markdown
AC 1: {one-line title}
GIVEN {precondition: identity, data state, environment}
WHEN  {user action}
AND   {additional action} (optional)
THEN  {observable expected result}
AND   {additional expectation} (optional)
```

硬性要求（G4）：

| 要求 | 说明 |
| ----- | -------------------------------- |
| 三要素齐备 | 缺少前置条件 / 动作 / 可观测结果中任意一项即不合格（不要求特定关键字） |
| 可观测 | 不写「体验流畅」「运行正常」「友好」 |
| 可自动化 | 每条 AC 至少能产出 1 个测试步骤 |
| 原子性 | 一条 AC 只验证一件事 |
| 覆盖度 | 每个 Story >= 3 条 AC，含 >=1 条异常 + >=1 条边界 |
| 可量化 | 涉及性能 / 数量 / 时长的必须给出数字 |

反模式 -> 正确做法：

| 反模式 | 正确做法 |
| ----------- | ------------------------------------ |
| THEN 页面显示正常 | THEN 订单列表在 1 秒内渲染完成，显示 3 条有效订单，按创建时间倒序排列 |
| GIVEN 用户已登录 | GIVEN 用户使用一个已绑定会员卡且有 1 笔已完成订单的账号登录 |

### S6 Jira 字段

逐项填写 Story 模板的字段表。把每个 `{guidance block}` 替换为真实取值。任何 **`Example`** 引用块（`> **\`Example\`**` …）仅供作者参考——绝不要把示例内容复制进 Story 产出。绝不要把表格开头的引导语句或 HTML 注释复制进 Story 产出。

| 字段 | 处理方式 |
| ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 必填字段 | 全部必填；缺一项建单即失败 |
| Agile Team | 按 `mcp.jira.agile_team` 默认值填写；该键为空表示团队无默认值，留给人工填写，不要编造 |
| Label | 只从 `mcp.jira.labels` 的合法枚举中选取，大小写严格遵循 `labels.case_sensitive`；只自动填充 `labels.auto_fill` 列出的类别。带 `auto_apply: always` 的类别（如 `ai_provenance` → `AIGenerated`）无条件应用，用于标记由 agent 创建 / 同步的工单。**`business_domain`**（当 `filter_gate: true` 时）是筛选硬门禁：按 Story 的功能性质对照 `labels.source` 上的官方领域定义判定领域（不是按标题字面措辞），命中多个时取最贴近核心价值的那个；缺失 / 填错会在下游被过滤掉。**`platform`**（存在时）：通过 `platform.platform_binding` 与 Component 规则保持一致——任何 Component 为 `iOS`（依 `components.platform_rule.ios_only`）的工单必须同时带 `iOS` platform 标签；单平台工单取该平台，跨平台工单显式判定。`process_labels.auto_fill` 为 false 的流程类标签只做检查、不自动填充；不要编造枚举之外的标签——先按 `labels.source` 指引与 TL / SM 对齐。`labels` 为空的团队无此约束 |
| Component | 按 `mcp.jira.components.platform_rule` 填写：由 `ios_only` 指定的平台专属工单选对应 Component，`android` = `none` 的平台工单不选 Component，跨端 / 平台无关的工单按需留空。**当 Component 设为 `iOS` 时，必须同步设置 `labels.platform` 中的 `iOS` 标签**（Component 与 platform 标签同源，保持一致）。未配置 `components` 的团队不处理 |
| Priority | 不填 |
| 条件填充字段 | 按条件填写（字段名来自团队配置，如 Impacted Systems） |
| 估点字段 | **始终留空**（Custom Field 1 / Custom Field 2） |
| 发布字段 | 不填（Fix Version；由发布流程 / CRQ 回填） |
| 链接的工作项 | 遍历团队配置的链接集（`mcp.jira.links`）逐一建立 |

## 4. INVEST 自检

| 维度 | 判定标准 |
| --------------- | ---------------- |
| **I**ndependent | 能否独立交付 |
| **N**egotiable  | 是否只写做什么、不写怎么做 |
| **V**aluable    | 是否具备独立价值 |
| **E**stimable   | 信息是否足够估点 |
| **S**mall       | 是否 <= 1 个 Sprint |
| **T**estable    | 每条 AC 是否可测试 |

任一项不通过 -> 重新拆分。

## 5. 质量门禁

- 每个 Story 都有 Parent（Epic）
- 每个 Story >= 3 条 AC，含异常与边界
- AC 中无模糊词
- 每个 Story 都有 Figma 链接
- 团队配置的链接集中列出的回链全部完整
- INVEST 六项全部通过
- 没有填写任何需要人工估点的字段
- 无 **`Example`** 标记残留、未替换的 `{…}` 引导占位符、HTML 注释、Wiki 标记（`h2.`、`{{…}}`、`[url|url|smart-link]`），也无高置信度的模板示例粘贴（依 prd-authoring 质量门禁 G2a）；**不要**单独因业务领域术语（Bonvoy、Marriott 等）而报警。按花括号层数判断：残留的**单层 `{x}`** 是泄漏的引导占位符（需修）；**双层 `{{x}}`** 是 Wiki 等宽序列化，不是占位符——判定为坏之前先用 `responseContentFormat: "markdown"` 重读
- Label 按 `mcp.jira.labels` 完整：`ai_provenance` 已应用；每个 `mandatory` 类别都有取值（`business_domain` 对照 `labels.source` 上的官方领域定义判定，不按标题字面措辞）；当工单的 Component 为 `iOS` 时，`iOS` platform 标签存在（Component ↔ platform 标签一致）；无枚举之外的标签
- 当团队要求描述自包含时：每条描述都自包含

## 6. 输出

不保存中间文件：Story 清单只在会话内给出（每个 Story 一个完整字段块，含句式、描述、AC、Jira 字段取值、回链），直接作为建单步骤的输入。交付后停止并等待 PO 确认；不要写 `stories-*.md`/`.yaml` 之类中间产物。

## 7. 相关

- 模板：references/user-story.md（单一模板；团队差异由 profile 驱动）
- 上游：prd-authoring、tech-solution-prd、tech-solution-detail
- 下游：user-story-publish
