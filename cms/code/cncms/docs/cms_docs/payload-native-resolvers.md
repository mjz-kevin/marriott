# Payload Native Resolvers

This document explains how to use the generated Payload-native federation
artifacts in this CMS.

The short version: our Payload collections are the source of truth, and the
native-resolver generator turns those collection types into reusable federation
building blocks. Query modules should import those generated building blocks
instead of re-creating native entity SDL or resolver wiring by hand.

Usually, Payload Native Resolvers are used by auto-generated resolvers under src/federation/generated/

`PageLayout` is only one example. The workflow is generic and is expected to be
used for many more Payload-native collection types over time.

## What This Covers

This manual is about the generated federation layer around these files:

- `src/federation/scripts/generate-payload-native-resolvers.ts`
- `src/federation/generated/payload-reference-resolvers.ts`
- `src/federation/generated/payload-native-types.ts`
- `src/federation/generated/payload-entity-typedefs.ts`
- `src/federation/generated/payload-codegen-mappers.ts`

Use this doc when you are:

- adding a new subgraph query for a Payload-native collection type,
- checking whether native entity wiring is already generated,
- deciding what belongs in generated imports vs custom query modules.

## Main Idea

When a query module imports `PayloadNativeTypes.<Type>`, it is
importing generated native federation support for that Payload type family.

That generated support already covers the common native plumbing:

- native SDL for the Payload type and its generated dependencies,
- generated `__resolveReference` resolvers for Payload entities,
- generated relationship field resolvers for single-collection
  relationship/upload fields,
- generated block-union `__resolveType` resolvers where needed,
- codegen mapper support so resolvers line up with `src/generated/payload-types.ts`.

Because of that, custom query modules should stay focused on custom query
behavior:

- define the query field,
- implement the root resolver,
- import the right generated native bundle,
- avoid duplicating native entity resolver logic.

## Generated Artifacts

The command `pnpm generate:subgraph-payload-resolvers` writes these files:

### `src/federation/generated/payload-reference-resolvers.ts`

Maps federation entity type names to shared Payload collection
`findByID`-style reference resolvers.

### `src/federation/generated/payload-native-types.ts`

Exports import bundles such as `PayloadNativeTypes.CNCmsPageLayout` (keys are
namespace-prefixed — see [Type Namespacing](#type-namespacing-cncms-prefix)).

Each bundle combines:

- the right generated SDL,
- native entity resolvers,
- generated relationship field resolvers where needed,
- generated union resolvers when needed.

### `src/federation/generated/payload-entity-typedefs.ts`

Contains the canonical generated SDL nodes for Payload-native types and their
dependencies.

### `src/federation/generated/payload-codegen-mappers.ts`

Connects GraphQL type names to `src/generated/payload-types.ts` so subgraph resolver
typing stays aligned with the Payload schema.

## Type Namespacing (`CNCms` prefix)

Every GraphQL type our subgraph defines is prefixed with `NAMESPACE_PREFIX = 'CNCms'`
so it does not collide with types owned by other services federated into the UXL
China Router. Our queries already sit under the `cncms` sub-query, but type names
live in the router's global type namespace and would otherwise clash.

Decisions:

- **What gets prefixed:** every object/enum/union/input/interface type
  (`PageLayout` → `CNCmsPageLayout`, `Hero` → `CNCmsHero`,
  `PaginatedPageLayouts` → `CNCmsPaginatedPageLayouts`, including nested block /
  group / enum / union types).
- **What does not:** built-in scalars, the custom scalars `JSON` / `DateTime` /
  `EmailAddress`, the federation root `Query`, and `CNCmsQuery` (already carries
  the namespace and is the `cncms` entry point). Field names, argument names,
  enum **values**, and block `blockType` discriminator values are unchanged.
- **Subgraph-facing only — no Payload-world rename:** `resolveTypeName()` still
  looks types up in Payload's schema by their real (unprefixed) names; the prefix
  is applied only when a name is **emitted** into a generated artifact. Collection
  slugs, field configs, `src/generated/payload-types.ts`, the Drizzle schema, and
  migrations are untouched, so the change needs **no database migration**.
- **Where the constant lives:** `NAMESPACE_PREFIX` is defined in the leaf
  `src/federation/subgraph-tools/namespace.ts` and re-exported from `subgraph.ts`.
  It must live in the leaf so build-time generators can import the helpers without
  pulling in `subgraph.ts`'s runtime query graph — importing that graph mid-regen
  crashes on the stale generated files (`Cannot read properties of undefined`).
- **SDL rename is AST-based, not string replacement:** `namespaceTypesInSDL()`
  parses the printed SDL and renames only type-definition names and `NamedType`
  references, driven by the known set of our non-scalar type names from the live
  Payload schema. Field names, args, enum values, and descriptions are in other
  AST positions and are never touched. A regex whole-word replace was rejected —
  it silently corrupts enum values / descriptions that happen to match a type name.
- **Discrete (non-SDL) sites use exact prefixing** via `namespaceType(name)`:
  `PayloadNativeTypes` outer keys, resolver-map keys, reference-resolver keys,
  codegen-mapper keys, and block-union `__resolveType` return values.
- **Codegen mapper direction:** GraphQL `CNCmsCampTemplate` → Payload TS type
  `CampTemplate` (the Payload model name stays unprefixed).
- **Hand-written query modules use literal `CNCms*` names**, not
  `gql\`...${NAMESPACE_PREFIX}...\`` interpolation — codegen's static
  `graphql-tag-pluck` cannot evaluate JS, so an interpolated prefix breaks type
  generation.
- **Consumers must use prefixed type references:** any `... on <Type>` inline
  fragment, named fragment, or `__typename` check becomes `... on CNCms<Type>`.
  Field-only queries (e.g. `cncms { pageLayout { slug } }`) are unaffected.
- **External coordination:** because `@key` entity types are renamed, the China
  Router supergraph composition must be recomposed against the `CNCms*` entity
  names, or federation entity resolution breaks. This is outside this repo.

## Normal Workflow

Use this workflow when adding or changing a custom subgraph query backed by a
Payload collection.

1. Update the Payload collection schema first.
2. Run `pnpm generate:subgraph-payload-resolvers`.
3. Import `PayloadNativeTypes.<Type>` in the query module.
4. Write only the custom query SDL and custom resolver logic.
5. Run `pnpm generate:subgraph-types`.
6. Run `pnpm lint:tsc`.

If the change is broader, `pnpm generate:all` is the safer one-command refresh.

## Query Module Pattern

This is the intended pattern for custom subgraph query modules:

```typescript
import { gql } from 'graphql-tag'
import { defineFedQuery } from '@/federation/types'
import { PayloadNativeTypes } from '@/federation/generated/payload-native-types'

export default defineFedQuery({
  imports: [PayloadNativeTypes.CNCmsPageLayout],
  typeDefs: gql`
    extend type CNCmsQuery {
      pageLayout(slug: String!): CNCmsPageLayout
    }
  `,
  resolvers: {
    CNCmsQuery: {
      pageLayout: async (_parent, { slug }, { payload }) => {
        const result = await payload.find({
          collection: 'page-layouts',
          where: { slug: { equals: slug } },
          depth: 0,
          limit: 1,
          overrideAccess: true,
        })

        return result.docs[0] ?? null
      },
    },
  },
})
```

The important point is not `PageLayout` itself. The important point is the
pattern:

- import the generated native bundle for the collection type,
- keep the query module small,
- let the generated layer handle native entity plumbing.

The same approach should apply to future collection types such as product,
article, campaign, or other Payload-native entities added to the subgraph.

## What Belongs In Generated Imports

Generated imports should own native Payload type wiring.

That usually means:

- native entity SDL,
- entity reference resolution,
- relationship field resolution for `depth: 0` Payload relation values,
- generated union resolution for Payload block structures,
- type-to-Payload mapping for GraphQL codegen.

## Relationship Field Resolvers

Payload's built-in GraphQL layer can work with `depth: 0` because it generates
field resolvers for relationship fields. Our federation native-resolver
generator now mirrors that pattern for single-collection relationship/upload
fields.

Those generated relationship/upload field resolvers route through
`resolvePayloadCollectionRelation(...)`, which calls the shared request loader
path. Request-scoped DataLoader is enabled by default via
`DEFAULT_DATA_LOADER_POLICY = { enabled: true }` in
`src/plugins/cache-manager/config.ts`, unless a collection opts out through
`custom.cache.dataLoader.enabled: false`.

That means a generated bundle such as
`PayloadNativeTypes.CNCmsPageLayout` now includes resolvers like:

- `ImageCTABlock.image`
- `PageMetaBlock.headerImage`
- `PageMetaBlock.backgroundImage`

These field resolvers should route through the shared request loader path and
accept all of these input shapes from Payload Local API reads:

- raw id like `1`
- reference object like `{ id: 1 }`
- already hydrated document object

The generated field resolver normalizes the value and loads the document
through the shared loader when needed.

This is why custom root resolvers can keep using `depth: 0` while still letting
nested GraphQL relation fields resolve correctly.

The generator also merges all generated resolver concerns for the same
type into one resolver object. That matters when a type needs both federation
entity behavior such as `__resolveReference` and generated field resolvers on
the same type name.

## Current Implementation

This is the current implementation split for native relationship field
resolution.

### Add In The Generator

- `generate-payload-native-resolvers.ts` generates the native resolver bundle
  end to end.
- Generator schema analysis collects relationship/upload field metadata
  from the Payload-generated GraphQL schema.
- The renderer for `payload-native-types.ts` emits field resolvers
  for those fields and merges them with any generated
  `__resolveReference` or `__resolveType` entries for the same type.

### Add In Shared Runtime Code

- One shared helper normalizes relation values from `depth: 0` reads.
- That helper accepts:
  - raw ids such as `1`
  - reference objects such as `{ id: 1 }`
  - already hydrated documents
- That helper loads through the shared request loader path when a lookup is
  still needed.

### Keep Out Of Query Modules

- Do not add one-off field resolvers such as `ImageCTABlock.image` in custom
  query files.
- Do not switch a root resolver to `depth: 1` just to work around missing
  generated native field resolvers.
- Do not hand-edit files in `src/federation/generated/`.

Current scope:

- single-collection relationship fields
- single-collection upload fields
- `hasMany` arrays of those values

Polymorphic relation wrappers can be added later if needed, but they are not
required for the current `PageLayout` media issue.

## What Still Belongs In Custom Query Modules

Custom query modules still own:

- root query field design,
- arguments and filtering behavior,
- caching policy for the custom query,
- custom business logic,
- any non-generated composition between multiple sources.

## What Not To Do

Avoid these patterns:

- Do not edit files in `src/federation/generated/` by hand.
- Do not redefine native Payload entity SDL inside query modules if a generated
  import already covers it.
- Do not add manual `__resolveReference` or block-union resolver logic to a
  query module unless there is a proven gap in the generator.
- Do not add manual relationship field adapters such as `ImageCTABlock.image`
  inside query modules if the generator can own them.
- Do not switch root queries to `depth: 1` just to compensate for missing
  generated relationship field resolvers.

## Practical Check Before Writing Resolvers

Before adding resolver code to a query module, ask:

1. Is this native Payload type already available in
   `PayloadNativeTypes`?
2. Is this resolver concern really custom query behavior, or is it native
   entity plumbing that should stay generated?

If it is native plumbing, prefer the generated layer.

## Related Docs

- `docs/cms_docs/custom-graphql-queries.md`
- `docs/cms_docs/subgraph-caching-strategy.md`
- `src/federation/queries/index.ts`
- `src/federation/subgraph.ts`
