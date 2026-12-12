import { gql } from 'graphql-tag'
import { defineFedQuery } from '@/federation/types'
import { PayloadNativeTypes } from '@/federation/generated/payload-native-types'
import { validateApiKey } from '@/federation/preview'

export default defineFedQuery({
  imports: [PayloadNativeTypes.CNCmsMoreChoicesPage],
  typeDefs: gql`
    extend type CNCmsQuery {
      moreChoicesPage(slug: String!, previewSecret: String): CNCmsMoreChoicesPage
    }
  `,

  resolvers: {
    CNCmsQuery: {
      moreChoicesPage: async (_parent, { slug, previewSecret }, ctx) => {
        if (previewSecret) {
          await validateApiKey(previewSecret, ctx.payload, {
            collection: 'more-choices-pages',
            slug,
          })

          const items = await ctx.payload.find({
            collection: 'more-choices-pages',
            where: { slug: { equals: slug } },
            limit: 1,
            depth: 0,
            draft: true,
            overrideAccess: true,
          })

          return items.docs[0] ?? null
        }

        const key = ctx.cache.buildCollectionFieldCacheKey({
          scope: 'public',
          collection: 'more-choices-pages',
          field: 'slug',
          value: slug,
        })

        return ctx.cache.readThrough({
          key,
          fetcher: async () => {
            const items = await ctx.payload.find({
              collection: 'more-choices-pages',
              where: {
                slug: { equals: slug },
                _status: { equals: 'published' },
              },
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
