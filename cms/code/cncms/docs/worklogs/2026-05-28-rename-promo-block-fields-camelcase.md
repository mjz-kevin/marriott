# 2026-05-28 — Rename Promo block fields to camelCase, fix campaignTemplate resolver

## Problem

Colleague reported `cncms.campaignTemplate(slug: "campaign-8").pageSections[*].PromoBannerSections` returning `null` from `/api/subgraph` while the same data was present on the REST endpoint. Investigation surfaced two independent bugs.

1. **Spaced field names in 4 campaign blocks.** Block configs declared `name: 'Promo Banner Sections'` (and three siblings: `'Promo Content Sections'`, `'Card Sections'`, `'Tab container sections'`). Payload's `formatName()` strips spaces silently to produce a GraphQL-safe identifier (`PromoBannerSections`), but the REST/DB layer keeps the literal spaced key. Payload's own built-in GraphQL bridges this asymmetry via `formattedNameResolver` (attaches the raw `Field` to `extensions.field` and emits an explicit `resolve: parent => parent[field.name]`), but our subgraph generator runs `printType(...)` on the schema — which drops the `resolve` function. Default field resolvers then read `parent[sdlName]` → `undefined` → field returns `null` from the subgraph. Payload's typings already document the rule (`Field.name` TSDoc in `docs/payload_src/packages/payload/src/fields/config/types.ts`: *"Must be alphanumeric and cannot contain ' . '"*) but it's not enforced at runtime.

2. **Resolver name mismatch in `campaign-pages.queries.ts`.** typeDefs declared `campaignTemplate(slug:...): CampTemplate` but the resolver key was `campaign:`. Codegen's `useIndexSignature: true` (`src/federation/codegen.ts:17`) wraps every resolver type in `WithIndex<T> = T & Record<string, any>`, so `tsc` accepts any string key and the typo passed unnoticed. Apollo fell back to the default `_parent.campaignTemplate` resolver, returning `undefined` → null for the entire query.

## Solutions

1. **Renamed all four field configs to lowerCamelCase** (`promoBannerSections`, `promoContentSections`, `cardSections`, `tabContainerSections`) — `src/blocks/campaign/{PromoBanner,PromoContent,PromoCard,PromoTabs}/config.ts`. Ran `pnpm generate:all`; all generated artifacts updated cleanly. Derived type names (`PromoBanner_PromoBannerSections`, `PromoCard_CardSections`, etc.) are unchanged because Payload's `toWords(name, capitalize=true)` collapses both inputs to the same PascalCase intermediate.

2. **Renamed the resolver key** `campaign:` → `campaignTemplate:` in `src/federation/queries/campaign-pages/campaign-pages.queries.ts`.

3. **Added a one-line rule to AGENTS.md** under `## Fields`: field `name` must be lowerCamelCase, per Payload's `Field.name` TSDoc (alphanumeric only).

End-to-end verification: deleted and re-seeded `campaign-8` in the worktree DB, queried `/api/subgraph` — `promoBannerSections` / `promoContentSections` populated with the full nested block tree (PromoHeader / PromoContent / PromoFooter + CouponCard / PromoImage / PromoTabs), matching the REST response shape exactly.

## Notes

- **`pnpm migration:drift` exits clean.** For `blocks`-type fields, the field name is not a DB column identifier — it's a *value* stored in the `path` text column of the `_*_blocks_*` join tables. Renaming the field doesn't change the schema at all; existing rows just become unreachable (the new code reads by `path='promoBannerSections'`, the old rows have `path='Promo Banner Sections'`).
- **Data migration shipped:** `src/migrations/20260528_121454_rewrite_promo_block_paths.ts`. Pure data, no DDL — `pnpm migration:drift` stays clean because the runtime schema didn't change. Uses a PL/pgSQL `DO` block that walks every `public.*` table with a `_path` column and runs `replace()` on each of the four old segments. Idempotent (`WHERE _path LIKE '%<old>%'` filter), so re-applying on an env that's already been migrated is a no-op. Down() reverses the replacement.
- **Why the existing TSC didn't catch the resolver typo.** `useIndexSignature: true` in `src/federation/codegen.ts` makes every resolver type permissive. Tightening this is a separate cleanup — flipping to `false` and re-typing `base-schema.ts` / federation glue with `Partial<Resolvers>` would turn typos like this into compile errors. Out of scope here.
- **Tests.** `pnpm lint:tsc` clean, `pnpm lint` clean (539 pre-existing warnings, 0 errors), `pnpm test` (integration) 109/109 passing. `pnpm test:e2e` failed at the Playwright `webServer` startup step (port 3000 conflict with a separate dev server in the main repo — unrelated to this branch).
