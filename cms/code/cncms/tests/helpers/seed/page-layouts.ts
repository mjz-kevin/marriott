import type { Payload } from 'payload'
import type { PageLayout } from '@/generated/payload-types'

const SLUG_NS = 'seed-pl'

type SectionInput = NonNullable<PageLayout['sections']>[number]

interface PageLayoutSample {
  title: string
  slug: string
  sections: () => SectionInput[]
}

const samples: PageLayoutSample[] = [
  {
    title: 'Homepage',
    slug: `${SLUG_NS}-homepage`,
    sections: () => [
      {
        blockType: 'didiPerkCardList',
        listType: 'carousel',
        items: [
          {
            blockType: 'didiPerkCard',
            cardName: '滴滴出行V7礼遇卡',
            memberLevels: ['platinum'],
            validDays: 90,
            primaryColor: 'gold',
          },
        ],
      },
    ],
  },
  {
    title: 'Campaign Page',
    slug: `${SLUG_NS}-campaign`,
    sections: () => [
      {
        blockType: 'didiCallToActionButton',
        label: '领取滴滴出行礼遇卡',
        url: '/didi/claim-card',
      },
    ],
  },
  {
    title: 'Empty Page',
    slug: `${SLUG_NS}-empty`,
    sections: () => [],
  },
]

/** Seed all sample page-layouts with media. Returns the created documents. */
export async function seedPageLayouts(payload: Payload) {
  const docs: PageLayout[] = []
  for (const sample of samples) {
    const doc = await payload.create({
      collection: 'page-layouts',
      data: {
        title: sample.title,
        slug: sample.slug,
        sections: sample.sections(),
        _status: 'published',
      },
      overrideAccess: true,
    })
    docs.push(doc)
  }

  return { docs }
}

/** Delete all page-layouts and media created by this seed. */
export async function cleanupPageLayouts(payload: Payload) {
  await payload.delete({
    collection: 'page-layouts',
    where: { slug: { like: `${SLUG_NS}%` } },
    overrideAccess: true,
  })
}
