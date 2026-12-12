/**
 * Integration test for document duplication.
 *
 * Verifies that duplicating documents with deeply nested arrays and blocks
 * generates new unique IDs for every row, preventing PK collisions.
 *
 * Regression test for: listFilterAllowlistPlugin injecting a bare `id` stub
 * that pre-empted Payload's `baseIDField` (which carries the `beforeDuplicate`
 * hook responsible for regenerating array/block row IDs).
 */
import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import getCMS from '@/utilities/getCMS'
import type { MarketingPage } from '@/generated/payload-types'

const SLUG_NS = 'dup-doc-int'

let sourceDoc: MarketingPage
const createdIds: number[] = []

beforeAll(async () => {
  const payload = await getCMS()

  // Clean up any leftover test data from previous runs
  await payload.delete({
    collection: 'marketing-pages',
    where: { slug: { like: `${SLUG_NS}%` } },
    overrideAccess: true,
  })

  // Create a source document with nested arrays and blocks
  sourceDoc = await payload.create({
    collection: 'marketing-pages',
    data: {
      title: `${SLUG_NS} Source`,
      slug: `${SLUG_NS}-source`,
      sections: [
        {
          blockType: 'marketing-section',
          title: 'Section 1',
          subSections: [
            {
              title: 'Sub Section A',
              cardList: [
                {
                  blockType: 'promotion-card',
                },
                {
                  blockType: 'promotion-card',
                },
              ],
            },
            {
              title: 'Sub Section B',
              cardList: [
                {
                  blockType: 'mini-card',
                },
              ],
            },
          ],
        },
        {
          blockType: 'marketing-section',
          title: 'Section 2',
          subSections: [
            {
              title: 'Sub Section C',
            },
          ],
        },
      ],
    } as never,
    overrideAccess: true,
  })
  createdIds.push(sourceDoc.id)
})

afterAll(async () => {
  const payload = await getCMS()
  for (const id of createdIds) {
    await payload
      .delete({ collection: 'marketing-pages', id, overrideAccess: true })
      .catch(() => {})
  }
})

/** Helper: duplicate with a unique slug to avoid unique constraint collisions. */
async function duplicateDoc(suffix: string): Promise<MarketingPage> {
  const payload = await getCMS()
  const doc = (await payload.create({
    collection: 'marketing-pages',
    data: { title: `${SLUG_NS} ${suffix}`, slug: `${SLUG_NS}-${suffix}` } as never,
    overrideAccess: true,
    draft: true,
    duplicateFromID: sourceDoc.id,
  })) as unknown as MarketingPage
  createdIds.push(doc.id)
  return doc
}

describe('document duplication', () => {
  it('should duplicate a document with nested arrays and blocks without PK collision', async () => {
    const duplicated = await duplicateDoc('dup-basic')

    expect(duplicated).toBeDefined()
    expect(duplicated.id).not.toBe(sourceDoc.id)
  })

  it('should generate new IDs for all nested block rows', async () => {
    const duplicated = await duplicateDoc('dup-blocks')

    const srcSections = sourceDoc.sections!
    const dupSections = duplicated.sections!

    expect(dupSections).toHaveLength(srcSections.length)

    for (let i = 0; i < srcSections.length; i++) {
      expect(dupSections[i].id).toBeDefined()
      expect(dupSections[i].id).not.toBe(srcSections[i].id)
    }
  })

  it('should generate new IDs for nested array rows (subSections)', async () => {
    const duplicated = await duplicateDoc('dup-arrays')

    const srcSubSections = sourceDoc.sections![0].subSections!
    const dupSubSections = duplicated.sections![0].subSections!

    expect(dupSubSections).toHaveLength(srcSubSections.length)

    for (let i = 0; i < srcSubSections.length; i++) {
      expect(dupSubSections[i].id).toBeDefined()
      expect(dupSubSections[i].id).not.toBe(srcSubSections[i].id)
    }
  })

  it('should generate new IDs for deeply nested block rows (cardList inside subSections)', async () => {
    const duplicated = await duplicateDoc('dup-deep')

    const srcCards = sourceDoc.sections![0].subSections![0].cardList!
    const dupCards = duplicated.sections![0].subSections![0].cardList!

    expect(dupCards).toHaveLength(srcCards.length)

    for (let i = 0; i < srcCards.length; i++) {
      expect(dupCards[i].id).toBeDefined()
      expect(dupCards[i].id).not.toBe(srcCards[i].id)
    }
  })

  it('should allow duplicating the same document multiple times', async () => {
    const dup1 = await duplicateDoc('dup-multi-1')
    const dup2 = await duplicateDoc('dup-multi-2')

    expect(dup1.id).not.toBe(dup2.id)
    expect(dup1.sections![0].id).not.toBe(dup2.sections![0].id)
    expect(dup1.sections![0].subSections![0].id).not.toBe(dup2.sections![0].subSections![0].id)
  })
})
