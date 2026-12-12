import type { ResolverLoaders } from '@/plugins/cache-manager'

type ScalarID = number | string

interface ResolvePayloadCollectionRelationArgs {
  collection: string
  depth?: number
  loaders: ResolverLoaders
  scope?: string
  value: unknown
}

interface ResolvePayloadCollectionRelationSingleArgs extends ResolvePayloadCollectionRelationArgs {
  hasMany?: false
}

interface ResolvePayloadCollectionRelationManyArgs extends ResolvePayloadCollectionRelationArgs {
  hasMany: true
}

function toScalarID(value: unknown): null | ScalarID {
  if (typeof value === 'string') return value
  if (typeof value === 'number' && Number.isFinite(value)) return value
  return null
}

function toRecord(value: unknown): null | Record<string, unknown> {
  if (!value || typeof value !== 'object' || Array.isArray(value)) return null
  return value as Record<string, unknown>
}

function isHydratedDoc(value: Record<string, unknown>): boolean {
  return Object.keys(value).some((key) => key !== 'id' && key !== '__typename')
}

/**
 * Intended to be used by generated resolvers for resolving relationships
 * between a depth:0 Payload relationship field and the nested GraphQL object
 * shape expected by the federation schema.
 */
async function resolveSingleRelation(
  value: unknown,
  args: Omit<ResolvePayloadCollectionRelationArgs, 'hasMany' | 'value'>,
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
): Promise<any> {
  // if value is a raw id
  const scalarID = toScalarID(value)
  if (scalarID !== null) {
    return args.loaders.loadByID({
      collection: args.collection,
      id: scalarID,
      depth: args.depth ?? 0,
      scope: args.scope ?? 'public',
    })
  }

  // if value is { id: ... } or already a hydrated doc
  const record = toRecord(value)
  if (!record) return null

  const objectID = toScalarID(record.id)
  if (objectID === null) return null

  if (isHydratedDoc(record)) {
    return record
  }

  return args.loaders.loadByID({
    collection: args.collection,
    id: objectID,
    depth: args.depth ?? 0,
    scope: args.scope ?? 'public',
  })
}

/**
 * Resolves a depth:0 Payload relationship/upload field into the nested GraphQL
 * object shape expected by the federation schema.
 *
 * Supports raw ids, `{ id }` references, and already-hydrated documents for
 * single-collection relationships.
 */
export async function resolvePayloadCollectionRelation(
  args: ResolvePayloadCollectionRelationManyArgs,
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
): Promise<any[]>
export async function resolvePayloadCollectionRelation(
  args: ResolvePayloadCollectionRelationSingleArgs,
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
): Promise<any>
export async function resolvePayloadCollectionRelation(
  args: ResolvePayloadCollectionRelationManyArgs | ResolvePayloadCollectionRelationSingleArgs,
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
): Promise<any> {
  if (args.value === null || args.value === undefined) {
    return args.hasMany ? [] : null
  }

  if (args.hasMany) {
    const values = Array.isArray(args.value) ? args.value : []
    const resolved = await Promise.all(
      values.map((value) =>
        resolveSingleRelation(value, {
          collection: args.collection,
          depth: args.depth,
          loaders: args.loaders,
          scope: args.scope,
        }),
      ),
    )

    return resolved.filter((value) => value !== null)
  }

  return resolveSingleRelation(args.value, {
    collection: args.collection,
    depth: args.depth,
    loaders: args.loaders,
    scope: args.scope,
  })
}
