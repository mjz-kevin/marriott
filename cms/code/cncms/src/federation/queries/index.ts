import type { DocumentNode } from 'graphql'
import deepMerge from '@/utilities/deepMerge'
import type { Resolvers } from '../generated/resolvers-types'

// Import all query modules
// Add new query modules here as you create them
import campaignPagesQueries from './campaign-pages/campaign-pages.queries'
import jsonPagesQueries from './json-pages/json-pages.queries'
import legalPagesQueries from './legal-pages/legal-pages.queries'
import loyaltyQueries from './loyalty-pages/loyalty-pages.queries'
import marketingQueries from './marketing-pages/marketing-pages.queries'
import moreChoicesQueries from './more-choices-pages/more-choices-pages.queries'

// Collect all modules
const modules = [
  campaignPagesQueries,
  jsonPagesQueries,
  loyaltyQueries,
  marketingQueries,
  moreChoicesQueries,
  legalPagesQueries,
]

const importedEntities = [...new Set(modules.flatMap((m) => m.imports ?? []))]
const dedupedImportedTypeDefs = [...new Set(importedEntities.flatMap((entity) => entity.typeDefs))]

// Collect all typeDefs
export const typeDefs: DocumentNode[] = [
  ...dedupedImportedTypeDefs,
  ...modules.map((m) => m.typeDefs),
]

const resolverLayers: Partial<Resolvers>[] = [
  ...importedEntities.map((entity) => entity.resolvers as Partial<Resolvers>),
  ...modules.map((m) => m.resolvers as Partial<Resolvers>),
]

// Merge all resolvers using deep merge, so
// 1. that nested resolver objects (e.g. CNCmsQuery) are merged together instead of overwritten.
// 2. the same entity resolvers from multiple imports will result in the last one winning, which is the same behavior since they all point to the same function.
export const resolvers: Resolvers = resolverLayers.reduce(
  (acc, layer) => deepMerge(acc, layer),
  {} as Resolvers,
)
