import type { GraphQLField } from 'graphql'

import type { SingularLabel, SubgraphFieldPolicy } from './types'

const BUILTIN_SCALAR_NAMES = new Set(['String', 'Int', 'Float', 'Boolean', 'ID'])

/**
 * Reserved Payload field-name suffix that opts a field out of the federation
 * subgraph SDL and out of auto-generated nested resolvers. Used by
 * `audienceVariantsField()` for `<name>AudVar` sibling arrays.
 *
 * Why a name suffix instead of `custom.subgraph.hidden`: Payload's GraphQL
 * builder (`fieldToSchemaMap.formattedNameResolver`) only attaches the
 * Payload field config to `extensions.field` when the field name had to be
 * re-formatted, so for normal fields we cannot read `field.custom` from the
 * GraphQL schema. The reserved suffix is documented in AGENTS.md.
 *
 * Why so terse: array tables auto-derive identifiers as
 * `<parent>_<...>_<arrayName>_<index|fk>`, which can blow past Postgres' 63-
 * char limit when nested under version-table prefixes. A short reserved
 * stem keeps the auto-derived identifiers under the limit without forcing
 * dbName overrides at every nesting site.
 */
export const HIDDEN_FIELD_SUFFIX = 'AudVar'

/**
 * Exact field names always stripped from the subgraph. Used by the
 * audience-targeting helper (`withAudienceTargeting`) — the targeting field
 * is read only by the server-side audience filter, never by the public API,
 * so it must not appear in the subgraph SDL.
 */
export const HIDDEN_FIELD_NAMES = new Set<string>(['audienceTargeting'])

/**
 * Field names always stripped from the public subgraph regardless of per-collection config:
 * the drafts status enum, the publication workflow status, and Payload auth fields
 * (defense-in-depth — these internal/lifecycle fields must never reach a public consumer
 * even if a collection were accidentally exposed/keyed).
 */
export const ALWAYS_STRIP_FIELD_NAMES = new Set<string>([
  '_status',
  'workflowStatus',
  'hash',
  'salt',
  'password',
  'resetPasswordToken',
  'resetPasswordExpiration',
  'apiKey',
  'enableAPIKey',
  'loginAttempts',
  'lockUntil',
  'sessions',
])

/**
 * Auto-injected fields hidden from the public subgraph by default. Covers both Payload-injected
 * fields (no authored field definition) and project-level shared field helpers that are internal
 * lifecycle metadata not meant for public consumers:
 * - `createdAt`/`updatedAt`: Payload timestamps, on every collection.
 * - `prefix`: Payload upload storage path, on upload collections.
 * - `lastPublishedAt`/`lastPublishedBy`/`lastUpdatedBy`: publication workflow fields added by
 *   shared field helpers in `src/fields/`. Internal editorial metadata — not useful to API consumers.
 *   (`lastPublishedBy`/`lastUpdatedBy` are also hidden by the relationship-deny rule since `users`
 *   is not exposed, but listing them here makes the intent explicit and future-proofs against
 *   `users` ever gaining `exposed: true`.)
 *
 * Stripped by name where present, harmless where absent — so a collection no longer has to list
 * them in `custom.subgraph.hiddenFields`. Unlike the security set above this is a project default,
 * not a hard requirement: expose one globally by removing it here, or per-collection via
 * `hiddenFields: [{ field, hidden: false }]`.
 *
 * `id` is deliberately NOT in this set: it is the federation `@key(fields: "id")` and the
 * handle the App team resolves entities by, so it must stay on every exposed type
 * (render-native-typedefs throws if a keyed type lacks it).
 */
export const AUTO_INJECTED_HIDDEN_FIELD_NAMES = new Set<string>([
  'createdAt',
  'updatedAt',
  'prefix',
  'lastPublishedAt',
  'lastPublishedBy',
  'lastUpdatedBy',
])

/**
 * Returns true when a Payload field opts out of the federation subgraph for the given type's
 * policy. Hidden fields are omitted from the printed SDL, from dependency traversal, and from
 * auto-generated nested resolvers. They remain editable in the admin UI and visible to Payload's
 * own GraphQL/REST endpoints. Hiding sources, in order:
 * 1. the reserved `AudVar` suffix / `audienceTargeting` name (audience system);
 * 2. always-stripped names (`_status` + auth fields);
 * 3. per-type hidden names (auto-injected defaults + `hiddenFields`, minus re-enables);
 * 4. relationship/upload default-deny — a relation is kept only when every `relationTo` target
 *    is an `exposed` collection, so author/user/internal relations never appear.
 */
export function isFieldHiddenFromSubgraph(
  field: GraphQLField<unknown, unknown>,
  policy: SubgraphFieldPolicy,
): boolean {
  if (HIDDEN_FIELD_NAMES.has(field.name)) return true
  if (field.name.endsWith(HIDDEN_FIELD_SUFFIX) && field.name !== HIDDEN_FIELD_SUFFIX) return true
  if (policy.alwaysStrip.has(field.name)) return true
  if (policy.explicitHiddenFieldNames.has(field.name)) return true

  const fieldConfig = field.extensions?.field as
    | { type?: unknown; relationTo?: unknown }
    | undefined
  if (fieldConfig && (fieldConfig.type === 'relationship' || fieldConfig.type === 'upload')) {
    const targets = Array.isArray(fieldConfig.relationTo)
      ? fieldConfig.relationTo
      : [fieldConfig.relationTo]
    const allExposed = targets.every(
      (target) => typeof target === 'string' && policy.exposedCollectionSlugs.has(target),
    )
    if (!allExposed) return true
  }

  return false
}

/**
 * Converts a slug-like value into a GraphQL-compatible PascalCase type name.
 * @example
 * Input: "page-layouts"
 * Output: "PageLayouts"
 */
export function toPascalCase(value: string): string {
  const parts = value.match(/[A-Za-z0-9]+/g) ?? []
  return parts.map((part) => part[0].toUpperCase() + part.slice(1)).join('')
}

/**
 * Returns the first localized singular label string when labels are configured as an object map.
 * @example
 * Input: { en: "User", fr: "Utilisateur" }
 * Output: "User"
 */
export function resolveSingularLabel(value: SingularLabel): string | null {
  if (typeof value === 'string') return value
  if (!value || typeof value !== 'object') return null

  const first = Object.values(value)[0]
  return typeof first === 'string' ? first : null
}

/**
 * Resolves the GraphQL type name for a Payload entity using graphQL.singularName, labels, then slug fallback.
 * @example
 * Input: { slug: "media", graphQL: { singularName: "MediaAsset" } }
 * Output: "MediaAsset"
 */
export function resolveTypeName(entity: {
  slug: string
  graphQL?: false | { singularName?: string | null }
  labels?: { singular?: SingularLabel }
}): string {
  const configuredName = entity.graphQL === false ? null : (entity.graphQL?.singularName ?? null)
  const rawName = configuredName ?? resolveSingularLabel(entity.labels?.singular) ?? entity.slug

  return toPascalCase(rawName)
}

// /**
//  * Resolves the generated Payload TypeScript interface name for a collection slug.
//  * Payload singularizes the final slug segment for collection model names.
//  * @example
//  * Input: "camp-templates"
//  * Output: "CampTemplate"
//  */
// export function resolvePayloadCollectionTypeName(slug: string): string {
//   const segments = slug.split('-')
//   const lastSegment = segments.at(-1)

//   if (lastSegment) {
//     segments[segments.length - 1] = singularizeSlugSegment(lastSegment)
//   }

//   return toPascalCase(segments.join('-'))
// }

// function singularizeSlugSegment(segment: string): string {
//   if (segment === 'media') return segment
//   if (segment.endsWith('ies')) return `${segment.slice(0, -3)}y`
//   if (segment.endsWith('s')) return segment.slice(0, -1)

//   return segment
// }

/**
 * Renders an object key without quotes when valid, otherwise as a JSON string literal.
 * @example
 * Input: "PageLayout"
 * Output: "PageLayout"
 */
export function renderKey(name: string): string {
  return /^[$A-Z_][0-9A-Z_$]*$/i.test(name) ? name : JSON.stringify(name)
}

/**
 * Converts a PascalCase name to lowerCamelCase for generated export identifiers.
 * @example
 * Input: "PageLayout"
 * Output: "pageLayout"
 */
export function toLowerCamelCase(name: string): string {
  if (!name) return name
  return name[0].toLowerCase() + name.slice(1)
}

/**
 * Escapes template-literal-sensitive characters before writing SDL into generated gql template strings.
 * @example
 * Input: "type X { note: String `raw` }"
 * Output: "type X { note: String \\`raw\\` }"
 */
export function escapeForTemplateLiteral(content: string): string {
  return content.replace(/\\/g, '\\\\').replace(/`/g, '\\`').replace(/\$\{/g, '\\${')
}

/**
 * Skips built-in/introspection GraphQL types that should not be emitted into generated SDL files.
 * @example
 * Input: "__Schema"
 * Output: true
 */
export function shouldSkipTypeName(typeName: string): boolean {
  return typeName.startsWith('__') || BUILTIN_SCALAR_NAMES.has(typeName)
}
