import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { PreviewTooltip } from '@/components/preview/share-component/PreviewTooltip'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

type CountdownUnit = {
  label: string
  value: string
}

const getText = (value: unknown): string | null =>
  typeof value === 'string' && value.trim() ? value.trim() : null

const getTagLabel = (tag: PreviewBlockLike): string | null => {
  if (tag.blockType === 'regular-tag') return getText(tag.text)
  if (tag.blockType === 'points-per-night-tag' && typeof tag.pointsPerNight === 'number') {
    return `${tag.pointsPerNight} pts/night`
  }
  if (tag.blockType === 'auction-qualifier-tag' && typeof tag.entryPoints === 'number') {
    return `${tag.entryPoints} entry points`
  }

  return null
}

const getCountdownUnits = (endDateTime: string): CountdownUnit[] | null => {
  const end = new Date(endDateTime).getTime()
  if (Number.isNaN(end)) return null

  const remaining = Math.max(0, end - Date.now())
  const days = Math.floor(remaining / (1000 * 60 * 60 * 24))
  const hours = Math.floor((remaining % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))
  const minutes = Math.floor((remaining % (1000 * 60 * 60)) / (1000 * 60))

  return [
    { label: '天', value: String(days).padStart(2, '0') },
    { label: '时', value: String(hours).padStart(2, '0') },
    { label: '分', value: String(minutes).padStart(2, '0') },
  ]
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title = getText(block.title) ?? 'Untitled slide'
  const body = getText(block.body)
  const imageUrl = resolveMediaURL(block.image)
  const cta = block.cta && typeof block.cta === 'object' ? (block.cta as PreviewBlockLike) : null
  const tags = Array.isArray(block.tags) ? block.tags : Array.isArray(block.tag) ? block.tag : []
  const visibleTags = tags
    .filter((tag): tag is PreviewBlockLike => Boolean(tag) && typeof tag === 'object')
    .map((tag) => ({
      iconUrl: resolveMediaURL(tag.icon),
      label: getTagLabel(tag),
    }))
    .filter((tag) => tag.label || tag.iconUrl)
    .slice(0, 3)
  const ctaText = getText(cta?.text)
  const ctaTarget = getText(cta?.target) ?? getText(block.target)
  const endDateTime = getText(block.endDateTime)
  const countdownUnits = endDateTime ? getCountdownUnits(endDateTime) : null

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Hero Banner"
      path={context.path}
      slug="hero-banner"
    >
      <div className={styles.heroBannerPreview}>
        <div className={styles.heroBannerImage}>
          {imageUrl ? (
            <PreviewImage src={imageUrl} alt={title} />
          ) : (
            <span>No image configured.</span>
          )}
        </div>
        <div className={styles.heroBannerOverlay} />
        <div className={styles.heroBannerContent}>
          {visibleTags.length ? (
            <div className={styles.heroBannerTags}>
              {visibleTags.map((tag, index) => (
                <span key={`${tag.label ?? 'tag'}-${index}`} className={styles.heroBannerTag}>
                  {tag.iconUrl ? (
                    <span className={styles.heroBannerTagIcon}>
                      <PreviewImage alt="" src={tag.iconUrl} />
                    </span>
                  ) : null}
                  {tag.label ? <span>{renderPreviewText(tag.label)}</span> : null}
                </span>
              ))}
            </div>
          ) : null}
          {countdownUnits ? (
            <div className={styles.heroBannerCountdownLayer}>
              <div aria-label="Countdown" className={styles.heroBannerCountdown}>
                {countdownUnits.map((unit) => (
                  <span key={unit.label} className={styles.heroBannerCountdownUnit}>
                    <span className={styles.heroBannerCountdownValue}>{unit.value}</span>
                    <span className={styles.heroBannerCountdownLabel}>{unit.label}</span>
                  </span>
                ))}
              </div>
            </div>
          ) : null}
          <div className={styles.heroBannerBottomContent}>
            <h3 className={styles.heroBannerTitle}>{renderPreviewText(title)}</h3>
            {body ? <p className={styles.heroBannerBody}>{renderPreviewText(body)}</p> : null}
            {ctaText ? (
              <PreviewTooltip target={ctaTarget}>
                <button
                  className={styles.heroBannerCta}
                  title={ctaTarget ?? undefined}
                  type="button"
                >
                  <span>{renderPreviewText(ctaText)}</span>
                  <span className={styles.heroBannerCtaIcon}>›</span>
                </button>
              </PreviewTooltip>
            ) : null}
          </div>
        </div>
      </div>
    </PreviewBlockFrame>
  )
}

export const heroBannerPreviewModule: PreviewBlockModule = {
  slug: 'hero-banner',
  label: 'Hero Banner',
  category: 'Common Banners',
  status: 'specific',
  Component,
}
