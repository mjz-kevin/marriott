# Harness 流水线新建方式与文件规范（官方定义 × 现网对照）

> 用途：为 `pipeline-agent`（见 [`harness-pipeline-authoring-design.md`](harness-pipeline-authoring-design.md)）的「规则生成 / 发布」环节提供依据。
> 依据：Harness 官方文档源码仓 [harness/developer-hub](https://github.com/harness/developer-hub/tree/main/docs/platform/git-experience)（main 分支，2026-11-03 读取），现网数据见 [`harness-ai-interview.md`](harness-ai-interview.md) §0。

**结论**：新建 Remote 流水线时，官方对 YAML 路径只有两条硬性要求：以 `.harness/` 开头、在仓库内唯一。固定目录结构只在 **Autocreation（Git 侧自动创建）** 时才是必须的。文件名官方不限制，name / identifier 以 YAML 内容为准。现网路径已完全符合 Autocreation 约定。

---

## 1. 官方的新建方式

| 方式 | 入口 | 路径要求 | 写入 Git 的方式 |
| --- | --- | --- | --- |
| Inline | UI / API 选 Inline | 无（存 Harness 数据库） | 不进 Git |
| Remote（Harness 侧创建） | UI 选 Remote；API / MCP `harness_create` 带 `store_type=REMOTE` + `connector_ref` / `repo_name` / `branch` / `file_path` | UI 会预填 YAML Path，可以改；官方原文："Make sure that your YAML path starts with `.harness/` and is unique." | **Harness 直接 commit** 到指定分支（可以选新分支并顺手开 PR） |
| Import from Git | UI Import；MCP `harness_execute(resource_type=pipeline, action=import)`，参数 `repo_name` / `branch` / `file_path` / `connector_ref` | "YAML path starts with `.harness/` and the YAML file already exists in the specified Git repo and branch" | 先在 Git 里提交，再到 Harness 登记 |
| Autocreation | 往仓库 push 文件，由 Webhook 触发 | **必须按固定目录**（见 §2），Harness 靠路径推断实体类型和作用域 | 先在 Git 里提交，合并到默认分支后自动创建 |

另外两种是迁移 / 同步，不算新建：

- **Move inline to Git**：路径预填、可改。
- **Bi-directional sync**：只支持 `.yaml` / `.yml`。Webhook 默认跟踪 `.harness` 目录，可以另配 Folder Path。

前提条件（各方式通用）：

- 仓库和分支必须事先存在（"Harness does not create the repository / branch for you"）。
- 外部 Git 需要 Git Connector；Harness Code Repository 不需要。
- 远端流水线默认从**默认分支**读取。从其他分支 import 的流水线，打开时要手动选分支。

## 2. Autocreation 目录约定（官方原文）

所有文件必须放在 `.harness/` 下。下表的目录名都是固定的：`orgs`、`projects`、`pipelines`、`input_sets`、`templates`、`services`、`envs`、`infras`、`overrides`。

| 实体 | 作用域 | 路径模板 |
| --- | --- | --- |
| Pipeline | Project | `.harness/orgs/<org_identifier>/projects/<project_identifier>/pipelines/<file_path_name>.yaml` |
| Input Set | Project | `.harness/orgs/<org>/projects/<project>/pipelines/<pipeline_identifier>/input_sets/<file_path_name>.yaml` |
| Template | Account | `.harness/templates/<template_identifier>/<version>.yaml` |
| Template | Org | `.harness/orgs/<org>/templates/<template_identifier>/<version>.yaml` |
| Template | Project | `.harness/orgs/<org>/projects/<project>/templates/<template_identifier>/<version>.yaml` |
| Service | Account / Org / Project | `.harness/services/<name>.yaml` / `.harness/orgs/<org>/services/<name>.yaml` / `.harness/orgs/<org>/projects/<project>/services/<name>.yaml` |
| Environment | Account / Org / Project | `.harness/[orgs/<org>/[projects/<project>/]]envs/<production\|pre_production>/<name>.yaml` |
| Infrastructure | Account / Project | `.harness/[orgs/<org>/projects/<project>/]envs/<env_type>/<env_identifier>/infras/<name>.yaml` |
| Overrides | 各作用域 | `.../overrides/[ENV_REF]/<name>.yaml`；按 Service 细分为 `.../overrides/[ENV_REF]/services/[SERVICE_REF]/<name>.yaml`；按 Infra 细分为 `.../overrides/[ENV_REF]/infras/[INFRA_ID]/<name>.yaml`；两者都有为 `.../services/[SERVICE_REF]/infras/[INFRA_ID]/<name>.yaml` |

官方示例：

```text
.harness/orgs/test_org/projects/test_project/pipelines/demo_autocreation_pipeline.yaml
.harness/orgs/test_org/projects/test_project/pipelines/demo_autocreation_pipeline/input_sets/demo_autocreation_inputSet.yaml
.harness/templates/test_template/v1.yaml
```

Autocreation 的限制与风险：

| 项 | 官方说明 | 影响 |
| --- | --- | --- |
| 分支 | 只有提交到**默认分支**（main / master 等）的文件才会自动创建 | YAML 读 `dev` 而 `dev` 不是默认分支的仓库，不会自动创建，只能 import |
| Webhook | 必须事先注册，作用域要覆盖目标实体（项目级 Webhook 只能在本项目里创建；账号级可以跨 org / project） | 需要确认现网是否注册、作用域在哪一层 |
| 权限 | **不经过 Harness RBAC**：能推默认分支的人就能建流水线 | 管控点转移到 Git 侧（分支保护 / CODEOWNERS）和 OPA |
| OPA | 支持用 On Save 策略拦截：Webhook 触发时 `input.metadata.principalType == "SERVICE"`，并可读 `input.pipeline.gitConfig.repoName`；需要找 Harness 开 FF `PIPE_ENABLE_OPA_GOVERNANCE_FOR_AUTO_CREATION`（CD 实体对应 `CDS_OPA_GOVERNANCE_FOR_WEBHOOK`） | 现网 Policy Set 查到 0 条 |
| 删除 | Git 里删了文件，Harness 实体不会跟着删（只创建，不完整同步） | 下线流水线仍需在 Harness 侧操作 |
| 规模 | 单次 Webhook 事件最多创建 500 个实体，超出部分跳过并告警 | 对本场景无影响 |
| 平台 | Harness Code Repository 不支持 autocreation | 现网用 GitHub Enterprise，无影响 |

## 3. 文件名与 identifier

### 3.1 文件名

官方原文："The file path name of the entity YAML can be anything, as the name and identifier of the entity are picked up from the YAML itself. If the name and identifier are not provided in the YAML, then the file name will be used as the name and identifier."

- 「文件名 = identifier」是**团队约定**，不是官方要求，但建议写成硬规则：便于检索，也能避免同一目录下出现两份同 id 的 YAML。
- 模板按 `<template_identifier>/<versionLabel>.yaml` 组织（目录名为模板 id，文件名为版本号）。
- 同一配置仓放多条流水线时，官方建议流水线和 Input Set 分子目录存放。

### 3.2 identifier 规则（[Entity Identifier Reference](https://github.com/harness/developer-hub/blob/main/docs/platform/references/entity-identifier-reference.md)）

| 规则 | 内容 |
| --- | --- |
| 字符 | 首字符只能是 `a-z` / `A-Z` / `_`；后续字符可以是 `0-9 a-z A-Z _ $ -`。文档注明 `-` **只允许出现在 secret 的 identifier 里**，所以流水线 identifier 不能带 `-` |
| 建议校验正则（流水线） | `^[A-Za-z_][A-Za-z0-9_$]*$` |
| 大小写 | 区分大小写 |
| 保留字 | `or and eq ne lt gt le ge div mod not null true false new var return step parallel stepGroup org account status liteEngineTask notification` |
| 唯一性 | 流水线在 Project 内唯一；stage / step 在各自的父实体内唯一 |
| 不可变 | 创建时可以改，**保存后不可改**；改 name 不影响 identifier；删掉重建会断开 Trigger（`pipelineIdentifier`）等引用 |
| 冲突 | UI 里遇到重名时会自动加 `-1` / `-2` 后缀，生成时应主动避免重名，不要依赖这个机制 |

### 3.3 不进 Git 的实体

Trigger 只存在 Harness 数据库里，通过 `pipelineIdentifier` + `pipelineBranchName` 关联流水线（取哪个分支的 YAML）。新建流水线时，Trigger 要在 Harness 侧单独创建。

## 4. 现网对照

| 项 | 现网 | 与官方关系 |
| --- | --- | --- |
| 存储 | 以 REMOTE 为主；APP `kongbase*`、CMS 3 条为 INLINE | 新建统一走 REMOTE |
| 路径 | `.harness/orgs/cnexperience/projects/<project>/pipelines/<id>.yaml`（cnmobile / cncms 一致） | ✅ 完全符合 Autocreation 约定 |
| 文件名 | `<pipeline_id>.yaml` | ✅ 符合团队约定 |
| Account 模板 | `AAD/harness` 中的 `.harness/templates/CICD/2.1.24.yaml` | ✅ 符合模板约定 |
| YAML 仓库 | APP 分散在业务仓 + `cnsto-harness` / `cnmobile-harness`；CMS 集中在 `cncms-harness` | 官方两种都支持；新建按 profile `yaml_repo` 确定 |
| identifier 风格 | `Android_Adhoc_Build`、`iOS_Dragon_App_Testflight_Dev`、`DiDiCICDFE`、`cncms_integrity` 混用 | ✅ 都合法；风格不统一属于团队规范问题（访谈 B2） |
| YAML 分支 | 不统一（如 `frontend-monorepo` 读 `main`、`Android_Adhoc_Build` 读 `dev`） | ⚠️ 非默认分支不会触发 autocreation |
| Connector | APP 混用 `org.git` / `gittemp`；CMS 全部 `org.git` | 新建应固定为 profile `connector_ref` |
| Webhook | 未知 | ⚠️ 待确认 |
| OPA | Account / cncms 查到 0 条（或权限不足） | ⚠️ 启用 autocreation 前建议补上 |

## 5. 对 pipeline-agent 设计的建议

1. **发布环节固定为 Git-first，不用 `harness_create` + REMOTE。** 后者是 Harness 直接 commit，绕过了 `create-pr` 的确认闸，和「Git 只走 PR」冲突。固定流程：

   ```text
   写入 yaml_path → 开分支 → 提 PR（人工确认） → 人工合并
     → 目标分支是默认分支且已注册 Webhook：等 autocreation，回读校验
     → 否则：harness_execute(pipeline, import, repo_name / branch / file_path / connector_ref)
     → 回读 storeType=REMOTE、gitDetails.filePath / repoName、entityValidityDetails.valid
   ```

2. **`yaml_path` 改成全占位符**，`org_id` / `project_id` 从 profile `mcp.harness` 取，不要写死：

   ```yaml
   yaml_path: ".harness/orgs/{org_id}/projects/{project_id}/pipelines/{pipeline_id}.yaml"
   input_set_path: ".harness/orgs/{org_id}/projects/{project_id}/pipelines/{pipeline_id}/input_sets/{input_set_id}.yaml"  # 如需随流水线新建 Input Set
   ```

3. **规则生成环节校验 identifier**：正则 `^[A-Za-z_][A-Za-z0-9_$]*$`；排除保留字；用 `harness_list(pipeline)` 确认项目内不重名；还要确认配置仓里目标路径不存在。identifier 创建后不可改，要在 PR 前请人确认。
4. **文件名强制等于 `pipeline.identifier`**，并在校验门里比对两者。
5. **Trigger 不在本期范围内**（它不进 Git）。如果新流水线需要 PR / 定时触发，在交付清单里列为人工项。
6. **启用 autocreation 前**，建议同时推动：默认分支保护和 CODEOWNERS 覆盖 `.harness/`；OPA On Save 策略（principalType + repoName）。

## 6. 待客户确认（建议补进访谈 A2 / B1 / B2）

| # | 问题 | 为什么问 |
| --- | --- | --- |
| Q1 | `cncms-harness`、`cnsto-harness`、各业务仓的**默认分支**是什么？YAML 读取分支是否打算统一？ | 决定 autocreation 还是 import |
| Q2 | 这些仓库有没有注册 GitX Webhook？作用域是 Account、Org 还是 Project？ | autocreation 的前提 |
| Q3 | 是否允许 autocreation？还是要求一律在 Harness 侧 import / 登记？ | autocreation 不经过 RBAC |
| Q4 | `.harness/` 目录有没有 CODEOWNERS / required reviewers？ | Git 侧是唯一管控点 |
| Q5 | identifier 命名风格要不要统一（如 `<App>_<Purpose>[_<Env>]`）？name 和 identifier 是否保持一致？ | 现网风格混用；identifier 不可变，要先定规则 |
| Q6 | 新流水线是否需要随建 Input Set / Trigger？谁来建？ | Trigger 不进 Git，需要在 Harness 侧操作 |
| Q7 | `gittemp` Connector 是否还在用，还是新建一律用 `org.git`？ | 确定 profile `connector_ref` |

## 参考

- [Autocreation of Entities in Harness](https://github.com/harness/developer-hub/blob/main/docs/platform/git-experience/autocreation-of-entities.md)
- [Configure Git Experience for Harness entities](https://github.com/harness/developer-hub/blob/main/docs/platform/git-experience/configure-git-experience-for-harness-entities.md)
- [Import a pipeline](https://github.com/harness/developer-hub/blob/main/docs/platform/git-experience/import-a-pipeline.md)
- [Move inline entities to Git](https://github.com/harness/developer-hub/blob/main/docs/platform/git-experience/move-inline-entities-to-git.md)
- [Bi-directional sync](https://github.com/harness/developer-hub/blob/main/docs/platform/git-experience/gitexp-bidir-sync-setup.md)
- [Manage a Harness pipeline repo using Git Experience](https://github.com/harness/developer-hub/blob/main/docs/platform/git-experience/manage-a-harness-pipeline-repo-using-git-experience.md)
- [Git Experience overview](https://github.com/harness/developer-hub/blob/main/docs/platform/git-experience/git-experience-overview.md)
- [Entity Identifier Reference](https://github.com/harness/developer-hub/blob/main/docs/platform/references/entity-identifier-reference.md)
