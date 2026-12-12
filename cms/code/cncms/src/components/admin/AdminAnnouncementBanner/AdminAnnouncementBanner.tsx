'use client'

import { usePayloadAPI } from '@payloadcms/ui'
import { CircleAlert } from 'lucide-react'
import type { CSSProperties } from 'react'
import React, { useMemo } from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import type { AdminAnnouncement, Media } from '@/generated/payload-types'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'
import { renderLexicalHTML } from '@/utilities/richText/renderLexicalHTML'

interface PublicConfigData {
  PUBLIC_CONSOLE_ASSET_HOST?: string | null
}

interface AnnouncementImage {
  alt: string
  url: string
}

interface AnnouncementImagePair {
  dark: AnnouncementImage | null
  light: AnnouncementImage | null
}

const FALLBACK_BANNER_IMAGE_PATH = '/static/img/landing/landscape-bg.JPG'

const QUICK_ACCESS_LINKS = [
  { href: '/admin/component-catalog', label: '组件试用入口' },
  { href: '/admin/collections/audiences', label: '人群包配置入口' },
  { href: '/admin/collections/reviews', label: '待审核任务入口' },
  { href: '/admin/account', label: '个人中心入口' },
] as const

const SUPPORT_EMAIL = 'CN_CMS_Support@marriott.com'

function buildFallbackBannerImageURL(assetsHost?: string | null): string {
  const configuredURL = buildConsoleAssetURL(FALLBACK_BANNER_IMAGE_PATH)
  if (configuredURL !== FALLBACK_BANNER_IMAGE_PATH) return configuredURL

  const host = assetsHost?.replace(/\/$/, '')
  return host ? `${host}${FALLBACK_BANNER_IMAGE_PATH}` : configuredURL
}

function resolveMediaImage(media: unknown): AnnouncementImage | null {
  if (!media || typeof media !== 'object') return null

  const url = resolveMediaURL(media)
  if (!url) return null

  const mediaAlt = (media as Partial<Media>).alt
  const alt = typeof mediaAlt === 'string' ? mediaAlt.trim() : ''
  return { alt, url }
}

function resolveAnnouncementImages(
  imageGroup: AdminAnnouncement['header'] | AdminAnnouncement['footer'],
): AnnouncementImagePair | null {
  if (!imageGroup) return null

  const light = resolveMediaImage(imageGroup.image)
  const dark = resolveMediaImage(imageGroup.imageDark)
  if (!light && !dark) return null

  return { light, dark }
}

function AnnouncementThemeImages({
  images,
}: {
  images: AnnouncementImagePair
}): React.ReactElement {
  const { dark, light } = images

  if (light && dark) {
    return (
      <>
        <img
          alt={light.alt}
          className="admin-announcement-banner__image admin-announcement-banner__image--light"
          src={light.url}
        />
        <img
          alt={dark.alt || light.alt}
          className="admin-announcement-banner__image admin-announcement-banner__image--dark"
          src={dark.url}
        />
      </>
    )
  }

  const image = light ?? dark
  if (!image) return <></>

  return <img alt={image.alt} className="admin-announcement-banner__image" src={image.url} />
}

function splitRichTextSections(html: string | null): string[] {
  if (!html) return []

  if (typeof document === 'undefined') return [html]

  const doc = new DOMParser().parseFromString(`<div>${html}</div>`, 'text/html')
  const root = doc.body.firstElementChild
  if (!root) return [html]

  const sections: string[] = []
  let current: Element[] = []

  for (const child of Array.from(root.children)) {
    if (child.tagName === 'H2' && current.length > 0) {
      sections.push(current.map((node) => node.outerHTML).join(''))
      current = [child]
      continue
    }

    current.push(child)
  }

  if (current.length > 0) {
    sections.push(current.map((node) => node.outerHTML).join(''))
  }

  return sections.length > 0 ? sections : [html]
}

function DashboardUtilityRow(): React.ReactElement {
  return (
    <div className="admin-announcement-banner__utility-row">
      <div className="admin-announcement-banner__section admin-announcement-banner__card admin-announcement-banner__quick-access">
        <h2>快速入口</h2>
        <ul className="list-bullet">
          {QUICK_ACCESS_LINKS.map(({ href, label }) => (
            <li key={href}>
              <a href={href}>{label}</a>
            </li>
          ))}
        </ul>
      </div>

      <div className="admin-announcement-banner__section admin-announcement-banner__card admin-announcement-banner__help-support">
        <h2>帮助与支持</h2>
        <p className="admin-announcement-banner__support-note">
          <CircleAlert aria-hidden className="admin-announcement-banner__support-icon" size={16} />
          如遇权限或使用问题，请联系超级管理员或邮件至{' '}
          <a href={`mailto:${SUPPORT_EMAIL}`}>{SUPPORT_EMAIL}</a>
        </p>
      </div>
    </div>
  )
}

export const AdminAnnouncementBanner: React.FC = () => {
  const [{ data, isError, isLoading }] = usePayloadAPI('/api/globals/admin-announcement', {
    initialParams: { depth: 1 },
  })
  const [{ data: publicConfig }] = usePayloadAPI('/api/public-config')
  const announcement = data as AdminAnnouncement | null | undefined
  const config = publicConfig as PublicConfigData | null | undefined

  const headerImages = useMemo(
    () => (announcement?.enabled ? resolveAnnouncementImages(announcement.header) : null),
    [announcement],
  )
  const footerImages = useMemo(
    () => (announcement?.enabled ? resolveAnnouncementImages(announcement.footer) : null),
    [announcement],
  )
  const announcementHTML = useMemo(
    () => (announcement?.enabled ? renderLexicalHTML(announcement.content) : null),
    [announcement],
  )
  const contentSections = useMemo(() => splitRichTextSections(announcementHTML), [announcementHTML])
  const hasAnnouncement = Boolean(headerImages || announcementHTML || footerImages)

  const fallbackBannerImageURL = useMemo(
    () => buildFallbackBannerImageURL(config?.PUBLIC_CONSOLE_ASSET_HOST),
    [config?.PUBLIC_CONSOLE_ASSET_HOST],
  )
  const fallbackBannerStyle = useMemo<CSSProperties>(
    () => ({
      backgroundImage: `url(${JSON.stringify(fallbackBannerImageURL)})`,
    }),
    [fallbackBannerImageURL],
  )

  if (isLoading || isError) return null

  const utilityRow = <DashboardUtilityRow />

  if (!hasAnnouncement) {
    return (
      <aside
        aria-label="Dashboard welcome"
        className="admin-announcement-banner admin-announcement-banner--composed"
      >
        <div
          className="admin-announcement-banner__fallback admin-announcement-banner__card"
          style={fallbackBannerStyle}
        >
          <h1 className="admin-announcement-banner__fallback-title">
            Welcome to the China CMS Dashboard!
          </h1>
        </div>
        {utilityRow}
      </aside>
    )
  }

  return (
    <aside
      aria-live="polite"
      className="admin-announcement-banner admin-announcement-banner--composed"
    >
      {headerImages ? (
        <div className="admin-announcement-banner__header admin-announcement-banner__card">
          <AnnouncementThemeImages images={headerImages} />
        </div>
      ) : null}

      {utilityRow}

      {contentSections.length > 0 ? (
        <div className="admin-announcement-banner__sections">
          {contentSections.map((sectionHTML, index) => (
            <div
              key={`announcement-section-${index}`}
              className="admin-announcement-banner__section admin-announcement-banner__card"
              dangerouslySetInnerHTML={{ __html: sectionHTML }}
            />
          ))}
        </div>
      ) : null}

      {footerImages ? (
        <div className="admin-announcement-banner__footer admin-announcement-banner__card">
          <AnnouncementThemeImages images={footerImages} />
        </div>
      ) : null}
    </aside>
  )
}
