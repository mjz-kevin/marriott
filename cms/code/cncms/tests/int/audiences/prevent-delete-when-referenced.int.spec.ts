import type { Payload } from 'payload'

import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import getCMS from '@/utilities/getCMS'
import { cleanupAudiences, seedAudiences, type SeededAudiences } from '@test-helpers/seed/audiences'

/**
 * Exercises the `preventDeleteWhenReferenced` beforeDelete hook through the real
 * Local API write path (the same one the admin uses). Campaign templates carry
 * an `audienceTargeting` relationship on their `pageSections` blocks, which is
 * how an audience becomes "referenced".
 */

const PAGE_NS = 'mlc152-del-guard'
// Unique audience namespace so this file's seed/cleanup never collides with
// other files seeding audiences in parallel (e.g. subgraph/audiences).
const AUD_NS = 'pdwr'

let payload: Payload
let seeded: SeededAudiences

const targetingHero = (audienceId: number) => ({
  blockType: 'hero',
  variant: 'default',
  audienceTargeting: [audienceId],
})

const createTargetingPage = (slug: string, audienceId: number) =>
  payload.create({
    collection: 'camp-templates',
    data: { title: `Del Guard ${slug}`, slug, pageSections: [targetingHero(audienceId)] } as never,
    overrideAccess: true,
  })

const cleanup = async () => {
  await payload
    .delete({
      collection: 'camp-templates',
      where: { slug: { like: PAGE_NS } },
      overrideAccess: true,
    })
    .catch(() => {})
  await cleanupAudiences(payload, AUD_NS)
}

beforeAll(async () => {
  payload = await getCMS()
  await cleanup()
  seeded = await seedAudiences(payload, AUD_NS)
})

afterAll(cleanup)

describe('preventDeleteWhenReferenced (audiences)', () => {
  it('blocks deletion and names the referencing document', async () => {
    const audienceId = seeded.audienceIdBySuffix['high-value']
    await createTargetingPage(`${PAGE_NS}-blocked`, audienceId)

    let message = ''
    try {
      await payload.delete({ collection: 'audiences', id: audienceId, overrideAccess: true })
    } catch (err) {
      message = err instanceof Error ? err.message : String(err)
    }
    expect(message).toMatch(/still referenced by 1 content item/i)
    expect(message).toContain(`Del Guard ${PAGE_NS}-blocked`)

    // The audience must survive the blocked delete.
    const stillThere = await payload.findByID({
      collection: 'audiences',
      id: audienceId,
      overrideAccess: true,
    })
    expect(stillThere).toBeDefined()
  })

  it('allows deleting an audience that no content references', async () => {
    const audienceId = seeded.audienceIdBySuffix['staff']
    await payload.delete({ collection: 'audiences', id: audienceId, overrideAccess: true })
    await expect(
      payload.findByID({ collection: 'audiences', id: audienceId, overrideAccess: true }),
    ).rejects.toThrow()
  })

  it('allows deletion once the referencing content is removed', async () => {
    const audienceId = seeded.audienceIdBySuffix['gold-shanghai']
    const page = await createTargetingPage(`${PAGE_NS}-removable`, audienceId)

    await expect(
      payload.delete({ collection: 'audiences', id: audienceId, overrideAccess: true }),
    ).rejects.toThrow(/still referenced/i)

    await payload.delete({ collection: 'camp-templates', id: page.id, overrideAccess: true })

    await payload.delete({ collection: 'audiences', id: audienceId, overrideAccess: true })
    await expect(
      payload.findByID({ collection: 'audiences', id: audienceId, overrideAccess: true }),
    ).rejects.toThrow()
  })

  it('blocks when referenced only by the latest draft (not the published state)', async () => {
    const audienceId = seeded.audienceIdBySuffix['bi-city']

    // Publish without targeting → the live `_rels` row holds no audience ref.
    const page = await payload.create({
      collection: 'camp-templates',
      data: {
        title: `Del Guard ${PAGE_NS}-draft`,
        slug: `${PAGE_NS}-draft`,
        _status: 'published',
        pageSections: [{ blockType: 'hero', variant: 'default' }],
      } as never,
      overrideAccess: true,
    })

    // Add targeting in a draft → only the latest version references the audience.
    await payload.update({
      collection: 'camp-templates',
      id: page.id,
      draft: true,
      data: { pageSections: [targetingHero(audienceId)] } as never,
      overrideAccess: true,
    })

    await expect(
      payload.delete({ collection: 'audiences', id: audienceId, overrideAccess: true }),
    ).rejects.toThrow(/still referenced/i)
  })
})
