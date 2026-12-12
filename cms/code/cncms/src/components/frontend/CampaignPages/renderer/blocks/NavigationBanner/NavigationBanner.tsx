import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type { CampaignNavigationBannerBlock } from '../../model/types'
import { CampaignImageView } from '../../primitives/CampaignImage'
import styles from '../../styles/campaign-page.module.css'

type Props = {
  block: CampaignNavigationBannerBlock
}

export const NavigationBanner: React.FC<Props> = ({ block }) => {
  if (!block.items.length) return null

  return (
    <nav aria-label={block.title ?? 'Campaign sections'} className={styles.navigationBanner}>
      {block.items.map((item) => (
        <a className={styles.navigationBannerItem} href={item.target ?? '#'} key={item.id}>
          <CampaignImageView className={styles.navigationBannerIcon} image={item.icon} />
          <span>{renderPreviewText(item.label)}</span>
        </a>
      ))}
    </nav>
  )
}
