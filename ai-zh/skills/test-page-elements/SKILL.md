---
name: test-page-elements
description: 在用户连接 iOS 真机并把 App 停在某个页面后，attach 到当前前台 App，自动分析页面结构，按定位器优先级把该页面所有可交互元素整理成元组定位器，并作为类属性放在 tests/mobile/ios/pages/ 下对应 Page Object 类（继承 BasePages）的顶部（优先合并进已有/语义匹配的 Class；确实没有匹配时才新建页面文件承载该页面元素）。当用户说采集当前页面元素 / 把这个页面的元素加进 Page Object / dump the page object 时使用。也配合 test-debug-script 调试使用：检测当前页面的元素定位器是否已变更或不合理（与现有 Page Object 比对），并在用户二次确认后对相应 Page Object 定位器做定点替换/更新。
---

# Skill：真机当前页面 -> Page Object 元素（加入 tests/mobile/ios/pages/）

用户连接 iOS 真机并把 App 停在**待采集页面**；本 Skill attach 到当前前台 App，dump 当前 page source，自动分析元素结构，按定位器优先级为每个元素挑一个稳定定位器，最后整理成**类属性元组定位器**，放到 `tests/mobile/ios/pages/` 下对应 Page Object 类（继承 `BasePages`）的**顶部**（**优先合并进已有/语义匹配的 Class**；确实没有匹配时才**新建页面文件**承载该页面元素）。

> **元素定位器的唯一数据源是 `tests/mobile/ios/pages/` 下的 Page Object**：采集结果直接落为对应类的元组定位器（置于该 Class 顶部，优先合并进已有页面，无匹配时新建页面），供 `test-case-authoring` 内联、`test-case-to-script` 复用。

交付物是「页面元素定位器」，供后续写伪代码 / step / Page Object 方法时直接引用。

> ⛔ **Confluence 内容语言约束（硬性，不可跳过）**：在为 [page_doc 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4280157634) 生产/更新任何内容时（页面标题、页面概览、章节标题、表头、描述文字、Page Map & Inventory 导航文档的清单/关系图等），**正文必须用英文**。唯一例外：从真机 App dump 出来的**元素原始取值**（`name` / `label` / `value` 等，控件上实际显示的字符串，可能含中文）**原样保留、不翻译** - 它们是真实定位器/屏幕文案，翻译会破坏定位。即页面「骨架/描述用英文，采集到的控件原始文案原样保留」。

## 前置（必须先确认）

1. iOS 真机已连接、已解锁唤醒，App **停在待采集页面**。
2. RemoteXPC 隧道 + Appium Server 已启动（见 `README.md` 的「Run」/「iOS 真机测试」）。
3. 依赖已安装（`appium`、`Appium-Python-Client`，见 `requirements.txt`）。
4. `config/env/.env.ios.lle` 已配置（`DEVICE_ID` / `BUNDLE_ID` 等）。

> 本 Skill **不重启也不切换 App**：采集使用 `noReset` 且不带 `bundleId`，直接 attach 到当前前台，所以采到的就是用户眼前这个页面。

## 两种使用场景

- **场景 A - 采集（默认）**：用户主动说「采集当前页面元素 / 把这个页面加进 Page Object」，**或被 `test-case-authoring` 的「缺失元素采集门禁」调用**（authoring 搜索现有 Page Object 发现某页面/控件缺定位器，用户在对话框里选了「现在采集」），**或被 `test-debug-script` 的「缺失元素自动采集分支」调用**（两种情况：(1) authoring 阶段用户选了「调试阶段再采」的占位页面；(2) 运行时发现 authoring 标了 ready 其实是空标 - 真机走到该页面报 NoSuchElement/等不到，而 page_doc 与 Page Object 里都没有该页面/控件的真实定位器 - 经对话框确认后采集），都是把整页元素新增/更新进对应 Page Object。见下文「工作流」。采集完成后：若是 authoring 阶段调用 -> 回到 `test-case-authoring` 用新定位器回填 `<to be confirmed>`；若是调试阶段调用 -> 回到 `test-debug-script` 替换占位/`NotImplementedError`/接上调用链并请用户重跑。
- **场景 B - 调试联动核验**：配合 `test-debug-script` 调试时，检测当前真机页面的元素定位器与现有 Page Object 是否不一致（已变更 / 失效 / 不合理），列出差异 -> 用户二次确认 -> **只替换确认过的条目**。见下文「场景 B：调试联动核验」。

## 工作流（场景 A - 采集）

```
- [ ] 1. 先与用户确认：App 已停在目标页面，隧道 + Appium 已启动，.env.ios.lle 已就绪
- [ ] 2. 明确（或请用户告知）该页面对应哪个 Page Object 类（例如 login -> login_page.py 中的 LoginPage）；优先合并进已有/语义匹配的 Class，确实没有匹配时才新建页面文件承载该页面。⛔ 需要新建页面文件时，必须先主动与用户确认文件名/类名（给出建议默认值 + 备选，由用户定了再建），不要自己命名
- [ ] 3. **只运行一次**固定采集脚本 `python .cursor/skills/test-page-elements/script/collect_page.py`（attach 到当前前台，**不要持久化任何 png 截图或 xml 文件**）读取当前 page source；基于它提取该页面全部关键可交互元素，供下一步分别写入 Page Object 和 page_doc 文档。⛔ **严禁临时写采集脚本 / 建多个 Appium session / 冷启动切页面 / 反复 dump 验证猜测** - 见下文「采集与落地」中的采集会话硬约束；这是采集变慢的第一大原因
- [ ] 4. 分析元素结构，按定位器优先级为每个可交互/有语义的控件挑一个稳定定位器
- [ ] 5. 整理成类属性元组定位器，合并/更新到对应 Class 顶部（优先合并进已有/合适的 Class；无匹配时新建页面文件，class Xxx(BasePages)）；并按 README 规范创建/更新 page_doc 元素文档（**四个章节全部必填：Page Overview / Keywords / Page Relationships / Key Interactive Elements - 不要只写元素表；Keywords 必须包含中文 App 标题/英文页面名/slug/业务域同义词/标志性元素名以便搜索命中；Page Relationships 只记录直接父子跳转，无关联则整节省略**）+ 在「Page Map & Inventory」导航文档中登记该页面（新增/更新清单行 + 关系图节点/边）
- [ ] 6. 向用户汇总：识别了多少个元素、关键定位器有哪些；对使用 xpath 兜底 / 共用定位器的元素提示复核
```
## 采集与落地

> ⛔ ⛔ **采集会话硬约束（不可跳过；违反即错；这是采集变慢的第一大原因）**：采集**只有一步** - 在仓库根目录激活 `.venv` 后，**有且只有一次运行固定脚本 `python .cursor/skills/test-page-elements/script/collect_page.py`**，把它单次 dump 的 `page_source` 作为采集结果，直接基于它分析/落地。以下行为严禁（每一项都会带来每次 20-40 秒的 WDA 重新 attach 开销，是实测的采集变慢根因）：
> - ❌ **不要临时写任何采集/探测脚本**（例如用 `cat > ... <<PY` 现写现跑的 `/tmp/dump_*.py`、`/tmp/state.py`、`/tmp/relaunch.py`）。需要的能力固定脚本已覆盖；如果缺能力，**改固定脚本本身**，不要另起一个。
> - ❌ **不要在一次采集中创建多个 Appium session**（多个 `webdriver.Remote(...)` + `driver.quit()`）。每个 session 都要重新 attach WDA；几个就是几分钟。全程只允许固定脚本内部的那一个 session。
> - ❌ **不要冷启动 / 切换 App / 轮询等待**（`terminate_app` / `activate_app` / `activate` + `time.sleep(...)` 轮询页面）。本 Skill 采集的前提是「用户已把 App 停在目标页面」；固定脚本是纯 `noReset` attach 当前前台、不切页面；需要重启或翻页，请**用户**在采集前手动完成。
> - ❌ **不要为了「看某几个控件在不在」反复 dump。** 一次 dump 的 `page_source` 已包含整页内容；要筛元素，就在**已经拿到的文本里**分析，不要重连真机去验证猜测。
>
> 如果固定脚本确实缺某项能力（例如需要多输出一个字段），**先改脚本、过一遍评审、再复用**，而不是在采集流程里现写一次性脚本 - 固定脚本是本 Skill 唯一的采集入口。

- 采集会话：**直接运行固定采集脚本 `.cursor/skills/test-page-elements/script/collect_page.py`**（attach 到当前前台 App，`noReset`，不切页面，dump 当前页面的 `page_source`；连接配置自动复用项目的 `config/env/.env.ios.<ENV>`，与 `conftest.py` 一致）。**不再每次临时写脚本。** 用法（仓库根目录、激活 `.venv` 后）：`python .cursor/skills/test-page-elements/script/collect_page.py`（默认打印到 stdout；加 `--out /tmp/xxx.txt` 可临时写文件，读完自行删除）。**不要持久化任何 png 截图或 xml 文件。**
- 落地目标（两个，都必须做）：
  1. **Page Object（给自动化脚本用）**：`tests/mobile/ios/pages/` 下对应的 Page Object 类，把新元素**作为类属性元组定位器合并到该 Class 顶部**；**优先合并进已有/语义匹配的 Class**（例如 `login_page.py` 中的 `LoginPage`），确实没有匹配时**才新建页面文件**承载该页面元素（类继承 `BasePages`）。⛔ **新建页面文件前必须主动与用户确认文件名/类名**：给出建议默认值（贴合现有命名风格，例如 `property_list_page.py` -> `PropertyListPage`）+ 几个备选，由用户定了再建，绝不自己命名就落地。
  2. **Confluence 页面元素文档（给用例设计/人工参考用）**：把该页面全部关键可交互元素**严格按 [README 规范](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4261314561/iOS+Page+Elements+Documentation+Specification+README) 整理成文档，并用 `Atlassian-MCP-Server` 的 Confluence 工具在 [page_doc 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4280157634)（folderId `4280157634`、`spaceId 4005003910`、`cloudId 627b9bb1-1899-4ff6-bc6e-066cf136a066`）中创建/更新对应文档**（自包含、无图片、不嵌 xml；创建/移动时把 `parentId` 设为 `4280157634`）。若同名页面的文档已存在，就地更新其内容。⚠️ **写 Confluence 前必须读一遍该 README 页面并逐条对齐其规范**，重点关注：
     - **⭐ 一律用 `contentFormat: html` 创建/更新（一次成型，不走 markdown）**：`createConfluencePage` / `updateConfluencePage` 一律传 `contentFormat: "html"`，body 用 HTML 片段（`<h2>`/`<table><thead><tr><th>...`/`<div data-type="panel-note">...</div>` 等，必要时先用 `getContentFormatGuide` 对齐宏语法）。**不要用 markdown** - 已踩过两个坑：(1) 向 `createConfluencePage` 传 markdown 会把整个 body 存成一个 `<p>`（表格/标题不渲染，需要二次重排）；(2) 若页面含 panel/smart-link 等宏，整体 markdown 替换会抛 **422（data loss）**。HTML 建页能一次渲染出 note panel + 表格。
     - **标题** = `iOS Page Elements - <Page Name> (<slug>)`（英文，`<Page Name>` 用英文页面名，例如 `iOS Page Elements - Home (home_page)`；与 README 及所有现有 page_doc 文档对齐，**不要中文标题**）；
     - **固定四章结构**（与 README §3 对齐）：(1) Page Overview（一句话用途 + meta 表：slug / 登录态（如适用）/ 采集来源 / 元素数）；(2) Keywords（逗号分隔的搜索词/别名：中文 App 标题、英文页面名、slug、业务域及同义词、标志性元素 `name`，便于 AI 搜索命中）；(3) Page Relationships（只记录**直接**跳转：`Reached from` 父页面/入口页 + `Navigates to` 子页面/目标页，各带该页面文档链接；**该页面与任何页面都没有直接关系时，整节省略，不要留空标题**）；(4) Key Interactive Elements，一张**逐行完整**的表，**列固定且顺序固定**：`Type | name (locator) | label | value | coordinates(x,y,w,h) | visible`；Tab bar 等公共元素合并进这张主表，不要另起一节；
     - **`label`/`value` 与 `name` 重复时留空**；元素数写成纯数字；`visible` 据实记录（yes/no）。
     - **⭐ 登录态拆分（同一页面登录前后元素不同）**：部分页面在**登录前（游客、未登录）与登录后（已登录会员）**渲染的元素不同（例如首页登录前有「加入/登录」横幅，登录后被会员信息替换）。这类页面**拆成两份独立文档分别记录**，各自自包含：登录前 slug 加后缀 `_logged_out`，标题 `iOS Page Elements - <Page Name> (Logged Out) (<slug>_logged_out)`；登录后 slug 加 `_logged_in`，标题 `iOS Page Elements - <Page Name> (Logged In) (<slug>_logged_in)`。在文档顶部用 note 标注登录态，并在概览 meta 表中加一行 `Login state`。**登录态不影响元素的页面**仍用单份文档、slug 不加后缀。先为当前采集到的那个状态创建/更新文档，另一个状态等后续采集到再建。
  3. **⭐ Page Map & Inventory 导航文档登记（每采新页面必做，不可漏）**：每次采集**新页面**时，除创建上面的元素文档外，**必须在 [iOS Page Map & Inventory 导航文档](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) 中**：(1) 在「3. Page Inventory」表中新增一行（`slug / Page name / Login state / Element count / Reached from / Document link`）；(2) 在「2. Page Relationship Map」的 2.1 缩进大纲**和** 2.2 父子表中都加入该页面（挂到它的入口页下，并在关系表中记录 Reached from / Navigates to）。如果该页面已在清单中，就**更新其元素数**并按需修正关系。**登录态拆分的页面**在清单中**各占一行**（登录前/登录后各一行）。⚠️ 该导航页含 panel 宏，**用 `contentFormat: html` 更新**（markdown 会抛 422 并丢数据），追加时保留已有宏与已有行/表。README 模板页**不再承载页面清单**，只放结构规范，所以无需在 README 登记。
     - **⭐ 更新大页面/导航页优先用「增量编辑」而不是整页替换（这是实测的发布变慢第一大原因）**：对 Page Map 这种**又大又含 panel 宏**的页面，用 `updateConfluencePage` 整页重发 HTML body 会把工具调用参数撑爆 -> 极慢甚至卡死/超时（实测曾卡约 8 分钟）。改用**细粒度编辑**（例如 `updateConfluenceContent` 的局部编辑能力：只提交「在某行后插一行 / 给某张表追加一行 / 在某处追加一段」的最小改动），payload 极小，一次 dry-run + 一次写入即成。只有整页确实需要重排时才整页替换。

> **边界**：本 Skill 的职责是把元素**作为类属性定位器合并/更新进目标 Page Object 的对应 Class（Class 顶部）** - 优先合并进已有 Class（例如 `LoginPage`），无匹配时新建页面文件，这是允许的操作。被保护的是**与本次采集无关的项目历史文件**（`conftest.py`、`pytest.ini`、`features/debug.py`、Android 侧等）- 不要动它们。采集一律走固定脚本 `.cursor/skills/test-page-elements/script/collect_page.py`（随 Skill 一起分发、可复用，不需要每次重写）。风格与现有 iOS 母版（`login_page.py`/`account_page.py` 等，参考 Android 框架）对齐。

```python
from appium.webdriver.common.appiumby import AppiumBy
from .base_pages import BasePages


class LoginPage(BasePages):
    USER_ID_INPUT = (
        AppiumBy.IOS_CLASS_CHAIN,
        '**/XCUIElementTypeTextField[`name == "emailField"`]',
    )
    LOGIN_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "signInButton")
```

- 定位器命名用大写下划线 + 业务语义（`LOGIN_BUTTON` / `USER_ID_INPUT`），与现有 `login_page.py` / `account_page.py` 风格一致。
- 操作方法优先复用 `BasePages`（`click/input_text/wait_until_*/is_element_displayed/switch_to_tab`），不要重复造等待/点击的轮子。

## 定位器优先级（与 .cursor/profiles/test_script_memory.yaml 对齐）

`ACCESSIBILITY_ID` > `IOS_PREDICATE` > `IOS_CLASS_CHAIN` > `XPATH`（兜底）。

- 自动跳过明显是 hash / 动态生成的 `name`（RULE_002），避免选到易变属性。
- 只采集**可交互 / 有语义**的控件（按钮、输入框、cell、静态文本、tab 等），过滤空容器。
- 定位器与语义必须先对照真机 dump 的坐标/层级核验过再用（RULE_007 / RULE_009），命名要反映控件的真实功能。

## 合并约定（不要整体覆盖同一个 Page Object + 每个控件只留一份） ⭐

同一页面在**不同状态**下采到的元素（例如账户页常态 vs.「退出登录确认」对话框状态）**都要保留**，
但**每个控件只留一份**（不要因为它的 value/文案每次刷新都变就存多份）：

- **去重依据 = 稳定控件身份**：`AppiumBy type + 定位器字符串`。忽略 `label`/`value` 这类随数据刷新变化的动态内容 - 取值在运行时通过稳定定位器获取，**不要把动态值写进定位器/常量**。
- 稳定身份相同 -> 同一个控件 -> 覆盖更新（复用旧属性名）；之前没有的 -> 作为新类属性追加。
- 旧类中已有、本次没采到的控件 -> **保留**（不要丢，累积不同状态）。
- **共用定位器控件的例外**：当多个语义不同的控件共用一个定位器时，仅凭稳定身份无法区分；标注 `# ambiguous: shares a locator with X, needs a more precise locator added by a human`，保留区分，避免丢控件，并提示人工用 Appium Inspector 补一个精确定位器。
- ⚠️ 不要因为属性名不同就把同一个控件堆多份；落地前先按稳定身份去重。

## 场景 B：调试联动核验（配合 `test-debug-script`） 🔁

当用户用 `test-debug-script` 调试、怀疑某页面的定位器**已变更 / 失效 / 不合理**（例如 NoSuchElement、点错控件、定位到了易变属性）时，`test-debug-script` 可以指回本 Skill 做一次定点的「真机现状 vs 现有 Page Object」**核验与更新**。核心原则：**不整体覆盖、不自行改动，只在用户二次确认后对差异项做定点替换。**

### 触发时机

- `test-debug-script` 做了单步 dump（RULE_009）后发现：某步骤用的定位器在真机 page source 中**找不到 / 匹配 0 个 / 匹配多个 / 指向错误控件**。
- 用户在调试中说「这个元素的定位器好像不对 / 页面改版了 / 帮我核验一下这个页面的定位器」。

### 工作流（场景 B - 核验/更新）

```
- [ ] 1. 确认真机停在「调试失败的那个页面」，环境与前置一致（隧道 + Appium + .env.ios.lle）
- [ ] 2. 定位该页面对应的 Page Object（tests/mobile/ios/pages/<page>_page.py 及类名）以及本次调试涉及的定位器
- [ ] 3. **只运行一次**固定采集脚本 `python .cursor/skills/test-page-elements/script/collect_page.py` 读取当前 page source（attach 到当前前台，**不要持久化 png/xml**；⛔ 同样不要临时写脚本/建多个 session/冷启动切页面，见「采集会话硬约束」），并读取现有 Page Object 的元组定位器
- [ ] 4. 逐条比对「现有定位器」vs「真机现状」，每条判定为：✅ 一致 / ⚠️ 失效（匹配 0 个）/ ⚠️ 不精确（匹配多个）/ ⚠️ 语义错误（指向错误控件，RULE_007）/ ⚠️ 易变（含 hash 动态属性，RULE_002）
- [ ] 5. 对每个有问题的定位器，按定位器优先级给出「建议的新定位器」（accessibility_id > ios_predicate > ios_class_chain > xpath 兜底）
- [ ] 6. ⛔ 输出差异清单并做二次确认（见下），逐条列出「属性名 | 旧定位器 | 真机现状 | 建议的新定位器 | 问题类型」
- [ ] 7. 用户确认后：只替换确认过的条目（复用旧属性名，保持稳定身份去重规则）；未确认的条目不动
- [ ] 8. 回写后向用户汇总改了哪些条目；提示回到 test-debug-script 重跑验证
```

### ⛔ 二次确认门禁（不可跳过，本场景的核心约束）

发现差异后**必须停下来**，把差异原样列给用户，并**逐条**等待确认；未确认的条目**绝不改动**：

> 我把真机页面 `<page>` 与现有 `tests/mobile/ios/pages/<page>_page.py` 做了比对，发现以下定位器与真机现状不一致：
>
> | 属性 | 旧定位器 | 真机现状 | 建议的新定位器 | 问题类型 |
> |--------|-----------|---------|---------------|---------|
> | `LOGIN_BUTTON` | `(ACCESSIBILITY_ID, "signInBtn")` | 匹配 0 个 | `(ACCESSIBILITY_ID, "signInButton")` | 失效 |
>
> 你确认替换哪些？回复「确认替换 <属性，或全部>」我就更新；未确认的条目保持原样。

- **只替换用户确认的条目**，逐条来；用户可以要求改建议值 / 只改其中一部分 / 全部保留。
- 替换时**复用旧属性名**（按稳定身份对同一控件覆盖更新，遵循本文件的「合并约定」），不要新增重复条目，不要删除本次不涉及的其他定位器。
- 如果真机现状显示某控件在改版后确实被移除/消失了，**不要自行删除**；标注出来并提示用户确认后再处理。
- 更新后提示用户：回到 `test-debug-script`，用 `.venv/bin/python -m pytest tests/mobile/ios/plan/debug.py -v --app-platform ios` 重跑验证；如果这个差异反映的是某种通用规律，由 `test-debug-script` 走经验提炼流程回写 `.cursor/profiles/test_script_memory.yaml`。

## ⛔ 汇总门禁

采集完成后，向用户汇总结果并停下来，请用户确认落地位置是否合适、使用 xpath 兜底的条目是否需要复核：

> 我已 attach 到当前前台 App 并采集了页面 `<page>`，识别出 N 个元素：
> (1) 已作为类属性定位器合并/写入 `tests/mobile/ios/pages/` 下对应类 `<Xxx>Page(BasePages)` 的顶部（合并进已有页面或新建页面文件）；
> (2) 已按 README 规范在 Confluence page_doc 文件夹创建/更新该页面的 `iOS Page Elements - <Page Name> (<slug>)` 文档（英文标题、自包含、无图片/xml、固定四章结构：Page Overview / Keywords / Page Relationships / Key Interactive Elements，列固定，重复取值留空）；
> (3) 已在 [iOS Page Map & Inventory 导航文档](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) 中登记该页面（Inventory 表新增/更新行 + 2.1 大纲 + 2.2 关系表）。
> 建议用 Appium Inspector 复核使用了 xpath 兜底 / 共用定位器的元素。
> - 如果是被 `test-case-authoring` 的缺失元素门禁调用：若还有其他缺口页面，**把 App 切到下一个页面**继续；缺口全部采完后我回到 `test-case-authoring` 用新定位器回填 `<to be confirmed>`、刷新缺口清单并继续。
> - 如果你是独立采集：是否继续采集下一个页面？



