import type { Metadata } from 'next'
import { draftMode, headers as nextHeaders } from 'next/headers'
import { notFound } from 'next/navigation'
import { cache } from 'react'

import { LegalPagePreviewRenderer } from '@/components/LegalPagePreviewRenderer'
import { LivePreviewListener } from '@/components/LivePreviewListener'
import { PreviewModeBanner } from '@/components/PreviewModeBanner'
import type { LegalPage } from '@/generated/payload-types'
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

export default async function LegalPageRoute({ params, searchParams }: Params) {
  const { slug: rawSlug } = await params
  const slug = decodeURIComponent(rawSlug)
  const { isEnabled: draft } = await draftMode()
  const sp = await searchParams
  const locale = readPreviewLocale(sp.locale)

  const page = await queryLegalPageBySlug({ slug })

  if (!page) {
    notFound()
  }

  const publishedPage = await queryPublishedLegalPageByID({ id: page.id })

  return (
    <>
      {draft ? (
        <PreviewModeBanner
          doc={page}
          externalLinks={getInAppPageLinks({
            pageType: 'legal',
            previewSlug: page.slug || slug,
            publishedSlug: publishedPage?.slug,
          })}
          locale={locale}
        />
      ) : null}
      {draft ? <LivePreviewListener /> : null}
      <LegalPagePreviewRenderer
        title={page.title}
        slug={page.slug}
        status={page._status}
        description={page.description}
        content={page.content}
        backgroundImage={page.backgroundImage}
        locale={locale}
      />
    </>
  )
}

export async function generateMetadata({ params }: Params): Promise<Metadata> {
  const { slug: rawSlug } = await params
  const slug = decodeURIComponent(rawSlug)
  const page = await queryLegalPageBySlug({ slug })

  if (!page) {
    return {}
  }

  return {
    title: page.title,
  }
}

const queryLegalPageBySlug = cache(async ({ slug }: { slug: string }) => {
  const { isEnabled: draft } = await draftMode()
  const payload = await getCMS()
  const headers = await nextHeaders()
  const { user } = await payload.auth({ headers })

  const result = await payload.find({
    collection: 'legal-pages',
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

  return (result.docs?.[0] as LegalPage | undefined) || null
})

const queryPublishedLegalPageByID = cache(async ({ id }: { id: LegalPage['id'] }) => {
  const payload = await getCMS()
  const headers = await nextHeaders()
  const { user } = await payload.auth({ headers })

  const result = await payload.find({
    collection: 'legal-pages',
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

  return (result.docs?.[0] as LegalPage | undefined) || null
})
