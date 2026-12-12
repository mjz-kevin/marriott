---
name: test-debug-script
description: 调试/运行 feature、自动化用例的助手（`test-debug-script`）。当用户说「debug/run <feature>.feature / run the case（运行用例）/ 用例报错，帮我看看 / 某个步骤卡住、失败、在某个页面停很久」时使用。系统化定位失败步骤，修复 tests/mobile/ios/ 下 pages/steps/features 或 conftest 中的定位器与等待/断言逻辑；并在调试全程记录用户的有用反馈，抽象成通用规则草案，只有在用户确认后才提炼写入 .cursor/profiles/test_script_memory.yaml，持续迭代。
---

# test-debug-script：调试/运行 feature（定位 -> 修复 -> 记录反馈 -> 用户确认 -> 提炼经验）

主线最后一段（在 `test-case-to-script` 生成代码之后）。当用户在真机上调试用例时，本 Skill 帮助**系统化定位失败根因、修复问题并验证通过**，并在调试全程**记录用户的有用反馈**；调试通过后，把这些反馈**抽象成通用规则草案、由用户确认**，再提炼回写到 `.cursor/profiles/test_script_memory.yaml`，持续迭代该文件。

> ⛔ **Confluence 内容语言约束（硬性，不可跳过）**：当本 Skill 因调试需要在 [page_doc 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4280157634/page_doc) 下创建/更新页面元素文档，或在 [Page Map & Inventory 导航页](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) 中登记页面时，**本 Skill 写入的所有内容必须用英文**（页面标题一律 `iOS Page Elements - <Page Name> (<slug>)`、章节标题、表头、描述文字）。唯一例外：从真机 App dump 出来的**元素原始取值**（`name`/`label`/`value` 等，控件上实际显示的字符串，可能含中文）**原样保留、不翻译** - 它们是真实定位器/屏幕文案，翻译会破坏定位。

## 触发入口

用户表达以下任一意图时进入本 Skill：

- 「debug/run `<feature>`.feature」/「运行 `<feature>` 用例」
- 「用例报错 / 某个步骤卡住 / 点了登录又弹回来 / 在某个页面停很久」- 帮我看看
- 贴出 pytest 失败输出请你排查
- 「自动跑着调 / Agent 自己跑」- 由本 Agent 直接运行 pytest、读输出并迭代修复（见下文「⚠️ 验证门禁」中的 **🤖 让 Agent 自动跑调试** 选项及其边界）

## 工作前必做（顺序不可调换）

1. **读 `.cursor/agents/ai-test-agent.md` + `.cursor/profiles/test_script_memory.yaml`**：应用所有 `scope` 匹配的规则；很多失败其实就是违反规则，所以先用已有规则自检。
2. **确认运行环境**：Appium Server `/status` 在线、真机已连接（`xcrun devicectl list devices`）、`config/env/.env.ios.lle` 的 `DEVICE_ID` / `BUNDLE_ID` / 账号就绪。环境不满足就先提示用户，不要盲跑。

   > 📌 **固定运行约定（iOS - 本项目，照抄即可，不要反复试命令/路径）**：
   > - **Python 解释器一律用项目 venv**：`.venv/bin/python`（系统 `python`/`python3` 没有 pytest，会直接报 `No module named pytest`）。
   > - **用 pytest 选项 `--app-platform ios` 指定平台，而不是环境变量**。写 `PLATFORM=ios` 无效；插件会默认 `app_platform=android`，去找不存在的 `config/env/.env.android.lle` 并以 `FileNotFoundError` 退出。
   > - **env 文件已存在且被 gitignore**：`config/env/.env.ios.lle`（含 `DEVICE_ID`/`BUNDLE_ID`/`WDA_BUNDLE_ID`/`XCODE_ORG_ID`/`LOGIN_USERNAME`/`LOGIN_PASSWORD` 等）。它是隐藏文件，`ls config/env/` 看起来是空的属于正常 - 用 `ls -a` 或直接读取确认，**不要误以为它丢了而重新创建**。设备/WDA/账号通常不需要改。
   > - **固定入口**：`tests/mobile/ios/plan/debug.py`（里面逐行注册了 `scenarios(...)`；新用例由 `test-case-to-script` 追加）。
   > - **标准运行命令（跑单个 feature，优先按文件名过滤）**：
   >   ```bash
   >   .venv/bin/python -m pytest tests/mobile/ios/plan/debug.py --app-platform ios --include-features <feature>.feature
   >   ```
   >   `--include-features` 是项目内置选项，按 feature 文件名精确筛选，最可靠。
   > - **⚠️ 不要用 `-k <feature 名>` 过滤**：pytest-bdd 的用例函数名是由场景文案生成的（例如 `full_login_flow.feature` -> `test_member_completes_the_full_signin_flow`），所以 `-k full_login` 会把所有用例都取消选择（0 selected）。必须用 `-k` 时，先 `--collect-only -q` 看真实的 node 名再按其关键词过滤（例如 `-k signin`）。
   > - **跑全部已注册用例**：去掉 `--include-features` 即可（`.venv/bin/python -m pytest tests/mobile/ios/plan/debug.py --app-platform ios`）。
   > - **Appium 已在跑就复用**：如果插件检测到 `127.0.0.1:4723` 的 `/status` 在线，就直接复用、不重新启动；只有不在线时才自动启动。
3. **取失败证据**：读最近一次运行输出（终端文件 / `allure_report/`（`allure open`）/ `allure-results/` 中的原始结果 / 失败截图 `screenshots/`），弄清**哪一步失败、什么异常**。
4. **知道去哪里看页面结构**：需要看某页面在真机上的真实结构时，**先读 [Page Map & Inventory 导航页](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) 在清单/关系图中定位需要的页面，再进 [page_doc 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4280157634/page_doc)（用 `Atlassian-MCP-Server` 的 Confluence 工具读对应的 `iOS Page Elements - <Page Name> (<slug>)` 文档），有就直接读**；当 page_doc 里缺该页面，或需要对照真机现状复核时，走 `test-page-elements` 采集当前页面，并**按 [README 规范](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4261314561/iOS+Page+Elements+Documentation+Specification+README) 把关键可交互元素表写进 page_doc 文档**（不要持久化 png/xml）。**不要临时另写一个 dump 脚本。**

   > ⛔ **本地优先、不要批量预读 Confluence（硬约束，防止跑偏和烧时间）**：调试第一步永远是**先跑一次 pytest 拿到真实失败证据**（见「系统化调试流程」第 3 步），然后根据证据只修 `tests/mobile/ios/` 下本地的 pages/steps/features/conftest。**读 Confluence page_doc 只是在「确实看不到某页面结构 / 怀疑元素缺失」时按需触发的单页读取**，不是工作前的必经步骤。
   > - **不要**在还没有失败证据时，就把 feature 涉及的每个页面的 page_doc / Page Map 从 Confluence 批量「预读」一遍 - 这会触发大量慢速 MCP 调用，是过去本 Skill 耗时极长的根因。
   > - 命中「§4 看页面结构」或「§4.5 缺失元素分支」时，**一次只读当前卡住的那个页面**的 page_doc 文档，然后回到本地调试。
   > - 本项目 `pages/` 下已有完整的 Page Object（定位器是类属性）；**绝大多数失败靠读本地 Page Object + 失败栈就能定位**，完全不需要动 Confluence。

## 系统化调试流程（必须按顺序遵守）

```
- [ ] 1. 读 .cursor/agents/ai-test-agent.md + .cursor/profiles/test_script_memory.yaml，应用通用规则并做第一轮自检
- [ ] 2. 确认 Appium 在线 + 真机已连接 + config/env/.env.ios.lle 就绪
- [ ] 3. 定位失败步骤与异常类型（AssertionError / TimeoutException / NoSuchElement ...）
- [ ] 4. 如果不清楚当前在哪个页面：**先读 [Page Map & Inventory 导航页](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) 定位需要的页面，再进 page_doc 中对应的 `iOS Page Elements - <Page Name> (<slug>)` 文档核验真实页面与元素 name/坐标（RULE_009）**；当 page_doc 缺该页面或需要在真机上复核时，走 `test-page-elements` 采集当前页面 -> 按 README 规范把关键可交互元素表写进 page_doc 文档（不要持久化 png/xml）；**如果发现某定位器与真机现状不符（失效/匹配多个/语义错误/含 hash），指回 `test-page-elements` 场景 B：列出差异 -> 用户二次确认 -> 定点替换对应 Page Object 定位器**
- [ ] 4.5 **判断本次失败是否属于「元素缺失」（两条判据，任一命中即进入「⛔ 缺失元素自动采集分支」）**：
      (1) **上游占位判据** - 步骤抛 `NotImplementedError`/是占位实现，或 Page Object 中对应定位器是 `<to be confirmed>`/占位符，或 pre_code 缺口清单把该页面/控件标注为「调试阶段再采」；
      (2) **运行时判据（即使 authoring 标了 ready 也要查）** - 失败异常是 NoSuchElement/等不到元素/匹配 0 个/`is_*_displayed` 持续为 False（且已排除竞态 RULE_010 与隐式+显式等待叠加 RULE_005），**且** §4 的 Page Map & Inventory -> page_doc 核查发现当前停留的页面没有对应文档，或失败控件在 page_doc 与对应 Page Object 里都没有定位器（authoring 的「ready」是空标；该页面/控件从未在真机上采集过）。
      一旦命中：告知用户该页面/控件缺真机采集，用 `AskQuestion` 确认「现在连真机采集」，确认后调用 `test-page-elements`（场景 A）采集、回填/接上调用链，然后重跑（见下文「⛔ 缺失元素自动采集分支」）
- [ ] 5. 按证据定位根因（对照下文「常见根因速查表」）
- [ ] 6. 最小改动 tests/mobile/ios/ 下的 pages/steps/features 或 conftest；改完跑 --collect-only 做静态自检
- [ ] 7. ⚠️ 暂停并请用户在真机上重跑验证
- [ ] 8. 全程把调试中用户的有用反馈/纠正/偏好（原话 + 上下文）记入「本轮候选经验」清单
- [ ] 9. 通过 -> 清理本轮产生的临时脚本/诊断日志/硬等待（只删本轮新增的，不要动已有 POM 方法或其他用例的代码）；清理后跑 --collect-only 自检
- [ ] 10. 把候选经验抽象成规则草案，⚠️ 请用户确认；确认后才写入 .cursor/profiles/test_script_memory.yaml；不通过 -> 回到第 4 步
```

**看不到页面就不要猜**：定位不清时，**先看 Confluence「iOS 页面元素文档」（[page_doc 文件夹](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4280157634/page_doc)）里是否已有该页面的 `iOS Page Elements - <Page Name> (<slug>)` 文档，有就直接读、不要重采**；当 page_doc 缺该页面时，用项目已有的采集能力（配合 `test-page-elements`），让真机 App 停在目标页面，attach 到当前前台（noReset + 不带 bundleId，不重启/不切 App，复用 `plan/ios_test_config.py` 里的连接信息）读取当前 page source，然后**按 [README 规范](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4261314561/iOS+Page+Elements+Documentation+Specification+README) 提取该页面完整的关键可交互元素表，写进 page_doc 文件夹中新建/更新的对应 `iOS Page Elements - <Page Name> (<slug>)` 文档**（**不要持久化任何 png 截图或 xml 文件**）。基于文档的元素表，精确核验当前在哪个页面以及元素的真实 name/坐标（RULE_009）。只有确实需要模拟「多步链路后的中间态」场景时，才临时写一个单步脚本（复用 `conftest.py` 的建会话逻辑 / `XCUITestOptions`）读一次 page source 做即时检查，读完立刻删除 - 不要留在正式代码里，也不要持久化图片/xml。

## 调试中随手记录用户反馈（全程，不要等到最后）

调试过程中，用户常会顺口给出关键信息；这些往往比自动定位更准，必须**当场捕捉**，而不是等调试通过后回忆：

- **记什么**：用户的纠正（「这个按钮其实是关闭，不是清空」）、偏好（「以后一律用 accessibility_id」）、领域知识（「这个页面加载慢是正常的，多等一会」）、对根因的判断、对某类修法的认可/否决。
- **怎么记**：在本次会话内维护一份「本轮候选经验」清单，每条记成 `用户原话 + 当时上下文（哪一步 / 什么现象）+ 你判断的可复用点`。先原话记录，**暂不抽象、不写文件**。
- **区分一次性与通用**：只针对当前元素/用例的具体指令属于一次性（照做即可，不入库）；只有能泛化到「以后所有同类用例/页面」的才是候选经验。
- **即使调试还没通过也持续积累**：候选经验留在清单里，等调试通过后一起抽象/确认/入库。

## 常见根因速查表（对照 .cursor/profiles/test_script_memory.yaml 中的规则）

| 现象 | 可能根因 | 规则 |
|------|--------------|----------|
| 每个页面都停很久 / 整体很慢 | 隐式 + 显式等待叠加并自旋（`implicitly_wait` + `WebDriverWait`） | RULE_005 |
| 否定判断（is_at_xxx 返回 False）非常慢 | 判断方法用了长超时 / 串行等待多个元素 | RULE_006 |
| 弹窗/页面打开后立刻关闭，随后 NoSuchElement | 点到了语义被误读的控件（例如 label=Clear 实际是关闭 X） | RULE_007 |
| 登录/跳转明显成功但断言失败，或某个残帧报 StaleElement | 在跳转未稳定前就断言上一个页面的控件 / 抓到了 error-icon 残帧（竞态） | RULE_010 |
| 结果元素定位器 name 猜错（例如 guestName vs accountName） | 没有按真机 dump 来，猜了 accessibility_id/name | RULE_009 |
| 文本相等断言失败但肉眼看起来一样 | App 渲染出空格/格式差异（例如「Qiao Yuheng」中间带空格） | RULE_008 |
| 固定 sleep 后偶发失败/变慢 | 用了 time.sleep 硬等待 | RULE_001 |
| 定位器跨版本失效 | 用了含 hash 的动态属性 / 深层绝对 xpath | RULE_002 / RULE_003 |
| 按 @visible 过滤偶发匹配 0 个 / 不稳定 | XCUITest 的 visible 是实时计算的、不稳定，不适合作为主定位条件；改用固定宽度/name/结构特征 | RULE_013 |
| 选项/结果匹配到了相似的另一个（例如「member flexible-change rate」被当成「flexible-change rate」） | 用 CONTAINS 匹配到了更长的那个；应该 BEGINSWITH/精确匹配 | RULE_013 |
| 点了卡片/入口没跳转，或 element.click 很慢 | 事件没绑在文本/容器上，或被等待 idle 拖慢；改用按坐标的 mobile:tap（由 rect 计算） | RULE_014 |
| 点一次没反应，等很久才点第二次（烧时间） | 点击后没校验结果、依赖下游长等待；应该点击后用短超时校验结果，无效就立即重试 | RULE_010 / RULE_014 |
| 找不到元素 / 错选了下方的同名项 | 目标在可见区域外且没滚动，或整屏滚动一次冲过头落到相邻同构区块；改用增量滚动、命中即停 | RULE_015 |
| 拿到元素后操作报 StaleElement / 'not present in current view' / 404 | 持续刷新的页面元素被重建，复用了旧引用；拿到就立刻用 + stale 时重新查找并重试 | RULE_016 |
| 输入框掉字（test->tet / auto->auo），或重试后变成 placeholder | 一次性 send_keys 太快掉字，反复 clear 又读回 placeholder；改用逐字符输入 + 归一化校验 | RULE_017 |
| 列表/地图页每一步都整体很慢 | App 持续刷新从不 idle，Appium 等待 idle 把速度拖慢；降低 waitForIdleTimeout（例如 1），谨慎关闭 quiescence | RULE_018 |
| StepDefinitionNotFoundError（找不到某条 step 语句） | 同一条 step 语句在 feature 里用了不同关键字，但只注册了 @given；应该把 @given/@when/@then 一起注册 | RULE_019 |
| 某个页面/步骤整体等很久但不报错 | 残留的 time.sleep 硬等待，或连续步骤对同一页面的同一批元素反复做长超时 wait_until_displayed | RULE_020 |

## ⛔ 缺失元素自动采集分支（配合 `test-case-authoring` 的「先占位、调试阶段再采」） 🔁

当用户在 `test-case-authoring` 里选了「先占位，调试阶段再采」时，那些缺失元素的页面/控件会以 `<to be confirmed>`/占位 / `NotImplementedError` 的形式带进脚本。**真机调试走到这些页面/控件并失败时，由本 Skill 就地补齐缺口** - 而不是让用户回去重做 authoring。

### 触发识别（任一命中即进入本分支）

**两条判据，任一命中即进入 - 不要只看上游有没有埋占位：**

**A. 上游占位判据（authoring 明确留了缺口）**
- 步骤抛 `NotImplementedError` 或命中明显的占位实现；
- Page Object 中对应的定位器取值是 `<to be confirmed>`/占位常量，或 `pre_code/<JIRA_KEY>.md` 的缺口清单把该页面/控件标注为「用户选择在调试阶段采集 / 待真机补齐」；
- 失败集中在某个「从 authoring 阶段起就没有真实定位器」的页面（新页面没有 Page Object，或已有 Page Object 缺某个控件）。

**B. ⭐ 运行时缺失元素判据（authoring 误判 ready，其实是缺失）- 不依赖上游占位**

即使缺口清单把页面标成了 ready、步骤也有看似真实的调用链，**只要运行时同时满足以下两条，就判定为「疑似元素缺失」并进入本分支的对话框**（而不是把它当成普通的定位器失效/竞态继续磨）：

1. **失败异常属于「找不到元素」一类**：`NoSuchElementException` / `TimeoutException`（等不到元素）/ 匹配 0 个 / `is_*_displayed` 持续为 False 导致断言失败；且已排除纯竞态（RULE_010）、隐式+显式等待叠加（RULE_005）等非元素缺失原因；
2. **当前真机页面在知识库中没有覆盖**：按「工作前必做 §4」先读 [Page Map & Inventory 导航页](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) -> page_doc，**发现当前停留的页面没有对应的 `iOS Page Elements - <Page Name> (<slug>)` 文档**，或 page_doc 有该页面但本次失败的控件在文档与对应 Page Object 里都没有对应定位器（即 authoring 的「ready」其实是空标；该页面/控件从未在真机上采集过）。

> ⚠️ **典型场景**：登录流程中的「登录弹窗 / 登录表单页」这类中间页面 - authoring 常常只因为 `LoginPage` 恰好有个同名方法就标成 ready，但该页面的实际控件从未采集、page_doc 里也没有这个页面 - 于是运行时一走到该页面就报 NoSuchElement。此时**不要**在现有 `LoginPage` 的旧定位器上反复试；而应按判据 B 弹对话框确认后采集这个页面。
> 区分：如果该页面在 page_doc / Page Object 中**有覆盖**，只是某个定位器与真机现状不符（匹配 0 个/多个/语义错误/含 hash）-> 走 `test-page-elements` **场景 B**（定点核验/替换），而不是本分支。本分支（场景 A 采集）针对的是「该页面/控件从未在真机上采集过」。

### ⛔ 采集前对话框确认（不可跳过）

**本分支必须先弹对话框征得用户同意再采集** - 因为采集需要用户把真机 App 停在那个页面，并准备好隧道 + Appium 环境，这无法全自动完成。用 `AskQuestion` 弹出选项：

> 调试在步骤 `<失败步骤>` 处失败。根因判定为**该页面/控件缺少真机采集的元素定位器**：
> - 如果是上游占位：你在 authoring 阶段选了「调试阶段再采」，现在仍是占位（`<to be confirmed>` / `NotImplementedError`）；
> - 如果是运行时发现（authoring 标了 ready 其实是空标）：当前停留的页面 `<页面>` 在知识库 page_doc / 对应 Page Object 中都没有该控件的真实定位器；该页面/控件从未在真机上采集过，所以运行时报 NoSuchElement/等不到。
> 用 `AskQuestion` 弹出选项：
> - **「现在连真机采集」**：请连接 iOS 真机并把 App 停在 `<缺失页面>`，我会立即进入 `test-page-elements`（场景 A）attach 到当前前台并采集，回填/接上调用链，然后重跑。
> - **「暂时不采 / 我自己处理」**：我就停下来不自行采集，等你准备好或给出其他处理方式。

### 用户确认「现在采集」之后的流程

```
- [ ] 1. 确认真机已连接、隧道 + Appium 在线、.env.ios.lle 就绪，且 App 已停在缺失元素的页面（环境同 test-page-elements 的前置）
- [ ] 2. 调用 test-page-elements（场景 A）attach 到当前前台并采集该页面元素 -> 落为对应 Page Object 的类属性定位器（优先合并进已有/语义匹配的 Class；确实需要新建页面文件时先与用户确认文件名/类名），并按 README 规范补一份 page_doc + 在导航文档中登记
- [ ] 3. 回到本 Skill：用新定位器回填 Page Object 中的 `<to be confirmed>`/占位，把对应步骤的 NotImplementedError/占位替换成真实调用链（接上刚采集到的定位器/方法）
- [ ] 4. 跑 --collect-only 做静态自检，然后 ⚠️ 暂停并请用户在真机上重跑验证
- [ ] 5. 还有更多缺失元素的页面/控件 -> 切到下一个页面并重复第 1-4 步；缺口清零后继续正常调试
```

- 采集/回填/替换完成后，仍要走本 Skill 的「⚠️ 验证门禁」请用户重跑；如果从中提炼出通用经验，走「经验提炼」流程回写 `.cursor/profiles/test_script_memory.yaml`。
- 如果调试中发现的是「某个已有定位器与真机现状不符」（不是占位），走 `test-page-elements` **场景 B**（差异清单 -> 二次确认 -> 定点替换），而不是本分支；本分支专门用于补齐 authoring 阶段留下的占位/缺失元素（场景 A）。

## 修改原则

- **最小改动**：优先改定位器、等待策略、断言归一化；不要重构无关代码。
- **定位器失效走定点核验**：当根因是 Page Object 定位器被改动/失效/不精确/语义错误时，优先指回 `test-page-elements` 场景 B（真机现状 vs 现有 Page Object -> 差异清单 -> 用户二次确认 -> 只替换确认项），不要自行整体覆盖 Page Object。
- **与记忆对齐**：修完后确保代码符合 `.cursor/profiles/test_script_memory.yaml` 中的所有规则（尤其是等待/定位/断言）。
- **保持风格**：POM 模式、Page Object 继承 `BasePages`、元组定位器、显式等待，与现有 `tests/mobile/ios/pages/login_page.py` 的风格一致（RULE_001）。

## ⚠️ 验证门禁（不可跳过 - 必须弹三选一对话框）

修改完成后（或代码刚生成、需要首次运行时），**必须停下来**，用 `AskQuestion` 弹出结构化选项，让用户选择由谁来跑、结果怎么处理：

> 我已定位并修复：`<一句话根因>`。改动在 `<文件>`。运行命令：`.venv/bin/python -m pytest tests/mobile/ios/plan/debug.py --app-platform ios --include-features <feature>.feature`
> 用 `AskQuestion` 弹出以下选项：
> - **🤖 让 Agent 自动跑调试**：由本 Agent 直接用 `Shell` 运行 `.venv/bin/python -m pytest tests/mobile/ios/plan/debug.py --app-platform ios --include-features <feature>.feature`（真机/隧道/Appium 环境必须已就绪），自动读取运行输出定位失败步骤与异常，按「系统化调试流程」迭代修复并再次运行，直到通过或遇到需要人工介入的阻塞点（例如需要把 App 停在某页面以便采集、环境不可用）。
> - **✅ 我已在真机上重跑且调试通过**：进入经验提炼/收尾。
> - **✏️ 我自己跑了，有报错**：把报错 / 卡住的步骤贴给我，我继续排查。

**说明「🤖 让 Agent 自动跑调试」的边界**：Agent 自动运行仅限于「跑 pytest + 读输出 + 编辑 `tests/mobile/ios/` 下的 pages/steps/features/conftest + 重跑」这个循环；当出现**需要用户物理介入**的情况（真机未连接 / 隧道或 Appium 离线 / 需要把 App 停在某页面供 `test-page-elements` 采集 / 需要用户确认定点替换定位器 / 缺失元素分支的采集前确认），仍然停下来弹对话框，不自行假设环境、也不自行跳过确认门禁。

**在用户回复「调试通过」或 Agent 自动运行确实通过之前，不要宣布修复完成。**

## ✅ 调试通过后的清理（收尾必做 - 在经验提炼之前）

调试通过后，先**清理本轮调试产生的临时/多余代码**，再进入经验提炼。目标是仓库里只留下「修复本身」，不留调试脚手架。

**清理范围（只清本轮调试自己产生的东西）：**
- **临时探测/dump 脚本**：调试过程中为了「看某页面结构 / 复现中间态 / dump 某元素坐标」写的单步脚本（常放在 `plan/` 下、以 `_` 前缀命名、文件头写了「临时/用于调试」）- 全部删除，呼应「临时脚本读完即删、不留在正式代码、不持久化 png/xml」。
- **临时诊断日志**：为定位本问题临时加的 `logger.info("[xxx diag] ...")` / `print(...)` 诊断输出（尤其是那些每次调用都额外发 WDA 请求去读 rect/hittable/window 的）- 问题解决后移除，避免拖慢运行、污染日志。
- **调试期硬等待/临时兜底**：为了「先跑起来」塞进去的 `time.sleep` / 注释掉的旧实现 / 反复试错留下的猜测定位器 - 按 RULE_001/RULE_020 清理或改成显式等待。

**清理红线（避免越界；宁可不删也不要误删）：**
- **只删「本轮新增的」**：用 `git status` / 文件创建时间 / 文件头声明判断归属。**不是本轮产生的东西**（例如上一条用例留下的脚本、更早的自检工具）**一律不动** - 要不要清理是另一件事，不要顺手删别人的东西。
- **不要动已有的 POM 公共方法**：Page Object 里本次没命中、但属于既有 POM 约定或被其他平台/用例引用的方法（用 `grep` 确认引用方）- 删掉就属于「重构无关代码」，超出调试清理范围，保留。
- **跨平台/跨用例共享代码要谨慎**：改之前先 `grep` 确认没有其他引用，不要在清理本条用例时把别的用例弄坏。
- **遵守最小改动**：只做清理，不顺手重构无关逻辑。

**清理后必做**：跑一次 `--collect-only` 静态自检（在标准命令后加 `--collect-only -q`），确认删除/改动没有破坏 import 与 step 绑定、目标用例仍能正常收集，然后再进入经验提炼。

## 经验提炼（本 Skill 的核心产物）

调试通过后，把「本轮候选经验」清单中值得泛化的条目**抽象成规则草案 -> 请用户确认 -> 确认后才写入** `.cursor/profiles/test_script_memory.yaml`。整个流程四步，顺序不可跳过：

**（1）记录**：来源是调试全程随手积累的「本轮候选经验」清单（用户反馈 + 你从纠正中提炼出的规律），保留每条的原话与上下文。

**（2）抽象**：从候选经验中剥掉具体 name/坐标/账号等一次性细节，提炼成一条 `scope + category + rule + rationale`；把具体的坑作为例子放进 `rationale`。
- **只提炼通用经验**：只保留能泛化到「以后所有同类用例/页面」的做法；**丢弃**只针对某个具体元素/用例的定位处理。
- **去重**：如果已有规则已覆盖，就不要新增；改为在它的 `rationale` 里补一个例子；只有确实是新规则才递增 `id`（RULE_00X）。

**（3）用户确认（门禁，不可跳过）**：把抽象后的规则草案原样列给用户确认，用户明确同意后才持久化。格式如下：

> 本轮调试我提炼出以下可复用经验，准备写入 `.cursor/profiles/test_script_memory.yaml`，请确认：
>
> ```yaml
>   - id: "RULE_0XX"
>     scope: "iOS"
>     category: "WAIT_STRATEGY"
>     rule: "<一句话通用规则>"
>     rationale: "<为什么 / 本轮踩的坑示例>"
> ```
>
> 确认请回复「确认提炼」（也可以指出措辞 / scope 的修改 / 是否合并进已有的 RULE_0XX / 是否丢弃某条）。

- **用户确认之前绝不写入 `test_script_memory.yaml`。**
- 如果用户要求修改，按反馈调整草案并**再次确认**，直到用户认可。
- 如果用户判断某条不值得提炼，就丢弃，不入库。

**（4）写入**：用户确认后，在 `.cursor/profiles/test_script_memory.yaml` 的 `rules:` 下追加最终条目，`id` 在当前最大值上递增。条目结构（与 `.cursor/agents/ai-test-agent.md` 一致）：

```yaml
  - id: "RULE_00X"
    scope: "iOS"                 # iOS | Android | CrossPlatform | All
    category: "WAIT_STRATEGY"    # LOCATOR_STRATEGY / WAIT_STRATEGY / GESTURE / ASSERTION / NAMING / STABILITY
    rule: "一句话通用规则"
    rationale: "为什么 / 本轮踩的坑（可含具体示例）"
```

这样记忆就能**持续迭代**：下次生成代码（`test-case-to-script`）或再次调试时，先读这个文件就能自动避开同类问题。


