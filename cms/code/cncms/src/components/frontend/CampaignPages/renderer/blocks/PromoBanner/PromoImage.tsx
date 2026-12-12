import React from 'react'

import type { CampaignPromoImageBlock } from '../../model/types'
import { CampaignImageView } from '../../primitives/CampaignImage'
import styles from '../../styles/campaign-page.module.css'

type Props = {
  block: CampaignPromoImageBlock
}

export const PromoImage: React.FC<Props> = ({ block }) => (
  <div className={styles.promoImageFrame}>
    <CampaignImageView className={styles.promoImage} image={block.image} />
  </div>
)
