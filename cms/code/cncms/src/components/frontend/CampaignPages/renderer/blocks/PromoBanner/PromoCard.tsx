import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type { CampaignPromoCardBlock } from '../../model/types'
import { CampaignImageView } from '../../primitives/CampaignImage'
import { CtaButton } from '../../primitives/CtaButton'
import styles from '../../styles/campaign-page.module.css'

type Props = {
  block: CampaignPromoCardBlock
  presentation?: 'destination' | 'offer'
}

export const PromoCard: React.FC<Props> = ({ block, presentation = 'offer' }) => {
  if (presentation === 'destination') {
    return (
      <article className={styles.destinationCard}>
        <CampaignImageView className={styles.destinationImage} image={block.image} />
        <h3>{renderPreviewText(block.title)}</h3>
        {block.description ? <p>{renderPreviewText(block.description)}</p> : null}
        {block.ctas?.[0] ? <CtaButton cta={block.ctas[0]} kind="destination" /> : null}
      </article>
    )
  }

  return (
    <article className={styles.offerCard}>
      <div className={styles.offerMediaWrap}>
        <CampaignImageView className={styles.offerMedia} image={block.image} />
        {block.limitLabel ? (
          <span className={styles.limitBadge}>{renderPreviewText(block.limitLabel)}</span>
        ) : null}
      </div>
      <div className={styles.offerContent}>
        <h3>{renderPreviewText(block.title)}</h3>
        {block.subtitle ? (
          <p className={styles.offerSubtitle}>{renderPreviewText(block.subtitle)}</p>
        ) : null}
        {block.ctas?.length ? (
          <div className={styles.buttonRow}>
            {block.ctas.map((cta) => (
              <CtaButton cta={cta} key={cta.id} />
            ))}
          </div>
        ) : null}
        {block.description ? (
          <p className={styles.finePrint}>{renderPreviewText(block.description)}</p>
        ) : null}
      </div>
    </article>
  )
}
