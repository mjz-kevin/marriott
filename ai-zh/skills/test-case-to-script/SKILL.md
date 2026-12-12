---
name: test-case-to-script
description: 把伪代码落地为可执行的 pytest + pytest-bdd + Appium（iOS）测试代码（`test-case-to-script`）。支持「implement a feature（实现某个 feature）」入口：在 tests/mobile/ios/pre_code/<feature>.md 中找到对应伪代码，产出按「页面」拆分的 step 定义到 tests/mobile/ios/steps/<page>_steps.py（与 Page Object 一一对应，绝不按 Jira Key 一个文件一份），由 feature 通过 BDD 跨页面组合这些通用 step，并在 steps/__init__.py 中导出。生成后必须由用户在真机上调试，调试通过后才保存用例。当用户已有伪代码，或要求 implement a feature（实现某个 feature）并希望拿到可运行脚本时使用。
---

# test-case-to-script：伪代码 -> 可执行的 pytest+Appium 代码

把伪代码落地为可运行的 iOS 自动化脚本。**关键约束：生成后必须由用户调试，调试通过后才保存用例。**

## 触发入口

进入本 Skill 有两种方式：

1. **直接给出伪代码**：用户已粘贴/写好伪代码，直接落地。
2. **「implement a feature（实现某个 feature）」指令**：用户说「实现 `CNAPP-611` feature / 把 `<JIRA_KEY>` 落地成代码」。此时**先在 `tests/mobile/ios/pre_code/<JIRA_KEY>.md` 中找到对应伪代码**（同名匹配，例如「实现 CNAPP-611」-> `tests/mobile/ios/pre_code/CNAPP-611.md`），读取场景头、编号步骤明细与行内定位器片段，**信息足够之后**再生成代码；元素细节不足时回到 `tests/mobile/ios/pages/` 查。**如果在 `pre_code/` 中找不到对应伪代码，不要编造** - 提示用户先走 `test-case-authoring`（从 Jira MCP 拉取用例生成伪代码）。

> **检查页面元素知识库时的搜索顺序（始终「先导航页 -> 再具体页面」）**：当伪代码/Page Object 中的元素信息不足，需要到 Confluence 页面元素知识库核对某个页面的控件事实时，**必须先用 `Atlassian-MCP-Server` 的 `getConfluencePage` 读取 [iOS Page Map & Inventory 导航文档](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316)（pageId `4280157316`）** - 它是知识库入口：第 2 节页面关系图 + 第 3 节页面清单（slug / 页面名 / 登录态 / 元素数 / 文档链接）。先在导航页中定位需要的页面及其文档链接，**再点进 [page_doc 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4280157634/page_doc) 下对应的 `iOS Page Elements - <Page Name> (<slug>)` 文档查看具体元素表**。⛔ 元素定位器落地仍以 `tests/mobile/ios/pages/` 下的 Page Object 为唯一数据源；知识库文档只用于事实核对 / 补缺参考；若导航文档中缺该页面，指回 `test-case-authoring` 的缺失元素采集门禁。

## 与 `test-case-authoring` 的交接契约（最重要的关联逻辑，必须遵守）

本 Skill 的输入是 `test-case-authoring` 的**两份产物**：`pre_code/<JIRA_KEY>.md`（含场景头、编号步骤明细、行内定位器，以及结尾的**「页面与元素定位器缺口清单」**）和 `features/<JIRA_KEY>.feature`。**落地 step 时以缺口清单的分级作为执行契约**，逐步判断是「真实现」还是「占位」：

- **ready（清单中点名了可复用的 Page Object + 可用元素/方法）**：**必须真正接上 Page Object 实现** - 调用清单中点名的现有方法/定位器（例如 `view_rooms()`、`fill_guest_info()`、`GUEST_INFO_TITLE`，可选字段 `CITY_INPUT`/`STREET_ADDRESS1_INPUT`），把该 feature 步骤变成可运行的真实调用链。**严禁对「ready」的步骤仍写 `NotImplementedError` 占位**（那会丢掉 authoring 已准备好的结果，让静态收集「看起来通过」而实际什么都没实现）。
- **partially missing / 待真机复核（页面已建，少数用于动态断言的展示/稳定标识定位器待复核）**：**接上已有定位器做真实调用**，但对「待复核」的定位器采用**温和降级** - 先用已有定位器跑，断言用归一化后的「互相包含」而不是严格相等（RULE_008），并在 step docstring 中用 `⚠️ ... pending real-device re-check` 明确标注并指向 `test-page-elements`；**不要整体 `NotImplementedError`**。
- **fully missing（整页没有匹配的现有页面 / 关键交互定位器完全缺失）**：正常情况下这类缺口应已在 `test-case-authoring` 的「⛔ 缺失元素采集门禁」里由 `test-page-elements` 采集补齐；**如果到本阶段仍发现 fully missing（说明用户选了「跳过占位」或 authoring 阶段漏采），先提示用户「这些步骤仍缺元素，建议回到 `test-case-authoring` 的缺失元素采集门禁连真机补齐」**，只有用户坚持继续时才写 `NotImplementedError`（或最小占位），并明确告诉用户「哪个步骤缺什么、必须先经 `test-page-elements` 补齐」；**不要凭空编造定位器**。

> 一句话：**「ready」必须真实现，「partially missing」真实现 + 温和降级 + 标注，只有「fully missing」才占位。** 落地前通读 `pre_code/<JIRA_KEY>.md` 里的整份缺口清单，逐步骤与清单对齐后再动手；如果实现过程中发现标了「ready」的方法/定位器其实不存在，回到 Page Object 核对，不要直接降级成占位。

## 输出落地约定（必须遵守）

- **step 定义按「页面」拆分（核心约定，必须遵守）**：**不要按 Jira Key 建一个 `<jira_key>_steps.py`**；而是**与 Page Object 一一对应、按页面**落到 `tests/mobile/ios/steps/<page>_steps.py`（例如酒店详情页 -> `property_detail_steps.py`，房价列表页 -> `room_list_steps.py`，review booking 页 -> `review_booking_steps.py`，guest info 页 -> `guest_info_steps.py`；首页 -> `home_steps.py`，酒店列表 -> `property_list_steps.py`，与现有 `home_steps.py`/`property_list_steps.py`/`landing_steps.py` 风格完全一致）。**每个 step 归属于它真正操作/断言的那个页面**，该文件只 `import` 该页面的 Page Object。**由 feature 通过 BDD 跨页面组合散落在各页面文件中的通用 step** - 同一个页面 step 可被多个 feature 复用，不绑定任何单个 Jira Key。**每个 `<page>_steps.py` 结尾保留一个继承 `BaseSteps` 的 `XxxSteps` 类**（与现有文件一致）。
- **Jira 可追溯**：在 feature 文件头保留 `# jira: <JIRA_KEY> | <url>` 注释作为该用例的可追溯标识；**step 文件不再写 `# jira:` 文件头，也不写 `scenarios(...)`** - step 是按页面复用的通用资产，feature 通过 `plan/debug.py` 逐条注册。
- **导出**：新建任何 `<page>_steps.py` 后，在 `steps/__init__.py` 追加 `from .<page>_steps import *`（复用已有页面文件时无需重复追加）。
- Page Object / 页面元素：放在 `tests/mobile/ios/pages/` 下，与其他页面一样，作为**对应脚本 Class 的类属性元组定位器，置于该 Class 顶部**（与现有 `login_page.py`/`account_page.py` 风格一致）。**优先复用已有页面中语义匹配的 Class**（login_page/home_page/account_page/landing_page 等）；只有确实没有匹配的现有页面时，**才可以新建页面文件**承载该页面元素（不要按 Jira Key 一页一文件）。**`<page>_steps.py` 与 `<page>.py`（Page Object）应保持一一对应的页面语义关系。** 类继承 `base_pages.BasePages`，复用 `self.click/input_text/wait_until_*/is_element_displayed/switch_to_tab`。
- 如果 feature 还不存在或需要更新，写入/更新到 `tests/mobile/ios/features/<JIRA_KEY>.feature`（默认平铺；用例变多后为 `features/<domain>/<JIRA_KEY>.feature`）。
- **feature 注册**：在 `tests/mobile/ios/plan/debug.py` 中追加一行 `scenarios(feature_dir.joinpath("<JIRA_KEY>.feature").as_posix())`（与 Android `plan/debug.py` 对齐）。

> **本 Skill 是这些 step/Page Object/feature 的唯一生产入口（硬约束）**：`tests/mobile/ios/steps/<page>_steps.py`、对应的 Page Object、`<JIRA_KEY>.feature` **只能由本 `test-case-to-script` 流程生产/更新**，并且**必须先有对应伪代码（`pre_code/<JIRA_KEY>.md`）才动手** - 不要绕过本流程、或在没有伪代码时手写/编造这些文件。如果还没有伪代码，先走 `test-case-authoring` 再回来。

> **只保护「项目已有的历史文件」（硬约束）**：不要修改**当前项目中已存在的历史文件** - 不要动 `tests/mobile/ios/features/debug.py`、`tests/pytest.ini`、Android 侧的任何文件，以及现有的 iOS `conftest.py`/`pages`/`steps` 等。**本流程新建的文件以及后续新增的文件可以自由修改/追加**（例如在新增的 `tests/mobile/ios/plan/debug.py` 中追加 `scenarios(...)`，更新本次新写的 feature/steps/Page Object）。运行入口统一走**新增的** `tests/mobile/ios/plan/debug.py`；新文件优先贴合现有 iOS 母版样式（参考 Android 框架）。

## 流水线位置

主线最后一段：Jira 用例 -> 伪代码（`test-case-authoring`）-> **伪代码 -> pytest+appium 代码** -> 调试（`test-debug-script`）。

## 项目结构约定（当前框架事实）

- `tests/mobile/ios/features/*.feature`：Gherkin 场景（英文关键字 + 中文步骤）；**通过新增的 `tests/mobile/ios/plan/debug.py` 注册**（逐条 `scenarios(...)`，与 Android `plan/debug.py` 对齐），**不修改**现有的 `features/debug.py`
- `tests/mobile/ios/steps/<page>_steps.py`：**按页面拆分**的 `@given/@when/@then` 绑定（与 Page Object 一一对应，例如 `property_detail_steps.py`/`room_list_steps.py`/`review_booking_steps.py`/`guest_info_steps.py`，与现有 `home_steps.py`/`property_list_steps.py`/`landing_steps.py` 对齐）；**不是按 Jira Key 一文件一份**；由 feature 通过 BDD 跨页面组合这些通用 step。`(driver, ...)` 直接取 conftest 的 `driver` fixture 并调用该页面的 Page Object；通过 `steps/__init__.py` 里的 `from .<page>_steps import *` 导出。每个文件结尾保留一个继承本目录 `base_steps.BaseSteps` 的 `XxxSteps` 类（注意：iOS `conftest.py` 用 `tests.mobile.android.steps.base_steps.BaseSteps` 截图，这是现有风格 - 不要改）
- `tests/mobile/ios/pages/`：Page Object 继承 `base_pages.BasePages`，页面元素作为**对应 Class 顶部的类属性元组定位器**（与现有页面一致）；优先合并进已有/语义匹配的 Class，确实没有匹配时才新建页面文件
- 连接/账号：`config/env/.env.ios.lle` + `tests/mobile/ios/conftest.py`（提供 `driver` fixture、失败自动截图、按 marker 登录）；**不要用 `config.py`，不要自己构建 capabilities/session**
- marker：**只用 `tests/pytest.ini` 中已注册的**（`@GuestUser`/`@MemberUser`/`@PlatinumUser`/`@resetAPP`/`@mockAPI` 等），**不要写 `@ios`**（未注册会告警）

## 工作流（必须按顺序遵守）

```
- [ ] 1. 如果是「实现某个 feature」入口，按 feature 名读取伪代码 tests/mobile/ios/pre_code/<feature>.md，拿到场景/步骤/行内定位器（信息不足时回到 tests/mobile/ios/pages/ 查）
- [ ] 2. 读取 `.cursor/profiles/test_script_memory.yaml`（保证代码逻辑能跑通的通用技术规则）与 `.cursor/profiles/test_case_memory.yaml`（场景步骤写得粗时，按用户习惯精确拆解实现逻辑）；应用 scope 匹配的规则，并按记录的拆解顺序精确拆解命中 step_pattern 的高层/模糊步骤
- [ ] 3. 生成/更新 feature、Page Object（页面元素作为 `tests/mobile/ios/pages/` 下对应 Class 顶部的类属性定位器，优先合并进已有页面，无匹配时新建页面文件）与 step 定义（**按页面拆分到 `tests/mobile/ios/steps/<page>_steps.py`，与 Page Object 一一对应，绝不按 Jira Key 一文件一份**；每个 step 归属它操作/断言的页面；由 feature 通过 BDD 跨页面组合）。**逐步骤对照 pre_code 缺口清单分级落地（见「与 test-case-authoring 的交接契约」）：ready -> 必须调用 Page Object 真实实现，不要再写 NotImplementedError；partially missing -> 真实实现 + 温和降级（归一化包含）+ docstring 标注待复核；fully missing -> 才允许占位并提示补齐**。在 steps/__init__.py 中导出新增的 `<page>_steps.py`，并在 tests/mobile/ios/plan/debug.py 中追加本 feature 的 scenarios(...) 注册
- [ ] 4. 静态自检：`.venv/bin/python -m pytest tests/mobile/ios/plan/debug.py --collect-only -q --app-platform ios`（确认场景被收集、无 undefined step、import 正常）
- [ ] 5. ⚠️ 暂停并提示用户在真机上调试/运行该用例
- [ ] 6. 等待用户的调试反馈
- [ ] 7. 通过 -> 保存/确认用例；不通过 -> 修定位器或逻辑并回到第 4 步
```

## 生成约定

- 优先 `AppiumBy.ACCESSIBILITY_ID`，其次 `IOS_PREDICATE` / `IOS_CLASS_CHAIN`，`XPATH` 作兜底；任何不确定的地方用占位符并**明确告知用户需要替换**。
- Page Object 继承 `BasePages`，定位器是类属性元组，复用 `self.click/input_text/wait_until_clickable/wait_until_displayed/is_element_displayed/switch_to_tab`，不要重复造等待/点击的轮子。
- step 用 `parsers.parse('... "{var}" ...')` 传参；断言语义清晰并带中文错误信息。
- 复用现有 conftest 的 `driver` fixture 和 `tests/mobile/ios/pages/login_page.py` 的风格，不要重复造轮子；标签只用 `tests/pytest.ini` 中已注册的 marker。
- **两份记忆的分工（必须分清）**：`test_case_memory.yaml` = **理解层 / 步骤拆解** - 当用户写的场景步骤写得粗（高层/模糊/省略中间操作）时，**按用户习惯精确拆解实现逻辑**（一个高层步骤展开成哪些 UI 子操作、按什么顺序）；`test_script_memory.yaml` = **实现层 / 代码运行** - 保证生成脚本的代码逻辑稳定跑通的通用技术规则（等待/定位/断言/稳定性）。一句话：前者管「拆得对不对（懂不懂用户）」，后者管「代码跑不跑得起来」。落地某个步骤前先查 `test_case_memory.yaml`；如果它的 `step_pattern` 命中当前（模糊的）步骤，就**按记录的 `breakdown` 顺序**生成子操作（具体定位器仍以 Page Object / 真机为准）；如果用户在本次实现中表达了新的「这类写得粗的步骤我实际是这么拆的」，抽象成一条 `CASE_xxx` 追加到 `test_case_memory.yaml`。
- **选择身份无关的列表对象时统一「取第一张卡 + 动态复用」（`CASE_002`）**：只要是在**任意层级的列表/选择页**上选择/操作某个对象，而该对象的具体身份与用例真实目标无关（只是把流程走通 / 验证某个字段文案）- **酒店、房型（如「Room, 1 extra-large bed」）、房价（如「可灵活改期的房价」）同等对待**：把硬编码的对象名/规格列从 Examples 中去掉，改成「该层级列表页出现后，先抓取第一张卡的信息（index=0）-> 点击第一张卡（不依赖名称/规格）-> 下游与运行时抓取到的值做动态比对」。只有断言**强依赖**某个特定对象身份时才保留硬编码值。

## 静态自检命令

```bash
source .venv/bin/activate
.venv/bin/python -m pytest tests/mobile/ios/plan/debug.py --collect-only -q --app-platform ios   # 场景是否被收集、是否有 undefined step
```

## ⚠️ 生成后提示用户修改/验证（门禁，不可跳过）

代码生成并通过静态自检后，**必须停下来**，主动提示用户**修改 / 真机调试验证**，话术如下：

> 代码已生成：step 定义**按页面拆分**到 `tests/mobile/ios/steps/<page>_steps.py`（与 Page Object 一一对应，由 feature 通过 BDD 跨页面组合），页面元素已作为类属性定位器加到 `tests/mobile/ios/pages/` 下对应 Class，已在 `steps/__init__.py` 中导出，feature 已在 `tests/mobile/ios/plan/debug.py` 中注册，静态收集通过。
> 请按需检查/修改，然后在真机上运行验证：
> `.venv/bin/python -m pytest tests/mobile/ios/plan/debug.py -v --app-platform ios`
> 验证通过后回复「调试通过」，我就正式保存这条用例；如果失败或需要调整，把报错/说明贴给我，我据此修定位器或逻辑。

**在用户明确回复「调试通过」之前，不要宣布用例完成，也不要进入下一条用例。** 如果用户反馈失败或要求修改，按反馈修复、重跑静态自检并再次请其验证；只有从中提炼出跨用例的通用经验，才向 `.cursor/profiles/test_script_memory.yaml` 追加一条通用规则。

**交接给 `test-debug-script`**：一旦用户开始真机调试（或反馈报错/卡住），**进入 `test-debug-script`** - 系统化定位失败 -> 最小修复 -> 请用户重跑；调试通过后由 `test-debug-script` 完成「记录用户反馈 -> 抽象 -> 用户确认 -> 回写 `.cursor/profiles/test_script_memory.yaml`」的提炼闭环，无需用户再次点名。**当由 `ai-test-agent` 编排主线时**，仍遵守该 Agent 的逐步 `AskQuestion` 门禁：本 Skill 交付可执行代码后，先停下来等用户确认再进入 `test-debug-script`（不要在用户未明确选择时把 Skill 串成一轮执行）。

