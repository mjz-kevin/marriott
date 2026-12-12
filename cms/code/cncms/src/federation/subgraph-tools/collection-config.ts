/**
 * Per-collection configuration for the public Apollo Federation subgraph.
 *
 * Surfaced onto Payload's config via the module augmentation below, so `collection.custom.subgraph`
 * is type-checked and auto-completed at every collection definition site. The subgraph generator
 * (`src/federation/scripts/`) reads the same type, so the authoring surface and the codegen never
 * drift.
 *
 * Design note — field hiding is collection-level (`hiddenFields`), NOT per-field. There is
 * deliberately no `field.custom.subgraph.hidden`: hiding works by name off the *generated* SDL,
 * because the fields worth hiding are often auto-injected by Payload (timestamps, upload internals)
 * and never appear in a collection's `fields` array, so there is no field object to carry a
 * per-field flag. The common auto-injected fields (`createdAt`, `updatedAt`, `prefix`) are hidden
 * automatically (see `AUTO_INJECTED_HIDDEN_FIELD_NAMES` in the generator); `hiddenFields` is only
 * for hiding any additional field by name.
 */

/**
 * Per-collection subgraph policy — `collection.custom.subgraph`.
 * Secure by default: every flag omitted ⇒ the collection is not independently queryable,
 * not a federation entity, and not reachable by traversal.
 */
/**
 * A `hiddenFields` entry: a bare field name to hide, or `{ field, hidden }` to hide (`hidden: true`,
 * the default) or re-enable (`hidden: false`) a field. Re-enabling only applies to the auto-injected
 * defaults (`createdAt`/`updatedAt`/`prefix`); security fields (`_status`, auth) cannot be re-enabled.
 */
export type SubgraphHiddenField = string | { field: string; hidden?: boolean }

export interface CollectionSubgraphConfig {
  /**
   * Emit `@key(fields: "id")` on this type AND a `__resolveReference`, making it resolvable via
   * the federation `_entities` field (and referenceable/extendable by other subgraphs).
   *
   * Implication: when true, ANY client can fetch a document of this collection by arbitrary id
   * through `_entities`, bypassing the slug root-queries and their draft filters — i.e. the
   * collection becomes enumerable. Set true ONLY when another subgraph genuinely references this
   * entity. Independent of `exposed` (nesting) and of root queries. Default: false.
   */
  key?: boolean
  /**
   * Allow-list this collection as a relationship/upload TARGET. A relation/upload field is
   * stripped from the SDL (and its target type omitted from the schema) unless the target
   * collection sets this true.
   *
   * Implication: when true, fields pointing here survive and this type appears as a plain object
   * reachable ONLY by nesting from a parent the caller can already see. It does NOT add a root
   * query and does NOT make the type `_entities`-resolvable (that is `key`). Set true only for
   * content + media. Default: false (no type can traverse in; this type never enters the schema
   * unless a root query imports it directly).
   */
  exposed?: boolean
  /**
   * Per-field overrides for what appears in this collection's subgraph type. Each entry is a bare
   * name (hide it) or `{ field, hidden }` to hide (`true`, default) or re-enable (`false`).
   *
   * Hidden by default without any entry: the security set (`_status`, auth — these CANNOT be
   * re-enabled) and the auto-injected set (`createdAt`/`updatedAt`/`prefix` — these CAN). So
   * `[{ field: 'updatedAt', hidden: false }]` re-exposes the timestamp on one collection, and
   * `['sizes']` hides an extra upload field. This is the single field-level mechanism — there is no
   * per-field `field.custom.subgraph.hidden` (see the design note above). Default: none.
   */
  hiddenFields?: SubgraphHiddenField[]
}

declare module 'payload' {
  interface CollectionCustom {
    subgraph?: CollectionSubgraphConfig
  }
}
