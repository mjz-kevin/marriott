import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type {
  CampaignPromoBannerBlock,
  CampaignPromoContentBlock,
  CampaignPromoFooterBlock,
  CampaignPromoHeaderBlock,
} from '../../model/types'
import styles from '../../styles/campaign-page.module.css'
import { PromoContent } from './PromoContent'
import { PromoFooter } from './PromoFooter'
import { PromoHeader } from './PromoHeader'

type Props = {
  block: CampaignPromoBannerBlock
}

const isPromoHeader = (
  block: CampaignPromoBannerBlock['sections'][number],
): block is CampaignPromoHeaderBlock => block.kind === 'promo-header'

const isPromoContent = (
  block: CampaignPromoBannerBlock['sections'][number],
): block is CampaignPromoContentBlock => block.kind === 'promo-content'

const isPromoFooter = (
  block: CampaignPromoBannerBlock['sections'][number],
): block is CampaignPromoFooterBlock => block.kind === 'promo-footer'

export const PromoBanner: React.FC<Props> = ({ block }) => {
  const headers = block.sections.filter(isPromoHeader)
  const contents = block.sections.filter(isPromoContent)
  const footers = block.sections.filter(isPromoFooter)
  const isDestinationGuide = contents.some((content) => content.layout === 'destination-guide')
  const hasContentBackgroundImage = contents.some(
    (content) => content.layout !== 'feature' && content.backgroundImage?.src,
  )

  if (isDestinationGuide) {
    const heading = headers[0]

    return (
      <section className={styles.destinationSection} id={block.id}>
        {heading ? <h2>{renderPreviewText(heading.title)}</h2> : null}
        {contents.map((content) => (
          <PromoContent block={content} key={content.id} />
        ))}
      </section>
    )
  }

  return (
    <section
      className={`${styles.peachSection} ${hasContentBackgroundImage ? styles.mediaPromoSection : ''}`}
      id={block.id}
    >
      {headers.map((header) => (
        <PromoHeader block={header} key={header.id} />
      ))}
      {contents.map((content) => (
        <PromoContent block={content} key={content.id} />
      ))}
      {footers.map((footer) => (
        <PromoFooter block={footer} key={footer.id} />
      ))}
    </section>
  )
}
