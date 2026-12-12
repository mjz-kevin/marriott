import { buildSubgraphSchema } from '@apollo/subgraph'
import type { GraphQLSchema } from 'graphql'
import deepMerge from '@/utilities/deepMerge'
import * as base from './base-schema'
import * as queries from './queries'

// Namespace prefix for every GraphQL type our subgraph defines. Defined in the
// leaf subgraph-tools/namespace.ts so build-time generators can import it without
// loading this runtime module's query graph; re-exported here as the subgraph-level surface.
export { NAMESPACE_PREFIX } from './subgraph-tools/namespace'

// Merge base + query typeDefs and resolvers
const typeDefs = [base.typeDefs, ...queries.typeDefs]
const resolvers = deepMerge(base.resolvers, queries.resolvers)

// Build and cache the federation-aware schema
let schema: GraphQLSchema | null = null

export function getSubgraphSchema(): GraphQLSchema {
  if (!schema) {
    schema = buildSubgraphSchema({
      typeDefs,
      resolvers,
    })
  }
  return schema
}
