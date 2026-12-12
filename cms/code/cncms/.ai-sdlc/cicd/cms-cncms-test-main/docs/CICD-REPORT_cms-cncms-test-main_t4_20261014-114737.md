# CICD-REPORT cms-cncms-test-main t4

- 时间：2026-10-14T11:47:37+0800
- run_id：cms-cncms-test-main
- trigger：t4
- profile：cms-test

## 目标

- 应用：cncms
- 环境：test（低环境，不在 high_risk_envs，免 C2 确认门禁）
- 源：branch main @ f5377692ccd2960c8dbb7335caffb14830a06b6c
  （2026-10-14 经 GitHub MCP get_branch 核实远端 main）
- Jira 回写：关闭（用户确认不回写）

## 流水线

- id：cncms_cicd_custom_migration
- name：cncms-CICD-Migration
- 选择：app=cncms（profile 唯一命中，不在 deny_list）
- 触发路径：harness-invoke `scripts/stage_run.py --execute --wait`
  （沿用 t3 成功路径；MCP pipeline.run 无 stage 选择能力）

## Stage 子集（skill 从历史 stagesExecuted 反查，两次互证）

- 执行：CI, Setup_CD_App, Setup_CD_Migration, Deploy_Test_Migration, Deploy_Test
- 来源：harness_execution_history
- 触发后核验：stagesExecution=true，totalStagesCount=5，生产 stage 未入计划，governance=pass

## 参数日志

- params/20261014-112157_t4_harness-invoke-params.yaml
- input set：testdeploy
- 覆盖：changeme → test20261014；codebase branch=main

## 执行句柄（本轮 stage_run.py 直接返回，非认领他人执行）

- id：u-5DTxAMQaSHwrK4Ecfo3g
- runSequence：177
- triggerType：MANUAL
- url：https://marriott.harness.io/ng/account/v9v9EP_lQrehegNHrzmF9Q/all/orgs/cnexperience/projects/cncms/pipelines/cncms_cicd_custom_migration/deployments/u-5DTxAMQaSHwrK4Ecfo3g/pipeline
- triggered_at：2026-10-14T11:23:30+0800
- terminal_at：2026-10-14T11:47:05+0800

## 终态

- **IgnoreFailed**（终态，部署已推进）
- failedStagesCount：0
- 无 stage 被判定为 Failed
- 带被忽略失败的 stage：
  CI；Setup CD App；Setup CD Migration；Deploy Test Migration；Deploy Test
  （含矩阵子节点 Deploy Test Migration_0、Deploy Test_0）
- 轮询说明：`--wait` 中途遇网络 TimeoutError 退出，未重触发；
  改按 interval_seconds=30 只读轮询同一句柄至终态。

## 结论

t4 触发成功，目标环境被正确约束在 test，生产 stage 未参与。
终态 IgnoreFailed 与本流水线历史执行（含 t3 seq 175）的普遍终态一致。
构建/部署质量由验证环节判定，本环节只回报 Harness 返回的结果。
不自动重跑；下一环境（stg/prod）须另开 run 并过 C2 确认。
