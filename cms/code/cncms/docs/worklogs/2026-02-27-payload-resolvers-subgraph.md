# Worklog: Federation Type Contract Strategy and Reference Resolver Generation

Date: 2026-02-27

## Background

Initial question from implementation discussion:

> "sections are defined in `src/collections/PageLayouts/index.ts` ... should I just use JSON or should I use the exact deep type?"

This expanded into a larger architecture decision:

- How to model `sections` in federation (`JSON` vs explicit nested GraphQL block types).
- How to avoid hand-maintaining dozens of block field definitions in subgraph SDL.
- How to automate federation `__resolveReference` mapping from entity type to Payload collection slug.

## Key Struggles

- Tension between type-safety and maintenance:
  - Strongly typed subgraph fields improve discoverability and query ergonomics.
  - But with many fast-changing block components, manual SDL maintenance becomes expensive and drift-prone.
- Performance concern:
  - Large `sections` blobs as JSON can be heavy to parse on clients.
  - But full manual deep typing can introduce large maintenance overhead without net delivery speed gains.
- Source-of-truth ambiguity:
  - Payload generates internal GraphQL schema, but federation is a separate custom schema layer in this repo.
  - Needed a practical way to reuse Payload metadata without trying to make federation fully auto-derived from Payload runtime GraphQL.
- Resolver mapping challenge:
  - Need to generate `__resolveReference` automatically.
  - Must map GraphQL type names to Payload collection slugs correctly, including renamed subgraph entities (`UserProfile`, `MediaAsset`).

## Documentation Signals Used

Quoted project and Payload docs that drove decisions:

- `docs/cms_docs/custom-graphql-queries.md`:
  - "Hand-crafted schema exposing only selected entities"
- `docs/payload_docs/56.graphql-schema.md`:
  - "run the following command to generate the schema: `pnpm payload-graphql generate:schema`"
- `docs/payload_docs/54.graphql-overview.md`:
  - "The labels you provide for your Collections and Globals are used to name the GraphQL types that are created to correspond to your config."
- `docs/marriott_docs/uxl-schema-design-standards.md`:
  - "`JSON` - a type representing arbitrary JSON data."

## Opinionated Conclusions Reached

- Federation contract should remain deliberate, not mirror all Payload internals blindly.
- For `sections`, keeping JSON is acceptable when frontend needs most/all block fields and blocks change frequently.
- Automate repetitive parts that are deterministic:
  - `__resolveReference` generation from Payload config.
  - Entity import-based SDL reuse and resolver reuse to reduce duplicate inline declarations.
- Avoid runtime string-based type-to-collection resolution in hot paths when we can generate inlined resolvers ahead of time.

## Benefits and Drawbacks Discussed

Benefits:

- Removes repeated manual `__resolveReference` code in query modules.
- Keeps source of truth aligned with Payload config slugs.
- Catches mapping ambiguity at generation time (duplicate/unknown type mapping).
- Scales better as entity count grows.
- Keeps query modules focused on business query resolvers instead of boilerplate reference plumbing.

Drawbacks:

- Adds generated artifacts and generation step complexity.
- Requires alias configuration where subgraph names intentionally diverge from Payload names.
- Does not yet auto-generate full deep federation block SDL for all components.
- JSON-based section payload still carries client parse and payload-size tradeoffs.

## Implemented Solution

Implemented code changes in this thread:

1. Added reference resolver generator:
   - `src/federation/scripts/generate-payload-reference-resolvers.ts`
2. Added alias mapping for renamed entity types:
   - `src/federation/reference-resolver-aliases.ts`
   - `UserProfile -> User`
   - `MediaAsset -> Media`
3. Generated inlined resolver map:
   - `src/federation/generated/payload-reference-resolvers.ts`
4. Updated query modules to consume generated reference resolvers:
   - `src/federation/queries/users/users.queries.ts`
   - `src/federation/queries/media/media.queries.ts`
   - `src/federation/queries/page-layouts/page-layouts.queries.ts`
5. Added script wiring:
   - `generate:payload-resolvers-subgraph` in `package.json`
   - integrated into `generate:all`
6. Added generated native-type import registry and query-level `imports` support for deduplication:
   - moved to generated import objects in `src/federation/generated/payload-native-types.ts`
   - `imports` now accepts direct `{ typeDefs, resolvers }` objects in `src/federation/types.ts#QueryModule`
   - `src/federation/queries/index.ts` dedupes imported objects directly via reference identity
7. Updated PageLayout query to use generated import object:
   - `imports: [PayloadNativeTypes.PageLayout]`
   - updated `src/federation/queries/page-layouts/page-layouts.queries.ts` to stop embedding `type PageLayout`

## Final Architecture (Current State)

- Keep federation query modules custom and focused.
- Centralize entity reference resolution in generated map with inlined collection slugs.
- Maintain small alias layer for subgraph naming divergence.
- Support query-level `imports` to dedupe entity SDL/resolver registration when multiple modules use the same entity type.
- Continue using JSON for `sections` where full deep typed federation modeling is not worth ongoing maintenance cost.

## Next Architecture Step (If Needed)

- Build a second generator that extracts selected Payload entity/field SDL automatically (with whitelist controls), then composes those into federation modules.
- Keep strict allow-list to avoid leaking full Payload internal GraphQL surface into subgraph.

## Payload Native Generation (Current State)

### Goal

- Stop manually maintaining deep native entity SDL in federation.
- Reuse Payload GraphQL type system as the source of truth.
- Keep federation scalar ownership centralized and stable.

### Final Generator Behavior

`src/federation/scripts/generate-payload-native-resolvers.ts` now:

1. Loads Payload config (`@payload-config`).
2. Builds Payload GraphQL schema in memory via `configToSchema(config)`.
3. For each native imported entity (`PageLayout`, `Media`, `User`, etc.), computes full transitive referenced types.
4. Emits full SDL slice (root + nested object/interface/union/input/enum) into:
   - `src/federation/generated/payload-entity-typedefs.ts`
5. Injects federation directive:
   - `@key(fields: "id")` on the root native type.
6. Generates `__resolveReference` for each native type from collection slug:
   - `payload.findByID({ collection, id, depth: 0, overrideAccess: true })`
7. Detects block unions from Payload schema metadata (`extensions.blockSlug`) and emits union `__resolveType` maps automatically.
8. Generates:
   - `src/federation/generated/payload-native-types.ts`
   - `src/federation/generated/payload-reference-resolvers.ts`
   - `src/federation/generated/payload-codegen-mappers.ts`

### Why Loader Logic Exists (`loadPayloadGraphQLConfigToSchema`)

- Bare import `@payloadcms/graphql` was not reliably resolvable in this workspace (transitive dependency behavior under pnpm/payload run).
- Loader was implemented to try:
  1. bare import
  2. resolved path
  3. pnpm fallback path
- This kept generation deterministic without modifying Payload package code.

### Problems and fixes

1. Problem: generated SDL broke TS parsing.
   - Cause: GraphQL descriptions contained backticks (for example `date-time`) inside JS template literals.
   - Fix: escape template-literal-sensitive characters (`\`, `` ` ``, `${`) before writing `gql` strings.

2. Problem: subgraph build failed with duplicate scalar definitions (`DateTime`).
   - Cause: each generated native SDL slice re-declared shared scalars.
   - Fix: generator skips scalar declarations; shared scalars are defined once in `src/federation/base-schema.ts`.

3. Problem: codegen failed with `Unknown type: JSON`.
   - Cause: scalar filtering removed generated `JSON`, but base schema only declared `DateTime`.
   - Fix: add shared scalar definitions/resolvers in `src/federation/base-schema.ts` for `DateTime`, `JSON`, and `EmailAddress`.

4. Problem: `tsc` failed on generated union `__resolveType`.
   - Cause: resolver returned `string | null` instead of the literal GraphQL union type.
   - Fix: generate block maps with `as const` and typed key lookup so `__resolveType` matches codegen resolver signature.

### Final Workflow (Current)

1. Define/update Payload collections/blocks in `src/collections/**`.
2. Run:
   - `pnpm generate:types`
   - `pnpm generate:db-schema`
   - `pnpm generate:payload-resolvers-subgraph`
3. Write federation query module using imports from `PayloadNativeTypes`.
4. Run:
   - `pnpm generate:types-subgraph`
5. Implement/adjust subgraph query resolvers with generated resolver types.
6. Validate with:
   - `pnpm lint:tsc`

### Practical Impact

Benefits:
- Native type fields (including nested block unions) come from Payload schema automatically.
- Reduced manual SDL drift across subgraph query modules.
- Shared scalar contract and resolver ownership is explicit in one place (`base-schema.ts`).

Tradeoffs:
- Generator complexity increased.
- Depends on stable access to Payload GraphQL schema builder.
- Generated output size is larger because full type closure is emitted.
