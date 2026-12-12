import { promises as fs } from 'node:fs'
import path from 'node:path'
import configPromise from '@payload-config'
import prettier from 'prettier'
import { buildPayloadCodegenMappersContent } from './generator-tools/render-codegen-mappers'
import { buildNativeTypeDefsContent } from './generator-tools/render-native-typedefs'
import { buildPayloadNativeTypesContent } from './generator-tools/render-native-types'
import { buildReferenceResolversContent } from './generator-tools/render-reference-resolvers'
import {
  collectNativeCollections,
  loadPayloadGraphQLSchema,
  type GetSubgraphPolicy,
} from './generator-tools/schema'
import type { CollectionLike, SubgraphFieldPolicy } from './generator-tools/types'
import { ALWAYS_STRIP_FIELD_NAMES, AUTO_INJECTED_HIDDEN_FIELD_NAMES } from './generator-tools/utils'

/**
 * Resolves absolute output paths for all generated federation files.
 * @example
 * Input: process.cwd() = "/cncms"
 * Output: { outputTypeDefsFile: "/cncms/src/federation/generated/payload-entity-typedefs.ts", ... }
 */
function getOutputPaths() {
  const outputResolverFile = path.resolve(
    process.cwd(),
    'src',
    'federation',
    'generated',
    'payload-reference-resolvers.ts',
  )
  const outputNativeFile = path.resolve(
    process.cwd(),
    'src',
    'federation',
    'generated',
    'payload-native-types.ts',
  )
  const legacyOutputNativeBaseName = `${['payload', 'native', 'types', 'resolvers'].join('-')}.ts`
  const legacyOutputNativeFile = path.resolve(
    process.cwd(),
    'src',
    'federation',
    'generated',
    legacyOutputNativeBaseName,
  )
  const outputTypeDefsFile = path.resolve(
    process.cwd(),
    'src',
    'federation',
    'generated',
    'payload-entity-typedefs.ts',
  )
  const outputCodegenMappersFile = path.resolve(
    process.cwd(),
    'src',
    'federation',
    'generated',
    'payload-codegen-mappers.ts',
  )

  return {
    outputResolverFile,
    outputNativeFile,
    legacyOutputNativeFile,
    outputTypeDefsFile,
    outputCodegenMappersFile,
  }
}

/**
 * Formats generated source text with the project's Prettier config before saving.
 * @example
 * Input: ("/cncms/src/federation/generated/file.ts", "export  const x=1")
 * Output: writes formatted TypeScript using repo Prettier settings
 */
async function writeFormattedFile(filePath: string, content: string): Promise<void> {
  const prettierConfig = (await prettier.resolveConfig(filePath)) ?? {}
  const formattedContent = await prettier.format(content, {
    ...prettierConfig,
    filepath: filePath,
  })

  await fs.writeFile(filePath, formattedContent, 'utf8')
}

/**
 * Builds schema-derived federation artifacts and writes them to src/federation/generated.
 * @example
 * Input: current Payload config + generated GraphQL schema
 * Output: refreshed payload-reference-resolvers.ts, payload-native-types.ts, payload-entity-typedefs.ts, and payload-codegen-mappers.ts
 */
async function main(): Promise<void> {
  const config = await configPromise
  const collections = config.collections as CollectionLike[]

  // Only collections that opt into the subgraph (`exposed` and/or `key`) get a generated typedef /
  // PayloadNativeTypes entry / reference resolver. Everything else (users, api-keys, audiences,
  // rbac, …) is never emitted, so it cannot be imported into a query module — un-importable, not
  // merely un-traversable.
  const subgraphCollections = collections.filter(
    (collection) =>
      collection.custom?.subgraph?.exposed === true || collection.custom?.subgraph?.key === true,
  )
  const { nativeTypes, resolverTypeToCollection } = collectNativeCollections(subgraphCollections)
  const payloadGraphQLSchema = await loadPayloadGraphQLSchema(config)

  const collectionBySlug = new Map(collections.map((collection) => [collection.slug, collection]))

  // Secure-by-default subgraph policy derived from each collection's `custom.subgraph`:
  //  - `exposed: true` allow-lists a collection as a relationship/upload traversal target;
  //  - `key: true` makes a type a federation @key entity (resolvable via _entities);
  //  - `hiddenFields` strips additional fields from the type by name.
  const exposedCollectionSlugs = new Set(
    collections
      .filter((collection) => collection.custom?.subgraph?.exposed === true)
      .map((collection) => collection.slug),
  )

  const keyedTypeNames = new Set<string>()
  const policyByTypeName = new Map<string, SubgraphFieldPolicy>()
  for (const [typeName, info] of nativeTypes.entries()) {
    const collection = collectionBySlug.get(info.collectionSlug)
    const subgraph = collection?.custom?.subgraph
    if (subgraph?.key === true) keyedTypeNames.add(typeName)

    // Auto-injected defaults are hidden, then per-collection `hiddenFields` hide/re-enable on top.
    // Security fields (ALWAYS_STRIP) are enforced separately below and can never be re-enabled.
    const explicitHiddenFieldNames = new Set(AUTO_INJECTED_HIDDEN_FIELD_NAMES)
    for (const entry of subgraph?.hiddenFields ?? []) {
      const field = typeof entry === 'string' ? entry : entry.field
      const reEnable = typeof entry === 'object' && entry.hidden === false
      if (reEnable) {
        if (ALWAYS_STRIP_FIELD_NAMES.has(field)) {
          throw new Error(
            `Collection "${info.collectionSlug}" cannot re-enable security-stripped field "${field}" on the subgraph.`,
          )
        }
        explicitHiddenFieldNames.delete(field)
      } else {
        explicitHiddenFieldNames.add(field)
      }
    }

    policyByTypeName.set(typeName, {
      alwaysStrip: ALWAYS_STRIP_FIELD_NAMES,
      exposedCollectionSlugs,
      explicitHiddenFieldNames,
    })
  }

  // Non-entity referenced types (block types, union members) carry no per-type config — only the
  // security always-strip, the auto-injected defaults, and the relationship default-deny.
  const defaultPolicy: SubgraphFieldPolicy = {
    alwaysStrip: ALWAYS_STRIP_FIELD_NAMES,
    exposedCollectionSlugs,
    explicitHiddenFieldNames: new Set(AUTO_INJECTED_HIDDEN_FIELD_NAMES),
  }
  const getPolicy: GetSubgraphPolicy = (typeName) => policyByTypeName.get(typeName) ?? defaultPolicy

  // Only keyed collections get a @key directive AND a __resolveReference, so non-keyed types are
  // not resolvable via `_entities` (closes by-id entity enumeration).
  const referenceResolverEntries = [...resolverTypeToCollection.entries()]
    .filter(([typeName]) => keyedTypeNames.has(typeName))
    .sort(([a], [b]) => a.localeCompare(b))
  const nativeEntries = [...nativeTypes.entries()].sort(([a], [b]) => a.localeCompare(b))
  const typeDefsBuild = buildNativeTypeDefsContent(
    nativeEntries,
    payloadGraphQLSchema,
    keyedTypeNames,
    getPolicy,
  )

  // Generates src/federation/generated/payload-reference-resolvers.ts to map entity type names to Payload collection findByID resolvers.
  const referenceResolversContent = buildReferenceResolversContent(referenceResolverEntries)
  // Generates src/federation/generated/payload-native-types.ts to expose native import bundles with entity and union resolvers for query modules.
  const payloadNativeTypesContent = buildPayloadNativeTypesContent(
    nativeEntries,
    typeDefsBuild.fullTypeDefsExportByTypeName,
    typeDefsBuild.nativeDependencyTypeNamesByTypeName,
    typeDefsBuild.blockUnionResolversByTypeName,
    typeDefsBuild.relationshipFieldResolversByTypeName,
  )
  // Generates src/federation/generated/payload-codegen-mappers.ts to connect GraphQL types to src/generated/payload-types.ts for resolver typing.
  const payloadCodegenMappersContent = buildPayloadCodegenMappersContent(nativeEntries)
  // Generates src/federation/generated/payload-entity-typedefs.ts to provide canonical SDL nodes and per-entity full typedef arrays.
  const {
    outputResolverFile,
    outputNativeFile,
    legacyOutputNativeFile,
    outputTypeDefsFile,
    outputCodegenMappersFile,
  } = getOutputPaths()

  await Promise.all([
    writeFormattedFile(outputResolverFile, referenceResolversContent),
    writeFormattedFile(outputNativeFile, payloadNativeTypesContent),
    writeFormattedFile(outputTypeDefsFile, typeDefsBuild.content),
    writeFormattedFile(outputCodegenMappersFile, payloadCodegenMappersContent),
    fs.rm(legacyOutputNativeFile, { force: true }),
  ])
}

try {
  await main()
} catch (error: unknown) {
  console.error(error)
  process.exit(1)
}
