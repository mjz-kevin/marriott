import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import getCMS from '@/utilities/getCMS'
import { getSubgraphSchema } from '@/federation/subgraph'
import { executeSubgraph } from '@test-helpers/subgraph'

const SLUG_NS = 'preview-draft-int'
const PUBLISHED_TITLE = 'Published Title'
const DRAFT_TITLE = 'Draft Title (Updated)'
const TEST_KEY_NAME = 'Integration Test Key'

let testApiKeyValue: string
let actualSlug: string

beforeAll(async () => {
  const payload = await getCMS()

  // Clean up any leftover test data
  await payload.delete({
    collection: 'loyalty-pages',
    where: { slug: { like: SLUG_NS } },
    overrideAccess: true,
  })
  await payload.delete({
    collection: 'api-keys',
    where: { name: { equals: TEST_KEY_NAME } },
    overrideAccess: true,
  })

  // Create a published loyalty page
  const doc = await payload.create({
    collection: 'loyalty-pages',
    data: {
      title: PUBLISHED_TITLE,
      slug: SLUG_NS,
      _status: 'published',
    } as never,
    overrideAccess: true,
  })
  actualSlug = doc.slug

  // Create a draft version with updated title (simulates autosave edit)
  await payload.update({
    collection: 'loyalty-pages',
    id: doc.id,
    data: {
      title: DRAFT_TITLE,
    } as never,
    draft: true,
    overrideAccess: true,
  })

  // Seed an API key
  const apiKey = await payload.create({
    collection: 'api-keys',
    data: {
      name: TEST_KEY_NAME,
      active: true,
    } as never,
    overrideAccess: true,
  })
  expect(apiKey.key).toBeDefined()
  testApiKeyValue = apiKey.key!
})

afterAll(async () => {
  const payload = await getCMS()
  await payload.delete({
    collection: 'loyalty-pages',
    where: { slug: { like: SLUG_NS } },
    overrideAccess: true,
  })
  await payload.delete({
    collection: 'api-keys',
    where: { name: { equals: TEST_KEY_NAME } },
    overrideAccess: true,
  })
})

const LOYALTY_PAGE_QUERY = /* GraphQL */ `
  query LoyaltyPage($slug: String!, $previewSecret: String) {
    cncms {
      loyaltyPage(slug: $slug, previewSecret: $previewSecret) {
        title
        slug
      }
    }
  }
`

describe('subgraph draft preview', () => {
  describe('without previewSecret', () => {
    it('returns the published version', async () => {
      const schema = getSubgraphSchema()
      const result = await executeSubgraph<{
        cncms: { loyaltyPage: { title: string; slug: string } | null }
      }>(schema, LOYALTY_PAGE_QUERY, { slug: actualSlug })

      expect(result.errors).toBeUndefined()
      expect(result.data?.cncms.loyaltyPage).toBeDefined()
      expect(result.data?.cncms.loyaltyPage?.title).toBe(PUBLISHED_TITLE)
    })
  })

  describe('with valid previewSecret', () => {
    it('returns the draft version when API key is valid', async () => {
      const schema = getSubgraphSchema()
      const result = await executeSubgraph<{
        cncms: { loyaltyPage: { title: string; slug: string } | null }
      }>(schema, LOYALTY_PAGE_QUERY, { slug: actualSlug, previewSecret: testApiKeyValue })

      expect(result.errors).toBeUndefined()
      expect(result.data?.cncms.loyaltyPage).toBeDefined()
      expect(result.data?.cncms.loyaltyPage?.title).toBe(DRAFT_TITLE)
    })

    it('updates lastUsedAt on the API key record', async () => {
      const payload = await getCMS()

      // Wait briefly for async fire-and-forget to complete
      await new Promise((resolve) => setTimeout(resolve, 500))

      const keys = await payload.find({
        collection: 'api-keys',
        where: { name: { equals: TEST_KEY_NAME } },
        limit: 1,
        overrideAccess: true,
      })

      const key = keys.docs[0]
      expect(key).toBeDefined()
      expect(key!.lastUsedAt).not.toBeNull()
      expect(key!.lastUsedInfo).toBeDefined()
    })

    it('returns null when document does not exist', async () => {
      const schema = getSubgraphSchema()
      const result = await executeSubgraph<{
        cncms: { loyaltyPage: { title: string } | null }
      }>(schema, LOYALTY_PAGE_QUERY, {
        slug: 'non-existent-page-slug',
        previewSecret: testApiKeyValue,
      })

      expect(result.errors).toBeUndefined()
      expect(result.data?.cncms.loyaltyPage).toBeNull()
    })
  })

  describe('with invalid previewSecret', () => {
    it('returns UNAUTHORIZED error for non-existent key', async () => {
      const schema = getSubgraphSchema()
      const result = await executeSubgraph<{
        cncms: { loyaltyPage: { title: string } | null }
      }>(schema, LOYALTY_PAGE_QUERY, {
        slug: actualSlug,
        previewSecret: 'cncms_pk_invalid_key_that_does_not_exist',
      })

      expect(result.errors).toBeDefined()
      expect(result.errors![0].message).toContain('Invalid or inactive')
      expect(result.errors![0].extensions?.code).toBe('UNAUTHORIZED')
    })

    it('returns UNAUTHORIZED when API key is deactivated', async () => {
      const payload = await getCMS()

      // Deactivate the key
      const keys = await payload.find({
        collection: 'api-keys',
        where: { name: { equals: TEST_KEY_NAME } },
        limit: 1,
        overrideAccess: true,
      })
      const entry = keys.docs[0]
      expect(entry).toBeDefined()

      await payload.update({
        collection: 'api-keys',
        id: entry!.id,
        data: { active: false },
        overrideAccess: true,
      })

      const schema = getSubgraphSchema()
      const result = await executeSubgraph<{
        cncms: { loyaltyPage: { title: string } | null }
      }>(schema, LOYALTY_PAGE_QUERY, { slug: actualSlug, previewSecret: testApiKeyValue })

      expect(result.errors).toBeDefined()
      expect(result.errors![0].extensions?.code).toBe('UNAUTHORIZED')

      // Re-activate for other tests
      await payload.update({
        collection: 'api-keys',
        id: entry!.id,
        data: { active: true },
        overrideAccess: true,
      })
    })

    it('returns UNAUTHORIZED when API key is expired', async () => {
      const payload = await getCMS()

      // Set expiration to the past
      const keys = await payload.find({
        collection: 'api-keys',
        where: { name: { equals: TEST_KEY_NAME } },
        limit: 1,
        overrideAccess: true,
      })
      const entry = keys.docs[0]
      expect(entry).toBeDefined()

      await payload.update({
        collection: 'api-keys',
        id: entry!.id,
        data: { expiresAt: '2020-01-01T00:00:00.000Z' },
        overrideAccess: true,
      })

      const schema = getSubgraphSchema()
      const result = await executeSubgraph<{
        cncms: { loyaltyPage: { title: string } | null }
      }>(schema, LOYALTY_PAGE_QUERY, { slug: actualSlug, previewSecret: testApiKeyValue })

      expect(result.errors).toBeDefined()
      expect(result.errors![0].message).toContain('expired')
      expect(result.errors![0].extensions?.code).toBe('UNAUTHORIZED')

      // Remove expiration for other tests
      await payload.update({
        collection: 'api-keys',
        id: entry!.id,
        data: { expiresAt: null },
        overrideAccess: true,
      })
    })
  })

  describe('no previewSecret returns published version', () => {
    it('returns published version when previewSecret is null', async () => {
      const schema = getSubgraphSchema()
      const result = await executeSubgraph<{
        cncms: { loyaltyPage: { title: string; slug: string } | null }
      }>(schema, LOYALTY_PAGE_QUERY, { slug: actualSlug, previewSecret: null })

      expect(result.errors).toBeUndefined()
      expect(result.data?.cncms.loyaltyPage?.title).toBe(PUBLISHED_TITLE)
    })
  })
})
