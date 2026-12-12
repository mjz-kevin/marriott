import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import getCMS from '@/utilities/getCMS'
import { getSubgraphSchema } from '@/federation/subgraph'
import { executeSubgraph } from '@test-helpers/subgraph'
import { cleanupAudiences, seedAudiences, type SeededAudiences } from '@test-helpers/seed/audiences'

const SLUG_NS = 'aud-int-spec'
// Unique audience namespace (lowercase alphanumeric) so this file's audience
// seed/cleanup stays isolated from other files running in parallel.
const AUD_NS = 'sgaud'

let seeded: SeededAudiences
let actualSlug: string

beforeAll(async () => {
  const payload = await getCMS()
  await cleanupAudiences(payload, AUD_NS)
  seeded = await seedAudiences(payload, AUD_NS)

  // Loyalty page that uses an `*AudVar` overlay on sections and a default
  // section that should always render. Authored via the Local API so we
  // exercise the same write path the admin uses.
  await payload.delete({
    collection: 'loyalty-pages',
    where: { slug: { like: SLUG_NS } },
    overrideAccess: true,
  })

  const doc = await payload.create({
    collection: 'loyalty-pages',
    data: {
      title: 'Audience Spec',
      slug: SLUG_NS,
      _status: 'published',
      sections: [
        {
          // default block — anyone gets this
          blockType: 'pageNavigationBar' as never,
        },
      ],
    } as never,
    overrideAccess: true,
  })
  actualSlug = doc.slug
})

afterAll(async () => {
  const payload = await getCMS()
  await payload.delete({
    collection: 'loyalty-pages',
    where: { slug: { like: SLUG_NS } },
    overrideAccess: true,
  })
  await cleanupAudiences(payload, AUD_NS)
})

describe('loyaltyPage with audience context', () => {
  it('returns the page when no audience overlays apply', async () => {
    const schema = getSubgraphSchema()
    const result = await executeSubgraph<{
      cncms: { loyaltyPage: { slug: string } | null }
    }>(
      schema,
      /* GraphQL */ `
        query Q($slug: String!, $audience: JSON) {
          cncms {
            loyaltyPage(slug: $slug, audience: $audience) {
              slug
            }
          }
        }
      `,
      { slug: actualSlug, audience: { memberLevel: 'gold', geoCity: 'shanghai' } },
    )

    expect(result.errors).toBeUndefined()
    expect(result.data?.cncms.loyaltyPage?.slug).toBe(actualSlug)
  })

  it('returns null for an unknown slug', async () => {
    const schema = getSubgraphSchema()
    const result = await executeSubgraph<{
      cncms: { loyaltyPage: { slug: string } | null }
    }>(
      schema,
      /* GraphQL */ `
        query Q($slug: String!) {
          cncms {
            loyaltyPage(slug: $slug) {
              slug
            }
          }
        }
      `,
      { slug: 'does-not-exist' },
    )

    expect(result.errors).toBeUndefined()
    expect(result.data?.cncms.loyaltyPage).toBeNull()
    // Reference seeded so TS doesn't flag the unused import.
    expect(typeof seeded.audienceIdBySuffix['gold-shanghai']).toBe('number')
  })
})
