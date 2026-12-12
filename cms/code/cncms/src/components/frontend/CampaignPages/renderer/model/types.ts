export type CampaignImage = {
  alt?: string | null
  src?: string | null
}

export type CampaignTheme = {
  accentColor?: string | null
  cardBackgroundColor?: string | null
  contentBackgroundColor?: string | null
  mutedTextColor?: string | null
  pageBackgroundColor?: string | null
  primaryTextColor?: string | null
  sectionBackgroundColor?: string | null
}

export type CampaignBrandAssets = {
  footerLogo?: CampaignImage | null
  footerMark?: CampaignImage | null
  primaryLogo?: CampaignImage | null
}

export type CampaignCta = {
  disabled?: boolean | null
  id: string
  label: string
  target?: string | null
  variant?: 'primary' | 'secondary' | 'text'
}

export type CampaignNavItem = {
  icon?: CampaignImage | null
  id: string
  label: string
  target?: string | null
}

type CampaignBaseBlock = {
  id: string
  theme?: CampaignTheme
}

export type CampaignHeroBlock = CampaignBaseBlock & {
  backgroundImage?: CampaignImage | null
  dateLabel?: string | null
  headline: string
  kind: 'hero'
  logo?: CampaignImage | null
  subtitle?: string | null
}

export type CampaignInfoBarBlock = CampaignBaseBlock & {
  ctas?: CampaignCta[]
  kind: 'campaign-info-bar'
  logo?: CampaignImage | null
  text?: string | null
}

export type CampaignNavigationBannerBlock = CampaignBaseBlock & {
  items: CampaignNavItem[]
  kind: 'navigation-banner'
  title?: string | null
}

export type CampaignPromoHeaderBlock = CampaignBaseBlock & {
  backgroundImage?: CampaignImage | null
  icon?: CampaignImage | null
  kind: 'promo-header'
  subtitle?: string | null
  title: string
}

export type CampaignPromoCardBlock = CampaignBaseBlock & {
  ctas?: CampaignCta[]
  description?: string | null
  image?: CampaignImage | null
  kind: 'promo-card'
  limitLabel?: string | null
  subtitle?: string | null
  title: string
}

export type CampaignBenefitCardBlock = CampaignBaseBlock & {
  ctas?: CampaignCta[]
  description?: string | null
  image?: CampaignImage | null
  kind: 'benefit-card'
  subtitle?: string | null
  title: string
}

export type CampaignCouponCardBlock = CampaignBaseBlock & {
  amount: string
  currencySymbol?: string | null
  kind: 'coupon-card'
  label?: string | null
  threshold?: string | null
}

export type CampaignPromoImageBlock = CampaignBaseBlock & {
  image?: CampaignImage | null
  kind: 'promo-image'
}

export type CampaignPromoTabsBlock = CampaignBaseBlock & {
  cards: CampaignPromoCardBlock[]
  kind: 'promo-tabs'
  tabs: Array<{
    cards?: CampaignPromoCardBlock[]
    id: string
    label: string
    target?: string | null
  }>
  title?: string | null
}

export type CampaignDisclaimerBlock = CampaignBaseBlock & {
  body?: string | null
  heading?: string | null
  kind: 'disclaimer'
}

export type CampaignPromoContentChildBlock =
  | CampaignBenefitCardBlock
  | CampaignCouponCardBlock
  | CampaignDisclaimerBlock
  | CampaignPromoCardBlock
  | CampaignPromoImageBlock
  | CampaignPromoTabsBlock

export type CampaignPromoContentBlock = CampaignBaseBlock & {
  backgroundImage?: CampaignImage | null
  ctas?: CampaignCta[]
  kind: 'promo-content'
  layout: 'auto' | 'coupon-grid' | 'destination-guide' | 'feature' | 'offer-stack'
  sections: CampaignPromoContentChildBlock[]
}

export type CampaignPromoFooterBlock = CampaignBaseBlock & {
  ctas?: CampaignCta[]
  kind: 'promo-footer'
  note?: string | null
}

export type CampaignPromoBannerBlock = CampaignBaseBlock & {
  kind: 'promo-banner'
  sections: Array<CampaignPromoContentBlock | CampaignPromoFooterBlock | CampaignPromoHeaderBlock>
}

export type CampaignFooterBlock = CampaignBaseBlock & {
  kind: 'footer'
  logo?: CampaignImage | null
  mark?: CampaignImage | null
}

export type UnsupportedCampaignSection = CampaignBaseBlock & {
  kind: 'unsupported'
  sourceBlockType: string
}

export type CampaignPageSection =
  | CampaignFooterBlock
  | CampaignHeroBlock
  | CampaignInfoBarBlock
  | CampaignNavigationBannerBlock
  | CampaignPromoBannerBlock
  | UnsupportedCampaignSection

export type MappingDiagnostic = {
  code:
    | 'missing-content'
    | 'missing-media'
    | 'missing-target'
    | 'unsupported-section'
    | 'unsupported-shape'
  message: string
  path: Array<number | string>
}

export type CampaignPageViewModel = {
  assets: CampaignBrandAssets
  diagnostics?: MappingDiagnostic[]
  id: string
  sections: CampaignPageSection[]
  slug: string
  theme: CampaignTheme
  title: string
}
