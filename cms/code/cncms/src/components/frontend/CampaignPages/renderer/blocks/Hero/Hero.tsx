import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type { CampaignHeroBlock } from '../../model/types'
import { CampaignImageView } from '../../primitives/CampaignImage'
import styles from '../../styles/campaign-page.module.css'

type Props = {
  block: CampaignHeroBlock
}

export const Hero: React.FC<Props> = ({ block }) => (
  <section className={styles.hero}>
    <CampaignImageView className={styles.heroImage} image={block.backgroundImage} />
    <div className={styles.heroShade} />
    <div className={styles.heroContent}>
      <CampaignImageView className={styles.heroLogo} image={block.logo} />
      <h1 className={styles.heroHeadline}>{renderPreviewText(block.headline)}</h1>
      {block.dateLabel ? (
        <p className={styles.heroDate}>{renderPreviewText(block.dateLabel)}</p>
      ) : null}
      {block.subtitle ? (
        <p className={styles.heroSubtitle}>{renderPreviewText(block.subtitle)}</p>
      ) : null}
    </div>
  </section>
)
