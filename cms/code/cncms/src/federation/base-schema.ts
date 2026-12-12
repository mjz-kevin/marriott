import { gql } from 'graphql-tag'
import { DateTimeResolver, EmailAddressResolver, JSONResolver } from 'graphql-scalars'
import type { Resolvers } from './generated/resolvers-types'
import packageJson from '../../package.json' with { type: 'json' }

export const typeDefs = gql`
  extend schema
    @link(
      url: "https://specs.apollo.dev/federation/v2.9"
      import: ["@key", "@shareable", "@external"]
    )

  scalar DateTime
  scalar JSON
  scalar EmailAddress

  type Query {
    cncms: CNCmsQuery!
  }

  type CNCmsQuery {
    version: String!
    serverTime: DateTime!
  }
`

export const resolvers: Resolvers = {
  DateTime: DateTimeResolver,
  JSON: JSONResolver,
  EmailAddress: EmailAddressResolver,
  Query: {
    // cncms fields have their own resolvers, TypeScript doesn't know that, so we cast to any to avoid type errors
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    cncms: () => ({}) as any,
  },
  CNCmsQuery: {
    version: () => packageJson.version,
    serverTime: () => new Date().toISOString(),
  },
}
