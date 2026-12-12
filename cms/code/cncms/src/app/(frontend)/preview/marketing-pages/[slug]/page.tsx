import type { Metadata } from 'next'
import { draftMode, headers as nextHeaders } from 'next/headers'
import { notFound } from 'next/navigation'
import { cache } from 'react'

import { LivePreviewListener } from '@/components/LivePreviewListener'
import { MarketingPagePreviewRenderer } from '@/components/MarketingPagePreviewRenderer'
import { PreviewModeBanner } from '@/components/PreviewModeBanner'
import { resolveDocAudiences } from '@/federation/audiences/resolveDocAudiences'
import type { MarketingPage } from '@/generated/payload-types'
import {
  buildPreviewAudienceCtx,
  readPreviewAudienceIds,
  readPreviewSkipAudience,
} from '@/utilities/buildPreviewAudienceCtx'
import getCMS from '@/utilities/getCMS'
import { readPreviewLocale } from '@/utilities/readPreviewLocale'

type Params = {
  params: Promise<{
    slug: string
  }>
  searchParams: Promise<Record<string, string | string[] | undefined>>
}

export const dynamicParams = true
export const dynamic = 'force-dynamic'

export default async function MarketingPageRoute({ params, searchParams }: Params) {
  const { slug: rawSlug } = await params
  const slug = decodeURIComponent(rawSlug)
  const { isEnabled: draft } = await draftMode()
  const sp = await searchParams
  const page = await queryMarketingPageBySlug({ slug })

  if (!page) {
    notFound()
  }

  const ctx = await buildPreviewAudienceCtx(readPreviewAudienceIds(sp.aud), {
    skipTargeting: readPreviewSkipAudience(sp.skipAud),
  })
  const resolved = resolveDocAudiences(page, ctx)

  return (
    <>
      {draft ? <PreviewModeBanner doc={page} /> : null}
      {draft ? <LivePreviewListener /> : null}
      <MarketingPagePreviewRenderer
        title={resolved.title}
        slug={resolved.slug}
        status={resolved._status}
        description={resolved.description}
        backgroundImage={resolved.backgroundImage}
        locale={readPreviewLocale(sp.locale)}
        sections={resolved.sections}
        bottomSheet={resolved.bottomSheet}
      />
    </>
  )
}

export async function generateMetadata({ params }: Params): Promise<Metadata> {
  const { slug: rawSlug } = await params
  const slug = decodeURIComponent(rawSlug)
  const page = await queryMarketingPageBySlug({ slug })

  if (!page) {
    return {}
  }

  return {
    title: page.title,
  }
}

const queryMarketingPageBySlug = cache(async ({ slug }: { slug: string }) => {
  const { isEnabled: draft } = await draftMode()
  const payload = await getCMS()
  const headers = await nextHeaders()
  const { user } = await payload.auth({ headers })

  const result = await payload.find({
    collection: 'marketing-pages',
    depth: 2,
    draft,
    user,
    overrideAccess: false,
    limit: 1,
    pagination: false,
    where: {
      slug: {
        equals: slug,
      },
    },
  })

  return (result.docs?.[0] as MarketingPage | undefined) || null
})
