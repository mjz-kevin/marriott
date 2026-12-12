# Marriott MCP Gateway：设计方案与排期

## 1. 背景与问题
- 研发在 Cursor 等 AI 工具里需要访问内部系统：GitHub Enterprise（git.marriott.com）、Jira、Confluence、Figma、Harness。
- 现状：每个系统各接一个 MCP 服务，每个人在本机配置多个 PAT（个人访问令牌）。
- 问题：
  - 配置分散：每人要维护 4–5 个 PAT 和多套 MCP 配置，新人接入成本高。
  - 凭证明文散落在本地 `mcp.json` 中，容易泄露，无法统一吊销。
  - 无统一审计：不知道 AI 以谁的身份、调用了哪个系统的什么接口。
  - 各 MCP 服务质量、权限模型不一致。

## 2. 方案目标
- 一个 MCP 入口、一次登录，打通多个内部系统。
- 每次调用都以用户本人身份、用本人凭证执行（不使用共享账号）。
- 凭证不在服务端明文保存；可统一吊销；每次调用留审计日志。
- 遵循 MCP 官方规范（Streamable HTTP + OAuth 2.1），Cursor / VS Code / Claude 等客户端开箱即用。

## 3. 整体架构
- 客户端（Cursor 等）→ Marriott MCP Gateway（`/mcp`）→ 各系统 REST API（GitHub、Jira/Confluence、Figma、Harness）。
- 网关同时承担三个角色：
  1. MCP 服务器：对外暴露工具（tools/list、tools/call）。
  2. OAuth 2.1 授权服务器：发现、动态注册、授权、换 token、刷新、吊销。
  3. 工具适配层：把工具调用翻译成各系统 REST 请求。
- 工具按系统前缀命名：`github_*`、`jira_*`、`confluence_*`、`figma_*`、`harness_*`。
- 当前 12 个只读工具：whoami、check_connections、github_get_file、github_list_pull_requests、github_get_pull_request_files、jira_get_issue、jira_search、confluence_search、confluence_get_page、figma_get_file、figma_get_images、harness_list_pipelines。

## 4. 鉴权方案（OAuth 2.1 一键登录）
- 用户在 Cursor 点击 Connect → 浏览器打开网关登录页 → 填写各工具 PAT（生产环境由 Marriott SSO 登录）→ 网关逐个校验 PAT 确属本人 → 授权完成跳回 Cursor。
- 流程符合 MCP 规范：受保护资源元数据（RFC 9728）→ 授权服务器元数据（RFC 8414）→ 动态客户端注册（RFC 7591）→ 授权码 + PKCE（S256）→ access token + refresh token。
- Token 设计：
  - access token：1 小时，只能访问 `/mcp`。
  - refresh token：只能用于续期；轮换使用，重放旧 refresh token 会判定为盗用并吊销该用户全部会话。
  - 登录有效期 30 天，到期重新登录。
- 凭证处理：PAT 经 AES-256-GCM 加密后封装进 token，只有网关持有解密密钥；服务端只保存吊销计数器。
- 保留备用方式：Web 门户生成 token 手动粘贴，供不支持 OAuth 的客户端或脚本使用。

## 5. 安全设计
- 身份校验：每个 PAT 都调用对应系统的 who-am-I 接口，确认邮箱与本人一致；用户 ID 与邮箱首次绑定后不可被他人冒用。
- 密钥：签名密钥与加密密钥生产环境托管在 KMS / Vault，不落盘。
- 吊销：一键吊销用户所有 token；更换凭证后旧 token 立即失效。
- 防护：PKCE、授权码一次性、refresh token 与 access token 不可互换、登录页同源校验、跨站请求拒绝。
- 审计：每次工具调用记录用户、客户端、系统、工具、结果、耗时，接入 SIEM。
- 备选方案：若安全团队不接受凭证放入 token，改为凭证存 Vault、token 只带身份；代码已预留统一的凭证读取接口。

## 6. 原型进展（已完成）
- 已跑通：OAuth 2.1 一键登录、Web 门户、凭证加密封装、12 个只读工具、吊销与审计日志。
- 测试：模拟 Cursor 的完整 OAuth 流程与 MCP 官方 SDK 客户端均验证通过；PKCE 错误、授权码重放、refresh 重放、跨站提交等均被正确拒绝。
- 实测：用真实凭证查询 Harness，返回 3 个项目、54 条流水线。

## 7. P1 生产化 · 试点 排期（2 名开发）
| 阶段 | 周次 | 工作内容 | 资源 |
|---|---|---|---|
| 前期调研 | 第 1–2 周 | 技术方案、安全合规评估、提交审批 | 2 名开发；安全团队评审 |
| 开发 | 第 3–8 周 | 部署上线环境、KMS、SSO 登录、扩充工具、监控审计 | 2 名开发；平台团队、IAM 团队配合 |
| 集成和安全 | 第 9–10 周 | 集成测试、渗透测试和整改 | 2 名开发；安全团队 |
| 试点上线 | 第 11–12 周 | 5–10 人试点，收集反馈 | 2 名开发；试点用户 |
| 缓冲 | 第 13–14 周 | 应对延期 | — |

- 总工期：14 周（约 3.5 个月），第 11 周试点上线。
- 工作量：约 108 人天（2 名开发）。
- 关键依赖：SSO 应用注册须在第 7 周前完成。

## 8. 资源与依赖
- 开发：2 名（开发 A 负责平台与安全，开发 B 负责工具与体验）。
- 协作团队：安全团队（方案评审、渗透测试）、IAM 团队（SSO 应用注册）、平台团队（K8s、域名、证书、出网代理、KMS）、安全运营（SIEM）、合规（数据出境评估）、试点用户 5–10 人。
- 基础设施：K8s 2 副本（1–2 核、2–4 GB）、KMS / Vault、负载均衡与域名、日志接入。

## 9. 风险
| 风险 | 影响 | 应对 |
|---|---|---|
| SSO 应用注册晚于第 7 周 | 整体延后 1–2 周 | 第 2 周提交申请并跟进 |
| 安全团队不接受凭证放入 token | +1–2 周 | 切换为凭证存 Vault 方案 |
| 数据出境评估周期长（atlassian.net、figma.com 为境外服务） | 部分工具暂缓 | 试点先开放内网系统（GitHub Enterprise、Harness） |
| 仅 2 名开发、无备份 | 请假即顺延 | 第 13–14 周缓冲吸收 |

## 10. 下一步
- 确认立项与 2 名开发人选。
- 第 1 周同步启动：安全评审、SSO / KMS / 域名 / 出网申请、数据出境评估。
- 确定试点团队与首批工具清单。
