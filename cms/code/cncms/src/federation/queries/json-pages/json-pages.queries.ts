import { gql } from 'graphql-tag'
import { defineFedQuery } from '@/federation/types'
import { PayloadNativeTypes } from '@/federation/generated/payload-native-types'

export default defineFedQuery({
  imports: [PayloadNativeTypes.CNCmsJsonPage],
  typeDefs: gql`
    extend type CNCmsQuery {
      jsonPage(slug: String!): CNCmsJsonPage
    }
  `,

  resolvers: {
    CNCmsQuery: {
      jsonPage: async (_parent, { slug }, ctx) => {
        const key = ctx.cache.buildCollectionFieldCacheKey({
          scope: 'public',
          collection: 'json-pages',
          field: 'slug',
          value: slug,
        })

        return ctx.cache.readThrough({
          key,
          fetcher: async () => {
            const items = await ctx.payload.find({
              collection: 'json-pages',
              where: { slug: { equals: slug } },
              limit: 1,
              depth: 0,
              overrideAccess: true,
            })

            return items.docs[0] ?? null
          },
        })
      },
    },
  },
})
