import { gql } from 'graphql-tag'
import { defineFedQuery } from '@/federation/types'
import { PayloadNativeTypes } from '@/federation/generated/payload-native-types'
import { fetchDraftWithAudience } from '@/federation/preview'
import { AudienceContext } from '@/federation/audiences/types'
import { resolveDocForAudience } from '@/federation/audiences/resolveForAudience'

export default defineFedQuery({
  imports: [PayloadNativeTypes.CNCmsCampTemplate],
  typeDefs: gql`
    extend type CNCmsQuery {
      campaignTemplate(slug: String!, audience: JSON, previewSecret: String): CNCmsCampTemplate
    }
  `,

  resolvers: {
    CNCmsQuery: {
      campaignTemplate: async (_parent, args, ctx) => {
        const audience = (args.audience ?? {}) as AudienceContext
        const { slug, previewSecret } = args
        if (previewSecret) {
          return fetchDraftWithAudience({
            collection: 'camp-templates',
            slug,
            audience,
            previewSecret,
            payload: ctx.payload,
            cache: ctx.cache,
          })
        }

        const doc = await ctx.cache.readThrough({
          key: ctx.cache.buildCollectionFieldCacheKey({
            scope: 'public',
            collection: 'camp-templates',
            field: 'slug',
            value: slug,
          }),
          fetcher: async () => {
            const items = await ctx.payload.find({
              collection: 'camp-templates',
              where: {
                slug: { equals: slug },
                _status: { equals: 'published' },
              },
              limit: 1,
              depth: 1,
              overrideAccess: true,
            })

            return items.docs[0] ?? null
          },
        })

        if (!doc) return null
        return resolveDocForAudience(ctx.cache, ctx.payload, doc, audience)
      },
    },
  },
})
