# 测试与验证

本仓库没有 CI，**所有验证都靠提交者本地执行**。按改动范围选择对应层级，至少完成第 1 层。

## 1. 静态检查（每次提交）

```bash
python init/check.py                    # 一致性检查，ERROR 必须为 0
python init/build.py --no-zip --yes     # 能否正常组装，汇总里「占位 / 缺失」必须为 0
```

提交前的完整自检项见 [change-checklist.md §10](change-checklist.md#10-提交前自检复制到-pr-描述)。

`check.py` 覆盖的内容见脚本头部注释；它**不**检查：Skill 正文逻辑是否正确、`.sh` 与 `.ps1` 逻辑是否等价、profile 值是否指向真实存在的 Jira / Confluence / Harness 对象。这些靠下面几层。

构建产物在 `init/dist/<role>/`，可以直接查看：

- `manifest.json`：本包的 agents / skills / profiles 清单及 `warnings`；
- `README.md`：给用户看的说明（由 `build.py` 生成）；
- `uninstall.sh`：确认注入的全量资产清单正确。

## 2. 脚本测试

| 范围 | 命令 |
| --- | --- |
| `sensitive-data-guard` | `python .cursor/skills/common/sensitive-data-guard/tests/run_tests.py`（用例说明见同目录 `TESTING.md`） |
| `kb-query` | `python .cursor/skills/common/kb-query/tests/run_tests.py`（fixture 为虚构的 `tests/fixtures/sample-repo/.kb/`，入库；用 `KB_NOW` 固定时间、`KB_NO_GIT` 跳过 git 检查，结果可复现） |
| `cursor-usage-report` | `python .cursor/skills/common/cursor-usage-report/tests/run_tests.py`（运行时在临时目录合成虚构的 `state.vscdb` + 用量 CSV，覆盖新旧两种气泡布局、子 agent 挂载、复制会话去重、宽松匹配、默认只统计当前会话（`CURSOR_CONVERSATION_ID`）/ `--conversation` / `--all` 范围选择、复制会话继承历史成本、计费类型拆分、未匹配行默认忽略与 `--all --include-unmatched` 对账；不读本机 Cursor 数据） |
| `security-findings`（`findings.py`，CI 构建失败分析） | `python .cursor/skills/cicd/security-findings/tests/run_tests.py`（纯离线：fixture 在代码里构造，按 2026-11 真实失败执行（MBY #87 TS6305、Campaign-Renderer #44 TS6133、cncms #284 非法 tag、CN Console Unified #48 签名权限、CN Console Single Env #78 CD）的形态合成；覆盖结论（构建失败 / 部署失败 / 未失败 / 不可用）、只报失败的叶子步骤、通知步骤失败不算、各类别判定（编译 / 单测 / lint / 依赖 / Dockerfile / hadolint 只列 error / 入参并指出非法字符 / 凭证 / 平台 / 未知）、噪声行（registry cache、回显的 RUN 命令）不参与判定、Sonar：模拟用例按真实 STO Sonar 插件日志（`Scan Results` 计数块 + `fail_on_severity … reached / not reached` + dashboard URL）合成——STO Critical（= BLOCKER）判 `sonar_blocker` 且只取 Sonar 扫描的问题（STO High = SonarQube CRITICAL、Aqua / Gitleaks 不算）、只有日志计数时判 BLOCKER 并提示 `fetch`、无 BLOCKER 且策略失败判 Quality Gate（不再要求 `fetch`）、扫描器报错 / 超时判平台、报告带 dashboard 与计数、成功的 Sonar 执行不分析、修掉部分 BLOCKER 后重跑的比对；与上一轮比对（已解决 / 仍在 / 新增，重跑成功全部解决）；密钥值脱敏但路径不误伤；`logs` 用假 GET 覆盖只下载失败叶子步骤日志、成功执行不下载、单个日志失败只记 `log_errors`、执行图读不到不写文件、不覆盖已有文件；`fetch` 覆盖两分区独立翻页、STO 不可用落盘、读失败不写文件）。联网冒烟：对一次真实失败执行跑 `findings.py logs`（只读）→ `findings.py analyze`，核对类别与文件行号是否与 Harness UI 一致 |
| `merge-gate`（`pr_review.py`） | `python .cursor/skills/code-review/merge-gate/tests/run_tests.py`（纯离线：评论读取（thread 分组含回复、全文不截断、resolved 状态 GraphQL 降级）、回复（挂到 thread 根评论 / 对话区、幂等标记、dry-run、部分失败）、resolve（作者本人拒绝、已 resolve 跳过）、patch 行号解析、锚点 inline / nearby / summary 判定、注释/空行锚到下一句语句（`nudged_from`；正文只引用注释则不挪）、APPROVE 拒绝、head 变化、幂等标记、四眼原则（作者本人 / 身份未知拒绝）、transport 选择（gh 优先 / 回退 http / 强制 gh 未登录报错）、`gh api` 命令形态（body 走 stdin、`--hostname` 显式），用假客户端不联网）。联网冒烟：`pr_review.py --host <host> existing --repo <o/r> --pr <n>`，看输出里的 `connection.transport` / `as_user` |
| `harness-invoke`（`preset_trigger.py` / `stage_run.py`） | `python .cursor/skills/cicd/harness-invoke/tests/run_tests.py`（纯离线：模板取自两条预设流水线的真实 runtime-input 模板；覆盖 profile 嵌套 flow 解析（URL 含冒号）、`<+input>` 槽位命名（codebase / 变量 / 步骤 env）、预设漂移（入参消失、取值不合法、新增必填、未知表达式、凭证非空）、范围判定（未登记 STG 网关、Harness 默认点名生产、含 Deployment stage、env 不在白名单、例外跨流水线不生效）、入参渲染无残留 `<+input>`、`record` / `adopt` 的锁文件与幂等（重复 record 拒绝、cancelled 可重录、failed 不可重录、已有 execution 不覆盖）、`fire` 只发一次（`record --fire` 一步触发、重复 fire 拒绝、fire 锁防并发、HTTP 拒绝记 not_sent 可重录、响应不可读走只读找回否则 unknown 且不重发、发送前范围复核）、`wait` 只读等待（无已发送执行拒绝、成功写回结论且不发送、已有结论不再轮询、失败退出码、他人流水线拒绝、自写日志）、敏感信息命中不落盘）；`stage_run.py`（cncms `testdeploy` 真实结构裁剪）：卡片摘要解析（占位符位置、执行阶段的入参与 `<+input>`、未跑阶段）、`--json` 试跑不发送且带确认卡命令、`--execute` 遇占位符拒绝、缺 `--answer` 拒绝、先写 `sessions/` + `params/` 再只发一次、重复命令被锁拒绝、敏感信息命中不写不发、`--wait-execution` 不经 `tee` 自写日志。联网冒烟（只读）：`preset_trigger.py prepare --preset ios-stg --branch develop`；`stage_run.py --profile cms-test --app cncms --env test --branch main --json` |
| 其他带 `scripts/` 的 Skill | 目前没有自动化测试。改动后至少用 `--help` / 只读子命令跑通一次，如 `python .cursor/skills/common/profile-select/scripts/profile.py list`、`python .cursor/skills/common/ai-sdlc-info/scripts/version.py --json` |
| 离线运行时定位（`upload_confluence_v2.py` / `export_pdf.py` / `profile.py runtime`） | `python .cursor/skills/common/profile-select/scripts/profile.py runtime`（`missing` 应为空）+ `python .cursor/skills/common/md-to-pdf/scripts/export_pdf.py --check-env`（`offline_mmdc` / `offline_pdf` / `offline_chromium` 应为 `true`）；再用一份含 mermaid 的虚构 md 实际导出一次 PDF |
| `confluence-publish` 上传脚本 | 只能发到 **test 空间**（`*-test.yaml` 的 `mcp.confluence`）验证，不要用 prod profile 试 |

新增脚本时，建议参考 `sensitive-data-guard/tests/` 的结构补测试（`cases.json` + `fixtures/` + `run_tests.py`），测试数据一律虚构。

> ⚠️ **`sensitive-data-guard` 的 `tests/fixtures/` 不入库**（`.cursor/skills/common/sensitive-data-guard/.gitignore` 忽略了它，出自提交 `c950c37`「排除测试用例」）。仓库里没记录原因，推测是 fixture 里故意写的「像真的一样」的假密钥会触发平台的 secret scanning。所以：
> - 刚克隆的仓库里 fixture 不全，`run_tests.py` 会报 `fixture does not exist`，要找维护者拿一份本地 fixture；
> - `cases.json` 是入库的，本地 fixture 可能和它对不上。**改规则前先跑一遍记下基线**，改完再跑，只看新增的失败；
> - 新增用例时，`cases.json` 正常提交，fixture 只留在本地，并通知其他维护者同步。

## 3. 在 Cursor 里实测 Agent / Skill

### 方式 A：直接在本仓库里用（改 Skill 正文时最快）

在 Cursor 中打开本仓库，仓库级 `.cursor/agents/`、`.cursor/skills/` 会被直接加载。

注意：

- **用户级（`~/.cursor/`，已安装的旧版本）也会同时加载**，同名 Skill 可能出现两份，触发到的未必是你改的那份。实测前可以先把用户级同名资产临时挪走，或用方式 B。
- 仓库内脚本按**自身位置**找配置：`upload_confluence_v2.py` 向上找最近的 `.cursor` 目录下的 `mcp.json`（仓库里即 `.cursor/mcp.json`，需自己放一份，已 git 忽略，**切勿提交**；也可用 `--mcp <path>` 指定）；`profile.py` 向上找 `.cursor/profiles/`。都不依赖固定层数，skill 换分组不影响。

### 方式 B：装一次自己构建的角色包（改打包 / 安装 / 路径相关内容时必须）

```bash
python init/build.py Dev --no-zip --yes          # 以 Dev 为例
cd init/dist/Dev && ./uninstall.sh --dry-run     # 先看会删什么
./uninstall.sh && ./install.sh                   # 模拟用户「先卸载再安装」
```

然后在**另一个业务仓库**里打开 Cursor，用触发词调用改动的 Skill / Agent，并问一句「当前 AI SDLC 是什么版本」确认装上的是时间戳版本。验证完记得装回正式版本。

`~/.cursor/mcp.json` 不会被卸载脚本删除，凭证无需重填。

## 4. 跨平台验证

| 改动 | macOS | Windows |
| --- | --- | --- |
| Skill 正文 / profile | 方式 A 即可 | 不需要 |
| Skill 下的 Python 脚本 | 跑一次 | **跑一次**（路径分隔符、`%APPDATA%`、`.exe` / `.cmd` 后缀是高发问题） |
| `init/templates/*` | `./install.sh`、`./uninstall.sh --dry-run` | `.\install.ps1`、`.\uninstall.ps1 -DryRun`（PowerShell 5.1 与 7 各一次更稳妥） |
| 运行时包 | 对应芯片的 `--runtime mac-silicon` / `mac-intel` 实装 | `--runtime win` 实装 |

没有 Windows 环境时，在 PR / commit 描述里写明「未在 Windows 验证」，并找有环境的同事补测。

## 5. 外部系统相关验证

- 涉及 Jira / Confluence 写入的流程：用 **test profile**（`app-test` / `cms-test`）跑，落到 test 空间（目前为 DBU4 下的「AI SDLC Poilt Test」目录）。
- 涉及 Harness 的流程：只能触发 profile 中 `mcp.harness.allowed_envs`（dev / test）内的低环境流水线；高环境已不在工具链范围，skill / `stage_run.py` 会直接拒绝，**不要为了测试把高环境加进白名单**，需要验证高环境就在 Harness UI 里手动做。
- 涉及 GitHub 写入（建分支 / push / PR / review）：在个人 fork 或约定的测试仓库上验证。
