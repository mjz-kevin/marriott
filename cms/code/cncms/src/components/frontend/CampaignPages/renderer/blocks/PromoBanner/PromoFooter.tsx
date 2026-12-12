import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type { CampaignPromoFooterBlock } from '../../model/types'
import { CtaButton } from '../../primitives/CtaButton'
import styles from '../../styles/campaign-page.module.css'

type Props = {
  block: CampaignPromoFooterBlock
}

export const PromoFooter: React.FC<Props> = ({ block }) => (
  <>
    {block.ctas?.length ? (
      <div className={styles.buttonRow}>
        {block.ctas.map((cta) => (
          <CtaButton cta={cta} key={cta.id} />
        ))}
      </div>
    ) : null}
    {block.note ? <p className={styles.finePrint}>{renderPreviewText(block.note)}</p> : null}
  </>
)
