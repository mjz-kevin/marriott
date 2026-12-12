---
schema: ai-sdlc-cicd/v1
run_id: cms-cncms-test-main
profile: cms-test
team: cms
target:
  selection: { app: cncms, target_env: test }
  env_label: test
  high_risk: false                     # test 不在 high_risk_envs[stg, prod]
source:
  kind: branch
  ref: main
  head_sha: 'f5377692ccd2960c8dbb7335caffb14830a06b6c'
  head_sha_verified_at: 2026-10-14T11:20:39+0800   # GitHub MCP get_branch 核实远端 main
pipeline:                            # app=cncms 在 profile pipelines 唯一命中，且不在 deny_list
  id: cncms_cicd_custom_migration
  name: cncms-CICD-Migration
  selector_echo: { app: cncms }
  base_url: https://marriott.harness.io
  org_id: cnexperience
  project_id: cncms
stage_execution:
  stages: [CI, Setup_CD_App, Setup_CD_Migration, Deploy_Test_Migration, Deploy_Test]
  source: harness_execution_history    # skill dry-run 从历史 stagesExecuted 反查（两次互证）
node: C5_report
status: done
trigger: 4
confirmation:                        # 低环境，本次触发免 C2
  required: false
  granted: false
  granted_at: null
  record: null
params_log: params/20261014-112157_t4_harness-invoke-params.yaml
execution:                           # 本次触发（t4）的句柄；本轮 stage_run.py 返回，非认领他人执行
  id: u-5DTxAMQaSHwrK4Ecfo3g
  url: https://marriott.harness.io/ng/account/v9v9EP_lQrehegNHrzmF9Q/all/orgs/cnexperience/projects/cncms/pipelines/cncms_cicd_custom_migration/deployments/u-5DTxAMQaSHwrK4Ecfo3g/pipeline
  run_sequence: 177
  triggered_at: 2026-10-14T11:23:30+0800
  terminal: IgnoreFailed
  terminal_at: 2026-10-14T11:47:05+0800
  failed_stage: null                   # failedStagesCount=0；各 stage 为 IgnoreFailed
  ignored_stages:
    - CI
    - Setup CD App
    - Setup CD Migration
    - Deploy Test Migration
    - Deploy Test
  trigger_type: MANUAL
  verified_at_trigger:
    stages_executed: [CI, Setup_CD_App, Setup_CD_Migration, Deploy_Test_Migration, Deploy_Test]
    stages_execution: true
    total_stages_count: 5
    production_stages_planned: false
    governance: pass
pending_question: null               # 用户已答：target_env=test / 不回写 Jira / 「继续」
user_answers:
  record: sessions/20261014-112039_user-answers-t4.md
  target_env: test
  jira_write_back: false
  continue_granted: true
execution_archive:                   # 历史触发句柄原样归档，绝不被新触发覆盖
  t3:
    id: EXijFJUpTyqSmY7Qm41TdQ
    url: https://marriott.harness.io/ng/account/v9v9EP_lQrehegNHrzmF9Q/all/orgs/cnexperience/projects/cncms/pipelines/cncms_cicd_custom_migration/deployments/EXijFJUpTyqSmY7Qm41TdQ/pipeline
    run_sequence: 175
    target_env: test
    triggered_at: 2026-10-12T12:06:12+0800
    terminal: IgnoreFailed
    terminal_at: 2026-10-12T12:34:09+0800
    failed_stage: null
    params_log: params/20261012-120500_t3_harness-invoke-params.yaml
    stage_execution:
      stages: [CI, Setup_CD_App, Setup_CD_Migration, Deploy_Test_Migration, Deploy_Test]
    verified_at_trigger:
      stages_executed: [CI, Setup_CD_App, Setup_CD_Migration, Deploy_Test_Migration, Deploy_Test]
      stages_execution: true
      total_stages_count: 5
      production_stages_planned: false
      governance: pass
    verdict: >-
      触发方式验证成功：stage 子集限定生效，目标环境被正确约束在 test，生产 stage 未参与。
      终态 IgnoreFailed 与本流水线历史执行（seq 174/171/167 等）的普遍终态一致，属既有的
      构建/部署质量问题，不是触发路径引入。构建质量由验证环节判定，本环节只回报 Harness 返回的结果。
blocked_reason: null
safety_note: >-
  t1/t2 两次经 MCP pipeline.run 传 stage 子集均被静默忽略、被拒于建计划阶段，无执行产生。
  t3 改走 skill 封装的 POST /pipeline/api/pipeline/execute/{pipelineId}/stages 成功（seq 175）。
  t4 沿用 t3 路径（stage_run.py --execute --wait），不再试其他键名。
jira:
  write_back: null
  commented: false
report: docs/CICD-REPORT_cms-cncms-test-main_t4_20261014-114737.md
history:
  - { trigger: 1, pipeline_id: cncms_cicd_custom, env: test, ref: main, execution_id: null, terminal: rejected_at_plan_creation, at: 2026-10-12T11:16:00+0800 }
  - { trigger: 2, pipeline_id: cncms_cicd_custom_migration, env: test, ref: main, execution_id: null, terminal: rejected_at_plan_creation, at: 2026-10-12T11:30:00+0800 }
  - { trigger: 3, pipeline_id: cncms_cicd_custom_migration, env: test, ref: main, execution_id: EXijFJUpTyqSmY7Qm41TdQ, terminal: IgnoreFailed, at: 2026-10-12T12:06:12+0800 }
  - { trigger: 4, pipeline_id: cncms_cicd_custom_migration, env: test, ref: main, execution_id: u-5DTxAMQaSHwrK4Ecfo3g, terminal: IgnoreFailed, at: 2026-10-14T11:23:30+0800 }
created_at: 2026-10-12T11:14:33+0800
updated_at: 2026-10-14T11:47:37+0800
note: 't4 终态 IgnoreFailed（seq 177 / u-5DTxAMQaSHwrK4Ecfo3g）。stage 子集仅 5 个、生产未入计划。不自动重跑。'
---

# Operation log (append-only)

- 2026-10-12T11:14:33+0800 — C0 profile 选定 cms-test（profile.py resolve 确认）。
- 2026-10-12T11:14:33+0800 — C1 按 app=cncms 唯一匹配 cncms_cicd_custom；目标环境 test 在 envs 内。
- 2026-10-12T11:14:33+0800 — C1 发现晋级链风险：不限定 stage 会跑到 Deploy_Production；
  经人工确认 env_stages.test = [CI, Setup_CD, Deploy_Test]，并补齐 env_inputs.test。
- 2026-10-12T11:14:33+0800 — C2 target_env=test 不在 high_risk_envs，低环境免确认门禁。
- 2026-10-12T11:14:33+0800 — C3 参数日志已落盘，params_log 已置位。
- 2026-10-12T11:16:00+0800 — C3 触发被 Harness 拒于建计划阶段，未产生执行。
  报错点名的问题节点：
  1. `Setup_CD` — "At least one of serviceRef and useFromStage fields is required"，
     说明 serviceRef 未按模板期望的层级落位。
  2. `Deploy_Dev` / `Deploy_Test` — "String cannot be cast to Collection"，
     `environments.values` 期望列表，而模板默认值是标量 `dev` / `test`。
  3. `Deploy_Staging` / `Deploy_Perf` / `Deploy_Production` — NullPointerException。
  **关键结论**：2 和 3 证明 stage 限定未生效——Harness 对被排除的 stage 也在建计划。
  按 S4 规则不得用猜测值重试（下一次若入参恰好合法，就会真部署到生产）。
- 2026-10-12T11:16:00+0800 — 旁证：`cncms_cicd_custom` 历史执行数为 0，而
  `cncms_cicd_custom_migration` 承载了近期全部 22 次执行，疑为团队实际在用的 cncms 部署流水线。
- 2026-10-12T11:28:00+0800 — 核实上述旁证成立：`cncms_cicd_custom_migration` runSequence 已到 174，
  `stagesExecution: true` / `allowStageExecutions: true`，团队确实用 stage 子集控制目标环境。
  已从 22 次执行的 stagesExecuted 反查出 dev/test/stg/prod 四个环境的 stage 子集（各有多次互证），
  并从 seq 164（目标 test）的 moduleInfo.cd 反查出真实 service/infra：
  serviceIdentifiers=[cncmsmigration, cncms]、infrastructureIdentifiers=[milzackshareddevrcnsh]。
  目标流水线随之由 cncms_cicd_custom 更正为 cncms_cicd_custom_migration。
- 2026-10-12T11:30:00+0800 — t2 触发 cncms_cicd_custom_migration（目标 test），改用 Harness REST API
  的标准键 `inputs.stageIdentifiers` 限定 stage 子集。再次被拒于建计划阶段，未产生执行。
  **结论（硬阻塞）**：两种键名均被静默忽略，Harness 仍对全部 stage 建计划。
  经 MCP 的 pipeline.run 不具备 stage 子集限定能力，晋级链流水线无法经 MCP 安全触发。
- 2026-10-12T11:30:00+0800 — 另一发现：Deploy_Test 报 "String cannot be cast to Collection" ——
  模板给 Deploy_Dev/Deploy_Test 的 environments.values 默认值是标量（dev / test），
  而运行期要求列表。即这些 stage 的默认值经 API 触发时不可用，必须显式传列表。
- 2026-10-12T12:06:12+0800 — t3 改走 skill 封装的 stage 子集端点触发成功（seq 175），
  触发后即核对 stagesExecuted 仅 5 个、生产 stage 未入计划；12:34:09 到达终态 IgnoreFailed。
- 2026-10-14T10:54:47+0800 — 【t4 开始】用户原话「部署cncms main分支」。
  C0 profile 仍为 cms-test（profile.py resolve 确认，未切换）。
- 2026-10-14T10:55:00+0800 — §5 续跑判定：state.md 中 execution.id=EXijFJUpTyqSmY7Qm41TdQ 且
  terminal=IgnoreFailed（终态）→ 无在飞执行，本次为新触发 t4；t3 句柄与终态原样归档至
  execution_archive.t3，不复用、不认领、不把 t3 结果当本次结果。
- 2026-10-14T10:55:30+0800 — C1 核实：profile 已移除 env_stages/env_inputs（改由 Harness 运行时权威），
  skill 的 stage 子集封装现从流水线历史执行的 stagesExecuted 反查（要求两次互证），
  本 Agent 不预设键名也不预设子集，沿用 t3 的成功路径。
- 2026-10-14T10:55:45+0800 — C1 head_sha 解析失败：git.marriott.com 与 GitHub MCP 均不可达
  （SSL_connect 失败 / TLS 断开，疑未连 VPN）。沿用本地 origin/main 缓存的 commit
  f5377692ccd2960c8dbb7335caffb14830a06b6c 作溯源记录，
  并明确标注「远端最新 SHA 未核实」。head_sha 仅审计用，不阻塞触发。
- 2026-10-14T10:56:01+0800 — C1 阻塞：**用户未指定目标环境**（只给了仓库与分支）。
  目标环境决定跑哪些 stage、是否过高风险硬门禁，按 C1 规则不得猜测 → 置 waiting_user，
  提问记录 sessions/20261014-105601_env-question-t4.md。未写 params 日志、未触发任何执行。
- 2026-10-14T11:20:39+0800 — 用户回答（逐字）已写入
  sessions/20261014-112039_user-answers-t4.md：
  「目标环境 = test」「Jira 回写 = 不回写」
  「VPN / SHA 核实 = 我先连 VPN，等我说了再触发」
  随后逐字：「继续」。
- 2026-10-14T11:20:39+0800 — C1 续跑：target_env=test，沿用 run_id cms-cncms-test-main。
  C2 免确认（test 不在 high_risk_envs）。Jira 回写关闭。
- 2026-10-14T11:20:39+0800 — 远端 main head SHA 经 GitHub MCP get_branch 核实为
  f5377692ccd2960c8dbb7335caffb14830a06b6c（与本地缓存一致）。
- 2026-10-14T11:21:57+0800 — C3 dry-run 确认：stages =
  [CI, Setup_CD_App, Setup_CD_Migration, Deploy_Test_Migration, Deploy_Test]
  （from execution history）；input set = testdeploy；
  placeholder changeme → test20261014；branch = main。
  参数日志落盘 params/20261014-112157_t4_harness-invoke-params.yaml，params_log 已置位。
  execution.id 仍为 null，即将沿用 t3 路径触发（stage_run.py --execute --wait）。
- 2026-10-14T11:23:30+0800 — C3 触发成功。stage_run.py 返回 execution.id =
  u-5DTxAMQaSHwrK4Ecfo3g（runSequence 177）。triggerType=MANUAL，为本轮
  --execute 直接返回的句柄，非认领他人执行。
- 2026-10-14T11:25:38+0800 — 触发后即核验：stagesExecuted =
  [CI, Setup_CD_App, Setup_CD_Migration, Deploy_Test_Migration, Deploy_Test]，
  stagesExecution=true，totalStagesCount=5，生产 stage 未入计划，governance=pass。
  已回填 execution 句柄，进入 C4 轮询终态（--wait 挂在同一次触发调用上）。
- 2026-10-14T11:37:44+0800 — stage_run.py --wait 在拉取执行摘要时遇 TimeoutError
  （网络超时），脚本退出，但执行仍在 Harness 上 Running。不重触发。
  改走 MCP harness_get 按 poll.interval_seconds=30 回退轮询同一句柄
  u-5DTxAMQaSHwrK4Ecfo3g。
- 2026-10-14T11:47:05+0800 — C4 到达终态 IgnoreFailed（failedStagesCount=0）。
  stagesExecuted 仍为上述 5 个。带被忽略失败的 stage：
  CI、Setup CD App、Setup CD Migration、Deploy Test Migration、Deploy Test。
  不重映射为失败，不继续等待。
- 2026-10-14T11:47:37+0800 — C5 报告已写
  docs/CICD-REPORT_cms-cncms-test-main_t4_20261014-114737.md。
  Jira 回写按用户确认关闭。本触发 done。
