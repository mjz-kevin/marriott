import { gql } from 'graphql-tag'
import { defineFedQuery } from '@/federation/types'
import { PayloadNativeTypes } from '@/federation/generated/payload-native-types'
import { resolveDocForAudience } from '@/federation/audiences/resolveForAudience'
import type { AudienceContext } from '@/federation/audiences/types'
import { fetchDraftWithAudience } from '@/federation/preview'

export default defineFedQuery({
  imports: [PayloadNativeTypes.CNCmsMarketingPage],
  typeDefs: gql`
    extend type CNCmsQuery {
      marketingPage(slug: String!, audience: JSON, previewSecret: String): CNCmsMarketingPage
    }
  `,

  resolvers: {
    CNCmsQuery: {
      marketingPage: async (_parent, args, ctx) => {
        const slug = args.slug as string
        const previewSecret = args.previewSecret as string | undefined
        const audience = (args.audience ?? {}) as AudienceContext

        if (previewSecret) {
          return fetchDraftWithAudience({
            collection: 'marketing-pages',
            slug,
            audience,
            previewSecret,
            payload: ctx.payload,
            cache: ctx.cache,
          })
        }

        // Cache the raw doc audience-independently (shared across all viewers of
        // this slug, hook-invalidated on page edits), then resolve per request
        // against only the audiences this doc references.
        const doc = await ctx.cache.readThrough({
          key: ctx.cache.buildCollectionFieldCacheKey({
            scope: 'public',
            collection: 'marketing-pages',
            field: 'slug',
            value: slug,
          }),
          fetcher: async () => {
            const items = await ctx.payload.find({
              collection: 'marketing-pages',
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
