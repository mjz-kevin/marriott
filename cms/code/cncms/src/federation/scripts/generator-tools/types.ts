import type { CollectionSubgraphConfig } from '../../subgraph-tools/collection-config'

// Canonical subgraph config type lives in subgraph-tools (and augments Payload's `custom`); the
// generator consumes the same definition so authoring and codegen never drift.
export type { CollectionSubgraphConfig } from '../../subgraph-tools/collection-config'

export type SingularLabel = string | Record<string, string> | undefined

/**
 * Resolved per-(entity-)type hiding inputs, computed once where config is available and threaded
 * through the closure / SDL-strip / nested-resolver passes so they never disagree.
 */
export interface SubgraphFieldPolicy {
  /** Field names always stripped regardless of config (`_status` + auth defense-in-depth). */
  alwaysStrip: ReadonlySet<string>
  /** Slugs of collections that opted in as relationship/upload targets (`exposed: true`). */
  exposedCollectionSlugs: ReadonlySet<string>
  /** Per-type hidden names: auto-injected defaults + `hiddenFields` hides, minus re-enables. */
  explicitHiddenFieldNames: ReadonlySet<string>
}

export interface CollectionLike {
  slug: string
  graphQL?: false | { singularName?: string | null }
  labels?: { singular?: SingularLabel }
  custom?: { subgraph?: CollectionSubgraphConfig } & Record<string, unknown>
}

export interface NativeCollectionInfo {
  collectionSlug: string
}

export interface NativeCollectionBuildResult {
  nativeTypes: Map<string, NativeCollectionInfo>
  resolverTypeToCollection: Map<string, string>
}

export interface BlockUnionResolverDefinition {
  unionTypeName: string
  blockTypeToGraphType: Record<string, string>
}

export interface RelationshipFieldResolverDefinition {
  collectionSlug: string
  fieldName: string
  hasMany: boolean
  parentTypeName: string
}

export interface NativeTypeDefsBuildResult {
  content: string
  fullTypeDefsExportByTypeName: Map<string, string>
  nativeDependencyTypeNamesByTypeName: Map<string, string[]>
  blockUnionResolversByTypeName: Map<string, BlockUnionResolverDefinition[]>
  relationshipFieldResolversByTypeName: Map<string, RelationshipFieldResolverDefinition[]>
}
