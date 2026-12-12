import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type { CampaignCta } from '../model/types'
import styles from '../styles/campaign-page.module.css'

type Props = {
  cta: CampaignCta
  kind?: 'destination' | 'pill' | 'standard'
}

export const CtaButton: React.FC<Props> = ({ cta, kind = 'standard' }) => {
  const className =
    kind === 'destination'
      ? styles.destinationCta
      : kind === 'pill'
        ? styles.ctaPill
        : cta.variant === 'secondary'
          ? styles.buttonSecondary
          : styles.buttonPrimary

  return (
    <a
      aria-disabled={cta.disabled ? 'true' : undefined}
      className={className}
      href={cta.disabled ? undefined : (cta.target ?? '#')}
    >
      {renderPreviewText(cta.label)}
      {kind === 'pill' ? <span aria-hidden="true">→</span> : null}
    </a>
  )
}
