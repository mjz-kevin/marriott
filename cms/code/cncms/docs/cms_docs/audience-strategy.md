# Audience strategy

Adobe Target-style content personalization: authors define **parameters**,
compose **rules** over them, and bundle rules into named **audiences**.
Content references audiences from `*AudVar` overlay variants and
`audienceTargeting` block fields; the subgraph resolver evaluates each
candidate audience against a viewer's `AudienceContext` once per request and
collapses the doc down to the matched variants.

This replaces the earlier hardcoded "segmentation + dimensions" registry —
adding a new parameter is a row in `audience-parameters`, not a code change.

## Collections

| Collection | Slug | Role |
| --- | --- | --- |
| **Audience Parameter** | `audience-parameters` | Re-usable wire-key + value-type. `type` ∈ `text / number / boolean / enum / dateTime`. For `enum` parameters, `options[]` declares the allowed values. The `enum` type is shown to editors as **"Options"** so the admin reads naturally; the internal value stays `enum`. `source` ∈ `wire / server` selects where the value comes from at request time (see *Value source*). |
| **Audience** | `audiences` | Top-level row carrying `name`, `slug`, `activeInd`, and `rules` (RuleTree JSON). |

The rule builder is mounted on `audiences.rules` as a custom Field component
wrapping [`react-querybuilder`](https://react-querybuilder.js.org/) — see
`src/components/admin/AudienceRuleBuilder/`.

## Wire shape

`AudienceContext: JSON` — a free-form key/value object carried alongside the
slug to page queries:

```graphql
query {
  loyaltyPage(slug: "rewards", audience: { memberLevel: "gold", memberPoints: 5000 }) { ... }
  marketingPage(slug: "summer", audience: { geoCity: "shanghai" }) { ... }
}
```

Keys must match an active `audience-parameters.key`. Values are coerced to
the parameter's `type` before evaluation. The frontend can introspect the
available parameter set at runtime:

```graphql
query { audienceParameters { id key label type options { value label } } }
```

## Value source (wire vs server)

Each parameter declares a `source` controlling where its value comes from at
request time:

- **`wire`** (default) — supplied by the frontend in `AudienceContext`.
- **`server`** — computed server-side via `serverProvider`. The resolver
  **overwrites** any wire value for that key with the computed fact, so the
  frontend cannot spoof it (`src/federation/audiences/buildServerFacts.ts`,
  merged in `matchAudiences.ts`).

`serverProvider` is the built-in fact to compute; it is required when
`source: 'server'` and conditionally shown in the admin. Today the only
provider is **`currentDateTime`** → the request's `now.getTime()` (Unix
epoch milliseconds). Add a provider by extending the `AudienceServerProvider` union and
`buildServerFacts`. An unknown/unset provider leaves the key unset, so any
audience referencing it simply fails to match (author error surfaces rather
than poisoning the cache).

## Rule tree

```ts
type RuleTree = RuleGroup
type RuleGroup = {
  combinator: 'and' | 'or'
  not?: boolean
  children: Array<RuleGroup | RuleLeaf>
}
type RuleLeaf = {
  parameterId: number
  operator: Operator
  value?: unknown // shape depends on operator
}
```

Validated in `audiences.beforeChange` — every `parameterId` must exist and
be active, every `operator` must belong to the parameter's type catalog, and
every `value` must match the operator's shape (and for enum parameters, the
parameter's `options`).

## Operator catalog

| Type | Operators |
| --- | --- |
| `text` (15) | `equals`, `doesNotEqual`, `equalsCaseSensitive`, `doesNotEqualCaseSensitive`, `contains`, `doesNotContain`, `containsCaseSensitive`, `doesNotContainCaseSensitive`, `startsWith`, `doesNotStartWith`, `endsWith`, `doesNotEndWith`, `matchesRegex`, `isOneOf`, `isNotOneOf` |
| `number` (10) | `equals`, `doesNotEqual`, `greaterThan`, `greaterThanOrEqual`, `lessThan`, `lessThanOrEqual`, `between` (value=[min,max], inclusive), `notBetween`, `isOneOf`, `isNotOneOf` |
| `boolean` (2) | `isTrue`, `isFalse` |
| `enum` (4) | `equals`, `doesNotEqual`, `isOneOf`, `isNotOneOf` |
| `dateTime` (2) | `after`, `before` |

Names mirror Adobe Target's *Custom parameters* operator list verbatim where
Adobe defines them; the remainder are type-symmetric extensions for parity.

### Value shapes

| Family | `value` |
| --- | --- |
| `equals` / `doesNotEqual` / `contains` / `startsWith` / `endsWith` / `matchesRegex` | scalar matching parameter `type` |
| `greaterThan` / `lessThan` / `ge` / `le` | number |
| `between` / `notBetween` | `[min, max]` (inclusive) |
| `isOneOf` / `isNotOneOf` | `[v1, v2, …]` |
| `isTrue` / `isFalse` | `null` |
| `after` / `before` | JSON number: Unix epoch milliseconds (compared numerically) |

New date/time rule values use JSON numbers containing integral Unix epoch
milliseconds. Existing ISO strings with a timezone remain readable in rules and
wire inputs and are normalized to numbers when rules are saved. The editor automatically selects the browser's UTC offset for the
displayed instant. Changing the display offset preserves the stored instant;
editing the clock converts that wall time to epoch milliseconds. The timezone
selection is not persisted.

## Field wrappers

| Helper | What it does |
| --- | --- |
| `audienceVariantsField({ name, baseField })` | Wraps any Payload field with a sibling `<name>AudVar` array. Each variant lists `audiences` + `value`; the subgraph resolver collapses to the best-matching variant at request time. |
| `audienceVariantBlocksField({ name, blocks })` | Convenience: wraps a `blocks` field. |
| `withAudienceTargeting(block)` | Adds an optional `audienceTargeting` relationship to a block. At request time, blocks whose `audienceTargeting` set has no match are dropped from their containing array. |

The `*AudVar` suffix and the `audienceTargeting` field name are reserved —
they are stripped from the public subgraph SDL automatically (see
`src/federation/scripts/generator-tools/utils.ts`).

## Deletion guard (referential integrity)

An audience referenced by existing content cannot be deleted (MLC-152). The
`beforeDelete` hook on the `audiences` collection
(`src/collections/Audiences/hooks/preventDeleteWhenReferenced.ts`) enforces it.
Design decisions:

- **Why a guard at all** — the `audiences_id` foreign keys on every `*_rels`
  table are `ON DELETE CASCADE`. Without the hook, deleting an audience
  silently strips the reference from published pages, leaving content pointing
  at an audience that no longer exists.
- **Detect via `_rels` tables, not field paths** — references live in
  `*AudVar[].audiences` and `audienceTargeting`, which can sit at any depth in
  a block tree. Every reference still lands in the owning collection's `_rels`
  table as an `audiences_id` row, so the hook scans those tables instead of
  walking dynamic, deeply-nested field paths.
- **Generic table discovery** — the hook queries
  `information_schema.columns` for every table with an `audiences_id` column
  (excluding `payload_locked_documents_rels`). A new collection that adds
  audience targeting is protected automatically, with no edit to this hook.
- **Two states block deletion** — the live `_rels` row (published / last-written
  state served publicly) **and** the latest version's `_rels` row (the current
  draft an editor is working on). Deletion is allowed only once the audience is
  removed from both. (Drafts write only to the `_v` tables, so the version
  check is required — see `docs/payload_docs/105.drafts.md`.)
- **Superseded versions do not block** — the version check joins
  `_<x>_v_rels` to `_<x>_v` filtered on `latest = true`. References surviving
  only in older, superseded versions are ignored, so "change the usage away"
  actually unblocks deletion instead of blocking it forever on history.
- **Transaction-bound reads** — the hook resolves the request's transaction
  drizzle instance (`payload.db.sessions[transactionID]?.db`, falling back to
  `payload.db.drizzle`) so reads see the in-flight transaction.
- **Actionable error** — thrown as a `409` `APIError` with `isPublic: true` so
  the admin surfaces the message (a bare `Error` shows a generic "Something went
  wrong" toast). It names the 5 most recently updated referencing documents by
  title and collection label, with an "and N more" suffix, so the editor knows
  where to remove the references.

## Resolution flow

The resolve step is **scoped to the audiences a doc actually references**, so
its per-request cost is O(audiences referenced by this doc) — typically single
digits — and independent of the total audience count, which can run to tens of
thousands of one-off audiences. A given page only references the handful of
audiences authors attached to *its* blocks and variant fields; match status
against the rest is irrelevant to rendering it, and never enters the hot path or
the cache key.

1. Fetch the raw doc, cached by slug (audience-independent, shared across all
   viewers of the slug).
2. `collectAudienceRefs(doc)` — walk the doc for every audience id referenced
   under `*AudVar[].audiences` or `audienceTargeting`.
3. Load only those audiences by id, then only the parameters their rules
   reference by id — per-id cache, one batched multi-get each.
4. Evaluate only those audiences against the request's `AudienceContext` →
   `matchedAudienceIds` (⊆ refs).
5. `resolveDocAudiences` — pick the best `*AudVar` variant by specificity
   (= leaf count of its matching audience) with editor-order tiebreak; drop
   `audienceTargeting` blocks whose audiences did not match.

The evaluator (`src/federation/audiences/evaluator.ts`) is a pure synchronous
tree walk; `resolveDocAudiences` is pure once audiences + parameters are loaded.
The whole resolve unit (`collectAudienceRefs` → scoped match →
`resolveDocAudiences`, in `resolveForAudience.ts`) must stay under 10 ms with the
collection at tens of thousands of audiences;
`tests/int/audiences/scoped-resolution.int.spec.ts` enforces it.

## Caching

Two cache tiers, both hook-invalidated:

- **Raw doc by slug** — `public/<collection>/slug/<slug>` (no audience in the
  key), shared across all viewers and cleared by a page edit via the
  cache-invalidation hook.
- **Per-id audiences / parameters** — `public/<collection>/id/<id>`, the same
  keys the generated loaders and `afterChange`/`afterDelete` hooks already use
  (`audiences = ['id','slug']`, `audience-parameters = ['id','key']`). Editing
  one audience clears exactly that entry; the rest stay warm.

The resolve runs per request after the raw-doc cache hit. An additional
resolved-output cache is intentionally **not** added — keying it on the viewer's
`AudienceContext` would churn the key per viewer for a sub-millisecond saving. If
profiling ever justifies it, key on `refs ∩ matched` (small and stable), never
the global matched set. See CLAUDE.md › *Flushing The Cache During Development*
for the Redis-restart workaround when iterating on audience definitions.

## Default parameters

The parameters every environment ships with. The five `member*` rows are seeded
by `src/migrations/20260602_071139_seed_audience_parameters.ts`; `currentTime`
was added through the admin UI and is **not** captured by any seed migration, so
a freshly-migrated environment will not have it until it is recreated (some
`member*` labels were also edited in-app after seeding — the labels below are the
live values).

| Key | Label (zh) | Type | Source | Provider | Meaning |
| --- | --- | --- | --- | --- | --- |
| `memberLevel` | 会员等级 | enum (Options) | wire | — | Marriott Bonvoy member level; value is the level code, aligned with the `member-levels` dictionary. |
| `memberPointsBalance` | 会员积分余额 | number | wire | — | Member's current available points balance (integer). |
| `memberNightsNextLevel` | 会员升级所需房晚数 | number | wire | — | Remaining nights to reach the next level; `0` at the highest level. |
| `memberDaysSinceJoining` | 会员加入天数 | number | wire | — | Cumulative days since the member joined (integer, from join date). |
| `memberCountry` | 会员注册国家 | text | wire | — | Country/region from the member profile address; ISO 3166-1 alpha-2 (e.g. `CN`, `GB`), from `address.country.code`. |
| `currentTime` | 时间窗 | dateTime | server | `currentDateTime` | Server-computed current UTC time; for time-window publishing (e.g. an activity page that goes live in the future). |

`memberLevel` option values (case-insensitive wire identifiers):

| Value | Label (zh) |
| --- | --- |
| `BASIC` | 会员 |
| `SILVER` | 银卡会员 |
| `GOLD` | 金卡会员 |
| `PLATINUM` | 白金卡会员 |
| `TITANIUM` | 钛金卡会员 |
| `AMBASSADOR` | 大使卡会员 |

## Adding a new parameter

1. Create the row in the admin `Audience › Audience Parameters` list.
2. Pick `type` (and `options` if `enum`).
3. Save. The new key is immediately available to rule authors (the
   `audience-parameters` cache invalidates on write) and to frontends via
   the `audienceParameters` discovery query.

No code change, no migration, no SDL bump — `AudienceContext` is `JSON` so
new keys flow through automatically.
