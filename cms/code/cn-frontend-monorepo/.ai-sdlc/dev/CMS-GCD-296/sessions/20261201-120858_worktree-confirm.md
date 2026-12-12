# D2 worktree confirmation · CMS-GCD-296

Asked: 2026-12-01T12:08:58+0800
Reason: Current workspace HEAD is feat-ai/GCD-302-Mby-Audio. Do not checkout/reset this tree. D2/D3 need a sibling worktree from the locked baseline.

Locked baseline: 60c896376440b2b240371f301d8f787b550ff7a0
Recommended path: /Users/kmeng673/marriott/cms/code/cn-frontend-monorepo-gcd296
Proposed Feature branch (not created until worktree exists): feat-ai/GCD-296-App-Download

Options for the main conversation to render:

```json
{
  "skill": "baseline-checkout",
  "dev_id": "CMS-GCD-296",
  "mode": "worktree_confirm",
  "questions": [
    {
      "id": "W1",
      "level": "P0",
      "kind": "gap",
      "dimension": "Scope & ends",
      "task": null,
      "upstream": null,
      "prompt": "Clarification is released. Create a sibling git worktree for GCD-296 from the locked baseline, so this GCD-302 workspace is left untouched?",
      "why": "D2 must not git checkout/reset feat-ai/GCD-302-Mby-Audio. A worktree is the safe way to lock 60c896376440b2b240371f301d8f787b550ff7a0 and then cut feat-ai/GCD-296-App-Download.",
      "allow_multiple": false,
      "open_input": false,
      "options": [
        {
          "id": "create_recommended",
          "label": "Create worktree at /Users/kmeng673/marriott/cms/code/cn-frontend-monorepo-gcd296 from 60c896376440b2b240371f301d8f787b550ff7a0, then cut feat-ai/GCD-296-App-Download there",
          "recommended": true
        },
        {
          "id": "create_custom_path",
          "label": "Create the worktree at a different path (DEV will specify)"
        },
        {
          "id": "not_now",
          "label": "Not now — leave D2/D3 until later"
        }
      ]
    }
  ]
}
```
