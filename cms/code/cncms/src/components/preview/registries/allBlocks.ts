import type { PreviewBlockModule, PreviewRegistry } from '@/components/preview/core/types'
import { benefitCardPreviewModule } from '@/components/preview/blocks/benefit-card'
import { promoCardIconPreviewModule } from '@/components/preview/blocks/promo-card-icon'
import { campaignInfoBarPreviewModule } from '@/components/preview/blocks/campaign-info-bar'
import { navigationBannerPreviewModule } from '@/components/preview/blocks/navigation-banner'
import { navigationItemPreviewModule } from '@/components/preview/blocks/navigation-item'
import { promoBannerPreviewModule } from '@/components/preview/blocks/promo-banner'
import { promoCardPreviewModule } from '@/components/preview/blocks/promo-card'
import { promoCardContentPreviewModule } from '@/components/preview/blocks/promo-card-content'
import { promoCardImagePreviewModule } from '@/components/preview/blocks/promo-card-image'
import { promoContentPreviewModule } from '@/components/preview/blocks/promo-content'
import { promoFooterPreviewModule } from '@/components/preview/blocks/promo-footer'
import { promoImagePreviewModule } from '@/components/preview/blocks/promo-image'
import { promoHeaderPreviewModule } from '@/components/preview/blocks/promo-header'
import { promoTabsPreviewModule } from '@/components/preview/blocks/promo-tabs'
import { heroBannerPreviewModule } from '@/components/preview/blocks/hero-banner'
import { campaignCardPreviewModule } from '@/components/preview/blocks/campaign-card'
import { circularCardPreviewModule } from '@/components/preview/blocks/circular-card'
import { cobrandCardPreviewModule } from '@/components/preview/blocks/cobrand-card'
import { hotelCardPreviewModule } from '@/components/preview/blocks/hotel-card'
import { miniCardPreviewModule } from '@/components/preview/blocks/mini-card'
import { optionCardPreviewModule } from '@/components/preview/blocks/option-card'
import { promotionCardPreviewModule } from '@/components/preview/blocks/promotion-card'
import { verticalCardPreviewModule } from '@/components/preview/blocks/vertical-card'
import { bottomSheetPreviewModule } from '@/components/preview/blocks/bottom-sheet'
import { cardListPreviewModule } from '@/components/preview/blocks/card-list'
import { carouselPreviewModule } from '@/components/preview/blocks/carousel'
import { pageNavigationBarPreviewModule } from '@/components/preview/blocks/page-navigation-bar'
import { ctaPreviewModule } from '@/components/preview/blocks/cta'
import { ctaButtonPreviewModule } from '@/components/preview/blocks/cta-button'
import { ctaGroupPreviewModule } from '@/components/preview/blocks/cta-group'
import { ctaTextPreviewModule } from '@/components/preview/blocks/cta-text'
import { couponCardAmountPreviewModule } from '@/components/preview/blocks/coupon-card-amount'
import { couponCardDescriptionPreviewModule } from '@/components/preview/blocks/coupon-card-description'
import { couponCardLabelPreviewModule } from '@/components/preview/blocks/coupon-card-label'
import { disclaimerPreviewModule } from '@/components/preview/blocks/disclaimer'
import { footerPreviewModule } from '@/components/preview/blocks/footer'
import { footerBackgroundImagePreviewModule } from '@/components/preview/blocks/footer-background-image'
import { footerDisclaimerTextPreviewModule } from '@/components/preview/blocks/footer-disclaimer-text'
import { footerImagePreviewModule } from '@/components/preview/blocks/footer-image'
import { heroPreviewModule } from '@/components/preview/blocks/hero'
import { promoHeaderSubtitlePreviewModule } from '@/components/preview/blocks/promo-header-subtitle'
import { promoHeaderTitlePreviewModule } from '@/components/preview/blocks/promo-header-title'
import { promoTabRichTextPreviewModule } from '@/components/preview/blocks/promo-tab-rich-text'
import { promoTabTitlePreviewModule } from '@/components/preview/blocks/promo-tab-title'
import { couponCardPreviewModule } from '@/components/preview/blocks/coupon-card'
import { bottomSheetItemPreviewModule } from '@/components/preview/blocks/bottom-sheet-item'
import { campaignPageNavigationItemPreviewModule } from '@/components/preview/blocks/campaign-page-navigation-item'
import { marketingPageNavigationItemPreviewModule } from '@/components/preview/blocks/marketing-page-navigation-item'
import { marketingSectionPreviewModule } from '@/components/preview/blocks/marketing-section'
import { sectionHeaderPreviewModule } from '@/components/preview/blocks/section-header'
import { subSectionHeaderPreviewModule } from '@/components/preview/blocks/sub-section-header'
import { termsAndConditionsPreviewModule } from '@/components/preview/blocks/terms-and-conditions'
import { auctionQualifierTagPreviewModule } from '@/components/preview/blocks/auction-qualifier-tag'
import { pointsPerNightTagPreviewModule } from '@/components/preview/blocks/points-per-night-tag'
import { regularTagPreviewModule } from '@/components/preview/blocks/regular-tag'

import { previewBlockMetadata } from './blockMetadata'

const genericModule = (meta: (typeof previewBlockMetadata)[number]): PreviewBlockModule => ({
  ...meta,
  status: 'generic',
})

const specificModules: PreviewBlockModule[] = [
  benefitCardPreviewModule,
  promoCardIconPreviewModule,
  campaignInfoBarPreviewModule,
  navigationBannerPreviewModule,
  navigationItemPreviewModule,
  promoBannerPreviewModule,
  promoCardPreviewModule,
  promoCardContentPreviewModule,
  promoCardImagePreviewModule,
  promoContentPreviewModule,
  promoFooterPreviewModule,
  promoImagePreviewModule,
  promoHeaderPreviewModule,
  promoTabsPreviewModule,
  heroBannerPreviewModule,
  campaignCardPreviewModule,
  circularCardPreviewModule,
  cobrandCardPreviewModule,
  hotelCardPreviewModule,
  miniCardPreviewModule,
  optionCardPreviewModule,
  promotionCardPreviewModule,
  verticalCardPreviewModule,
  bottomSheetPreviewModule,
  cardListPreviewModule,
  carouselPreviewModule,
  pageNavigationBarPreviewModule,
  bottomSheetItemPreviewModule,
  campaignPageNavigationItemPreviewModule,
  marketingPageNavigationItemPreviewModule,
  marketingSectionPreviewModule,
  sectionHeaderPreviewModule,
  subSectionHeaderPreviewModule,
  termsAndConditionsPreviewModule,
  auctionQualifierTagPreviewModule,
  pointsPerNightTagPreviewModule,
  regularTagPreviewModule,
  ctaPreviewModule,
  ctaButtonPreviewModule,
  ctaGroupPreviewModule,
  ctaTextPreviewModule,
  couponCardAmountPreviewModule,
  couponCardDescriptionPreviewModule,
  couponCardLabelPreviewModule,
  couponCardPreviewModule,
  disclaimerPreviewModule,
  footerPreviewModule,
  footerBackgroundImagePreviewModule,
  footerDisclaimerTextPreviewModule,
  footerImagePreviewModule,
  heroPreviewModule,
  promoHeaderSubtitlePreviewModule,
  promoHeaderTitlePreviewModule,
  promoTabRichTextPreviewModule,
  promoTabTitlePreviewModule,
]

const specificModuleAliases: Array<[slug: string, module: PreviewBlockModule]> = [
  ['bnft-crd-icon', promoCardIconPreviewModule],
  ['prm-crd-cnt', promoCardContentPreviewModule],
  ['prm-crd-img', promoCardImagePreviewModule],
  ['promo-tabs-rich-text', promoTabRichTextPreviewModule],
  ['prm-tabs-img', promoImagePreviewModule],
  ['promo-tabs-image', promoImagePreviewModule],
]

export const allPreviewBlockRegistry: PreviewRegistry = Object.fromEntries(
  previewBlockMetadata.map((meta) => [meta.slug, genericModule(meta)]),
)

for (const rendererModule of specificModules) {
  allPreviewBlockRegistry[rendererModule.slug] = rendererModule
}

for (const [slug, rendererModule] of specificModuleAliases) {
  const meta = previewBlockMetadata.find((item) => item.slug === slug)
  allPreviewBlockRegistry[slug] = {
    ...rendererModule,
    slug,
    label: meta?.label ?? rendererModule.label,
  }
}

export const pickPreviewRegistry = (slugs: string[]): PreviewRegistry => {
  return Object.fromEntries(
    slugs
      .map((slug) => {
        const rendererModule = allPreviewBlockRegistry[slug]
        return rendererModule ? ([slug, rendererModule] as const) : null
      })
      .filter((entry): entry is readonly [string, PreviewBlockModule] => entry !== null),
  )
}
