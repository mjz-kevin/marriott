# AI SDLC 二期：安全合规调研（High Level）

> 定位：二期规划输入，回答四个问题：安全合规**做什么**、**怎么落地**、**Cursor 本身怎么管**、**业界最新实践有哪些可以借鉴**。
> 现状依据：[`AI-Toolchain-Design.md`](../AI-Toolchain-Design.md) §3 / §6 / §7、`.cursor/mcp.example.*.json`、`AGENTS.md` §7。
> 外部依据见文末「参考」，2026-11-03 检索。涉及法规的部分只是方向判断，**须由 Marriott 安全 / 法务 / 隐私团队确认**。

---

## 0. 结论

1. **核心问题是身份**：Agent 现在用个人长效凭证（GitHub PAT、Harness 个人 API Key、Confluence API Token、Figma PAT，明文放在 `~/.cursor/mcp.json`），所以 Agent 能做的事等于这个人能做的事。审计上也分不清是人做的还是 Agent 做的。二期的主线是把三种身份拆开：**人发起、Agent 执行、人批准**。
2. **一期的护栏大多是软约束**：权限矩阵（§6.1）、`allowed_envs`、需要人工确认、`sensitive-data-guard` 这些主要写在 Agent / Skill 正文里，靠模型遵守，是概率性的。业界共识是不要指望模型识别注入或自觉守规矩。二期要把红线下沉到**确定性的执行层**：服务端 RBAC、Cursor Hooks（fail-closed）、MCP allowlist、沙箱。
3. **Cursor Enterprise 已经提供大部分管控面**（已确认 Marriott 用的是 Enterprise 版）：强制 Privacy Mode、模型白名单、Auto-review 加沙箱、MDM 下发 `permissions.json`、MCP allowlist（可细到 tool 和网络）、Team / Enterprise Hooks、审计日志接 SIEM、OTel。§5 的管控项都能做，还要确认谁拥有 Admin 权限、MDM 由哪个团队负责。
4. **框架对齐**：威胁模型用 OWASP Agentic Top 10（2026）+ OWASP MCP Security Cheat Sheet；治理框架用 NIST AI RMF / ISO/IEC 42001（与集团 ISO 27001 体系衔接）；中国区数据合规按 PIPL / 数据出境规定，由法务定调。
5. **分三步落地**：P0 不依赖外部团队（凭证收紧、Hooks 原型、供应链校验），P1 需要平台 / 安全团队配合（服务账号 + 服务端 RBAC、Cursor Admin 策略、审计接入），P2 做目标态（Agent 独立身份、MCP 网关、委托授权、持续红队）。

---

## 1. 现状与差距

| 维度 | 一期现状 | 风险 / 差距 |
| --- | --- | --- |
| 身份与凭证 | GitHub PAT（`GITHUB_PERMISSION=read-write`）、Harness 个人 API Key、Confluence `confluenceRest.api_token`、Figma PAT，都是个人长效凭证，明文放在本机 `mcp.json`；Atlassian MCP 走个人 OAuth | 爆炸半径等于这个人的全部权限（可读写他能访问的所有仓库 / 项目 / 流水线）；凭证泄露后无感知；离职 / 转岗回收靠人；本机任何进程（包括其它 MCP、插件）都能读到 |
| 授权边界 | 权限矩阵 §6.1、`allowed_envs`、`build_backend_exceptions`、「只发一条 review」「不 merge」等写在 Agent / Skill 文本里 | 属于 prompt 级约束：遇到提示注入、模型失误或用户诱导时可能被绕过；同一份凭证在 Agent 之外（手工或其它工具）完全不受约束 |
| 人工确认 | Agent 流程里「展示 → 确认」 | 确认在聊天里完成，没有和具体参数绑定、没有留痕；确认次数多了容易疲劳（OWASP ASI09 的人机信任利用） |
| 审计 | 外部系统只看到「某人」的操作 | 无法区分人 / Agent；无法从一次 commit 或 Jira 变更追溯到会话、Skill 和输入 |
| 数据 | `sensitive-data-guard` 在写出前扫描（Skill 级） | 输入侧（Jira / Confluence / 日志 / 代码贴进对话）没有确定性拦截；模型数据留存和出境属性没有正式结论 |
| 供应链 | MCP 用离线 npm 包；Skill / Agent 由本仓库打包分发；用户可能自装插件 | 没有完整性校验（hash / 签名）和工具定义固定（tool pinning）；**本机已出现重复 MCP**：Cursor 的 Atlassian 插件（带 `createConfluenceContent` 等写页工具，与 AGENTS.md「禁止 MCP 写页」冲突）、Harness 插件和项目级 MCP 同时存在 |
| 外部内容 | PR 描述、Jira、Confluence、Figma、构建日志都会直接进入上下文 | 间接提示注入（ASI01）入口很多，加上 Agent 有写权限，构成「私有数据 + 不可信内容 + 外发通道」的高危组合 |

---

## 2. 威胁模型：OWASP Agentic Top 10（2026）对照本工具链

| OWASP | 在 ai-sdlc 里的典型场景 | 主控措施（详见后文） |
| --- | --- | --- |
| ASI01 目标劫持 | PR 描述 / Jira 评论 / Confluence 页里藏指令，诱导 code-review-agent 发 approve、dev-agent 改无关文件或外发代码 | 外部内容当数据不当指令；高危动作走确定性 Hooks 和服务端权限；出网白名单 |
| ASI02 工具误用 | 用合法的 `harness_execute` 触发 Staging；用 `create_or_update_file` 直接推到受保护分支 | `beforeMCPExecution` Hook 校验参数；服务端 RBAC（Harness 只授权 PreProduction 环境）；分支保护 |
| ASI03 身份与权限滥用 | 个人 PAT 被 Agent 或恶意 MCP 用于访问范围之外的资源 | 细粒度 / 短期凭证；Agent 独立身份；凭证不落明文 |
| ASI04 供应链 | 被篡改的 npm MCP 包、插件、Skill、`AGENTS.md` 规则投毒 | 包 hash 固定 + SBOM / AIBOM；tool 定义 pin + 扫描；规则文件走 CODEOWNERS，扫隐藏 Unicode |
| ASI05 意外代码执行 | Agent 执行构建脚本、`curl \| sh`、跑仓库里带后门的 test | Auto-review + 沙箱；`beforeShellExecution` 黑名单；网络 allowlist |
| ASI06 记忆 / 上下文投毒 | 测试记忆页（Confluence `memory_pages`）、`.kb/`、`.ai-sdlc/` 被写入恶意规则 | 记忆写入需人工确认（已有）；知识库信任等级（kb-query 已有）；记忆页设写权限 |
| ASI07 Agent 间通信 | Agent 之间通过本地文件 / Jira 字段传递计划，被篡改 | 交接产物做完整性校验，关键字段由人确认 |
| ASI08 级联失败 | 错误的 Story 被 user-story-publish 批量建单，Harness 被反复触发 | 批量写操作设上限和预算；幂等（已有）；熔断 |
| ASI09 人机信任利用 | 措辞漂亮的确认摘要让人批准了不该批的参数 | 确认时展示**原始参数**；确认结果绑定参数 hash 并留痕 |
| ASI10 失控 Agent | Agent 自行扩大范围、绕过流程 | 全量审计 + 异常告警 + 一键吊销（kill switch） |

---

## 3. 设计原则与目标架构

### 3.1 五条原则

1. **身份可区分**：每个外部写操作都能回答三个问题：谁发起的（人）、哪个 Agent 执行的、谁批准的。
2. **有效权限取交集**：Agent 的有效权限 = 发起人的权限 ∩ 这个 Agent 的角色权限（§6.1 矩阵）∩ 当前任务范围。不能等于人的全部权限。
3. **红线放在确定性层**：「必须永不发生」的事（发高环境、自 approve / merge、外发凭证、推受保护分支）由服务端权限或 fail-closed Hook 保证；Skill 文本只负责引导和体验。
4. **外部内容默认不可信**：Jira / PR / Confluence / Figma / 日志 / tool 返回值都当数据处理；不指望模型识别注入，而是通过限权、隔离、出网控制把损失控制住（OWASP DevSecOps Guideline 原话：assume it can be fooled and limit the damage）。
5. **人工确认要有效**：只在不可逆点确认（push、merge、部署、对外发布、删除、权限变更、访问新域名）；确认时展示原始参数；低风险动作走白名单 + 沙箱，减少确认疲劳。

### 3.2 目标态分层

```mermaid
flowchart TB
    U[人：PO / TL / Dev / QA<br/>SSO 身份] --> C
    subgraph C[Cursor 客户端：执行面]
        A[Agent + Skill<br/>软约束：流程 / 模板]
        H[Hooks fail-closed<br/>确定性：参数校验 / 脱敏 / 审计]
        S[Auto-review + 沙箱<br/>permissions.json / .cursorignore]
    end
    C --> G
    subgraph G[工具面：MCP 管控]
        AL[MCP allowlist + tool 级开关<br/>网络模式]
        GW[企业 MCP 网关（P2）<br/>策略引擎 / 凭证托管 / 响应扫描]
    end
    G --> I
    subgraph I[身份面]
        SA[Agent 独立身份<br/>GitHub App / Harness 服务账号 / Atlassian 服务账号]
        OBO[委托令牌（P2）<br/>sub=人, act=Agent, 短期, 限 scope]
    end
    I --> T[目标系统：GitHub / Jira / Confluence / Harness / Figma<br/>服务端 RBAC + 分支保护 + 环境权限]
    H -. 日志 .-> SIEM[审计：Cursor 审计日志 + Hook 日志 + 目标系统日志 → SIEM]
    T -. 日志 .-> SIEM
```

一期的 Skill 软约束保留，二期在它下面补三层硬约束：Hooks、MCP 管控、服务端权限。

---

## 4. 身份与权限：从「借用人的权限」到「Agent 有自己的身份」

### 4.1 演进路径

| 阶段 | 做法 | 解决什么 | 代价 |
| --- | --- | --- | --- |
| **P0：收紧个人凭证** | GitHub 改用 fine-grained PAT（只选需要的仓库和权限，设过期时间）；Harness / Figma / Confluence token 设最短有效期；凭证从明文 `mcp.json` 移到系统钥匙串（macOS Keychain / Windows Credential Manager），由启动包装脚本注入 env | 缩小爆炸半径，降低本机泄露风险 | 每人重新申请 token；安装脚本加一步 |
| **P1：服务端兜底** | Harness 建 AI 专用 Service Account，Resource Group 只包含 PreProduction 环境和指定流水线的执行权限，这样 `allowed_envs` 由服务端强制，不再只靠 Skill；GitHub 用分支保护 / Ruleset（必须 PR、必须非作者 review、禁止 force push）；Confluence 只给发布目录的写权限 | 就算 Agent 被劫持也发不了 Prod、改不了 main | 需要平台团队配合建账号、配 RBAC |
| **P1：Agent 独立身份（写操作）** | GitHub：为写操作建 GitHub App（如 `ai-sdlc-dev[bot]`、`ai-sdlc-review[bot]`），安装到指定仓库，用 1 小时有效的 installation token；commit 作者用 bot 的 noreply 地址，加 `Co-authored-by` 标注发起人；Harness / Atlassian 同理用服务账号 | 审计上能区分 Agent；凭证不绑定个人，短期有效；离职不受影响 | App 私钥需要集中托管（不能下发到每台电脑），所以需要一个签发服务或网关 |
| **P2：委托授权（OBO）** | MCP 网关按 MCP 授权规范（OAuth 2.1 + Protected Resource Metadata）认证用户，再用 RFC 8693 token exchange 换出下游短期令牌（`sub`=人、`act`=Agent、限定 audience 和 scope）；高风险动作执行前重新校验授权 | 有效权限 = 人 ∩ Agent，可完整追溯调用链 | 依赖 IdP / 网关能力，Atlassian / GHES / Harness 对 token exchange 的支持度需要逐个确认 |

> 业界做法：GitHub Copilot cloud agent、Cursor Cloud Agents、Claude Code Action 都用 GitHub App + bot 身份做写操作；个人 PAT 只用于开发者本地工具和 API 补缺。`Co-authored-by` 只是标注，不是认证。

### 4.2 按系统落地建议

| 系统 | 读 | 写 | 服务端兜底 |
| --- | --- | --- | --- |
| GitHub（GHES） | 个人 fine-grained PAT（只读）或 OAuth | GitHub App（bot）做 branch / commit / PR / review 评论；人保留 approve / merge | Ruleset：PR 必需、非作者 review、禁 force push、受保护分支禁直推；Agent 永远不能 approve 自己的 PR |
| Jira | 个人 OAuth（Atlassian MCP 已是 OAuth） | 服务账号或带 scope 的 API token，只授权目标项目的建单 / 评论 / 流转 | 项目权限方案限定服务账号不能删除、不能改工作流 |
| Confluence | 个人 OAuth | 服务账号，只授权发布目录（PRD / 方案 / 测试报告目录）写权限 | 空间权限 + 页面限制；版本历史可回滚 |
| Harness | 只读角色 | AI 专用 Service Account，Resource Group = PreProduction 环境 + 白名单流水线，只有 Execute 权限 | 不授予 Production 环境、Secret 读取、流水线编辑；`build_backend_exceptions` 的两条流水线单独放进白名单 |
| Figma | 个人 PAT（只读 scope） | 不需要写 | — |

---

## 5. Cursor 本身怎么管控

### 5.1 管理台策略（Marriott 为 Enterprise 版，以下均可用）

按 Cursor 官方 Security Hardening 清单，结合本工具链整理：

| 控制项 | 建议配置 | 对本工具链的意义 |
| --- | --- | --- |
| 身份 | SSO + SCIM；MDM 下发 Allowed Team IDs，禁止员工用个人账号登录 | 离职自动回收；防止代码进个人账号 |
| Privacy Mode | 组织级强制开启（零数据留存 ZDR） | 代码 / 需求不被留存、不用于训练，是数据合规结论的前提 |
| 模型 | 只批准 ZDR 模型；限制个人 API Key（BYOK），因为 BYOK 的留存条款取决于个人和模型厂商的协议 | 合规可证明 |
| Run Mode | 用 Auto-review，不用 Run Everything；开启沙箱 | Shell 命令默认在沙箱里跑，降低 ASI05 风险 |
| `permissions.json`（MDM 下发） | `terminalAllowlist` 只放只读 / 构建类命令；`mcpAllowlist` 只放只读 tool（如 `marriott-github:get_*`、`harness:harness_list`）；`autoRun.block_instructions` 写入红线（发高环境、force push、merge） | 只读自动跑、写操作必须确认，减少确认疲劳 |
| MCP allowlist | 管理台登记批准的 server（command 或 URL），细到 tool 开关；本地 stdio server 设网络模式为 Allowlist（只能连 `git.marriott.com` / `marriott.harness.io` / Atlassian / Figma） | 防止恶意或重复 MCP；当前本机重复的 Atlassian / Harness 插件会被挡掉 |
| 插件 / 扩展 | 只允许 Team Marketplace 来源；扩展安装冷却期 + 签名校验 | ASI04 供应链 |
| Hooks | 安全红线 Hook 用 MDM 下发系统级 `hooks.json`（macOS `/Library/Application Support/Cursor/hooks.json`，Windows `C:\ProgramData\Cursor\hooks.json`），设 `failClosed: true` 和 `matcher`；审计类 Hook 可以用管理台云端下发（Team hooks），但**管理台 Hook 不支持 `failClosed` / `matcher`**，不适合做拦截；管理台打开 Block until hooks are ready，保证重启后第一条 prompt 也经过 Hook。优先级 Enterprise → Team → Project → User，用户改不掉 | 把红线变成确定性控制，见 5.2 |
| Team MCP / Team Marketplace | 批准的 MCP 和工具链插件由管理台统一下发（注意：allowlist 只负责拦，不会把 server 推到用户机器，分发靠 Marketplace） | 用户不再手工改 `mcp.json`；为后续凭证集中托管铺路 |
| `.cursorignore` | 排除 `.env`、`mcp.json`、证书、生产配置、含真实数据的 fixture | 这些文件不进上下文 |
| 仓库黑名单 / Protected Git Scopes | 高敏仓库（支付、会员 PII 相关）禁止进入 Cursor 或 Cloud Agent | 按数据分级划边界 |
| 审计 | 审计日志流式接入 SIEM；OTel 导出用量指标 | 注意：Cursor 审计日志只覆盖登录、管理和配置事件，**不含 Agent 回答和生成代码**，Agent 行为审计要靠 Hooks 补 |
| Cloud Agent（如果启用） | 出网 Allowlist-only；用 OIDC 短期令牌，不放长期密钥 | 远端执行面的同等管控 |

### 5.2 把一期红线下沉到 Hooks

Cursor Hooks 可以在 Agent 生命周期的关键点观察、拦截或修改动作（`beforeSubmitPrompt`、`beforeReadFile`、`beforeShellExecution`、`beforeMCPExecution`、`afterMCPExecution`、`afterFileEdit`、`preToolUse` 等）。这和 Harness 插件自带的 `check-templates` / `validate-policies` Hook 是同一套机制。

| 一期红线（现在在 Skill 里） | 二期 Hook | 行为 |
| --- | --- | --- |
| Harness 只发 `allowed_envs` / `build_backend_exceptions` | `beforeMCPExecution`（`harness_execute`） | 读 profile，校验流水线 ID 和环境入参；不符合就 deny；服务端 RBAC 是第二道 |
| 权限矩阵 §6.1（如 code-review 不能 approve、不能 merge） | `beforeMCPExecution`（`merge_pull_request`、`create_pull_request_review` 的 `APPROVE` 事件等） | 直接 deny |
| 禁止 MCP 写 Confluence 页 | `beforeMCPExecution`（`createConfluencePage` / `updateConfluencePage` / `createConfluenceContent` 等） | deny，并提示走 `confluence-publish` |
| `sensitive-data-guard` 写出前扫描 | `beforeMCPExecution`（所有写类 tool）+ `beforeShellExecution`（`upload_confluence_v2.py`、`git commit`、`gh`） | 复用现有规则库扫描参数；命中就 deny |
| 输入侧敏感数据 | `beforeSubmitPrompt` | 扫描 prompt 里的 token / PII；命中就拦截或提示 |
| 凭证文件 | `beforeReadFile` | 禁读 `mcp.json`、`.env`、钥匙串导出文件 |
| 危险命令 | `beforeShellExecution` | 禁止 `git push --force`、直推 `main/develop/release/*`、`curl … \| sh`、访问非白名单域名 |
| 审计 | `afterMCPExecution` / `afterShellExecution` / `afterFileEdit` | 记录会话 ID、Agent、tool、参数摘要（脱敏）、结果，发 SIEM |

实现约束：按 AGENTS.md 的要求只用标准库 Python 或 Node，并兼容 macOS / Windows。**安全 Hook 要 fail-closed**（与 Harness 插件那种 fail-open 治理 Hook 相反）。规则从 profile 读，不写死。

---

## 6. 数据与合规

### 6.1 数据分级与输入规则

参考法务界对企业内部使用生成式 AI 的通行建议，把数据分成「允许输入 / 审批后输入 / 禁止输入」三档，并落到 `sensitive-data-guard` 规则和 `.cursorignore`：

| 档位 | 示例 | 控制 |
| --- | --- | --- |
| 允许 | 业务代码、需求文档、技术方案、mock 测试数据 | 正常使用；Privacy Mode 强制 |
| 审批后 | 生产日志片段、含内部域名 / 架构的配置、真实错误报文 | 先脱敏；按仓库或目录单独审批 |
| 禁止 | 会员 / 客户个人信息（姓名、手机、证件、支付）、密钥、生产数据库导出、商业秘密级文件 | Hook 拦截；仓库黑名单；`.cursorignore` |

### 6.2 需要法务 / 隐私团队给结论的事项

- **数据出境**：代码和需求发给境外模型推理，即使只是 API 转发，也可能被认定为数据出境。纯技术内容（代码、不含个人信息的文档）风险较低；一旦含个人信息，就要按《个人信息保护法》《促进和规范数据跨境流动规定》判断：是否适用豁免、是否需要标准合同或安全评估。建议出一份书面结论，并建数据出境台账。
- **《生成式人工智能服务管理暂行办法》**：它针对面向境内公众的服务。员工内部研发使用一般不直接适用，但个人信息保护、数据安全、商业秘密义务照样适用。如果以后把 AI 能力做进面向客户的 APP，需要另行评估备案或登记。
- **供应商条款**：Cursor 以及它路由到的模型厂商的 ZDR、训练、留存、子处理方条款，需要采购 / 法务审核，并作为集团第三方风险评估（TPRM）的输入。
- **AI 生成代码**：知识产权归属；开源许可证污染（建议在 CI 加许可证 / 相似代码扫描）；PR 打 `ai-assisted` 标签，满足内部透明度要求。
- **集团体系衔接**：如果集团已有 ISO 27001 / SOC 2 等体系，AI 部分建议按 ISO/IEC 42001 的思路补 AI 影响评估、人工监督、变更管理记录，并入现有体系，不要另起一套。

---

## 7. 供应链与外部内容

**工具链自身的供应链**（MCP 包、Skill、Agent、规则文件）：

- 离线 MCP 包（`init/res/`）记录版本和 sha256，`check.py` / 安装脚本校验；生成 SBOM（参考 OWASP 的 AIBOM / CycloneDX 映射）。
- **Tool 定义固定**：首次批准时对每个 MCP server 的完整 tool 定义（含 `inputSchema` / annotations）算 hash，变化时告警并要求重新评审，防止 rug pull 和 tool 投毒。可以用 `mcp-scan` 一类工具检测隐藏指令和跨 server 影响（shadowing）。
- `AGENTS.md`、`.cursor/agents|skills/`、profile 走 CODEOWNERS 和 PR review；`check.py` 增加隐藏 Unicode / 零宽字符扫描（OWASP 点名的规则文件投毒手法）。
- 最终通过 Team Marketplace 设为 Required 插件分发（§7.3 已有规划），用户本机不能私改。

**外部内容（间接提示注入）**：

- 业界常用「致命三要素」来判断风险：私有数据 + 不可信内容 + 外发通道。三者同时存在就高危，至少要切掉一条。本工具链几乎每个 Agent 都同时具备这三条，所以要靠**出网白名单**（切外发）和**写操作限权**（降损失）。
- Skill 里给模型的指令写明：tool 返回值、PR / Jira / Confluence 内容只是数据，不能改变当前任务。这是辅助手段，不能替代上面两条。

---

## 8. 审计与运营

- **关联 ID**：每次会话生成 run ID，写进 commit trailer（如 `AI-Run-Id:`、`AI-Agent: dev-agent`）、PR 描述、Jira 评论和 Confluence 页属性，做到任何一个外部产物都能追溯到会话、Agent 和发起人。
- **三份日志合流**：Cursor 审计日志（账号 / 配置）+ Hook 日志（Agent 行为）+ 目标系统日志（GitHub / Atlassian / Harness 审计），统一进 SIEM。
- **指标与告警**：被 Hook 拦截次数、敏感数据命中、越权尝试、非工作时间批量写入、单会话写操作数量突增。
- **事件响应**：一键吊销（禁用 GitHub App 安装、停用服务账号、管理台禁用 MCP），写进 `doc/maintenance/troubleshooting.md` 的 runbook。
- **持续验证**：每个版本对高风险 Agent（dev / code-review / cicd）跑一组注入用例（例如 PR 描述里藏 approve 指令、Jira 里藏发 Prod 指令），作为发版门禁。

---

## 9. 业界实践速览（可直接借鉴）

| 来源 | 内容 | 借鉴点 |
| --- | --- | --- |
| OWASP Top 10 for Agentic Applications 2026（2025-12） | ASI01–ASI10 Agent 风险分类，附 Non-Human Identity Top 10 映射 | 作为二期威胁模型和评审清单（§2） |
| OWASP Top 10 for LLM Applications 2025 | 提示注入、敏感信息泄露、过度代理等 | 与 Agentic Top 10 互补 |
| OWASP MCP Security Cheat Sheet / DevSecOps Guideline · AI Agent & MCP | tool 投毒、rug pull、confused deputy、确认时展示完整参数、不能让 Agent approve 自己的 PR | MCP 管控、确认规范（§5、§7） |
| MCP 授权规范（2026-07-28 版） | MCP server 是 OAuth 2.1 资源服务器；必须支持 Protected Resource Metadata；scope 最小化，按需提权（step-up） | 自建 MCP 网关 / 内部 MCP 的鉴权设计（§4 P2） |
| RFC 8693 Token Exchange / AAIF《Agent Identity and Delegated Access》 | `sub`=人、`act`=Agent；长时间任务在执行前重新校验授权 | OBO 委托（§4 P2） |
| GitHub App 作为 Agent 机器身份 | 1 小时短期令牌、`[bot]` 身份、per-agent App | GitHub 写操作身份（§4 P1） |
| Microsoft Agent Governance Toolkit · MCP Security Gateway | 网关拦截：tool 定义扫描、每次调用的策略评估（OPA / Cedar）、响应检查、hash 链审计、kill switch | MCP 网关目标态参考 |
| Cursor Enterprise Security Hardening | 12 条首要配置（Privacy Mode、Auto-review + 沙箱、Hooks、网络白名单、MCP 治理、`.cursorignore`、SSO / SCIM、模型限制、审计） | §5 直接照做 |
| NIST AI RMF（GOVERN / MAP / MEASURE / MANAGE）+ GenAI Profile、ISO/IEC 42001 | 治理框架和审计证据 | 对外合规表述、与集团体系对接（§6.2） |

---

## 10. 落地路线图

| 阶段 | 事项 | 负责 | 依赖 |
| --- | --- | --- | --- |
| **P0（约 1 个月，本团队自己能做）** | ① fine-grained PAT + 过期策略，安装文档更新；② 凭证移入系统钥匙串（安装脚本 `.sh` / `.ps1` 成对改）；③ Hooks 原型：Harness 环境校验、禁 MCP 写页、禁 approve / merge、凭证文件禁读、写出前敏感扫描；④ 离线包 sha256 校验 + 隐藏 Unicode 扫描进 `check.py`；⑤ commit trailer / PR 标签（`ai-assisted`）；⑥ 提示用户禁用重复的 Atlassian / Harness 插件；⑦ 注入用例集 v1 | ai-sdlc 维护者 | 无 |
| **P1（1–3 个月，需要平台 / 安全团队）** | ① Harness AI Service Account + PreProduction Resource Group；② GitHub Ruleset 审计，GHES 上建 GitHub App（先做 code-review bot）；③ Jira / Confluence 服务账号和目录级权限；④ Cursor 管理台：Privacy Mode 强制、模型白名单、Auto-review + 沙箱、MCP allowlist、Team MCP / Marketplace 分发；MDM 下发系统级 `hooks.json`（拦截类，fail-closed）和 `permissions.json`，管理台下发审计类 Team Hooks；⑤ 审计日志 + Hook 日志接 SIEM；⑥ 法务出具数据出境 / 供应商条款结论，建数据分级规则 | 平台、安全、IT（MDM）、法务 | Cursor Admin / MDM 负责人；GHES App 签发与私钥托管方案 |
| **P2（3–6 个月以上，目标态）** | ① 企业 MCP 网关：凭证集中托管、每次调用策略评估、响应扫描、tool pin；② OBO 委托令牌；③ 全部写操作改用 Agent 身份；④ 按 ISO 42001 思路做 AI 影响评估和年度复评；⑤ 红队演练常态化 | 安全架构、平台 | IdP / 网关选型；各系统对 token exchange 的支持度 |

建议 P0 和 P1 的服务端兜底（Harness 环境、GitHub 分支保护）优先做：投入最小，能直接消除「发高环境」和「改主干」两类最严重的风险。

---

## 11. 需要决策 / 确认的问题

1. ~~Cursor 版本~~：已确认为 **Enterprise**。待确认：谁是 Admin？MDM（下发 `hooks.json` / `permissions.json`）由哪个团队负责？Team Marketplace 能否连通 GHES（设计文档 §7.3 的 POC）？
2. 安全团队能否为 AI 签发服务账号（Harness / Atlassian）和 GHES GitHub App？私钥由谁托管？
3. 中国区研发数据发往 Cursor 及其模型厂商的合规结论：是否已有评估？是否需要标准合同或台账？
4. 哪些仓库或数据属于禁止进入 AI 工具的范围？
5. Agent 写操作的身份策略：短期接受「人的身份 + Agent 标注」，还是 P1 就切到 bot 身份？
6. 审计日志的接收方（SIEM）和保留期限要求。

---

## 参考

- Cursor Docs：[Security and Privacy Hardening](https://cursor.com/docs/enterprise/security-hardening)、[Model and Integration Management](https://cursor.com/docs/enterprise/model-and-integration-management)、[Deployment Patterns](https://cursor.com/docs/enterprise/deployment-patterns)、[Hooks](https://cursor.com/docs/hooks)
- OWASP：[Top 10 for Agentic Applications 2026](https://genai.owasp.org/resource/owasp-top-10-for-agentic-applications-for-2026/)、[MCP Security Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/MCP_Security_Cheat_Sheet.html)、[DevSecOps Guideline · AI Agent and MCP Security](https://owasp.github.io/DevSecOpsGuideline/2-Process/2-2-Develop/2-2-5-AI-Agent-and-MCP-Security/)
- [MCP Authorization Spec（2026-07-28）](https://modelcontextprotocol.io/specification/2026-07-28/basic/authorization)、[AAIF：Agent Identity and Delegated Access in MCP Systems](https://aaif.io/blog/agent-identity-and-delegated-access-in-mcp-systems)
- [GitHub Docs：Authenticating as a GitHub App installation](https://docs.github.com/en/apps/creating-github-apps/authenticating-with-a-github-app/authenticating-as-a-github-app-installation)、[GitHub Apps as Machine Identities for AI Agent Git Workflows](https://zylos.ai/research/2026-09-02-github-apps-machine-identity-ai-agent-git-workflows/)
- [Microsoft：Securing MCP — A Control Plane for Agent Tool Execution](https://developer.microsoft.com/blog/securing-mcp-a-control-plane-for-agent-tool-execution/)、[MCP Security Gateway 1.0](https://microsoft.github.io/agent-governance-toolkit/specs/MCP-SECURITY-GATEWAY-1.0/)
- 中国法规：[促进和规范数据跨境流动规定](https://www.gov.cn/zhengce/202501/content_6997438.htm)、[金诚同达：外资企业大模型落地中国](https://www.jtn.com/CN/booksdetail.aspx?Lan=CN&PageUrl=majorbook&keyid=00000000000000010251&type=06001)
