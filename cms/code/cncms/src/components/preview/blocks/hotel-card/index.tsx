import React from 'react'

import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const hotelCodes = Array.isArray(block.hotelCodes)
    ? block.hotelCodes
        .map((item) =>
          item && typeof item === 'object' ? (item as { code?: unknown }).code : null,
        )
        .filter((code): code is string => typeof code === 'string' && code.trim().length > 0)
    : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Hotel Card"
      path={context.path}
      slug="hotel-card"
    >
      {hotelCodes.length ? (
        <ul className={styles.hotelCardList} aria-label="Hotel cards">
          {hotelCodes.map((code, index) => (
            <li className={styles.hotelCard} key={`${code}-${index}`}>
              <div
                className={styles.hotelCardImage}
                role="img"
                aria-label="Hotel image placeholder"
              >
                <span>Hotel</span>
              </div>
              <div className={styles.hotelCardContent}>
                <h3 className={styles.hotelCardTitle}>{renderPreviewText(code)}</h3>
                <p className={styles.hotelCardMeta}>10,000 积分 / 住宿</p>
              </div>
            </li>
          ))}
        </ul>
      ) : (
        <p className={styles.emptyState}>No hotel codes configured.</p>
      )}
    </PreviewBlockFrame>
  )
}

export const hotelCardPreviewModule: PreviewBlockModule = {
  slug: 'hotel-card',
  label: 'Hotel Card',
  category: 'Common Cards',
  status: 'specific',
  Component,
}
