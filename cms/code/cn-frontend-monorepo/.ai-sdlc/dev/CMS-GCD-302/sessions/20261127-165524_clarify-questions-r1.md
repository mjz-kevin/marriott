# Clarify questions · CMS-GCD-302 · round 1 (initial)

Machine-readable handoff for the parent to render as option cards.
First option = recommended default. Parent must append "Other (custom)".

```json
{
  "skill": "dev-clarify",
  "dev_id": "CMS-GCD-302",
  "mode": "initial",
  "round": 1,
  "questions": [
    {
      "id": "C1",
      "level": "P0",
      "kind": "ambiguity",
      "dimension": "Scope & ends",
      "task": null,
      "upstream": "PO",
      "prompt": "本仓 cn-frontend-monorepo 上 GCD-302（https://marriottcloud.atlassian.net/browse/GCD-302，S8-MBY Audio H5）要做到哪一截？AC4【CMS Comments】里同时写了 CMS 后台（定时发布、人群包-时间窗）和 H5 播放器细节；后台更像 cncms / GCD-304，播放细节 Story 正文又指向 S9。",
      "why": "决定改 H5 还是还要动 CMS 后台，以及 AC4 的验收口径",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "h5_consume",
          "label": "只做 H5 消费端：AC1 渲染、AC2 Hero 导航、AC3 锁定/解锁列表；AC4 只验收「已发布 CMS 内容无需发 H5 包即可更新」和 Preview。CMS 定时发布/人群包留给 cncms",
          "recommended": true
        },
        {
          "id": "h5_plus_player_comments",
          "label": "H5 消费端 + 把 CMS Comments 里所有播放器行为（Play/Pause/Seek/Complete/Error、主题色、底部安全区）都算进本 Story"
        },
        {
          "id": "include_cms_admin",
          "label": "连 CMS 定时发布、人群包-时间窗也要在本 monorepo 实现"
        }
      ]
    },
    {
      "id": "C2",
      "level": "P0",
      "kind": "contradiction",
      "dimension": "Main flow & triggers",
      "task": "T2",
      "upstream": "PO",
      "prompt": "现行 AC2 Hero Navigation：有 destination 时，点 Hero 图或可选 CTA 都要跳转；无 destination 则不可点。现有分支 feat-ai/GCD-302-Mby-Audio 的 MbyHeroCarousel 只有 CTA 按钮（文案写死「探索更多」），图片不可点。关联缺陷 GCD-719（https://marriottcloud.atlassian.net/browse/GCD-719）。以哪个为准？",
      "why": "决定 Hero 点击热区、CTA 是否可选、以及是否修 GCD-719 的 H5 侧",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "ac2_image_and_optional_cta",
          "label": "按现行 AC2：有 destination 则图片可点；CMS 有 CTA 文案才显示按钮；无 destination 纯展示",
          "recommended": true
        },
        {
          "id": "cta_only",
          "label": "维持现有实现：仅 CTA 按钮跳转，图片不跳"
        },
        {
          "id": "image_only",
          "label": "整图点击跳转，不显示 CTA 按钮"
        }
      ]
    },
    {
      "id": "C3",
      "level": "P0",
      "kind": "contradiction",
      "dimension": "Interface contract",
      "task": "T3",
      "upstream": "TL",
      "prompt": "AC3 写 Unlocked 用户选曲后进入 S9 Playback Journey；CMS Comments 又要求本页处理 Play/Pause/Seek/Switch/Complete/Error。现有代码已有 useMbyAudioPlayback（play/pause/reload），types 注释写「playback engine (S9) is deferred」。本 Story 播放做到哪？",
      "why": "决定播放器实现深度和单测范围，避免和 S9 重复或漏做",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "keep_inline_player",
          "label": "保留现有页内播放：选曲、play/pause、进度、同时只播一条、错误可重载；锁屏同步（CNAPP-7777）和完整 S9 旅程不纳入",
          "recommended": true
        },
        {
          "id": "full_comments_player",
          "label": "按 CMS Comments 在本 Story 做完整播放器（含 Seek、Complete、主题色、锁屏）"
        },
        {
          "id": "playlist_only",
          "label": "本 Story 只展示 Playlist，播放全部留给 S9，去掉现有页内播放"
        }
      ]
    },
    {
      "id": "C4",
      "level": "P0",
      "kind": "gap",
      "dimension": "Data & rules",
      "task": "T1",
      "upstream": "PO",
      "prompt": "CMS Comments 要求新建/更新组件支持 EN/ZH 系统语言切换。现有 H5 的 html lang 为 zh-CN，CTA 文案写死「探索更多」。本 Story 是否做界面语言切换？",
      "why": "决定是否上 i18n 框架，还是 CMS 配什么语言就展示什么",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "zh_chrome_cms_copy",
          "label": "Phase 1：Chrome 文案保持中文；标题/简介/章节名等 CMS 字段原样展示（中英内容由 CMS 配）",
          "recommended": true
        },
        {
          "id": "en_zh_ui",
          "label": "本 Story 补系统语言 EN/ZH 切换（按钮、无障碍文案、空态等）"
        },
        {
          "id": "cms_locale_fields",
          "label": "只保证 CMS 字段能分语言存储；H5 按系统语言选字段，但不做整套 UI chrome i18n"
        }
      ]
    },
    {
      "id": "C5",
      "level": "P0",
      "kind": "gap",
      "dimension": "Dependencies",
      "task": null,
      "upstream": null,
      "prompt": "工单状态已是「已完成」，但仍被 GCD-715、GCD-716（CMS 校验，属 cncms）、GCD-719（Hero 跳转）、CNAPP-7777（锁屏 pause 不同步）（https://marriottcloud.atlassian.net/browse/CNAPP-7777）挡住。本次 Feature 修哪些？",
      "why": "避免在 H5 仓去改 cncms 校验，或漏修 AC2 相关跳转",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "ac_gaps_plus_719_h5",
          "label": "只补本 Story AC 缺口（含 AC2，覆盖 GCD-719 的 H5 侧）；GCD-715/716 和 CNAPP-7777 不纳入",
          "recommended": true
        },
        {
          "id": "include_719_and_7777",
          "label": "H5 侧同时修 GCD-719 与 CNAPP-7777"
        },
        {
          "id": "include_all_blockers",
          "label": "四个 blocker 都修（含 cncms 上的 GCD-715/716）"
        }
      ]
    },
    {
      "id": "C6",
      "level": "non-blocking",
      "kind": "gap",
      "dimension": "Analytics / logging",
      "task": "T1",
      "upstream": "PO",
      "prompt": "功能需求第 6 条把详细 tracking 事件交给 S12；CMS Comments 要求页面/组件/条目可配 Data Tracking。现有代码已有 data-hero-id、data-cms-section 等。本 Story 埋点做到哪？",
      "why": "避免在没有 S12 契约时接分析 SDK",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "ids_only",
          "label": "只保证稳定 ID 和 data-* 属性，不接分析工具、不上报事件",
          "recommended": true
        },
        {
          "id": "full_events",
          "label": "本 Story 按实际行为触发埋点并传到约定分析工具"
        }
      ]
    }
  ]
}
```
