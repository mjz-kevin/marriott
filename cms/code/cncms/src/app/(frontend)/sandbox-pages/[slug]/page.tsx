import type { Metadata } from 'next'
import { draftMode, headers as nextHeaders } from 'next/headers'
import { notFound } from 'next/navigation'
import { cache } from 'react'

import { RenderSandboxPagesBlocks } from '@/components/SandboxPagesRenderer'
import { LivePreviewListener } from '@/components/LivePreviewListener'
import { PreviewModeBanner } from '@/components/PreviewModeBanner'
import getCMS from '@/utilities/getCMS'
import type { SandboxPage } from '@/generated/payload-types'
import { readPreviewLocale } from '@/utilities/readPreviewLocale'

type Params = {
  params: Promise<{
    slug: string
  }>
  searchParams: Promise<Record<string, string | string[] | undefined>>
}

export const dynamicParams = true
export const dynamic = 'force-dynamic'

export default async function SandboxPageRoute({ params, searchParams }: Params) {
  const { slug: rawSlug } = await params
  const slug = decodeURIComponent(rawSlug)
  const { isEnabled: draft } = await draftMode()
  const sp = await searchParams
  const page = await querySandboxPageBySlug({ slug })

  if (!page) {
    notFound()
  }

  return (
    <>
      {draft ? <PreviewModeBanner /> : null}
      {draft ? <LivePreviewListener /> : null}
      <RenderSandboxPagesBlocks
        blocks={page.blocks ?? null}
        locale={readPreviewLocale(sp.locale)}
      />
    </>
  )
}

export async function generateMetadata({ params }: Params): Promise<Metadata> {
  const { slug: rawSlug } = await params
  const slug = decodeURIComponent(rawSlug)
  const page = await querySandboxPageBySlug({ slug })

  if (!page) {
    return {}
  }

  return {
    title: page.title,
  }
}

const querySandboxPageBySlug = cache(async ({ slug }: { slug: string }) => {
  const { isEnabled: draft } = await draftMode()
  const payload = await getCMS()

  const headers = await nextHeaders()
  const { user } = await payload.auth({ headers })

  const result = await payload.find({
    collection: 'sandbox-pages',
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

  return (result.docs?.[0] as SandboxPage | undefined) || null
})
