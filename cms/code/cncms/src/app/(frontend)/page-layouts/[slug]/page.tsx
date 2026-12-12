import type { Metadata } from 'next'
import { draftMode, headers as nextHeaders } from 'next/headers'
import { notFound } from 'next/navigation'
import { cache } from 'react'

import { RenderPageLayoutSections } from '@/components/PageLayoutRenderer'
import { LivePreviewListener } from '@/components/LivePreviewListener'
import { PreviewModeBanner } from '@/components/PreviewModeBanner'
import getCMS from '@/utilities/getCMS'
import type { PageLayout } from '@/generated/payload-types'

type Params = {
  params: Promise<{
    slug: string
  }>
}

// Page layout routes are for preview only — no static pre-rendering.
export const dynamicParams = true
export const dynamic = 'force-dynamic'

export default async function PageLayoutPage({ params }: Params) {
  const { slug: rawSlug } = await params
  const slug = decodeURIComponent(rawSlug)
  // Uses Next.js Draft mode: https://nextjs.org/docs/app/guides/draft-mode
  const { isEnabled: draft } = await draftMode()
  const page = await queryPageLayoutBySlug({ slug })

  if (!page) {
    notFound()
  }

  return (
    <>
      {draft ? <PreviewModeBanner /> : null}
      {draft ? <LivePreviewListener /> : null}
      <RenderPageLayoutSections sections={page.sections ?? null} />
    </>
  )
}

export async function generateMetadata({ params }: Params): Promise<Metadata> {
  const { slug: rawSlug } = await params
  const slug = decodeURIComponent(rawSlug)
  const page = await queryPageLayoutBySlug({ slug })

  if (!page) {
    return {}
  }

  return {
    title: page.title,
  }
}

const queryPageLayoutBySlug = cache(async ({ slug }: { slug: string }) => {
  const { isEnabled: draft } = await draftMode()
  const payload = await getCMS()

  // Authenticate the user from their session cookie so access control is
  // enforced even in draft mode — no overrideAccess bypass. A user with
  // minimal permissions cannot escalate via preview mode.
  const headers = await nextHeaders()
  const { user } = await payload.auth({ headers })

  const result = await payload.find({
    collection: 'page-layouts',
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

  return (result.docs?.[0] as PageLayout | undefined) || null
})
