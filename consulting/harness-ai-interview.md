# Harness 流水线 AI 改造 · 客户访谈记录模板

> 用途：作为咨询开发方，与客户 DevOps / 平台团队访谈，摸清 Harness 流水线的现状与变更流程，为「流水线开发类 skill」「失败根因分析」等 AI 能力定方案。
> 预查方式：2026-10-30 通过 Harness MCP **只读**查询 `cnexperience` org 下 `cnmobile` / `cncms` 两个 project（流水线清单、模板、Trigger、Input Set、Policy Set）及部分流水线 / 模板 YAML。
> 预查只代表当时快照，**访谈时逐条请客户确认**；未查到 ≠ 不存在（可能是 API key 权限不足）。
> 填写约定：「客户回答」原话记录；「结论」写对方案的影响；「待办」写负责人 + 截止时间。不要在本文件中记录凭证、个人信息或密钥 ID。

---

## 0. 预查摘要（访谈开场可先给客户过一遍）

| 维度 | cnmobile（APP） | cncms（CMS） |
| --- | --- | --- |
| 流水线数量 | 25 | 17 |
| 存储方式 | 22 条 REMOTE（Git Experience），3 条 INLINE（`kongbase*`） | 14 条 REMOTE，3 条 INLINE（`PaymentConsoleVitestDiagnostics`、`HARNESS_STO_REMEDIATION_PLACEHOLDER`、`cncmsossuploadjobdeploy`） |
| YAML 所在仓库 | **分散在业务仓**：`android-dragon-app`、`ios-dragon-app`、`ios-dragon-module-{shop,trips,loyalty}`、`ios-dragon-library-{common,commonui}`；另有配置仓 `cnmobile-harness`（S3 上传）、`cnsto-harness`（`frontend-monorepo`、`kong`） | **独立配置仓** `cncms-harness`（14 条全部在此） |
| 文件路径约定 | `.harness/orgs/cnexperience/projects/<project>/pipelines/<id>.yaml`（两个 project 一致） | 同左 |
| Git 平台 / Connector | `git.marriott.com`（GitHub Enterprise）；Connector 混用 `org.git` 与 `gittemp` | 全部 `org.git` |
| YAML 读取分支 | 不统一：如 `frontend-monorepo` 读 `main`，`Android_Adhoc_Build` 读 `dev` | 待确认 |
| 是否用模板 | APP 原生流水线（Android / iOS）**未用模板**，手写 Run Step；`frontend-monorepo` 引用 `org.CICD@2.1.23-cnmobile` | 多条 `*CICDFE` / `CNConsole*` 基于 CICD 模板体系 |
| Trigger | `iOS_Dragon_App_Testflight_Dev`：PR Webhook + Nightly 定时；`detekt`：PR Webhook | `cncms_integrity`、`cncmsossuploadjobdeploy` 以 Webhook 触发为主 |
| Input Set | 抽查 `CNConsoleSingleEnvDeploy` 为 0 | — |
| OPA Policy Set | account / cncms project 均查到 0 条（或权限不足） | 同左 |
| 涉及模块 | CI、CD、CV（SRM）、PMS | CI、CD、CV、PMS；有 STO 占位流水线 |
| 疑似「沙箱」流水线 | `iOS_*_Automation_Sandbox`、`iOS_Dragon_App_Sandbox`、`Android_Harness_Sandbox`、`iOSCommonSandbox` 等 | — |

**模板体系（关键发现）**

- **三层模板并存**：Account 层（约 606 个版本）、Org 层 `cnexperience`（约 60 个）、Project 层（cnmobile 9 个、cncms 25 个）。
- **Account 层模板是 REMOTE 存储**：如 `CICD@2.1.24` 存在 `git.marriott.com/AAD/harness` 的 `.harness/templates/CICD/2.1.24.yaml`（Connector `account.git`）；**Org 层抽查为 INLINE**（如 `CICD@2.1.23-cnmobile`）。
- **版本号约定**：`<semver>[-<后缀>]`，后缀含团队 / 应用（`-cnmobile` `-cncms` `-campaign` `-mby` `-didi-fe` `-camputil` `-cnconsole`）、发布阶段（`-rc` `-debug` `testd`）、特性（`-feature-email` `-enable-integration-tests` `-pnpm`），**看起来是「复制母版 → 加后缀 → 团队私有改造」**。
- **主模板 `CICD`（Pipeline 型）编排**：`CI` → `Setup_CD` → `Deploy_Dev` → `Deploy_Test` → 并行 `Deploy_Staging` / `Deploy_Perf` → `Deploy_Production`，`allowStageExecutions: true`；内置 CR 校验（`VerifyCR` / `Create_Change_Request` / `UpdateCRQ`）、Dynatrace Monitored Service、Canary、Tosca、邮件通知。
- **预留扩展插槽**：`Pre_Build_Step`、`Post_Build_Step`、`Predeployment_step`、`Canary_Insert`、`Post_Deployment_Insert`（`insert` + `steps: <+input>`）——**这是新增 step 的天然落点**。
- 其它可复用积木：`CI` / `CD_Full` / `setup_cd`（Stage）；`cicd_build` / `cicd_push` / `cicd_scan` / `cicd_prepare` / `cicd_promote` / `unit_test_step_group_template` / `DockerBuildPush` / `OX_Security_Gate_Template`（StepGroup）；`sonarqube_scan` / `Dockerfile_Lint` / `Base_Image_Check` / `dockerfile-egress-check` / `restore_cache_npm` / `save_cache_npm`（Step）；`Lambda_CICD` / `DBOPS` / `Delete_Release` / `Delete_Resources`（Pipeline）；`CICD_notification`（Notification）。

**失败情况（近 7 天 errors / 执行次数，来自流水线摘要，供 RCA 选试点）**

| 流水线 | Project | 近 7 天失败 / 执行 | 最近 10 次状态分布 |
| --- | --- | --- | --- |
| `iOS_Dragon_App_Testflight_Dev` | cnmobile | 44 / 140 | Failed 5、Success 4、Running 1 |
| `CampaignRendererCICDFE` | cncms | 19 / 21 | Failed 7、IgnoreFailed 1、Aborted 1、Expired 1 |
| `CNConsoleSingleEnvDeploy` | cncms | 12 / 29 | Failed 4、IgnoreFailed 4、ApprovalRejected 2 |
| `cncms_integrity` | cncms | 12 / 43 | Success 7、Failed 3 |
| `CNConsoleUnified` | cncms | 10 / 16 | Failed 3、ApprovalRejected 3、IgnoreFailed 2 |
| `MBYCICDFE` | cncms | 7 / 18 | IgnoreFailed 6、Failed 3 |
| `frontend-monorepo` | cnmobile | 6 / 8 | Failed 8、IgnoreFailed 2 |
| `detekt` | cnmobile | 6 / 41 | Success 10 |

> 观察：`IgnoreFailed` 普遍（非阻断 step 失败被忽略），客户是否知道、是否有人看，值得问。

---

## A. 平台与资产现状

| # | 问题（对应你的点） | 追问 | 预查结果 | 客户回答 | 结论 | 待办 |
| --- | --- | --- | --- | --- | --- | --- |
| A1 | Harness 版本与 License 包含哪些模块（CI / CD / STO / FF / CCM / SRM / Chaos）？（点 11） | SaaS 还是自托管？有无 Harness AI / AIDA、AI DevOps Agent？构建分钟 / 并发上限？Harness Cloud 与自建 Delegate 怎么分工？iOS 构建机谁维护？ | SaaS `marriott.harness.io`；流水线模块含 CI / CD / CV / PMS；有 STO 占位流水线；Android 用 Harness Cloud（ubuntu-24 xlarge）。License 无法经 MCP 查询 | | | |
| A2 | 流水线 YAML 存哪里？Inline 还是 Remote？Remote 时在业务仓 `.harness/` 还是独立配置仓？（点 10） | 为什么 APP 分散在业务仓、CMS 集中在 `cncms-harness`？是否有统一方向？`gittemp` 与 `org.git` 两个 Connector 的区别和去留？YAML 读取分支（`main` / `dev`）规则？剩余 INLINE 是否计划迁移？有无 Terraform 管 Harness 资源？ | 见 §0：Remote 为主，APP 分散、CMS 集中；路径约定统一；Connector 混用；分支不统一 | | | |
| A3 | 是否用 Pipeline / Stage / Step Template？放在哪层（Account / Org / Project）？谁维护？（点 12） | Account 层 `AAD/harness` 由哪个团队维护？Org / Project 层带团队后缀的副本是谁创建的、是否允许？引用固定版本还是 stable？母版升级时如何同步到各团队副本？Org 层为什么是 INLINE？ | 三层并存；Account 层 REMOTE（`AAD/harness`），Org 层抽查 INLINE；版本号 `semver-后缀`；APP 移动端流水线未用模板 | | | |
| A4 | 模板、共享脚本、自定义 Plugin / 镜像（构建镜像、签名工具）分别放哪个仓库？（点 8） | 共享脚本是写在模板 Run Step 里，还是在业务仓（如 Android 的 `tools/appdome-cli`、`.github/scripts`）？构建镜像 / 基础镜像仓库是哪个？`Base_Image_Check` 的白名单在哪维护？iOS 签名证书 / Profile 怎么管？Vault 路径约定？ | 模板在 `AAD/harness`；Android 脚本在业务仓内；密钥走 Harness Secret + HashiCorp Vault | | | |
| A5 | Input Set、Overlay Input Set、Trigger 定义放在哪里？（点 9） | Input Set 是否 Git 同步？按环境还是按用途拆分？Trigger 由谁维护、是否纳入 Git？PR / 分支 / 定时触发分别对应哪些流水线？ | Trigger 有 PR Webhook、Nightly 定时；抽查 Input Set 为 0 | | | |

## B. 开发与变更流程

| # | 问题（对应你的点） | 追问 | 预查结果 | 客户回答 | 结论 | 待办 |
| --- | --- | --- | --- | --- | --- | --- |
| B1 | 修改流水线的标准流程？UI 改，还是改 YAML → PR → review → 合并生效？需要哪些审批？（点 3） | Remote 流水线在 UI 改会直接 commit 到哪个分支？是否允许直推？业务仓 / `cncms-harness` / `AAD/harness` 有无 CODEOWNERS、required reviewers？谁有 Harness 编辑权限（RBAC / 资源组）？改模板与改流水线流程是否不同？ | 未知（需客户说明） | | | |
| B2 | 有没有命名规范、YAML 规范、stage / step 编排规范？（点 4） | identifier 命名（现有混用 `PascalCase_Under`、`lowercase`、`camelCase`）？tags 约定？failure strategy、超时、审批位置、`IgnoreFailed` 使用规则？secret 引用方式？有无 OPA 强制？有无成文文档？ | 命名风格不统一；Policy Set 查到 0 | | | |
| B3 | 流水线变更有没有测试 / 沙箱（独立 project 或分支）？怎么验证不影响主交付路径？（点 5） | 现有 `*_Sandbox` 流水线是做什么的——验证流水线改动还是跑自动化测试？模板 `-rc` / `-debug` 版本是否就是灰度机制？改 Account 模板时如何评估引用方（影响面）？有无 dummy 服务 / 环境？ | 有多条 `*_Sandbox` 流水线；模板有 `-rc` / `-debug` / `testd` 版本 | | | |
| B4 | 有没有流水线变更的回滚机制、版本历史使用习惯？（点 6） | 回滚靠 Git revert、Harness YAML 历史，还是切回旧 `versionLabel`？是否看 Audit Trail？有没有流水线改动引发过事故？ | 模板保留多版本（可切版本回退）；流水线 Remote 有 Git 历史 | | | |
| B5 | 新增 step / stage 常用方式：Run Step、Plugin Step、Container Step、Template 引用？（点 7） | 是否要求优先用模板插槽（`Pre_Build_Step` / `Post_Build_Step` / `Predeployment_step` / `Canary_Insert` / `Post_Deployment_Insert`）？内联脚本 vs 仓库脚本的取舍？Plugin / 镜像有无白名单？ | 模板预留 5 个 insert 插槽；APP 流水线大量内联 Run Step | | | |

## C. AI 能力方向

| # | 问题（对应你的点） | 追问 | 预查结果 | 客户回答 | 结论 | 待办 |
| --- | --- | --- | --- | --- | --- | --- |
| C1 | 流水线如何新增或重构？改哪些文件 / codebase？新服务按模板自动生成 YAML，新增「流水线开发类 skill」（点 1） | 典型场景按频率排序（新服务接入 / 已有流水线加 step / 重复流水线模板化 / 从 GitHub Actions 迁移）？新服务接入需要哪些输入（服务名、技术栈、仓库、环境、制品）？一条流水线牵涉哪些资源（pipeline、Input Set、Trigger、Service、Environment、Infra、Connector、Secret），哪些允许 AI 生成、哪些必须平台团队建？能否提供 2～3 条标杆流水线？AI 权限边界选哪档：只出草稿 / 提 PR 由人审 / 不碰？ | 新服务大概率走「引用 `CICD` 模板 + 填 templateInputs」；产物就是对应仓库 `.harness/.../pipelines/<id>.yaml` | | | |
| C2 | 部署失败根因分析：失败时自动拉 stage / step 日志并给出分类和修复建议（点 2） | 失败最多的类型（编译 / 单测 / 签名 / 依赖 / Delegate / 健康检查 / CR 校验 / 审批）？日志能否交给 AI、允许哪个模型或网关？触发方式：人贴执行链接（现成 MCP 能力即可）还是失败自动触发（需 failure step / webhook）？结论推送到哪里（PR / Jira / 群）？有无 runbook / 常见错误表？`IgnoreFailed` 是否也要分析？ | 失败高发流水线见 §0，可作为试点 | | | |

---

## D. 访谈后：对方案的影响（会后填写）

| 决策点 | 选项 | 结论 |
| --- | --- | --- |
| AI 改流水线的落点 | 改仓库 YAML → 提 PR（推荐） / 调 Harness API 直写 / 只出草稿 | |
| 新 skill 范围 | 生成新流水线 / 插槽加 step / 模板化重构 / 迁移 | |
| 规则来源 | 客户已有规范 / 双方共建 / 先从现有标杆反推 | |
| 验证闭环 | YAML 校验 → 沙箱跑一次 → PR；沙箱载体（`*_Sandbox` / `-rc` 模板 / 独立 project） | |
| RCA 形态 | 只读诊断 skill（先做） / 流水线内自动 step（后做） | |
| 安全边界 | 是否沿用「只发低环境、不改高环境流水线」；模板（尤其 Account 层）是否禁止 AI 改 | |

> 若决定新增 skill：须同步 `init/roles.json`、`doc/AI-Toolchain-Design.md` §2 / §5 / §6、`AGENTS.md` 安全红线与 `CHANGELOG.md`；现有 `harness-invoke` 明确「不创建 / 不修改流水线」，新 skill 需单独定义权限。
