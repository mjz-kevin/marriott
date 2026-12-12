# Custom GraphQL Queries

Kun: docs WIP

This project exposes a custom Apollo subgraph at `/api/subgraph`
alongside Payload's built-in GraphQL at `/api/graphql`. The subgraph is being
used by UXL router to expose to frontend and interact with other services in the
super graph. This subgraph is designed to be compliant with Apollo Federation v2.

## Two GraphQL Endpoints

1. **`/api/graphql`** - Payload's auto-generated GraphQL API
   - Used for admin panel and internal tools.
   - All collections, globals, and auth exposed automatically.
   - Can be extended with custom queries/mutations via `payload.config.ts`.
   - Custom admin queries are defined in `src/queries/` directory.

2. **`/api/subgraph`** - Custom Apollo subgraph
   - Hand-crafted schema exposing only selected entities.
   - High performance, caching enabled.
   - Type-safe with drift prevention via codegen.
   - Custom subgraph queries are defined in `src/federation/` directory.

## Creating Subgraph Queries

Subgraph query modules should import native Payload entity SDL/resolvers from
`PayloadNativeTypes` instead of redefining entity types inline.

### File Structure

```plain
src/federation/
├── base-schema.ts                               # Apollo Federation directives, scalars, root Query
├── queries/
│   ├── page-layouts/
│   │   └── page-layouts.queries.ts              # Query module using native entity imports
│   └── index.ts                                 # Barrel file merging all queries + imported entities
├── types.ts                                     # defineFedQuery + QueryModule types
├── subgraph.ts                                  # Schema builder
└── generated/
    ├── payload-entity-typedefs.ts               # Generated native Payload SDL slices
    ├── payload-native-types.ts                  # Generated native { typeDefs, resolvers } import registry
    ├── payload-codegen-mappers.ts               # Generated codegen mappers
    └── resolvers-types.ts                       # Generated resolver types (DO NOT EDIT)
```

### Creating a New Subgraph Query

1. **Create a query file** in `src/federation/queries/[module]/[name].queries.ts`:

```typescript
// src/federation/queries/page-layouts/page-layouts.queries.ts
import { gql } from 'graphql-tag'
import { defineFedQuery } from '@/federation/types'
import { PayloadNativeTypes } from '@/federation/generated/payload-native-types'

export default defineFedQuery({
  // Import native Payload entity typeDefs + resolvers (including __resolveReference)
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
          depth: 1,
          limit: 1,
          overrideAccess: true,
        })

        return result.docs[0] ?? null
      },
    },
  },
})
```

If you later add a `Product` collection and run native subgraph artifact generation,
the pattern is the same:

```typescript
imports: [PayloadNativeTypes.CNCmsProduct]
```

2. **Import in barrel file** (`src/federation/queries/index.ts`):

```typescript
import pageLayoutsQueries from './page-layouts/page-layouts.queries'

const modules = [pageLayoutsQueries]
const importedEntities = [...new Set(modules.flatMap((m) => m.imports ?? []))]

export const typeDefs: DocumentNode[] = [
  ...importedEntities.map((entity) => entity.typeDefs),
  ...modules.map((m) => m.typeDefs),
]
```

3. **Generate artifacts**:

```bash
pnpm generate:all
```

4. **Verify types**:

```bash
pnpm lint:tsc
```

## Drift Prevention

`src/federation/codegen.ts` uses generated mappers from
`src/federation/generated/payload-codegen-mappers.ts`:

```typescript
import { payloadCodegenMappers } from './generated/payload-codegen-mappers'

config: {
  mappers: {
    ...payloadCodegenMappers,
  },
}
```

This means:

- The `PageLayout` resolver's `parent` parameter is typed as Payload's `PageLayout` type.
- If SDL declares a field that doesn't exist in Payload -> TypeScript error.
- If field name has a typo -> TypeScript error.
- If return type mismatches -> TypeScript error.

**Example of drift prevention:**

```typescript
// ❌ TypeScript error: 'foo' doesn't exist on PageLayout
slug: (parent) => parent.foo

// ❌ TypeScript error: 'slgu' is not a valid field resolver
slgu: (parent) => parent.slug

// ❌ TypeScript error: string not assignable to number
id: (parent) => String(parent.id)
```

## Apollo Federation 2 Directives

Use Apollo Federation v2 directives to define entity relationships:

```graphql
# Make a type a federation entity
type Product @key(fields: "id") {
  id: Int!
}

# Mark fields as external (defined by another subgraph)
type Review @key(fields: "id") {
  id: Int!
  product: Product @external
}

# Share a field across subgraphs
type Product @key(fields: "id") {
  id: Int! @shareable
}
```

## Naming Conventions

Follow Marriott naming conventions (see `docs/marriott_docs/marriott-naming-conventions.md`):

- Field names: `camelCase` (e.g., `createdDateTime`, `productId`)
- Type names: `UpperCamelCase` (e.g., `ProductQuery`, `MediaAsset`)
- ID suffix: `Id` with uppercase I, lowercase d
- Boolean suffix: `Ind` (e.g., `activeInd`, `enabledInd`)
- DateTime suffix: `DateTime` not `Timestamp` or `Dt`

Every subgraph type name is also prefixed with `CNCms` to avoid collisions in
the UXL China Router. Use the prefixed name in hand-written SDL and imports
(`PayloadNativeTypes.CNCmsPageLayout`, `type CNCmsPaginatedPageLayouts`) — write
the literal name, not `${NAMESPACE_PREFIX}` interpolation. The `cncms` namespace
field, scalars, and `CNCmsQuery` are not re-prefixed. See
[Type Namespacing](./payload-native-resolvers.md#type-namespacing-cncms-prefix).

## Access Control in Subgraph Resolvers

Subgraph resolvers should use `overrideAccess: true` since they're called by Apollo Router/Gateway (administrative operations):

```typescript
// ✅ Correct: Bypass access control for subgraph service
return payload.findByID({
  collection: 'page-layouts',
  id: ref.id,
  overrideAccess: true,
})

// ❌ Wrong: Access control may block Gateway requests
return payload.findByID({
  collection: 'page-layouts',
  id: ref.id,
  overrideAccess: false,
})
```

## Gotcha: `depth` in custom resolvers

Payload docs state: "Relationships will only populate down to the specified depth..." (`docs/payload_docs/57.querying-your-documents.md`).

- `depth: 0` returns scalar IDs for relationship/upload fields (for example `image: 1`).
- `depth: 1` returns populated objects for first-level relationships (for example `image: { id, ... }`).
- In custom subgraph resolvers, GraphQL does not auto-fetch by ID. If you return `image: 1`, the nested selection `image { id ... }` can fail because GraphQL receives a number, not an object.
- This is the key shape mismatch (`1` vs `{ id: 1 }` / populated doc), not just "relationship field" by itself.
- Default depth is `2` if omitted (`docs/payload_docs/59.depth.md`), but set depth explicitly in subgraph resolvers for predictable behavior.

## Testing Subgraph Queries

Test the subgraph endpoint:

```bash
# Introspect subgraph schema
curl -X POST http://localhost:3000/api/subgraph \
  -H 'Content-Type: application/json' \
  -d '{"query":"{ _service { sdl } }"}'

# Test a query
curl -X POST http://localhost:3000/api/subgraph \
  -H 'Content-Type: application/json' \
  -d '{"query":"{ cncms { pageLayout(slug: \"home\") { id slug } } }"}'
```
