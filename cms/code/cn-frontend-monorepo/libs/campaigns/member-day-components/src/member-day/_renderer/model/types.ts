export type MemberDayImage = {
  alt?: string | null;
  src?: string | null;
};

export type MemberDayTracking = {
  additionalMetadata?: Record<string, unknown> | null;
  enabled?: boolean | null;
  eventName?: string | null;
  scope?: string | null;
  trackClick?: boolean | null;
  trackImpression?: boolean | null;
  trackingId?: string | null;
};

export type MemberDayTheme = {
  accentColor?: string | null;
  cardBackgroundColor?: string | null;
  contentBackgroundColor?: string | null;
  mutedTextColor?: string | null;
  pageBackgroundColor?: string | null;
  primaryTextColor?: string | null;
  sectionBackgroundColor?: string | null;
};

export type MemberDayBrandAssets = {
  footerLogo?: MemberDayImage | null;
  footerMark?: MemberDayImage | null;
  primaryLogo?: MemberDayImage | null;
};

export type MemberDayCta = {
  disabled?: boolean | null;
  id: string;
  label: string;
  target?: string | null;
  tracking?: MemberDayTracking | null;
  variant?: 'primary' | 'secondary' | 'text';
};

export type MemberDayNavItem = {
  icon?: MemberDayImage | null;
  id: string;
  label: string;
  target?: string | null;
  tracking?: MemberDayTracking | null;
};

type MemberDayBaseBlock = {
  anchorId?: string | null;
  id: string;
  theme?: MemberDayTheme;
  tracking?: MemberDayTracking | null;
};

export type MemberDayHeroBlock = MemberDayBaseBlock & {
  backgroundImage?: MemberDayImage | null;
  dateLabel?: string | null;
  headline: string;
  kind: 'hero';
  logo?: MemberDayImage | null;
  subtitle?: string | null;
};

export type MemberDayInfoBarBlock = MemberDayBaseBlock & {
  ctas?: MemberDayCta[];
  kind: 'campaign-info-bar';
  logo?: MemberDayImage | null;
  text?: string | null;
};

export type MemberDayNavigationBannerBlock = MemberDayBaseBlock & {
  items: MemberDayNavItem[];
  kind: 'navigation-banner';
  title?: string | null;
};

export type MemberDayPromoHeaderBlock = MemberDayBaseBlock & {
  backgroundImage?: MemberDayImage | null;
  icon?: MemberDayImage | null;
  kind: 'promo-header';
  subtitle?: string | null;
  title: string;
};

export type MemberDayPromoCardBlock = MemberDayBaseBlock & {
  ctas?: MemberDayCta[];
  description?: string | null;
  image?: MemberDayImage | null;
  kind: 'promo-card';
  limitLabel?: string | null;
  subtitle?: string | null;
  title: string;
};

export type MemberDayBenefitCardBlock = MemberDayBaseBlock & {
  ctas?: MemberDayCta[];
  description?: string | null;
  image?: MemberDayImage | null;
  kind: 'benefit-card';
  subtitle?: string | null;
  title: string;
};

export type MemberDayCouponCardBlock = MemberDayBaseBlock & {
  amount: string;
  currencySymbol?: string | null;
  kind: 'coupon-card';
  label?: string | null;
  threshold?: string | null;
};

export type MemberDayPromoImageBlock = MemberDayBaseBlock & {
  image?: MemberDayImage | null;
  kind: 'promo-image';
};

export type MemberDayPromoTabsBlock = MemberDayBaseBlock & {
  cards: MemberDayPromoCardBlock[];
  kind: 'promo-tabs';
  tabs: Array<{
    cards?: MemberDayPromoCardBlock[];
    id: string;
    label: string;
    target?: string | null;
    tracking?: MemberDayTracking | null;
  }>;
  title?: string | null;
};

export type MemberDayDisclaimerBlock = MemberDayBaseBlock & {
  body?: string | null;
  heading?: string | null;
  kind: 'disclaimer';
};

export type MemberDayPromoContentChildBlock =
  | MemberDayBenefitCardBlock
  | MemberDayCouponCardBlock
  | MemberDayDisclaimerBlock
  | MemberDayPromoCardBlock
  | MemberDayPromoImageBlock
  | MemberDayPromoTabsBlock;

export type MemberDayPromoContentBlock = MemberDayBaseBlock & {
  backgroundImage?: MemberDayImage | null;
  ctas?: MemberDayCta[];
  kind: 'promo-content';
  layout:
    | 'auto'
    | 'coupon-grid'
    | 'destination-guide'
    | 'feature'
    | 'offer-stack';
  sections: MemberDayPromoContentChildBlock[];
};

export type MemberDayPromoFooterBlock = MemberDayBaseBlock & {
  ctas?: MemberDayCta[];
  heading?: string | null;
  kind: 'promo-footer';
  note?: string | null;
};

export type MemberDayPromoBannerBlock = MemberDayBaseBlock & {
  kind: 'promo-banner';
  sections: Array<
    | MemberDayPromoContentBlock
    | MemberDayPromoFooterBlock
    | MemberDayPromoHeaderBlock
  >;
};

export type MemberDayFooterBlock = MemberDayBaseBlock & {
  kind: 'footer';
  logo?: MemberDayImage | null;
  mark?: MemberDayImage | null;
};

export type UnsupportedMemberDaySection = MemberDayBaseBlock & {
  kind: 'unsupported';
  sourceBlockType: string;
};

export type MemberDaySection =
  | MemberDayFooterBlock
  | MemberDayHeroBlock
  | MemberDayInfoBarBlock
  | MemberDayNavigationBannerBlock
  | MemberDayPromoBannerBlock
  | UnsupportedMemberDaySection;

export type MappingDiagnostic = {
  code:
    | 'missing-content'
    | 'missing-media'
    | 'missing-target'
    | 'unsupported-section'
    | 'unsupported-shape';
  message: string;
  path: Array<number | string>;
};

export type MemberDayViewModel = {
  assets: MemberDayBrandAssets;
  diagnostics?: MappingDiagnostic[];
  id: string;
  sections: MemberDaySection[];
  slug: string;
  theme: MemberDayTheme;
  title: string;
  tracking?: MemberDayTracking | null;
};
