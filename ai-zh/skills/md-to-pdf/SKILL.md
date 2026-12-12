---
name: md-to-pdf
description: >-
  把定稿的本地 PRD / 技术方案 Markdown 文件离线转换成可读、排版良好的 PDF，
  用于本地评审、归档，或发给不使用 Confluence 的人。
  统一使用 scripts/export_pdf.py：mermaid 由 mmdc 渲染成高分辨率图片并内联
  （与发布步骤一致），本地设计图同样内联，宽表格默认横向排版并注入中文字体，
  缺图默认阻断导出。
  当用户要求把 PRD / 技术方案 md 转成 PDF、导出 PDF，或生成用于归档的 PDF 时使用；
  触发词：md 转 pdf / PRD 转 PDF / 技术方案转 PDF / 导出 PDF / export pdf。
metadata:
  agent: Eval Agent
---

# MD 转 PDF — 本地 Markdown 转 PDF

把已完成的本地 PRD / 技术方案 `.md`（连同它引用的本地图片与 mermaid 图）离线转换成可读、排版良好的 PDF —— 不做在线发布，也不改动源文件。

**转换方式**：统一使用本目录下的 `scripts/export_pdf.py`。脚本先用 `mmdc`（`@mermaid-js/mermaid-cli`）把 mermaid 代码块渲染成高分辨率 PNG（与发布步骤同一套渲染，因此图形一致），再用 `md-to-pdf`（无头 Chromium）产出 PDF；mermaid 图片与本地图片一律 base64 内联，以规避 Chromium 对加载本地资源的限制。**离线优先**：mmdc 与 md-to-pdf 都优先使用 AI-SDLC 运行时下预置的离线包（`runtime/tools/mermaid-cli`、`runtime/tools/md-to-pdf`），由随附的绿色版 Node 运行，并使用离线 Chromium（`runtime/tools/chromium`，作为 puppeteer 的 `executablePath` 注入）；只有离线包缺失时才回退到 `npx -y`（会联网下载）。所以在已安装 AI-SDLC 运行时的机器上，整个流程无需联网，也不依赖系统安装的 Chrome。

| 维度 | 说明 |
| --- | --- |
| 定位 | 把定稿的本地 PRD / 技术方案 `.md` 离线转换成可读、排版良好的 PDF |
| 输入 | 一个本地 `.md` 文件（及其引用的本地图片）；机器上已安装 AI-SDLC 运行时（离线 node + `runtime/tools`），或退一步有可用的 `npx`（Node.js） |
| 产出 | 与源 `.md` 同目录、同名的 `.pdf`（或 `--out` 指定的路径），以及统计信息与待处理项 |
| 方式 | `scripts/export_pdf.py`（mmdc 渲染 mermaid + md-to-pdf 产出 PDF；离线包 + 离线 Chromium 优先，npx 兜底） |
| 边界 | 只处理定稿的本地 `.md`；不写内容、不发布到 Confluence、不从 Figma 下载；缺图默认阻断导出，以免产出不完整的草稿 |

## 0. 配置取值

本 Skill 不读团队 profile；转换是纯本地操作，只依赖 Python 解释器与 `npx` 的解析方式（两者都来自 `.cursor/profiles/setup.json`）。

| 用途 | 键 / 来源 |
| ------ | ------ |
| python 路径 | 优先取 `.cursor/profiles/setup.json` 中当前平台（`windows` / `macos` / `linux`）/ `common` 段里的 `python`（展开开头的 `~`）；否则回退到 `PATH` 上的系统 `python` / `python3` |
| npx 路径 | 优先取 `.cursor/profiles/setup.json` 中当前平台 / `common` 段里的 `npx`；否则用系统 `PATH`；否则扫描运行时目录 `AI_SDLC_RUNTIME`（默认 `C:/AI-SDLC/runtime`）下的 `node-*` |
| 离线工具 | 位于 `AI_SDLC_RUNTIME/tools` 下：`mermaid-cli/`（mmdc）、`md-to-pdf/`（PDF）与 `chromium/`（无头浏览器）。存在 -> 完全离线；缺失 -> 回退到 `npx -y` + 系统/下载的 Chromium |

只有在离线工具链与 `npx` 都不可用时才阻断运行；按脚本打印的安装指引处理后重试。

## 1. 前置：环境自检

先执行 `--check-env`。`ready: true` 表示可以转换：要么离线工具链（`offline_pdf` + `offline_mmdc` + `offline_chromium`，由 AI-SDLC 运行时预置在 `runtime/tools/` 下）就绪 —— 完全离线，无需联网也无需系统 Chrome；要么有 `npx` 作为兜底（首次 `npx -y` 运行会联网获取 `md-to-pdf`、`@mermaid-js/mermaid-cli` 与无头 Chromium，之后使用 npm 缓存；网络受限时先预热一次缓存）。

```bash
python .cursor/skills/md-to-pdf/scripts/export_pdf.py --check-env
```

## 2. 工作流

```
转换进度：
- [ ] 步骤 1：定位本地 .md（定稿版本）；若它还在会话里未保存，先存成 .md
- [ ] 步骤 2：环境自检（--check-env），确认 `ready: true`（离线工具链就绪，或 npx 可用）
- [ ] 步骤 3：执行转换，产出 PDF
- [ ] 步骤 4：校验结果（mermaid_pending / images_missing 为空，PDF 可打开）
- [ ] 步骤 5：把产出 PDF 的绝对路径报告给用户
```

### 步骤 1：定位本地 .md

- 以定稿的本地 `.md` 全文作为转换源；若它还在会话里未保存，先存成本地 `.md`，再转换。
- 引用的本地设计图 / 截图必须相对 `.md` 的路径正确且文件存在；mermaid 图保留在正文中作为 ` ```mermaid ` 代码块（与撰写、发布步骤共用的约定）。

### 步骤 3：执行转换

> **命令形式（跨平台统一）**：命令为单行、不使用续行符，可直接在 Windows PowerShell / CMD、macOS 与 Linux 中运行。`python` 是从 `.cursor/profiles/setup.json` 解析出的解释器的占位符：运行前先读这个短文件，取与当前平台（`windows` / `macos` / `linux`）匹配段里的 `python` 字段，回退到 `common` 段（展开开头的 `~`）；只有两者都为空（或文件缺失）时，才回退到你 `PATH` 上的 `python` / `python3`。脚本会从同一个 `setup.json` 自动解析 `npx`，因此命令中无需指定 Node 路径。

```bash
python .cursor/skills/md-to-pdf/scripts/export_pdf.py --md "<.md 的绝对或相对路径>"
```

默认在源 `.md` 的同目录下输出同名 `.pdf`，A4 横向。常用选项：

| 选项 | 作用 |
| ------------------------ | -------------------------------- |
| `--out <PDF path>` | 指定输出路径（默认：与源 md 同名、同目录） |
| `--orientation portrait` | 纵向排版（默认是 `landscape`，对宽表格更友好；设计图多为高长手机截图的 PRD 推荐纵向——图片更大且不易跨页断开） |
| `--allow-missing-images` | 忽略缺失的本地图片并继续（默认缺图阻断；否则 PDF 会缺图） |
| `--keep-assets` | 保留渲染出的 mermaid PNG 附属目录（默认转换后清理） |
| `--check-env` | 只检查 `npx` 是否可用，然后退出 |

- **mermaid**：正文中的 ` ```mermaid ` 块由 `mmdc` 渲染成高分辨率 PNG 并内联，支持全部图类型（flowchart / sequenceDiagram / gantt 等）；渲染失败的图降级为代码块（保留源码，不静默丢弃）并计入 `mermaid_pending`。
- **本地图片**：`![alt](相对/绝对路径)` 中的本地图片会被读取并 base64 内联；`http/https` 网络图片与已内联的 `data:` 图片保持原样。路径失效的本地图片计入 `images_missing` 并默认阻断。
- **宽表格 / 中文**：注入中文字体栈（PingFang / Microsoft YaHei / Source Han Sans 等；由 Chromium 挑选一个可用的）并打印背景；宽表格默认横向排版，过宽单元格按词换行。
- **图片高度**：图片按比例缩放到单个可打印页高（纵向约 250mm，横向约 165mm），使每张高长设计图能放进一页、不被跨页切断；高长手机设计图较多时，优先用 `--orientation portrait` —— 横向可用高度更小，高图更容易跨页断开。

### 步骤 5：报告 PDF 路径

转换成功后，务必把产出 PDF 的**绝对路径**告知用户（脚本返回的 `pdf` 字段），便于直接打开、归档或分享 —— 不要只说「转换完成」而不给路径。若使用了 `--out`，就报告该路径；否则报告源 `.md` 旁边的同名、同目录路径。

## 强制规则

| 规则 | 说明 |
| ---- | ---- |
| 不改源文件 | 只读源 `.md`；转换在临时副本上进行，绝不回写或修改源文件及其图片 |
| 缺图即停 | 本地图片路径失效时默认阻断，不会静默产出不完整的 PDF；要忽略它，必须显式加 `--allow-missing-images` |
| 图必须真正渲染 | mermaid 一律经 `mmdc` 渲染成真实图片，不得伪装成代码块文本；`mermaid_pending` 非空即视为不达标 |
| 单一依赖 | PDF 输出与图渲染共用一套 Node 运行时，无需额外的 Python / 系统级依赖。优先使用 `runtime/tools/` 下的离线包（mermaid-cli / md-to-pdf / chromium）—— 完全离线；缺失时回退到 `npx -y`，那需要 Node.js + 网络。不要自行另造一条路径。 |
| 敏感信息 | 若待转换的 `.md` 含真实密钥、内部域名、会员 ID 等，先经 sensitive-data-guard 步骤处理，再决定是否导出 |
| 报告 PDF 路径 | 导出成功后必须把产出 PDF 的绝对路径报告给用户；只说「完成」而不给路径不达标 |

## 质量门禁

| 门禁 | 通过标准 | 不通过时的处理 |
| ---- | ---------------------------------- | ----------------------------------------------------------------------------------------- |
| 导出成功 | 退出码 0 且 `ok=true`，返回 `pdf` 路径，文件可打开 | 读 `log` 定位 md-to-pdf 的报错，修复后重跑 |
| 图完整 | `mermaid_pending` 为空 | 按图编号定位：离线工具链缺失且 `npx` 不可用 -> 安装 AI-SDLC 运行时（离线 `runtime/tools/`）或 Node.js；只有 `npx -y` 兜底才需联网下载 mermaid-cli 与 Chromium（网络受限 -> 预热缓存或使用离线包）；源码语法错误 -> 修 mermaid 后重跑 |
| 图片完整 | `images_missing` 为空 | 按记录定位：修正相对路径或补上文件；要忽略则加 `--allow-missing-images` |
| 排版可读 | 中文正常渲染，宽表格不溢出，mermaid 图清晰完整，单张设计图不被跨页切断 | 宽表格溢出 -> 保持默认横向或改 `--orientation`；高长设计图被跨页切断 -> 用 `--orientation portrait`；大图被推到下一页顶部 -> 属正常分页，不影响内容完整性 |

## 3. 相关

- 上游：prd-authoring、tech-solution-prd / tech-solution-spike / tech-solution-detail（产出本地 `.md`）
- 协作：发布步骤（把同一份 `.md` 发布到 Confluence，与本 Skill 共用 mmdc 渲染方式）
- 脚本：scripts/export_pdf.py
