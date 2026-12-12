import React from 'react'

/* eslint-disable @next/next/no-img-element */

import type { CampaignImage } from '../model/types'
import styles from '../styles/campaign-page.module.css'

type Props = {
  className?: string
  image?: CampaignImage | null
}

export const CampaignImageView: React.FC<Props> = ({ className, image }) => {
  if (!image?.src) {
    return <span aria-hidden="true" className={`${styles.imagePlaceholder} ${className ?? ''}`} />
  }

  return <img alt={image.alt ?? ''} className={className} src={image.src} />
}
