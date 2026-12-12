---
name: sensitive-data-guard
description: >-
  在把内容写入任何持久化或外部目标之前，扫描其中的密钥
  （用户名、密码、token、API key、AK/SK、私钥、JWT）与个人敏感
  信息（会员 / 客户姓名、手机号、地址、身份证、护照号、银行卡、邮箱），
  若不安全则阻止写入。支持维护多个白名单，并在本地
  记住所选白名单。在写入本地文件、Jira、
  Confluence、源码、commit 或任何外部系统之前使用。macOS 与 Windows 均可用。
---

# sensitive-data-guard

防止敏感数据泄露。在内容被写入**持久化或外部
目标**之前扫描它；若应用白名单后仍残留密钥或个人敏感信息，
则**不要写入**——先报告，再脱敏 / 移除，或（仅当确实安全时）把该取值
加入白名单。

## 跨平台说明（macOS / Windows）

- 脚本只依赖 **Python 3 标准库**，在 macOS 与 Windows 上均可运行。
- **优先从 `setup.json` 解析 Python 解释器（与 `upload_confluence_v2.py` 同源）。** 运行下面任何命令之前，先读取仓库文件 `.cursor/profiles/setup.json`（文件很短），取与当前平台匹配的小节（`windows` / `macos` / `linux`）中的 `python` 字段，缺失则回退到 `common` 小节。把该绝对路径作为每条命令里的 `python`（开头的 `~` 展开为用户家目录）。只有当平台小节与 `common` 的 `python` 都为空（或文件不存在）时，才回退到系统 `PATH` 上的 `python` / `python3`。这样可让解释器与便携运行时布局保持一致（例如 macOS 上 `~/.cursor/AI-SDLC/runtime/python-*/bin/python3`，Windows 上 `C:/AI-SDLC/runtime/python-*/python.exe`）。
- **扫描优先用 `--file` 或 `--text`**，以避免依赖 shell 管道（Windows 的 cmd/PowerShell
  对管道处理不一致）。
- 路径在 Python 中可用正斜杠 `/`，在 Windows 上同样有效。
- 本地白名单选择的存放位置（可用 `SENSITIVE_DATA_GUARD_HOME` 覆盖）：
  - **Windows：** `%APPDATA%\sensitive-data-guard\selection.json`
  - **macOS / Linux：** `~/.config/sensitive-data-guard/selection.json`

下面的示例假定以 skill 根目录 `.cursor/skills/sensitive-data-guard` 作为工作目录，
并把命令写作 `python`；`python` 是占位符，代表从
`.cursor/profiles/setup.json` 解析出的解释器（见「跨平台说明」）——请替换为该绝对路径，只有当
`setup.json` 中为空时才回退到系统 `python` / `python3`。

## 何时启用

在以下任何写入动作之前扫描：

- 写入 / 追加到**本地文件**（配置、日志、文档、`.env`、笔记……）
- 创建 / 更新 **Jira** 工单、评论或字段
- 创建 / 更新 **Confluence** 页面或评论
- 编写 / 修改**源码**，或 **git commit / PR 描述**
- 把内容发送到任何**外部系统 / API / 剪贴板**

如果只是读取、搜索，或仅在会话中向用户展示，则无需扫描。

## 检测范围

- **密钥：** password/passwd/pwd、token / api_key / access_token、AK/SK
  （access key + secret key）、AWS 密钥、GitHub/Slack/Google/阿里云密钥、Bearer
  token、JWT、PEM 私钥。
- **个人可识别信息（PII）：** 会员 / 客户姓名字段、Marriott Bonvoy 会员
  号、手机号（中国手机号 +
  国际号码）、邮箱、身份证号、护照号、银行卡 / 信用卡号、地址字段与中文街道地址。

完整规则清单与配置格式见 [reference.md](reference.md)。

## 首次设置（选择白名单）—— 每台机器只需一次

扫描器需要知道应用哪些白名单。该**选择保存在用户本机**，
因此只问一次。

```
设置清单：
- [ ] 1. 检查本地是否已保存选择
- [ ] 2. 若没有：展示可用白名单，让用户选择或新建一个
- [ ] 3. 保存选择
```

**第 1 步 —— 本地是否已保存选择？**

```bash
python scripts/config.py show
```

若打印出所选白名单名称 -> 设置已完成，**直接跳到「使用方式」**。不要再追问。

**第 2 步 —— 尚无选择。** 列出 skill 自带的白名单，询问要使用哪些（可多选），
或是否新建一个：

```bash
python scripts/config.py list
```

用 `AskQuestion` 让用户选择已有白名单，或新建一个：

```bash
python scripts/config.py create <name>   # 生成 whitelists/<name>.json
```

**第 3 步 —— 保存选择**（会替换此前的任何选择）：

```bash
python scripts/config.py use <name> [<name> ...]
```

该选择保存在本地配置目录（见上方「跨平台说明」）。它**不**属于
skill 内容，因此只留在本地。

只有当**用户明确要求更改**所使用的白名单时才重新配置——届时再次运行
`config.py use ...`（或 `add`）。

## 使用方式 —— 每次写入前扫描

扫描**你即将写入的原始内容**。优先用 `--file` 或 `--text`；已保存的白名单选择会
自动应用（除非你想临时覆盖，否则不要传 `--whitelist`）。

```bash
# 扫描你即将提交 / 上传的文件（推荐）
python scripts/scan.py --file path/to/content-file

# 扫描短文本（无需临时文件）
python scripts/scan.py --text "the string to be written"
```

在 macOS/Linux 上也可用 stdin（在 Windows 上优先用 `--file` / `--text`）：

```bash
python scripts/scan.py --stdin < path/to/content-file
```

按退出码处理：

- **退出码 0 -> CLEAN**：可以安全写入。
- **退出码 2 -> BLOCKED**：仍有敏感项。**不要写入。** 对每一项：
  1. 移除它，或替换为占位符 / 环境变量引用 / 掩码。
  2. 或者，仅当该取值确实不敏感时（占位符、公开样例、有公开记录的公开账号），
     把它加入白名单并重新扫描：
     ```bash
     # 编辑 whitelists/<name>.json -> 加到 "literals" 或 "patterns"
     ```
  3. 反复重扫直到显示 CLEAN，然后写入。
- **退出码 3 -> 错误**：修正调用方式（路径 / 参数有误）后重试。

每次命中都以**脱敏形式**展示（例如 `S3c*****`），因此报告本身不会泄露取值。

## 审计日志（自动记录）—— 每次扫描都写

`scan.py` 的每次运行（除非 `--no-log`）**仅在 BLOCKED 时**把结果**追加**到仓库的审计日志：

```
<repo root>/.ai-sdlc/sensitive-data-guard/scan-log.jsonl
```

- 采用 **JSONL**（每行一个 JSON），便于追加与聚合。
- **BLOCKED**：每条触发的规则写一行，记录**时间、被扫描文件、
  触发的规则（rule/desc）、行号、脱敏后的命中值**以及所用白名单。
- **CLEAN**：不写日志。
- 日志**只保留脱敏后的取值**，因此不会存储真实敏感数据。
- 加 `--no-log` 可让单次运行跳过记录；要更改路径，设置环境变量
  `SENSITIVE_DATA_GUARD_LOG`（指向具体日志文件，主要用于测试）。

示例行（已脱敏）：

```json
{"time":"2026-09-16T20:37:10+08:00","file":"path/to/file","triggered":true,"rule":"cn_mobile_phone","category":"pii","severity":"high","desc":"China mainland mobile phone number","line":4,"match_redacted":"139********","whitelists":["default"]}
```

## 统计触发频次

用 `stats.py` 聚合审计日志，查看总共触发了多少次，以及
按规则 / 类别 / 日期 / 文件的分布：

```bash
# 打印统计摘要（默认读取仓库根目录 .ai-sdlc 下的 scan-log.jsonl）
python scripts/stats.py

# 额外按文件拆分
python scripts/stats.py --by-file

# 以 JSON 输出（便于进一步处理）
python scripts/stats.py --json

# 指定日志文件
python scripts/stats.py --log path/scan-log.jsonl
```

输出包含：被阻断的扫描次数（去重后）、规则触发总数，以及
按规则、按类别、按日期（以及可选的按文件）的分布。

## 工作流（持久化 / 外部写入之前）

```
- [ ] 确认已有白名单选择（首次设置，只需一次）
- [ ] 扫描即将写入的原始内容（scan.py --file 或 --text）
- [ ] 退出码 0 -> 写入
- [ ] 退出码 2 -> 对每一项脱敏 / 移除 / 加白名单，重扫，然后写入
```

## 注意事项

- 不要在不告知用户的情况下，靠悄悄删掉用户的真实数据来「解决」命中；要报告发现了
  什么（脱敏后）以及如何处理。
- 白名单只用于**确实安全**的取值（占位符、公开样例）。绝不要为了绕过阻断而把真实
  凭证加入白名单。
- 脚本只依赖 Python 3 标准库——无需安装依赖。
- 审计日志（`.ai-sdlc/sensitive-data-guard/scan-log.jsonl`）是运行时产物，只含
  脱敏取值；若不希望它纳入版本控制，可在仓库的 `.gitignore` 中忽略
  `.ai-sdlc/sensitive-data-guard/`。
- 测试方式见 [tests/TESTING.md](tests/TESTING.md)。
