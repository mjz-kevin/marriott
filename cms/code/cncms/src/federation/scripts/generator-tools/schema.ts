import { configToSchema } from '@payloadcms/graphql'
import type { SanitizedConfig } from 'payload'
import {
  getNamedType,
  isInputObjectType,
  isInterfaceType,
  isObjectType,
  isUnionType,
  type GraphQLNamedType,
  type GraphQLSchema,
} from 'graphql'
import type {
  BlockUnionResolverDefinition,
  CollectionLike,
  NativeCollectionInfo,
  NativeCollectionBuildResult,
  RelationshipFieldResolverDefinition,
  SubgraphFieldPolicy,
} from './types'
import { isFieldHiddenFromSubgraph, resolveTypeName, shouldSkipTypeName } from './utils'

/** Resolves the field-hiding policy for a given GraphQL type name during traversal. */
export type GetSubgraphPolicy = (typeName: string) => SubgraphFieldPolicy

/**
 * Collects native collection GraphQL type names and validates one-to-one mapping to collection slugs.
 * @example
 * Input: [{ slug: "media" }, { slug: "users", graphQL: { singularName: "User" } }]
 * Output: nativeTypes map containing "Media" -> { collectionSlug: "media" } and "User" -> { collectionSlug: "users" }
 */
export function collectNativeCollections(
  collections: CollectionLike[],
): NativeCollectionBuildResult {
  const nativeTypes = new Map<string, NativeCollectionInfo>()
  const resolverTypeToCollection = new Map<string, string>()

  for (const collection of collections) {
    if (collection.graphQL === false) continue

    const typeName = resolveTypeName(collection)
    const existing = nativeTypes.get(typeName)

    if (existing && existing.collectionSlug !== collection.slug) {
      throw new Error(
        `Duplicate GraphQL type name "${typeName}" for collections "${existing.collectionSlug}" and "${collection.slug}".`,
      )
    }

    nativeTypes.set(typeName, {
      collectionSlug: collection.slug,
    })
    resolverTypeToCollection.set(typeName, collection.slug)
  }

  return { nativeTypes, resolverTypeToCollection }
}

/**
 * Builds Payload's GraphQL schema object from the sanitized Payload config.
 * @example
 * Input: Sanitized Payload config object
 * Output: GraphQLSchema instance returned by configToSchema(config).schema
 */
export async function loadPayloadGraphQLSchema(config: SanitizedConfig): Promise<GraphQLSchema> {
  const { schema } = configToSchema(config)
  return schema
}

/**
 * Collects direct named-type dependencies referenced by fields, args, interfaces, union members, or input fields.
 * @example
 * Input: GraphQL type "PageLayout"
 * Output: ["Int", "String", "PageLayout_Sections", "DateTime", "PageLayout__status"]
 */
function collectDirectTypeDependencies(
  type: GraphQLNamedType,
  getPolicy: GetSubgraphPolicy,
): string[] {
  const dependencies = new Set<string>()

  if (isObjectType(type) || isInterfaceType(type)) {
    const policy = getPolicy(type.name)
    if ('getInterfaces' in type && typeof type.getInterfaces === 'function') {
      for (const implementedInterface of type.getInterfaces()) {
        dependencies.add(implementedInterface.name)
      }
    }

    for (const field of Object.values(type.getFields())) {
      if (isFieldHiddenFromSubgraph(field, policy)) continue
      dependencies.add(getNamedType(field.type).name)
      for (const arg of field.args) {
        dependencies.add(getNamedType(arg.type).name)
      }
    }

    return [...dependencies]
  }

  if (isUnionType(type)) {
    for (const unionMemberType of type.getTypes()) {
      dependencies.add(unionMemberType.name)
    }
    return [...dependencies]
  }

  if (isInputObjectType(type)) {
    for (const inputField of Object.values(type.getFields())) {
      dependencies.add(getNamedType(inputField.type).name)
    }
    return [...dependencies]
  }

  return []
}

/**
 * Traverses the schema dependency graph to compute the transitive closure of types referenced by a root type.
 * @example
 * Input: schema + rootTypeName "PageLayout"
 * Output: Set {"PageLayout", "PageLayout_Sections", "ImageCTABlock", "PageMetaBlock", "Media", "PageLayout__status", ...}
 */
export function collectReferencedTypeNames(
  schema: GraphQLSchema,
  rootTypeName: string,
  getPolicy: GetSubgraphPolicy,
): Set<string> {
  const visited = new Set<string>()
  const queue: string[] = [rootTypeName]

  while (queue.length > 0) {
    const currentTypeName = queue.pop()
    if (!currentTypeName || visited.has(currentTypeName) || shouldSkipTypeName(currentTypeName)) {
      continue
    }

    const currentType = schema.getType(currentTypeName)
    if (!currentType) {
      throw new Error(
        `Unable to find GraphQL type "${currentTypeName}" in Payload-generated schema.`,
      )
    }

    visited.add(currentTypeName)

    for (const dependencyTypeName of collectDirectTypeDependencies(currentType, getPolicy)) {
      if (!visited.has(dependencyTypeName) && !shouldSkipTypeName(dependencyTypeName)) {
        queue.push(dependencyTypeName)
      }
    }
  }

  return visited
}

/**
 * Collects the names of fields that opt out of the federation subgraph via
 * `custom.subgraph.hidden: true`. Returns an empty set for non-object types.
 *
 * The SDL printer emits the full GraphQL type (including hidden fields).
 * We post-process that text with these names to strip the hidden lines.
 */
export function collectHiddenFieldNames(
  type: GraphQLNamedType,
  policy: SubgraphFieldPolicy,
): Set<string> {
  const hidden = new Set<string>()
  if (!isObjectType(type) && !isInterfaceType(type)) return hidden
  for (const [fieldName, field] of Object.entries(type.getFields())) {
    if (isFieldHiddenFromSubgraph(field, policy)) hidden.add(fieldName)
  }
  return hidden
}

/**
 * Removes hidden fields from a printed type SDL. GraphQL's printType emits
 * one field per line (no line-breaks within a single field for the shapes
 * Payload produces), so line-based stripping is safe here. If a hidden
 * field name is not found in the SDL, we throw so the mismatch is loud
 * rather than silently producing a wrong schema.
 */
export function stripHiddenFieldsFromPrintedType(
  typeSDL: string,
  hiddenFieldNames: Set<string>,
): string {
  if (hiddenFieldNames.size === 0) return typeSDL

  const lines = typeSDL.split('\n')
  const remainingHidden = new Set(hiddenFieldNames)
  const fieldLineRegex = (name: string) => new RegExp(`^\\s*${name}\\s*[:(]`)

  const kept = lines.filter((line) => {
    for (const name of remainingHidden) {
      if (fieldLineRegex(name).test(line)) {
        remainingHidden.delete(name)
        return false
      }
    }
    return true
  })

  if (remainingHidden.size > 0) {
    throw new Error(
      `stripHiddenFieldsFromPrintedType: failed to find hidden field lines for [${[
        ...remainingHidden,
      ].join(', ')}] in printed SDL. The printType output shape may have changed.`,
    )
  }

  return kept.join('\n')
}

/**
 * Injects a federation @key directive into a type definition header while preserving interface clauses.
 * @example
 * Input: 'type Media { id: Int! }', typeName='Media'
 * Output: 'type Media @key(fields: "id") { id: Int! }'
 */
export function injectFederationKeyDirective(typeSDL: string, typeName: string): string {
  const typeHeaderRegex = new RegExp(`^type\\s+${typeName}(\\s+implements\\s+[^\\{]+)?\\s*\\{`)
  if (!typeHeaderRegex.test(typeSDL)) {
    throw new Error(`Failed to inject @key directive for type "${typeName}".`)
  }

  return typeSDL.replace(
    typeHeaderRegex,
    (_match, implementsClause = '') => `type ${typeName}${implementsClause} @key(fields: "id") {`,
  )
}

/**
 * Derives union __resolveType mappings from Payload block metadata embedded on union member extensions.
 * @example
 * Input: union members with extensions.blockSlug: "imageCTA" -> "ImageCTABlock"
 * Output: [{ unionTypeName: "PageLayout_Sections", blockTypeToGraphType: { imageCTA: "ImageCTABlock" } }]
 */
export function collectBlockUnionResolvers(
  schema: GraphQLSchema,
  referencedTypeNames: Set<string>,
): BlockUnionResolverDefinition[] {
  const unionResolvers: BlockUnionResolverDefinition[] = []

  for (const typeName of [...referencedTypeNames].sort((a, b) => a.localeCompare(b))) {
    const type = schema.getType(typeName)
    if (!type || !isUnionType(type)) continue

    const blockTypeMappings = type.getTypes().map((unionMember) => {
      const extensions = unionMember.extensions as Record<string, unknown> | undefined
      const blockSlug = extensions?.blockSlug
      if (typeof blockSlug !== 'string') return null
      return [blockSlug, unionMember.name] as const
    })

    if (blockTypeMappings.length === 0 || blockTypeMappings.some((entry) => entry === null)) {
      continue
    }

    unionResolvers.push({
      unionTypeName: typeName,
      blockTypeToGraphType: Object.fromEntries(blockTypeMappings as [string, string][]),
    })
  }

  return unionResolvers
}

/**
 * Collects generated field resolvers needed to adapt depth:0 Payload relation
 * values (for example `1` or `{ id: 1 }`) into nested GraphQL object reads.
 *
 * This currently targets single-collection relationship/upload fields, which
 * is the shape used by the page-layout block media fields.
 */
export function collectRelationshipFieldResolvers(
  schema: GraphQLSchema,
  referencedTypeNames: Set<string>,
  nativeCollectionSlugs: ReadonlySet<string>,
  getPolicy: GetSubgraphPolicy,
): RelationshipFieldResolverDefinition[] {
  const definitions: RelationshipFieldResolverDefinition[] = []

  for (const typeName of [...referencedTypeNames].sort((a, b) => a.localeCompare(b))) {
    const type = schema.getType(typeName)
    if (!type || !isObjectType(type)) continue

    const policy = getPolicy(typeName)
    for (const [fieldName, field] of Object.entries(type.getFields())) {
      if (isFieldHiddenFromSubgraph(field, policy)) continue

      const fieldExtension = field.extensions?.field
      if (!fieldExtension || typeof fieldExtension !== 'object') continue

      const fieldConfig = fieldExtension as Record<string, unknown>
      const fieldType = fieldConfig.type
      const relationTo = fieldConfig.relationTo

      if (fieldType !== 'relationship' && fieldType !== 'upload') continue
      if (typeof relationTo !== 'string') continue
      if (!nativeCollectionSlugs.has(relationTo)) continue

      definitions.push({
        collectionSlug: relationTo,
        fieldName,
        hasMany: Boolean(fieldConfig.hasMany),
        parentTypeName: typeName,
      })
    }
  }

  return definitions
}
