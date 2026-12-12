import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type { CampaignCouponCardBlock } from '../../model/types'
import styles from '../../styles/campaign-page.module.css'

type Props = {
  block: CampaignCouponCardBlock
  className?: string
}

export const CouponCard: React.FC<Props> = ({ block, className }) => (
  <article className={[styles.couponCard, className].filter(Boolean).join(' ')}>
    <div className={styles.couponCardMain}>
      <strong className={styles.couponCardAmount}>
        {block.currencySymbol ? (
          <span className={styles.couponCardCurrency}>
            {renderPreviewText(block.currencySymbol)}
          </span>
        ) : null}
        <span className={styles.couponCardValue}>{renderPreviewText(block.amount)}</span>
      </strong>
      {block.threshold ? (
        <p className={styles.couponCardThreshold}>{renderPreviewText(block.threshold)}</p>
      ) : null}
    </div>
    <span aria-hidden="true" className={styles.couponCardDivider} />
    {block.label ? (
      <p className={styles.couponCardLabel}>{renderPreviewText(block.label)}</p>
    ) : null}
  </article>
)
