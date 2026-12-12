import React from 'react'

import type { CampaignFooterBlock } from '../../model/types'
import { CampaignImageView } from '../../primitives/CampaignImage'
import styles from '../../styles/campaign-page.module.css'

type Props = {
  block: CampaignFooterBlock
}

export const Footer: React.FC<Props> = ({ block }) => (
  <footer className={styles.footer}>
    <CampaignImageView className={styles.footerMark} image={block.mark} />
    <CampaignImageView className={styles.footerLogo} image={block.logo} />
  </footer>
)
