# CI/CD 运行报告 · Android_Adhoc_Build · CNAPP-6870-MBY-seamless · t1

| 项 | 值 |
|---|---|
| 流水线 | cnexperience / cnmobile / `Android_Adhoc_Build`（Android Adhoc Build） |
| 代码分支 | `CNAPP-6870-MBY-seamless`（仓库 android-dragon-app）；流水线 YAML 取自 `dev` |
| 范围判定 | env=test（来自 env 标签），在允许范围内；登记例外 `flavor=Stg` → 包连 STG 后端，只构建 + Appcircle 分发，不部署任何环境 |
| 输入 | flavor=Stg, variant=debug, appdome*=false/LLE（均为默认值），apiClientId=marriott_android, LOCALCMS_PREVIEWSECRET=***（空串） |
| 参数日志 | `params/20261022-130021_t1_harness-invoke-params.yaml` |
| 执行 | [#1192 · MUKh6n_PSviuSyRi6W2aSg](https://marriott.harness.io/ng/account/v9v9EP_lQrehegNHrzmF9Q/all/orgs/cnexperience/projects/cnmobile/pipelines/Android_Adhoc_Build/deployments/MUKh6n_PSviuSyRi6W2aSg/pipeline) |
| 触发方式 | MANUAL，由 Kevin.Meng2@marriott-sp.com 触发 |
| 时间 | 13:03:52 → 13:06:20（+08:00），共 2 分 27 秒；其中 stage 本身只跑了 9 秒 |
| **结果** | ❌ **失败** |
| 产物 / Appcircle | **无**：在 Clone Codebase 阶段就失败了，没有编译 APK，也没有上传 Appcircle |

## 失败位置（stage 级）
- **Stage**：Build Adhoc APK（`Build_Adhoc_APK`）→ 拉取代码（Clone Codebase）时失败，一个 step 都没开始执行
- **报错**：`SCM request failed with: UNKNOWN: No commit found for SHA: refs/heads/CNAPP-6870-MBY-seamless`

## 根因分析
- Harness 通过 git connector `gittemp` 去仓库 `cnexperience/android-dragon-app` 解析 `refs/heads/CNAPP-6870-MBY-seamless`，**没有找到这个分支**。
- 第一次提交 run 请求时也出现了同一个信号：Harness 默认去这个分支下找流水线 YAML，提示"分支或文件不存在"。之后改为从 `dev` 加载 YAML 才成功发起执行。
- 最可能的原因（按可能性排序）：
  1. 分支名有误：拼写、大小写或缺了前缀/后缀（例如应为 `feature/CNAPP-6870-…` 或 `CNAPP-6870-MBY-Seamless`）；
  2. 分支只在本地，还没推到远端；
  3. 分支已经被合并删除了。
- 本地没能核实这一点：GitHub MCP 和 `git ls-remote` 连 git.marriott.com 都在 TLS 握手阶段断开，查不到远端分支列表。
- 这不是代码编译或测试的问题，代码根本没被拉下来。

## 下一步
- 👤 DEV：在 git.marriott.com 上确认 android-dragon-app 里该分支的准确名称，并确认已经推送到远端。
- 确认后由人决定是否重跑（作为新的一次触发 t2），会重新确认运行时输入。本 Agent 不会自动重跑。
