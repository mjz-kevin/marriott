import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type { CampaignPromoHeaderBlock } from '../../model/types'
import { CampaignImageView } from '../../primitives/CampaignImage'
import styles from '../../styles/campaign-page.module.css'

type Props = {
  block: CampaignPromoHeaderBlock
}

export const PromoHeader: React.FC<Props> = ({ block }) => (
  <div className={styles.sectionHeading}>
    <CampaignImageView className={styles.sectionIcon} image={block.icon} />
    <div>
      <h2>{renderPreviewText(block.title)}</h2>
      {block.subtitle ? <p>{renderPreviewText(block.subtitle)}</p> : null}
    </div>
  </div>
)
