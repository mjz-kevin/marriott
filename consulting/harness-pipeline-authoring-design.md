# Harness 流水线查询 + 标准化新建 · 设计方案

> 状态：调研后的方案稿，**尚未实现**。落地时再改 `.cursor/agents/`、`.cursor/skills/`、`init/roles.json` 与 `doc/AI-Toolchain-Design.md`。
> 调研依据：现网 Harness（`cnmobile` / `cncms`，2026-11-01）、团队 profile、现有 `cicd-agent` / `harness-invoke`、[`harness-ai-interview.md`](harness-ai-interview.md)。

---

## 0. 一页结论

现有 `cicd-agent` **只触发已有流水线、不创建 / 不改定义**。要把「查 APP/CMS 现网 Harness」和「按模板新建一条流水线并验收」做成通用流程，应**新增一个 Agent + 三条 Skill**，不要扩写 `cicd-agent`。

| 问题 | 结论 |
| --- | --- |
| 谁来做 | 新 Agent：`pipeline-agent`（Pipeline Agent）。使用角色：**仅 TL / Dev**。QA 继续只用 `cicd-agent` 触发。 |
| 查什么 | 新 Skill：`harness-inventory`。运行时从 Harness 拉流水线 / 模板 / Service / Environment，不把可查询事实抄进 profile。 |
| 怎么新建 | 新 Skill：`harness-pipeline-authoring`（按标杆填模板 → 出 YAML）+ `harness-pipeline-publish`（YAML 进 Git → PR → 合并后 Harness 同步 / import）。冒烟部署**复用** `harness-invoke`，只发 `dev` / `test`。 |
| 通用怎么做 | Agent / Skill 一套；APP / CMS 差异进 profile 新段 `mcp.harness.authoring`（配置仓、Connector、默认模板版本、标杆流水线、族别）。 |
| 验收 4 门 | ① 参照模板 ② 约定路径写出 YAML ③ Harness 里出现合法流水线 ④ 低环境冒烟成功。 |
| 人工确认 | 6 个硬闸：意图、模板/标杆、入参表、YAML 草稿、发布方式、冒烟入参。另 1 个可选：是否登记进 `pipelines` 白名单。 |
| 本期不做 | 改 Account 层模板、新建 Secret / Connector / Environment / Infra、高环境部署、`utility` / STO 动态壳、手写移动端流水线（二期）。 |

```mermaid
flowchart TD
    PRE{"P-pre 查询还是新建？"} -->|"查询"| INV["P1 盘点现网资产"]
    PRE -->|"新建"| P0["P0 选 profile"]
    INV --> QDONE["只读报告 · 结束"]
    P0 --> P1["P1 盘点：模板 / 标杆 / Service / Env"]
    P1 --> P2{"P2 选定族别 + 模板 + 标杆"}
    P2 -->|"人工确认"| P3["P3 收集 templateInputs"]
    P3 -->|"人工确认"| P4["P4 生成 YAML + 对照模板校验"]
    P4 -->|"人工确认草稿"| P5["P5 Git 写 YAML + 提 PR"]
    P5 -->|"人工确认 / 合并"| P6["P6 Harness 同步或 import"]
    P6 --> P7["P7 低环境冒烟 · 复用 harness-invoke"]
    P7 -->|"人工确认入参"| P8["P8 报告四门验收"]
```

---

## 1. 调研：现网是什么样

### 1.1 两队拓扑（现网核对）

| 维度 | APP `cnmobile` | CMS `cncms` |
| --- | --- | --- |
| 流水线数量 | 26 | 17 |
| 存储 | 绝大多数 REMOTE；`kongbase*` 为 INLINE | 14 REMOTE + 3 INLINE |
| YAML 仓库 | **分散**：`android-dragon-app` / `ios-dragon-app` / 模块仓；FE 在 `cnsto-harness` | **集中**：`cncms-harness` |
| 路径约定 | `.harness/orgs/cnexperience/projects/<project>/pipelines/<id>.yaml` | 同左 |
| Git Connector | 混用 `gittemp`（Android Adhoc）与 `org.git`（frontend-monorepo） | 全部 `org.git` |
| 是否用 CICD 模板 | 原生 Android / iOS **不用**，手写 Run Step；`frontend-monorepo` 引用 `org.CICD@2.1.23-cnmobile` | `*CICDFE` / `cncms_cicd_custom_migration` 等引用 `org.CICD@<团队后缀版>` |
| 现有工具链能触发 | profile 只登记 4 条低环境交付线 | profile 登记 9 条；`utility` / STO 占位刻意不登记 |
| 沙箱 | 多条 `*_Sandbox`、另有 `iOS_Dragon_App_AISDLC_Test` | 无独立沙箱流水线 |

### 1.2 两条「族」，不能用同一套生成逻辑

**族 A — 模板流水线（本期主路径）**

现网标杆：

- CMS `DiDiCICDFE` → `org.CICD@2.1.11-didi-fe`，YAML 在 `cncms-harness`，codebase = `cn-frontend-monorepo`，`app: didi-renderer`
- CMS `cncms_cicd_custom_migration` → `org.CICD@2.1.10-cncms-migration`（CI + App/Migration 并行部署）
- APP `frontend-monorepo` → `org.CICD@2.1.23-cnmobile`，YAML 在 `cnsto-harness`，codebase = `sto-frontend-monorepo`

共同形态：整条流水线几乎只有 `template.templateRef` + `templateInputs`。编排由模板固定：

`CI → Setup_CD → Deploy_Dev → Deploy_Test → 并行 Deploy_Staging / Deploy_Perf → Deploy_Production`

模板预留插槽（本期只**保留为空 `<+input>`**，不擅自塞 step）：

`Pre_Build_Step` / `Post_Build_Step` / `Predeployment_step` / `Canary_Insert` / `Post_Deployment_Insert`

流水线 YAML 真正要填的是：identifier / name、codebase（`connectorRef` + `repoName`）、CI 变量（`app` / `dockerfilename` / `customtag`）、各环境 `environmentRef` / `serviceRef`。

**族 B — 手写移动端 CI（二期）**

现网标杆：`Android_Adhoc_Build`（REMOTE，`android-dragon-app` / `dev` 分支，Connector `gittemp`）。纯 CI、无 `environmentRef`，大量内联 Run Step（Gradle / Appdome / Appcircle / Vault）。**没有 CICD 模板可套**。本期若用户要「新建一条 Android / iOS 流水线」，Agent 应停下来说明：只能克隆最近邻标杆，且必须单独评审，不走族 A 自动生成。

### 1.3 模板层

- Account 层 REMOTE（`AAD/harness`，版本极多）— **AI 禁止改**
- Org 层 `cnexperience` 约 60 个版本，抽查为 INLINE；主模板 identifier 就是 `CICD`，版本号 `<semver>-<团队后缀>`
- Project 层：`cncms` 25 个、`cnmobile` 较少
- 团队私有改造方式：复制母版 → 加后缀（`-didi-fe` / `-cncms` / `-cnmobile` / `-campaign`）→ 流水线钉死该 `versionLabel`

新建流水线应**引用已有团队版本**，禁止 AI 新建 / 升级 Account 或 Org 模板。

### 1.4 一条流水线旁边还有什么

CMS 现网已有 16 个 Service（`didi_renderer`、`cncms`、`camp_utilities`、`payment_console` …）。模板流水线的 `serviceRef` / `environmentRef` / Infra **必须事先存在**。本期 AI **不创建** Service、Environment、Infrastructure、Connector、Secret——缺了就停，列出缺口交给平台 / DevOps。

Harness MCP 已具备：`pipeline` 的 list / get / create / import、`template` 的 list / get、`runtime_input_template`、`pipeline_resolved_yaml`、执行与诊断。**能力够，缺的是规范与闸门**，不是再写一套 REST。

### 1.5 和现有 `cicd-agent` 的边界

| | `cicd-agent` + `harness-invoke` | 本方案 `pipeline-agent` |
| --- | --- | --- |
| 对象 | profile `pipelines` **白名单里已有的**流水线 | 还没有、或尚未登记的流水线 |
| 动作 | 读入参 → 确认 → **触发** → 等到终态 | 盘点 → 套模板 → 写 YAML → PR / import → **低环境冒烟** |
| 禁止 | 创建 / 修改定义；高环境 | 改模板本体；建 Secret / Connector；高环境冒烟；把危险流水线登记进白名单 |
| 用户 | TL / Dev / QA | **仅 TL / Dev** |

冒烟部署必须调用现有 `harness-invoke`，不得在新 Agent 里另写一套触发。新流水线在未写入 `mcp.harness.pipelines` 之前，`harness-invoke` 会因「未登记」拒绝——所以 P7 需要一条**一次性、经确认的冒烟豁免**（见 §6），而不是改白名单。

---

## 2. 三层装配（与仓库约定对齐）

### 2.1 为什么是新 Agent，而不是扩 `cicd-agent`

1. `cicd-agent` 的硬范围写死了「Never create or modify a pipeline definition」。把创建塞进去，等于拆掉已有安全契约，QA 误触发创建的风险也变高。
2. 创建路径的状态、确认点、Git 写权限与触发路径完全不同（要写配置仓、提 PR）。
3. 仓库惯例：Agent 只编排「调哪个 Skill、何时停下来问人」；Skill 只写 Marriott 规范。创建规范（模板族、路径、校验）不应塞进 `harness-invoke`。

### 2.2 Agent

| 项 | 内容 |
| --- | --- |
| 文件 | `.cursor/agents/pipeline-agent.md` |
| 展示名 | Pipeline Agent |
| 用户 | 👤 TL / Dev |
| 模式 | `query`（只读盘点） / `create`（标准化新建，本期） |
| 本地状态 | `.ai-sdlc/pipeline/{run_id}/`（`state.md`、YAML 草稿、校验报告、PR / 执行句柄） |
| MCP | Harness **读 + 受限写**（创建 / import 流水线定义；**不读 Secret**；触发只通过 `harness-invoke`）；GitHub **读 + 写配置仓 PR**；Jira 可选评论；Confluence 只读 |

`query` 可在任意仓库由 TL / Dev 发起：「现在 APP / CMS 有哪些流水线 / 模板 / Service」。`create` 必须先能唯一定位目标项目（profile 的 `org_id` / `project_id`）。

二期再考虑的模式（本期 Agent 遇到就停、记到待办，不展开）：`add-step`（往插槽加 step）、`refactor`（手写流水线模板化）。

### 2.3 Skills

全部放现有分组 `cicd/`（与 `harness-invoke` 并列）。角色：`roles.json` 的 **TL + Dev**；**不发给 QA**。

| Skill | 职责 | 不负责 |
| --- | --- | --- |
| `harness-inventory` | 按当前 profile 的 org/project **只读**列出：流水线（id / storeType / git 路径 / 是否引用模板 / 近况）、模板（层 / identifier / versionLabel / 是否 stable）、Service、Environment。输出结构化目录，供人看，也供后续节点当输入。 | 不触发、不创建、不猜「哪条是交付线」（交付线仍是 profile `pipelines`） |
| `harness-pipeline-authoring` | 按族 A：选定标杆 → 读模板 + 标杆 YAML → 填 `templateInputs` → 生成目标 YAML → **对照模板做合规校验**（§5 门 ①）。族 B 本期直接 `blocked`。 | 不写 Git、不调 `harness_create`、不部署 |
| `harness-pipeline-publish` | 在约定路径写入 YAML → 开分支 / 提 PR（复用 `feature-branch` + `create-pr` 的确认闸）→ 合并后 `import` 或等待 Git Experience 同步 → 回读 `entityValidityDetails.valid`。 | 不改模板、不直写 INLINE、不绕过 PR 推 `main` / `dev` |

复用、不新写：`profile-select`、`sensitive-data-guard`、`kb-query`、`feature-branch`、`create-pr`、`harness-invoke`。

### 2.4 Profile 只记人的决策（新段）

可查询的（模板版本列表、入参规格、Service 清单）**不要抄进 profile**。只加 `mcp.harness.authoring`：

```yaml
# 示意，落地时四份 profile 一起加，注释用中文
mcp:
  harness:
    authoring:
      enabled: true
      family: template_cicd          # app-test 对移动端可写 handwritten_ci，本期 create 会 blocked
      yaml_repo: cnexperience/cncms-harness
      yaml_branch: main              # YAML 读取 / PR 目标分支
      yaml_path: ".harness/orgs/cnexperience/projects/cncms/pipelines/{pipeline_id}.yaml"
      connector_ref: org.git
      template_ref: org.CICD         # 允许引用的模板；钉死，AI 不得改成 Account 其它模板
      template_version: 2.1.11-didi-fe   # 本队当前标杆版本；升级是人的决策
      benchmarks:                    # 克隆用的现网标杆（人指定，不靠「名字像」）
        - { id: DiDiCICDFE, usage: fe-monorepo }
        - { id: cncms_cicd_custom_migration, usage: cms-app }
      smoke:
        env: test                    # 冒烟默认环境，必须 ∈ allowed_envs
        stages: [CI, Setup_CD, Deploy_Test]   # CMS 晋级链只跑这一段；APP 纯 CI 可省略
```

APP 两份 profile 示例差异：

| 字段 | `cms-*` | `app-*`（FE） | `app-*`（移动端） |
| --- | --- | --- | --- |
| `family` | `template_cicd` | `template_cicd` | `handwritten_ci`（本期 create → blocked） |
| `yaml_repo` | `cncms-harness` | `cnsto-harness` | 对应业务仓（`android-dragon-app` / `ios-dragon-app`） |
| `yaml_branch` | `main` | `main` | `dev` / `develop`（与现网一致，不统一） |
| `connector_ref` | `org.git` | `org.git` | 现网混用；标杆是 `gittemp` 则沿用标杆，禁止 AI 自己换 |
| `template_version` | 本队正在用的后缀版 | `2.1.23-cnmobile` | 无 |
| `benchmarks` | `DiDiCICDFE` 等 | `frontendmonorepo` | `Android_Adhoc_Build` / `iOS_Dragon_App_Testflight_Dev` |

---

## 3. 节点设计

> 对用户只展示「可读名」。内部码 `P-pre`…`P8` 只写在 `state.md`。

| 内部码 | 可读名 | Skill | 停下来的条件 |
| --- | --- | --- | --- |
| `P-pre` | 请求是否可执行 | — | 没说清「查询」还是「新建」；新建缺服务名 / 仓库 |
| `P0` | 初始化 / 选 profile | `profile-select` | profile 不可用 |
| `P1` | 盘点现网资产 | `harness-inventory` | Harness 鉴权失败 |
| `P2` | 选定族别、模板、标杆 | `harness-pipeline-authoring` | **人工确认**；族 B 或模板不在允许列表 → `blocked` |
| `P3` | 收集并确认入参 | 同上 | **人工确认**完整入参表；缺 Service / Env → `blocked`（列缺口） |
| `P4` | 生成 YAML 并校验模板合规 | 同上 | **人工确认**草稿；门 ① 失败不得进入 P5 |
| `P5` | 写入配置仓并提 PR | `harness-pipeline-publish` + `create-pr` | **人工确认**标题 / 正文 / reviewer；禁止直推目标分支 |
| `P6` | 创建 / 同步到 Harness | `harness-pipeline-publish` | 合并后才 import / 等同步；YAML 非法 → `blocked` |
| `P7` | 低环境冒烟 | `harness-invoke` | **人工确认**运行时入参；环境不在 `allowed_envs` → 与现网相同，**无放行通道** |
| `P8` | 报告四门验收 | — | 可选：是否建议把 id 登记进 profile `pipelines`（**AI 不得自己改 profile**） |

`query` 模式：`P-pre → P0 → P1 →` 输出目录后 `done`。可同时盘点 APP 与 CMS（两次 profile / 两次 project scope），在一份报告里对照。

### 3.1 各节点做什么

**P-pre**  
只看用户原话。缺意图就问，不先扫 Harness。一次问清：查询还是新建；新建则要服务 / 应用名、代码仓库、族别（FE 模板 / CMS 主站 / 移动端）。点名「Android 新流水线」→ 直接告诉用户本期只支持族 A，族 B 二期。

**P1 盘点（查询与新建共用）**  
对当前 `org_id` + `project_id` 拉：

1. 流水线：id、name、storeType、git `filePath` / `repoName` / `branch`、是否 `template.templateRef`、最近执行（若有）
2. 模板：scope（org / project）、identifier、versionLabel、type、stable
3. Service / Environment 标识列表
4. 对照 profile `pipelines`：哪些已是交付线、哪些未登记

查询模式到此结束，报告用表，不改任何外部系统。

**P2 选模板与标杆**  
规则（机器执行，不靠「看起来像」）：

1. `family` 必须是 `template_cicd`，否则停
2. `templateRef` / `versionLabel` **必须等于** profile `authoring.template_ref` / `template_version`（人要换版本 = 先改 profile，不在对话里改）
3. 标杆必须落在 `authoring.benchmarks`；多条则问人
4. 读标杆 YAML + 该版本模板，抽出必填 `templateInputs`

**P3 入参表（必须等人）**  
一张表，分三类：

| 类 | 字段 | 来源 |
| --- | --- | --- |
| 标识 | `name`、`identifier`、目标 `file_path` | 人提供；identifier 校验 `[A-Za-z][A-Za-z0-9_]*`，且 P1 目录中不存在 |
| 代码 | `connectorRef`、`repoName`、默认 build 分支 | Connector 用 profile；仓库必须是人指定的现有仓 |
| 运行 | `app`、`dockerfilename`、`serviceRef`、各低环境 `environmentRef` | `serviceRef` / `environmentRef` 必须出现在 P1 清单里 |

高环境 stage（Staging / Perf / Production）**可以留在 YAML 里**（模板自带），但 P7 不得执行它们。CR 号、Tosca、邮件 cc 保持标杆的 `<+input>` / 默认值，不编造。

缺 Service / Env / Infra → 停，输出「平台侧待建清单」，不调用 `harness_create` 去补。

**P4 生成 + 门 ①**  
以标杆 YAML 为底，只改 P3 确认过的字段。然后跑合规校验（§5）。通过后把完整 YAML 给人看，**等确认**才写盘。`sensitive-data-guard` 扫描草稿；命中则 blocked。

**P5 / P6 发布**  
推荐默认（访谈稿 C1 的推荐项，作为本方案基线）：

1. 在 `yaml_repo` 从 `yaml_branch` 拉出 `feat-ai/{story_or_slug}-harness-{identifier}`
2. 写入 `yaml_path`
3. `create-pr`：展示标题 / 正文 / reviewer，确认后才创建
4. **人合并 PR**（Agent 不 merge）
5. 合并后：若 Git Experience 已自动出现流水线 → P6 只回读校验；否则 `harness_execute(pipeline, import)`，参数用 profile 的 repo / branch / file_path / connector

禁止：

- `store_type=INLINE` 创建
- 对目标分支 `git push`
- 用 `harness_create` 把 YAML 直接提交到 `main` / `dev`（那会绕过 PR）
- 改 Account / Org 模板文件

**P7 冒烟**  
只跑 `authoring.smoke.env`（必须 ∈ `allowed_envs`）。CMS 晋级链带上 `smoke.stages`，不得落到 Staging / Prod。触发前走 `harness-invoke` 的入参确认卡（与日常部署同一套纪律：展示、等待、不默认必填项、不二次触发）。

未登记流水线的处理：`harness-invoke` 增加一个**仅供 `pipeline-agent` P7 使用的**调用约定——调用方必须同时给出 `smoke_once: true`、本次 `pipeline_id`、以及 `state.md` 里 P6 已成功的证据。Skill 校验：id 等于本次新建、env 在白名单、stage 子集不越界。这不是「把流水线加入日常可触发列表」。日常触发仍要人改 profile。

**P8 报告**  
四门验收逐项 ✅ / ❌。失败停在对应门，不自动重跑。成功可**建议**一段 profile `pipelines` 条目草稿，等人自己改 yaml。

---

## 4. 人工确认点（硬闸）

和 `cicd-agent` 的 C3_confirm 一样：**展示 ≠ 同意**。原话里的服务名、标杆默认值、上一轮确认，都不能代替「这一次」的确认。

| # | 节点 | 必须看到什么 | 同意之后才允许 | 绝不能用确认换到的事 |
| --- | --- | --- | --- | --- |
| H1 | P-pre | 模式（查询 / 新建）、目标团队、服务 / 仓库 | 进入 P0 | 把族 B 当成族 A 硬生成 |
| H2 | P2 | 模板 `ref@version`、标杆 id、将克隆的 stage 列表 | 进入 P3 | 换用未登记模板 / 升级 Account 模板 |
| H3 | P3 | 完整入参表：identifier、repo、app、dockerfile、serviceRef、低环境 env；缺口清单 | 进入 P4 | 人说「先建 Service」就让 AI 去建 |
| H4 | P4 | 完整 YAML 草稿 + 门 ① 校验报告（diff 相对标杆） | 进入 P5 | 门 ① 失败仍写仓 |
| H5 | P5 | 目标仓 / 分支 / 路径、PR 标题正文 reviewer | `gh pr create` / 等价 MCP | 直推 `main`/`dev`、INLINE 创建、Harness API 直接 commit |
| H6 | P7 | `harness-invoke` 入参表 + 将执行的 stage 子集 + 「仅低环境冒烟」 | 触发执行 | 冒烟 Staging / Prod；把新 id 写进 `pipelines` |
| H7 | P8（可选） | 建议的 profile 条目 | 人自己改 profile | AI 改 `.cursor/profiles/*.yaml` |

不需要确认的（自动做、失败则 blocked）：P1 只读盘点、P6 回读合法性、`sensitive-data-guard`、合并后的 import（H5 已覆盖「允许创建这条」）。

---

## 5. 四门验收标准

用户给的验收口径拆成可机器判定的门。P8 必须四门都给结论，缺一门就是未完成。

### 门 ① 是否参照模板

全部满足才算过（族 A）：

- YAML 根上有 `template.templateRef` = profile `authoring.template_ref`
- `versionLabel` = profile `authoring.template_version`（逐字）
- 未手写一套与模板平行的 `stages:`（只允许 `template` + `templateInputs`）
- 标杆里的 stage identifier 集合被保留（允许未填的 insert 仍为 `<+input>`）
- 相对标杆的 diff **只包含** P3 确认过的字段（name / identifier / codebase / app / dockerfile / service / env）；多出来的 step / 改掉的 failure strategy / 新 secret 引用 → 失败
- identifier 未与 P1 目录冲突；路径符合 `yaml_path`

族 B 本期不评此门，直接 `blocked`。

### 门 ② 新建 YAML 配置

- 文件落在 `{yaml_repo}` 的约定路径，内容与 P4 已确认草稿一致（hash）
- 经过 `sensitive-data-guard`
- 以 PR 形式存在（链接写入 `state.md`），而不是只在 `.ai-sdlc/` 本地

### 门 ③ 创建流水线

- Harness 该 project 下能 `get` 到同一 `identifier`
- `storeType=REMOTE`，`gitDetails.filePath` / `repoName` 与约定一致
- `entityValidityDetails.valid == true`
- 回读 YAML 的 `templateRef` / `versionLabel` 仍等于门 ①

### 门 ④ 部署成功

- 存在一次由本 Agent P7 触发的 execution（句柄 + build number）
- 目标环境 ∈ `allowed_envs`；CMS 实际 `stagesExecuted` ⊆ `authoring.smoke.stages`
- 终态为 `Success`，或 `IgnoreFailed` 且点名了被忽略的 stage（与 `harness-invoke` 口径一致）
- 失败则门 ④ ❌，附 stage 级摘要；**不自动重跑**

---

## 6. 安全与权限

沿用工具链红线，并加上「定义写入」特有的几条：

1. **高环境**：冒烟不得进入 staging / stg / uat / perf / prod。无确认放行通道。YAML 里可以保留这些 stage（模板如此），执行时用 stage 子集收口。
2. **不改模板本体**：Account / Org / Project 模板一律只读。要升 `versionLabel` 先改 profile。
3. **不建底层资源**：Service、Environment、Infra、Connector、Secret 不在本期 Skill 的 create 列表里。
4. **不碰危险流水线**：`utility`（自由 `environmentRef` + `K8sDelete`）、`HARNESS_STO_REMEDIATION_PLACEHOLDER`（动态 YAML）。inventory 可以列出来并标注「禁止作为标杆 / 禁止登记」。
5. **不读、不回显 Secret**：YAML 里只允许出现标杆已有的 `<+secrets.getValue(...)>` 引用；新增 secret 路径 → 门 ① 失败。
6. **Git 只走 PR**：配置仓与业务仓的 `.harness/` 都是评审对象。`create-pr` 的确认闸必须保留。
7. **日常触发白名单不自动膨胀**：P7 的 `smoke_once` 不能变成 `pipelines` 新条目。
8. **MCP 权限（设计文档 §6.1 落地时要加一行）**：Pipeline Agent · Jira R+W¹ · Confluence R · GitHub R+W（仅配置仓分支 / PR）· Harness R+W³ · Figma —。W³ = 创建 / import **本 project 的 pipeline 定义** + 经 `harness-invoke` 的低环境冒烟；禁止 delete、禁止改模板、禁止读 Secret。

---

## 7. 分阶段

| 期 | 范围 | 完成定义 |
| --- | --- | --- |
| **本期（方案落地）** | `query` + 族 A `create`（CMS FE / CMS 主站 / APP frontend-monorepo 同类） | 四门验收在一条真实新服务（或沙箱 identifier）上跑通；inventory 能同时出 APP / CMS 对照表 |
| **二期** | 族 B：以最近邻移动端流水线为底的**参数化克隆**（仍要 H2–H6）；插槽加 step（只写五个 insert） | 单独规范 + 独立标杆（如 `Android_Adhoc_Build`） |
| **三期** | Input Set / Trigger 纳入 Git；只读 RCA（失败 execution → `harness_diagnose`） | 不自动重跑；RCA 结论给人 |
| **明确不做** | 改 `AAD/harness` 母版、Terraform 管 Harness、高环境发布、AI 自建集群资源 | — |

访谈稿里仍空着的客户决策（B1 改流水线审批、A2 Connector 去留、C1 权限档）不阻塞本期：本方案已按「YAML → PR → 人合并 → 低环境冒烟」落档。若客户改口要「Harness API 直写」，只改 `harness-pipeline-publish` 的默认路径，Agent 节点不用拆。

---

## 8. 落地时要改的仓库资产（实现阶段清单，本期只设计）

按 [`change-checklist.md`](../maintenance/change-checklist.md) §1 / §4：

| 资产 | 动作 |
| --- | --- |
| `.cursor/agents/pipeline-agent.md` | 新建；节点、确认、禁止项、状态卡 |
| `.cursor/skills/cicd/harness-inventory/SKILL.md` | 新建 |
| `.cursor/skills/cicd/harness-pipeline-authoring/SKILL.md` + `references/`（族 A 校验规则、标杆字段表） | 新建 |
| `.cursor/skills/cicd/harness-pipeline-publish/SKILL.md` | 新建 |
| `.cursor/skills/cicd/harness-invoke/SKILL.md` | 增加「P7 smoke_once」约定，默认行为不变 |
| `.cursor/profiles/{app,cms}-{test,prod}.yaml` | 增加 `mcp.harness.authoring` |
| `init/roles.json` | TL / Dev 增加 agent + 三条 skill |
| `AGENTS.md` §2 / §3、`doc/AI-Toolchain-Design.md` §2 / §4 / §5 / §6 | 同步 |
| `CHANGELOG.md` Unreleased | 记「新增」 |
| `init/check.py` | 实现前若 Agent 先合入、Skill 未齐，把 skill 名写入 `PLANNED_SKILLS` |

---

## 9. 待你拍板（实现前）

下面 4 项会改变节点，不拍板就不写代码：

1. **首条试点走哪条标杆？** 建议 CMS `DiDiCICDFE` 克隆一条沙箱 id（如 `AiSdlcHarnessProbe`），Service / Env 用现成的 `didi_renderer` + `dev`/`test`。APP FE 用 `frontend-monorepo` 作第二试点。移动端不做首试点。
2. **发布默认是否接受「只走 PR、Agent 不 merge」？** 本方案按是。若要求 Agent 合并，要另加 CODEOWNERS / 保护分支例外，不建议。
3. **冒烟豁免 `smoke_once` 能否改 `harness-invoke`？** 本方案按是（最小口子、有 P6 证据）。若不允许改 invoke，P7 只能让人在 Harness UI 点一次，门 ④ 改为「人贴 execution URL，Agent 只读验收」。
4. **查询是否要跨项目一次出 APP+CMS？** 本方案按是（两次 scope，一份对照表）。若凭据只能看本队 project，则只出当前 profile 那一队。

---

## 10. 和访谈稿的衔接

| 访谈点 | 本方案怎么用 |
| --- | --- |
| C1 新服务按模板生成 YAML | 本期主路径：族 A + `templateInputs` |
| 点 3 / B1 改流水线流程 | 落成「YAML → PR → 人审 → 合并生效」，不走 UI 直改、不走 API 直写 main |
| 点 4 命名 / 编排 | 门 ① 用标杆 diff 代替尚未成文的规范；有成文规范再换成规则表 |
| 点 5 沙箱 | APP 已有 `*_Sandbox`；CMS 首试点用新 identifier，不改现网交付线 |
| 点 7 新增 step | 二期只允许五个 insert 插槽 |
| 点 8–12 仓库 / 模板层 | P1 只读呈现；创建时钉死 profile 里的仓、Connector、模板版本 |
| C2 失败 RCA | 三期；本期失败只给 stage 摘要（`harness-invoke` 已有） |
| 安全边界 | 只发低环境；Account 模板只读；不自动改 `pipelines` |
