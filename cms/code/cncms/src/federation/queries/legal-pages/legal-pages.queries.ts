import { gql } from 'graphql-tag'
import type { Payload } from 'payload'
import { defineFedQuery } from '@/federation/types'
import { PayloadNativeTypes } from '@/federation/generated/payload-native-types'
import type { LegalPage } from '@/generated/payload-types'
import { validateApiKey } from '@/federation/preview'

const isRecord = (value: unknown): value is Record<string, unknown> =>
  Boolean(value) && typeof value === 'object' && !Array.isArray(value)

const populateRichTextUploads = async (value: unknown, payload: Payload): Promise<unknown> => {
  if (Array.isArray(value)) {
    return Promise.all(value.map((item) => populateRichTextUploads(item, payload)))
  }

  if (!isRecord(value)) {
    return value
  }

  const next = Object.fromEntries(
    await Promise.all(
      Object.entries(value).map(async ([key, childValue]) => [
        key,
        await populateRichTextUploads(childValue, payload),
      ]),
    ),
  )

  if (
    next.type !== 'upload' ||
    next.relationTo !== 'media' ||
    (typeof next.value !== 'number' && typeof next.value !== 'string')
  ) {
    return next
  }

  const media = await payload.findByID({
    collection: 'media',
    id: next.value,
    depth: 0,
    overrideAccess: true,
    disableErrors: true,
  })

  return media ? { ...next, value: media } : next
}

export default defineFedQuery({
  imports: [PayloadNativeTypes.CNCmsLegalPage],
  typeDefs: gql`
    extend type CNCmsQuery {
      legalPage(slug: String!, previewSecret: String): CNCmsLegalPage
    }
  `,

  resolvers: {
    CNCmsQuery: {
      legalPage: async (_parent, { slug, previewSecret }, ctx) => {
        const withPopulatedUploads = async (
          doc: LegalPage | undefined,
        ): Promise<LegalPage | null> => {
          if (!doc) return null
          return {
            ...doc,
            content: (await populateRichTextUploads(
              doc.content,
              ctx.payload,
            )) as LegalPage['content'],
          } as LegalPage
        }

        if (previewSecret) {
          await validateApiKey(previewSecret, ctx.payload, { collection: 'legal-pages', slug })

          const items = await ctx.payload.find({
            collection: 'legal-pages',
            where: { slug: { equals: slug } },
            limit: 1,
            depth: 1,
            draft: true,
            overrideAccess: true,
          })

          return withPopulatedUploads(items.docs[0])
        }

        const key = ctx.cache.buildCollectionFieldCacheKey({
          scope: 'public',
          collection: 'legal-pages',
          field: 'slug',
          value: slug,
        })

        return ctx.cache.readThrough({
          key,
          fetcher: async () => {
            const items = await ctx.payload.find({
              collection: 'legal-pages',
              where: {
                slug: { equals: slug },
                _status: { equals: 'published' },
              },
              limit: 1,
              depth: 1,
              overrideAccess: true,
            })

            return withPopulatedUploads(items.docs[0])
          },
        })
      },
    },
  },
})
