---
schema: ai-sdlc-tech-solution/v1
ts_id: app-CNAPP-7514
mode: spike
profile: app-test
team: APP
title_hint: "[Android] Upgrade Embrace SDK to 9.x to adopt new Embrace Session functionality"
node: T6_done
status: done
round: 2
sources:
  prd:
    url: null                      # 用户明确声明无 PRD，以 Jira CNAPP-7514 为准（见 sessions/20261020-121107_mode-and-inputs.md）
    page_id: null
    page_version: null
    read_at: null
    substitute: jira:CNAPP-7514
  jira:
    - key: CNAPP-7514
      type: 故事
      role: spike_ticket            # Q6=use_story：TL 确认以 CNAPP-7514 作为 Spike 载体
      updated: 2026-10-10T04:34:34.229-0400
      read_at: 2026-10-20T12:11:07+0800
  solutions: []
  figma: []
  code:
    - repo: cnexperience/android-dragon-app
      local_path: /Users/kmeng673/marriott/mobile/code/android-dragon-app
      branch: dev
      commit: 52e0e7888a
      note: GitHub MCP 连接失败，改用本地仓库只读核查
  docs:
    - url: https://embrace.io/docs/android/upgrading/
      read_at: 2026-10-20T12:16:36+0800
    - url: https://repo1.maven.org/maven2/io/embrace/ (embrace-android-api/sdk/instrumentation-okhttp/gradle-plugin 9.3.1)
      read_at: 2026-10-20T12:16:36+0800
confirmers_required: [TL]
confirmed: { TL: { by: TL, at: "2026-10-20T12:52:35+0800" } }
current_version: v1.1
versions:
  - version: v1.0
    file: docs/TS-SPIKE_app-CNAPP-7514_v1.0_20261020-121859.md
    created_at: 2026-10-20T12:18:59+0800
    sha256: null                   # 签字后回填（起草时指纹 50e905bba3456873658b6a0d99554fe0ad9c2a1c20ee51d9d8f7ca69eef02723）
    status: superseded
    confirmed_by: null
    confirmed_at: null
    note: "初稿；2 个方案（A 一次升级 / B 两步），推荐 B；构建 PoC 待 TL 授权（sessions/20261020-122348_poc-run.md）"
  - version: v1.1
    file: docs/TS-SPIKE_app-CNAPP-7514_v1.1_20261020-124929.md
    created_at: 2026-10-20T12:49:29+0800
    sha256: "3cb48f17ff21538ae130bdb38733a32739bc708122b96369247986e204bf23f2"
    status: published
    confirmed_by: TL
    confirmed_at: 2026-10-20T12:52:35+0800
    note: "P1 改为 no_poc：第 4 章只保留静态核查和中断前的部分构建观察；构建验证移到开发 Story（O-01/O-02）；新增 startup_moment 移除、非空 Map 两项改动点"
published:
  url: "https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4397531372/APP-TS-Spike-CNAPP-7514-+Android+Upgrade+Embrace+SDK+to+9.x+to+adopt+new+Embrace+Session+functionality"
  page_id: "4397531372"
  page_version: 2
  title: "APP-TS-Spike-CNAPP-7514-[Android] Upgrade Embrace SDK to 9.x to adopt new Embrace Session functionality"
  version: v1.1
  published_sha256: "3cb48f17ff21538ae130bdb38733a32739bc708122b96369247986e204bf23f2"
  published_at: 2026-10-20T12:55:54+0800
writebacks:
  - target: jira:CNAPP-7514 web remote link
    result: skipped_by_TL
    note: "TL 指示“发布 不回链”：不写 Jira remote link，不对 Jira 做任何写操作"
history:
  - {version: v1.1, file: docs/TS-SPIKE_app-CNAPP-7514_v1.1_20261020-124929.md, url: "https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4397531372/APP-TS-Spike-CNAPP-7514-+Android+Upgrade+Embrace+SDK+to+9.x+to+adopt+new+Embrace+Session+functionality", page_version: 2, at: 2026-10-20T12:55:54+0800}
pending_spikes: []
created_at: 2026-10-20T12:11:07+0800
updated_at: 2026-10-20T12:55:54+0800
note: "kb-query skill 未安装，T1 上下文改为直接只读核查本地代码与官方文档。第1轮决定：路径选型 / 时间盒3个工作日 / 目标9.3.1 / USER_SESSION+Listener / 保留OkHttp埋点 / CNAPP-7514为Spike载体 / PoC仅本地不推送 / 作者—"
---

# Operation log (append-only)

- 2026-10-20T12:11:07+0800 T0：用户选择 mode=spike；声明无 PRD，以 CNAPP-7514 为准；profile 沿用已记忆的 app-test（team=APP）；创建目录。
- 2026-10-20T12:11:07+0800 T1：读取 Jira CNAPP-7514（描述 + AC）、本地 android-dragon-app（dev@52e0e7888a）、Embrace 升级指南、Maven 版本列表。GitHub MCP 不可用；kb-query 未安装。
- 2026-10-20T12:11:07+0800 T2：生成第 1 轮澄清清单 sessions/20261020-121107_clarify-r1.md（5 个 P0 + 3 个非阻塞），等待 TL 答复。
- 2026-10-20T12:15:00+0800 T2：TL 第 1 轮答复原文已追加至 sessions/20261020-121107_clarify-r1.md，Q1–Q8 全部关闭。
- 2026-10-20T12:16:36+0800 T2：下载 9.3.1 API/SDK 制品核查签名（tmp/embrace-9.3.1），生成第 2 轮澄清 sessions/20261020-121636_clarify-r2.md（1 个 P0 决策标准 + 1 个非阻塞），等待 TL 答复。
- 2026-10-20T12:18:00+0800 T2：TL 第 2 轮答复原文已追加（Q9=telemetry_safety，Q10=lite），全部 P0 关闭。
- 2026-10-20T12:18:59+0800 T3：按 tech-solution-spike 模板起草 v1.0（docs/TS-SPIKE_app-CNAPP-7514_v1.0_20261020-121859.md）；敏感扫描 CLEAN；3 张 mermaid 图渲染通过（tmp/m0-2.svg）。
- 2026-10-20T12:23:48+0800 T3→T4：方案数为 2，按 S5 两个都做 PoC；构建 PoC 需写用户代码仓库，暂停等 TL 授权（sessions/20261020-122348_poc-run.md）；进入签字门。
- 2026-10-20T12:25:00+0800 T4：TL 授权 P1=run_isolated，S1=wait_poc，W1=publish；在 tmp/poc-wt 建隔离 worktree，跑 Step 1（8.4.0）构建。
- 2026-10-20T12:48:00+0800 T4：TL 变更 P1=no_poc（“不用搭建代码 直接写技术方案”）；终止 Gradle，删除 worktree 和分支 poc/CNAPP-7514-embrace-tmp；android-dragon-app 的 dev 工作区与 PoC 前一致，没有推送。
- 2026-10-20T12:49:29+0800 T3→T4：生成 v1.1（docs/TS-SPIKE_app-CNAPP-7514_v1.1_20261020-124929.md），v1.0 标为 superseded；敏感扫描 CLEAN；等待 TL 签字。签字前不发布。
- 2026-10-20T12:52:35+0800 T4：TL 签字确认 v1.1（sessions/20261020-125235_signoff-v1.1.md）；指纹核对一致（3cb48f17…bf23f2）；W1=“发布 不回链”，不写 Jira，不导出 PDF。
- 2026-10-20T12:53:43+0800 T5：敏感扫描 CLEAN；check-env 与回退父页模式的 dry-run 通过；文件夹模式缺 Epic key（CNAPP-7514 没有 parent Epic），发布落点需要 TL 确认（sessions/20261020-125343_publish-target.md），没有写 Confluence 或 Jira。
- 2026-10-20T12:55:54+0800 T5→T6：PB1=legacy_parent，挂到父页 4198531132（技术方案）下。脚本 action=create，page_id=4397531372，页面版本 2；h2=9，2 张 mermaid 已渲染，mermaid_pending/image_pending 均为空；回读核对 h2=9、images=2。没有执行 --jira-remote-link，Jira 零写入（TL 指示“发布 不回链”）。没有导出 PDF。
