import type { Metadata } from 'next'
import { draftMode, headers as nextHeaders } from 'next/headers'
import { notFound } from 'next/navigation'
import { cache } from 'react'

import { LivePreviewListener } from '@/components/LivePreviewListener'
import { CampaignPagePreviewRenderer } from '@/components/preview/CampaignPages/CampaignPagePreviewRenderer'
import { PreviewModeBanner } from '@/components/PreviewModeBanner'
import { resolveDocAudiences } from '@/federation/audiences/resolveDocAudiences'
import type { CampTemplate } from '@/generated/payload-types'
import {
  buildPreviewAudienceCtx,
  readPreviewAudienceIds,
  readPreviewSkipAudience,
} from '@/utilities/buildPreviewAudienceCtx'
import getCMS from '@/utilities/getCMS'
import { getInAppPageLinks } from '@/utilities/inAppPageLinks'
import { readPreviewLocale } from '@/utilities/readPreviewLocale'

type Params = {
  params: Promise<{
    slug: string
  }>
  searchParams: Promise<Record<string, string | string[] | undefined>>
}

export const dynamicParams = true
export const dynamic = 'force-dynamic'

export default async function CampaignPageRoute({ params, searchParams }: Params) {
  const { slug: rawSlug } = await params
  const slug = decodeURIComponent(rawSlug)
  const { isEnabled: draft } = await draftMode()
  const sp = await searchParams
  const page = await queryCampaignTemplateBySlug({ slug })
  const locale = readPreviewLocale(sp.locale)

  if (!page) {
    notFound()
  }

  const publishedPage = await queryPublishedCampaignTemplateByID({ id: page.id })
  const ctx = await buildPreviewAudienceCtx(readPreviewAudienceIds(sp.aud), {
    skipTargeting: readPreviewSkipAudience(sp.skipAud),
  })
  const resolved = resolveDocAudiences(page, ctx)

  return (
    <>
      {draft ? (
        <PreviewModeBanner
          doc={page}
          externalLinks={getInAppPageLinks({
            pageType: 'campaign',
            previewSlug: page.slug || slug,
            publishedSlug: publishedPage?.slug,
          })}
          locale={locale}
        />
      ) : null}
      {draft ? <LivePreviewListener /> : null}
      <CampaignPagePreviewRenderer
        title={resolved.title}
        slug={resolved.slug}
        status={resolved._status}
        description={resolved.description}
        backgroundColor={resolved.backgroundColor}
        backgroundImage={resolved.backgroundImage}
        locale={locale}
        pageSections={resolved.pageSections}
      />
    </>
  )
}

export async function generateMetadata({ params }: Params): Promise<Metadata> {
  const { slug: rawSlug } = await params
  const slug = decodeURIComponent(rawSlug)
  const page = await queryCampaignTemplateBySlug({ slug })

  if (!page) {
    return {}
  }

  return {
    title: page.title,
  }
}

const queryCampaignTemplateBySlug = cache(async ({ slug }: { slug: string }) => {
  const { isEnabled: draft } = await draftMode()
  const payload = await getCMS()
  const headers = await nextHeaders()
  const { user } = await payload.auth({ headers })

  const result = await payload.find({
    collection: 'camp-templates',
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

  return (result.docs?.[0] as CampTemplate | undefined) || null
})

const queryPublishedCampaignTemplateByID = cache(async ({ id }: { id: CampTemplate['id'] }) => {
  const payload = await getCMS()
  const headers = await nextHeaders()
  const { user } = await payload.auth({ headers })

  const result = await payload.find({
    collection: 'camp-templates',
    depth: 0,
    draft: false,
    user,
    overrideAccess: false,
    limit: 1,
    pagination: false,
    where: {
      id: {
        equals: id,
      },
      _status: {
        equals: 'published',
      },
    },
  })

  return (result.docs?.[0] as CampTemplate | undefined) || null
})
