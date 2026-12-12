import React from 'react'
import type { HeroBannerBlock, Media } from '@/generated/payload-types'
import { BaseButton } from '@/components/preview/BaseButton'
import { renderPreviewText } from '@/components/preview/core/PreviewText'

export const blockType = 'hero-banner'

function getMediaUrl(field: HeroBannerBlock['image']): string | undefined {
  if (!field || typeof field === 'number') return undefined
  return (field as Media).url ?? undefined
}

function CountdownDisplay({ endDateTime }: { endDateTime: string }) {
  const end = new Date(endDateTime).getTime()
  // eslint-disable-next-line react-hooks/purity -- preview-only static countdown snapshot; does not tick
  const now = Date.now()
  const diff = end - now

  if (diff <= 0) {
    return (
      <div style={{ fontSize: '0.85rem', color: '#ff6b6b', fontWeight: 600 }}>
        ⏰ Countdown expired
      </div>
    )
  }

  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))
  const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))

  return (
    <div
      style={{
        display: 'flex',
        gap: '0.75rem',
        justifyContent: 'center',
        marginTop: '0.75rem',
      }}
    >
      {[
        { value: days, label: 'Days' },
        { value: hours, label: 'Hours' },
        { value: minutes, label: 'Min' },
      ].map(({ value, label }) => (
        <div key={label} style={{ textAlign: 'center' }}>
          <div
            style={{
              background: 'rgba(255,255,255,0.2)',
              borderRadius: 6,
              padding: '4px 10px',
              fontSize: '1.25rem',
              fontWeight: 700,
              color: '#fff',
              minWidth: 40,
            }}
          >
            {value}
          </div>
          <div style={{ fontSize: '0.7rem', color: 'rgba(255,255,255,0.7)', marginTop: 2 }}>
            {label}
          </div>
        </div>
      ))}
    </div>
  )
}

export const Component: React.FC<{ block: HeroBannerBlock }> = ({ block }) => {
  const { tags, title, body, cta, endDateTime, target } = block
  const imageUrl = getMediaUrl(block.image)

  // Extract first tag text for display
  const tagLabel =
    tags && tags.length > 0
      ? tags[0].blockType === 'regular-tag'
        ? tags[0].text
        : tags[0].blockType === 'points-per-night-tag'
          ? `${tags[0].pointsPerNight} pts/night`
          : tags[0].blockType === 'auction-qualifier-tag'
            ? `${tags[0].entryPoints} entry pts`
            : null
      : null

  return (
    <div
      style={{
        position: 'relative',
        width: '100%',
        minHeight: 300,
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        textAlign: 'center',
        padding: '2rem 1.5rem',
        color: '#fff',
        background: imageUrl ? `url(${imageUrl}) center / cover no-repeat` : '#2D2D3D',
        overflow: 'hidden',
      }}
    >
      {/* Dark overlay for text readability */}
      <div
        style={{
          position: 'absolute',
          inset: 0,
          background: 'rgba(0,0,0,0.35)',
        }}
      />

      <div
        style={{
          position: 'relative',
          zIndex: 1,
          minWidth: 0,
          maxWidth: 360,
          overflowWrap: 'anywhere',
          wordBreak: 'break-word',
        }}
      >
        {tagLabel && (
          <span
            style={{
              display: 'inline-block',
              background: 'rgba(255,255,255,0.2)',
              borderRadius: 20,
              padding: '4px 14px',
              fontSize: '0.75rem',
              fontWeight: 600,
              marginBottom: '0.75rem',
              backdropFilter: 'blur(4px)',
            }}
          >
            {renderPreviewText(tagLabel)}
          </span>
        )}

        {title && (
          <h1
            style={{
              maxWidth: '100%',
              fontSize: '1.5rem',
              fontWeight: 700,
              margin: '0 0 0.5rem',
              lineHeight: 1.3,
              overflowWrap: 'anywhere',
              wordBreak: 'break-word',
            }}
          >
            {renderPreviewText(title)}
          </h1>
        )}

        {body && (
          <p style={{ fontSize: '0.9rem', opacity: 0.9, margin: '0 0 1rem', lineHeight: 1.5 }}>
            {renderPreviewText(body)}
          </p>
        )}

        {cta?.text && <BaseButton label={cta.text} url={cta.target || target || '#'} />}

        {endDateTime && <CountdownDisplay endDateTime={endDateTime} />}
      </div>
    </div>
  )
}
