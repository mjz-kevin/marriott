import type { I18nLabel } from '@/utilities/resolveI18nLabel'

type InAppPageType = 'campaign' | 'legal'

export type InAppPageLink = {
  href: string
  label: I18nLabel
}

type InAppPageLinkOptions = {
  pageType: InAppPageType
  previewSlug?: string | null
  publishedSlug?: string | null
}

const PREVIEW_IN_APP_LABEL = { en: 'Hi-Fi Preview', zh: '高保真预览' }
const VIEW_IN_APP_LABEL = { en: 'Published Preview', zh: '已发布预览' }

function hasText(value: string | null | undefined): value is string {
  return typeof value === 'string' && value.trim().length > 0
}

function joinURL(baseURL: string, path: string): string {
  const trimmedBase = baseURL.trim().replace(/\/+$/, '')
  const normalizedPath = path.startsWith('/') ? path : `/${path}`

  return `${trimmedBase}${normalizedPath}`
}

function buildDraftModeHref({
  baseURL,
  path,
  secret,
  slug,
}: {
  baseURL?: string | null
  path: string
  secret?: string | null
  slug?: string | null
}): string | null {
  if (!hasText(baseURL)) return null
  if (!hasText(secret)) return null

  const encodedSecret = encodeURIComponent(secret.trim())
  const encodedSlug = hasText(slug) ? `&slug=${encodeURIComponent(slug.trim())}` : ''

  return joinURL(baseURL, `${path}?secret=${encodedSecret}${encodedSlug}`)
}

function getCampaignPreviewHref(previewSlug: string): string | null {
  return buildDraftModeHref({
    baseURL: process.env.CAMPAIGN_PAGE_IN_APP_BASE_URL,
    path: '/api/draft/member-day',
    secret: process.env.CAMPAIGN_PAGE_DRAFT_MODE_SECRET,
    slug: previewSlug,
  })
}

function buildPublishedHref(
  baseURL: string | null | undefined,
  slug?: string | null,
): string | null {
  if (!hasText(baseURL)) return null
  if (!hasText(slug)) return null

  return joinURL(baseURL, encodeURIComponent(slug.trim()))
}

function getCampaignPublishedHref(publishedSlug?: string | null): string | null {
  return buildPublishedHref(process.env.CAMPAIGN_PAGE_IN_APP_BASE_URL, publishedSlug)
}

function getLegalPreviewHref(previewSlug: string): string | null {
  return buildDraftModeHref({
    baseURL: process.env.LEGAL_PAGE_IN_APP_BASE_URL,
    path: '/api/draft/legal-page',
    secret: process.env.LEGAL_PAGE_DRAFT_MODE_SECRET,
    slug: previewSlug,
  })
}

function getLegalPublishedHref(publishedSlug?: string | null): string | null {
  return buildPublishedHref(process.env.LEGAL_PAGE_IN_APP_BASE_URL, publishedSlug)
}

export function getInAppPageLinks({
  pageType,
  previewSlug,
  publishedSlug,
}: InAppPageLinkOptions): InAppPageLink[] {
  const links: InAppPageLink[] = []

  const previewHref =
    pageType === 'legal' && hasText(previewSlug)
      ? getLegalPreviewHref(previewSlug)
      : pageType === 'campaign' && hasText(previewSlug)
        ? getCampaignPreviewHref(previewSlug)
        : null

  if (previewHref) {
    links.push({
      href: previewHref,
      label: PREVIEW_IN_APP_LABEL,
    })
  }

  const publishedSlugForHref = hasText(publishedSlug) ? publishedSlug : previewSlug

  const viewHref =
    pageType === 'legal'
      ? getLegalPublishedHref(publishedSlugForHref)
      : pageType === 'campaign'
        ? getCampaignPublishedHref(publishedSlugForHref)
        : null

  if (viewHref) {
    links.push({
      href: viewHref,
      label: VIEW_IN_APP_LABEL,
    })
  }

  return links
}
