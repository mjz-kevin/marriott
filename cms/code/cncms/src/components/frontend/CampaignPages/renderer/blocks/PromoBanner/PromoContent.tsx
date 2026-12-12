import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type {
  CampaignCouponCardBlock,
  CampaignCta,
  CampaignDisclaimerBlock,
  CampaignPromoCardBlock,
  CampaignPromoContentBlock,
  CampaignPromoImageBlock,
  CampaignPromoTabsBlock,
} from '../../model/types'
import { CampaignImageView } from '../../primitives/CampaignImage'
import { CtaButton } from '../../primitives/CtaButton'
import styles from '../../styles/campaign-page.module.css'
import { CouponCard } from './CouponCard'
import { PromoCard } from './PromoCard'
import { PromoImage } from './PromoImage'
import { PromoTabs } from './PromoTabs'

type Props = {
  block: CampaignPromoContentBlock
}

const isCouponCard = (
  block: CampaignPromoContentBlock['sections'][number],
): block is CampaignCouponCardBlock => block.kind === 'coupon-card'

const isDisclaimer = (
  block: CampaignPromoContentBlock['sections'][number],
): block is CampaignDisclaimerBlock => block.kind === 'disclaimer'

const isPromoCard = (
  block: CampaignPromoContentBlock['sections'][number],
): block is CampaignPromoCardBlock => block.kind === 'promo-card' || block.kind === 'benefit-card'

const isPromoImage = (
  block: CampaignPromoContentBlock['sections'][number],
): block is CampaignPromoImageBlock => block.kind === 'promo-image'

const isPromoTabs = (
  block: CampaignPromoContentBlock['sections'][number],
): block is CampaignPromoTabsBlock => block.kind === 'promo-tabs'

const isStackContent = (
  block: CampaignPromoContentBlock['sections'][number],
): block is CampaignPromoCardBlock | CampaignPromoImageBlock =>
  isPromoCard(block) || isPromoImage(block)

const renderDisclaimers = (disclaimers: CampaignDisclaimerBlock[]) =>
  disclaimers.map((disclaimer) =>
    disclaimer.body ? (
      <p className={styles.finePrint} key={disclaimer.id}>
        {renderPreviewText(disclaimer.body)}
      </p>
    ) : null,
  )

const renderCtaGroup = (ctas: CampaignCta[]) => (
  <div className={styles.promoContentCtas}>
    {ctas.map((cta) => (
      <CtaButton cta={cta} key={cta.id} kind="pill" />
    ))}
  </div>
)

const renderContentWithCtas = (
  content: React.ReactNode,
  ctas: CampaignCta[] | undefined,
  hasContentSections: boolean,
) => {
  if (!ctas?.length) return content
  if (!hasContentSections) return renderCtaGroup(ctas)

  return (
    <div className={styles.promoContentActionRow}>
      {renderCtaGroup(ctas)}
      <div className={styles.promoContentBody}>{content}</div>
    </div>
  )
}

const renderBackgroundImage = (block: CampaignPromoContentBlock) =>
  block.backgroundImage?.src ? (
    <div className={styles.promoContentBackgroundMedia}>
      <CampaignImageView
        className={styles.promoContentBackgroundImage}
        image={block.backgroundImage}
      />
    </div>
  ) : null

export const PromoContent: React.FC<Props> = ({ block }) => {
  const disclaimers = block.sections.filter(isDisclaimer)
  const backgroundImage = renderBackgroundImage(block)

  if (block.layout === 'destination-guide') {
    const tabs = block.sections.find(isPromoTabs)

    return (
      <>
        {backgroundImage}
        {tabs ? <PromoTabs block={tabs} /> : null}
      </>
    )
  }

  if (block.layout === 'feature') {
    const image = block.sections.find(isPromoImage)
    const coupon = block.sections.find(isCouponCard)
    const featureImage = image?.image ?? block.backgroundImage

    return (
      <>
        <div className={styles.featureCard}>
          <CampaignImageView className={styles.featureImage} image={featureImage} />
          {block.ctas?.length ? (
            <div className={styles.featureCtaGroup}>
              {block.ctas.map((cta) => (
                <CtaButton cta={cta} key={cta.id} kind="pill" />
              ))}
            </div>
          ) : null}
          {coupon ? <CouponCard block={coupon} className={styles.featureCoupon} /> : null}
        </div>
        {renderDisclaimers(disclaimers)}
      </>
    )
  }

  if (block.layout === 'coupon-grid') {
    const coupons = block.sections.filter(isCouponCard)

    return (
      <>
        {renderContentWithCtas(
          <>
            {backgroundImage}
            {coupons.length ? (
              <div className={styles.couponGrid}>
                {coupons.map((coupon) => (
                  <CouponCard block={coupon} key={coupon.id} />
                ))}
              </div>
            ) : null}
          </>,
          block.ctas,
          Boolean(backgroundImage || coupons.length),
        )}
        {renderDisclaimers(disclaimers)}
      </>
    )
  }

  const stackContent = block.sections.filter(isStackContent)

  return (
    <>
      {renderContentWithCtas(
        <>
          {backgroundImage}
          {stackContent.length ? (
            <div className={styles.offerStack}>
              {stackContent.map((content) =>
                content.kind === 'promo-image' ? (
                  <PromoImage block={content} key={content.id} />
                ) : (
                  <PromoCard block={content} key={content.id} />
                ),
              )}
            </div>
          ) : null}
        </>,
        block.ctas,
        Boolean(backgroundImage || stackContent.length),
      )}
      {renderDisclaimers(disclaimers)}
    </>
  )
}
