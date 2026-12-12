import type { GraphQLResolveInfo, GraphQLScalarType, GraphQLScalarTypeConfig } from 'graphql';
import type { CampTemplate as PayloadCampTemplate, JsonPage as PayloadJsonPage, LegalPage as PayloadLegalPage, LoyaltyPage as PayloadLoyaltyPage, MarketingPage as PayloadMarketingPage, Media as PayloadMedia, MoreChoicesPage as PayloadMoreChoicesPage } from '../../generated/payload-types';
import type { SubgraphContext } from '../types';
export type Maybe<T> = T | null;
export type InputMaybe<T> = Maybe<T>;
export type Exact<T extends { [key: string]: unknown }> = { [K in keyof T]: T[K] };
export type MakeOptional<T, K extends keyof T> = Omit<T, K> & { [SubKey in K]?: Maybe<T[SubKey]> };
export type MakeMaybe<T, K extends keyof T> = Omit<T, K> & { [SubKey in K]: Maybe<T[SubKey]> };
export type MakeEmpty<T extends { [key: string]: unknown }, K extends keyof T> = { [_ in K]?: never };
export type Incremental<T> = T | { [P in keyof T]?: P extends ' $fragmentName' | '__typename' ? T[P] : never };
export type Omit<T, K extends keyof T> = Pick<T, Exclude<keyof T, K>>;
export type RequireFields<T, K extends keyof T> = Omit<T, K> & { [P in K]-?: NonNullable<T[P]> };
/** All built-in and custom scalars, mapped to their actual values */
export type Scalars = {
  ID: { input: string; output: string; }
  String: { input: string; output: string; }
  Boolean: { input: boolean; output: boolean; }
  Int: { input: number; output: number; }
  Float: { input: number; output: number; }
  DateTime: { input: string; output: string; }
  EmailAddress: { input: any; output: any; }
  JSON: { input: any; output: any; }
  _FieldSet: { input: any; output: any; }
};

export type CNCmsAuctionQualifierTagBlock = {
  __typename?: 'CNCmsAuctionQualifierTagBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  entryPoints?: Maybe<Scalars['Float']['output']>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsAuctionQualifierTagBlock_Trackings>>;
};


export type CNCmsAuctionQualifierTagBlockiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsAuctionQualifierTagBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsAudioPlayerBlock = {
  __typename?: 'CNCmsAudioPlayerBlock';
  audio?: Maybe<CNCmsMedia>;
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  duration?: Maybe<Scalars['Float']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  subtitle?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};


export type CNCmsAudioPlayerBlockaudioArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsAudioPlayerListBlock = {
  __typename?: 'CNCmsAudioPlayerListBlock';
  audios: Array<CNCmsAudioPlayerListBlock_Audios>;
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  description?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};

export type CNCmsAudioPlayerListBlock_Audios = CNCmsAudioPlayerBlock;

export type CNCmsBenefitCard = {
  __typename?: 'CNCmsBenefitCard';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  body?: Maybe<CNCmsBenefitCard_Body>;
  header?: Maybe<CNCmsBenefitCard_Header>;
  id?: Maybe<Scalars['String']['output']>;
  tag?: Maybe<Scalars['JSON']['output']>;
  tagPlacement?: Maybe<CNCmsBenefitCard_tagPlacement>;
};


export type CNCmsBenefitCardtagArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsBenefitCard_Body = {
  __typename?: 'CNCmsBenefitCard_Body';
  bodySections?: Maybe<Array<CNCmsBenefitCard_Body_BodySections>>;
  collapsible?: Maybe<Scalars['Boolean']['output']>;
  content?: Maybe<Scalars['JSON']['output']>;
  cta?: Maybe<CNCmsBenefitCard_Body_Cta>;
  defaultExpanded?: Maybe<Scalars['Boolean']['output']>;
};


export type CNCmsBenefitCard_BodycontentArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsBenefitCard_Body_BodySections = CNCmsBnftCrdIcon;

export type CNCmsBenefitCard_Body_Cta = {
  __typename?: 'CNCmsBenefitCard_Body_Cta';
  ctaType?: Maybe<CNCmsBenefitCard_Body_Cta_ctaType>;
  disabled?: Maybe<Scalars['Boolean']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsBenefitCard_Body_Cta_Tracking>;
};

export type CNCmsBenefitCard_Body_Cta_Tracking = {
  __typename?: 'CNCmsBenefitCard_Body_Cta_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsBenefitCard_Body_Cta_ctaType {
  button = 'button',
  link = 'link'
}

export type CNCmsBenefitCard_Header = {
  __typename?: 'CNCmsBenefitCard_Header';
  eyebrow?: Maybe<Scalars['JSON']['output']>;
  subtitle?: Maybe<Scalars['JSON']['output']>;
  title?: Maybe<Scalars['JSON']['output']>;
};


export type CNCmsBenefitCard_HeadereyebrowArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};


export type CNCmsBenefitCard_HeadersubtitleArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};


export type CNCmsBenefitCard_HeadertitleArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export enum CNCmsBenefitCard_tagPlacement {
  bottomLeft = 'bottomLeft',
  bottomRight = 'bottomRight',
  topLeft = 'topLeft',
  topRight = 'topRight'
}

export type CNCmsBnftCrdIcon = {
  __typename?: 'CNCmsBnftCrdIcon';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
};


export type CNCmsBnftCrdIconiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsCampInfoBarCta = {
  __typename?: 'CNCmsCampInfoBarCta';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  ctaType?: Maybe<CNCmsCampInfoBarCta_ctaType>;
  disabled?: Maybe<Scalars['Boolean']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsCampInfoBarCta_Tracking>;
};

export type CNCmsCampInfoBarCta_Tracking = {
  __typename?: 'CNCmsCampInfoBarCta_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsCampInfoBarCta_ctaType {
  button = 'button',
  link = 'link'
}

export type CNCmsCampInfoBarText = {
  __typename?: 'CNCmsCampInfoBarText';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['JSON']['output']>;
};


export type CNCmsCampInfoBarTexttextArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsCampTemplate = {
  __typename?: 'CNCmsCampTemplate';
  backgroundColor?: Maybe<Scalars['String']['output']>;
  backgroundImage?: Maybe<CNCmsMedia>;
  description?: Maybe<Scalars['String']['output']>;
  endDate?: Maybe<Scalars['DateTime']['output']>;
  id: Scalars['Int']['output'];
  pageSections?: Maybe<Array<CNCmsCampTemplate_PageSections>>;
  slug?: Maybe<Scalars['String']['output']>;
  slugLockInd?: Maybe<Scalars['Boolean']['output']>;
  startDate?: Maybe<Scalars['DateTime']['output']>;
  title?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsCampTemplate_Tracking>;
};


export type CNCmsCampTemplatebackgroundImageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsCampTemplate_PageSections = CNCmsCampaignInfoBar | CNCmsFooter | CNCmsHero | CNCmsNavigationBanner | CNCmsPromoBanner;

export type CNCmsCampTemplate_Tracking = {
  __typename?: 'CNCmsCampTemplate_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export type CNCmsCampaignCardBlock = {
  __typename?: 'CNCmsCampaignCardBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  ctas?: Maybe<Array<CNCmsCampaignCardBlock_Ctas>>;
  description?: Maybe<Scalars['String']['output']>;
  descriptionLayout?: Maybe<CNCmsCampaignCardBlock_descriptionLayout>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
  imageLayout?: Maybe<CNCmsCampaignCardBlock_imageLayout>;
  subtitle?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsCampaignCardBlock_Trackings>>;
};


export type CNCmsCampaignCardBlockiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};


export type CNCmsCampaignCardBlockimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsCampaignCardBlock_Ctas = {
  __typename?: 'CNCmsCampaignCardBlock_Ctas';
  ctaType?: Maybe<CNCmsCampaignCardBlock_Ctas_ctaType>;
  disabled?: Maybe<Scalars['Boolean']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsCampaignCardBlock_Ctas_Tracking>;
};

export type CNCmsCampaignCardBlock_Ctas_Tracking = {
  __typename?: 'CNCmsCampaignCardBlock_Ctas_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsCampaignCardBlock_Ctas_ctaType {
  button = 'button',
  link = 'link'
}

export type CNCmsCampaignCardBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export enum CNCmsCampaignCardBlock_descriptionLayout {
  inner = 'inner',
  outer = 'outer'
}

export enum CNCmsCampaignCardBlock_imageLayout {
  background = 'background',
  center = 'center'
}

export type CNCmsCampaignInfoBar = {
  __typename?: 'CNCmsCampaignInfoBar';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  content?: Maybe<Array<CNCmsCampaignInfoBar_Content>>;
  id?: Maybe<Scalars['String']['output']>;
  logo?: Maybe<CNCmsMedia>;
};


export type CNCmsCampaignInfoBarlogoArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsCampaignInfoBar_Content = CNCmsCampInfoBarCta | CNCmsCampInfoBarText;

export type CNCmsCampaignPageNavigationItemBlock = {
  __typename?: 'CNCmsCampaignPageNavigationItemBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  name?: Maybe<Scalars['String']['output']>;
  page?: Maybe<CNCmsCampTemplate>;
  targetId?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsCampaignPageNavigationItemBlock_Trackings>>;
  url?: Maybe<Scalars['String']['output']>;
};


export type CNCmsCampaignPageNavigationItemBlockpageArgs = {
  draft?: InputMaybe<Scalars['Boolean']['input']>;
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsCampaignPageNavigationItemBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsCircularCardBlock = {
  __typename?: 'CNCmsCircularCardBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
  overline?: Maybe<Scalars['String']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsCircularCardBlock_Trackings>>;
};


export type CNCmsCircularCardBlockiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};


export type CNCmsCircularCardBlockimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsCircularCardBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsCobrandCardBlock = {
  __typename?: 'CNCmsCobrandCardBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  body?: Maybe<Scalars['String']['output']>;
  cta?: Maybe<CNCmsCobrandCardBlock_Cta>;
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsCobrandCardBlock_Trackings>>;
};


export type CNCmsCobrandCardBlockimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsCobrandCardBlock_Cta = {
  __typename?: 'CNCmsCobrandCardBlock_Cta';
  ctaType?: Maybe<CNCmsCobrandCardBlock_Cta_ctaType>;
  disabled?: Maybe<Scalars['Boolean']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsCobrandCardBlock_Cta_Tracking>;
};

export type CNCmsCobrandCardBlock_Cta_Tracking = {
  __typename?: 'CNCmsCobrandCardBlock_Cta_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsCobrandCardBlock_Cta_ctaType {
  button = 'button',
  link = 'link'
}

export type CNCmsCobrandCardBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsCouponCard = {
  __typename?: 'CNCmsCouponCard';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  code?: Maybe<Scalars['String']['output']>;
  couponCardContent?: Maybe<Array<CNCmsCouponCard_CouponCardContent>>;
  cta?: Maybe<Array<CNCmsCouponCard_Cta>>;
  id?: Maybe<Scalars['String']['output']>;
};

export type CNCmsCouponCard_CouponCardContent = CNCmsCpnCrdAmt | CNCmsCpnCrdDesc | CNCmsCpnCrdLbl;

export type CNCmsCouponCard_Cta = CNCmsCtaGroup;

export type CNCmsCpnCrdAmt = {
  __typename?: 'CNCmsCpnCrdAmt';
  amount?: Maybe<Scalars['String']['output']>;
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  currency?: Maybe<CNCmsCpnCrdAmt_currency>;
  description?: Maybe<Scalars['JSON']['output']>;
  id?: Maybe<Scalars['String']['output']>;
};


export type CNCmsCpnCrdAmtdescriptionArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export enum CNCmsCpnCrdAmt_currency {
  AUD = 'AUD',
  CAD = 'CAD',
  CHF = 'CHF',
  CNY = 'CNY',
  EUR = 'EUR',
  GBP = 'GBP',
  JPY = 'JPY',
  USD = 'USD'
}

export type CNCmsCpnCrdDesc = {
  __typename?: 'CNCmsCpnCrdDesc';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  description?: Maybe<Scalars['JSON']['output']>;
  id?: Maybe<Scalars['String']['output']>;
};


export type CNCmsCpnCrdDescdescriptionArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsCpnCrdLbl = {
  __typename?: 'CNCmsCpnCrdLbl';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  label?: Maybe<Scalars['JSON']['output']>;
};


export type CNCmsCpnCrdLbllabelArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsCta = {
  __typename?: 'CNCmsCta';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  ctaBlocks?: Maybe<Array<CNCmsCta_CtaBlocks>>;
  id?: Maybe<Scalars['String']['output']>;
};

export type CNCmsCtaButton = {
  __typename?: 'CNCmsCtaButton';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  ctaText?: Maybe<Scalars['String']['output']>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
  url?: Maybe<Scalars['String']['output']>;
};


export type CNCmsCtaButtoniconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsCtaGroup = {
  __typename?: 'CNCmsCtaGroup';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  ctas?: Maybe<Array<CNCmsCtaGroup_Ctas>>;
  id?: Maybe<Scalars['String']['output']>;
};

export type CNCmsCtaGroup_Ctas = {
  __typename?: 'CNCmsCtaGroup_Ctas';
  ctaType?: Maybe<CNCmsCtaGroup_Ctas_ctaType>;
  disabled?: Maybe<Scalars['Boolean']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsCtaGroup_Ctas_Tracking>;
};

export type CNCmsCtaGroup_Ctas_Tracking = {
  __typename?: 'CNCmsCtaGroup_Ctas_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsCtaGroup_Ctas_ctaType {
  button = 'button',
  link = 'link'
}

export type CNCmsCtaText = {
  __typename?: 'CNCmsCtaText';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['JSON']['output']>;
};


export type CNCmsCtaTexttextArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsCta_CtaBlocks = CNCmsCtaButton | CNCmsCtaText;

export type CNCmsDisclaimer = {
  __typename?: 'CNCmsDisclaimer';
  anchorId?: Maybe<Scalars['String']['output']>;
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  body?: Maybe<Scalars['JSON']['output']>;
  collapsible?: Maybe<Scalars['Boolean']['output']>;
  defaultExpanded?: Maybe<Scalars['Boolean']['output']>;
  display?: Maybe<CNCmsDisclaimer_display>;
  heading?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  lastUpdated?: Maybe<Scalars['DateTime']['output']>;
  semanticRole?: Maybe<CNCmsDisclaimer_semanticRole>;
};


export type CNCmsDisclaimerbodyArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export enum CNCmsDisclaimer_display {
  callout = 'callout',
  finePrint = 'finePrint',
  notice = 'notice'
}

export enum CNCmsDisclaimer_semanticRole {
  disclaimer = 'disclaimer',
  footnote = 'footnote',
  note = 'note'
}

export enum CNCmsFallbackLocaleInputType {
  none = 'none',
  zh = 'zh'
}

export type CNCmsFooter = {
  __typename?: 'CNCmsFooter';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  footerSections?: Maybe<Array<CNCmsFooter_FooterSections>>;
  id?: Maybe<Scalars['String']['output']>;
};

export type CNCmsFooterBackgroundImage = {
  __typename?: 'CNCmsFooterBackgroundImage';
  backgroundImage?: Maybe<CNCmsMedia>;
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
};


export type CNCmsFooterBackgroundImagebackgroundImageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsFooterDisclaimerText = {
  __typename?: 'CNCmsFooterDisclaimerText';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  disclaimerText?: Maybe<Scalars['JSON']['output']>;
  id?: Maybe<Scalars['String']['output']>;
};


export type CNCmsFooterDisclaimerTextdisclaimerTextArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsFooterImage = {
  __typename?: 'CNCmsFooterImage';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
};


export type CNCmsFooterImageimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsFooter_FooterSections = CNCmsCtaGroup | CNCmsFooterBackgroundImage | CNCmsFooterDisclaimerText | CNCmsFooterImage;

export type CNCmsHero = {
  __typename?: 'CNCmsHero';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  headline?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  images?: Maybe<Array<CNCmsHero_Images>>;
  subHeadline?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsHero_Tracking>;
  variant?: Maybe<CNCmsHero_variant>;
};

export type CNCmsHeroBannerBlock = {
  __typename?: 'CNCmsHeroBannerBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  body?: Maybe<Scalars['String']['output']>;
  cta?: Maybe<CNCmsHeroBannerBlock_Cta>;
  endDateTime?: Maybe<Scalars['DateTime']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
  tags?: Maybe<Array<CNCmsHeroBannerBlock_Tags>>;
  target?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsHeroBannerBlock_Trackings>>;
};


export type CNCmsHeroBannerBlockimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsHeroBannerBlock_Cta = {
  __typename?: 'CNCmsHeroBannerBlock_Cta';
  ctaType?: Maybe<CNCmsHeroBannerBlock_Cta_ctaType>;
  disabled?: Maybe<Scalars['Boolean']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsHeroBannerBlock_Cta_Tracking>;
};

export type CNCmsHeroBannerBlock_Cta_Tracking = {
  __typename?: 'CNCmsHeroBannerBlock_Cta_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsHeroBannerBlock_Cta_ctaType {
  button = 'button',
  link = 'link'
}

export type CNCmsHeroBannerBlock_Tags = CNCmsAuctionQualifierTagBlock | CNCmsPointsPerNightTagBlock | CNCmsRegularTagBlock;

export type CNCmsHeroBannerBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsHero_Images = {
  __typename?: 'CNCmsHero_Images';
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
};


export type CNCmsHero_ImagesimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsHero_Tracking = {
  __typename?: 'CNCmsHero_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsHero_variant {
  centered = 'centered',
  default = 'default',
  withCountdown = 'withCountdown'
}

export type CNCmsHotelCardBlock = {
  __typename?: 'CNCmsHotelCardBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  hotelCodes?: Maybe<Array<CNCmsHotelCardBlock_HotelCodes>>;
  id?: Maybe<Scalars['String']['output']>;
};

export type CNCmsHotelCardBlock_HotelCodes = {
  __typename?: 'CNCmsHotelCardBlock_HotelCodes';
  code?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsHotelCardBlock_HotelCodes_Trackings>>;
};

export type CNCmsHotelCardBlock_HotelCodes_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsJsonPage = {
  __typename?: 'CNCmsJsonPage';
  content?: Maybe<Scalars['JSON']['output']>;
  description?: Maybe<Scalars['String']['output']>;
  id: Scalars['Int']['output'];
  slug: Scalars['String']['output'];
  slugLockInd?: Maybe<Scalars['Boolean']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};

export type CNCmsLegalPage = {
  __typename?: 'CNCmsLegalPage';
  backgroundImage?: Maybe<CNCmsMedia>;
  content?: Maybe<Scalars['JSON']['output']>;
  description?: Maybe<Scalars['String']['output']>;
  id: Scalars['Int']['output'];
  slug?: Maybe<Scalars['String']['output']>;
  slugLockInd?: Maybe<Scalars['Boolean']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};


export type CNCmsLegalPagebackgroundImageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};


export type CNCmsLegalPagecontentArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export enum CNCmsLocaleInputType {
  zh = 'zh'
}

export type CNCmsLoyaltyPage = {
  __typename?: 'CNCmsLoyaltyPage';
  backgroundImage?: Maybe<CNCmsMedia>;
  carousel?: Maybe<CNCmsLoyaltyPage_Carousel>;
  description?: Maybe<Scalars['String']['output']>;
  id: Scalars['Int']['output'];
  sections?: Maybe<Array<CNCmsLoyaltyPage_Sections>>;
  slug?: Maybe<Scalars['String']['output']>;
  slugLockInd?: Maybe<Scalars['Boolean']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};


export type CNCmsLoyaltyPagebackgroundImageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsLoyaltyPage_Carousel = {
  __typename?: 'CNCmsLoyaltyPage_Carousel';
  items?: Maybe<Array<CNCmsLoyaltyPage_Carousel_Items>>;
  trackings?: Maybe<Array<CNCmsLoyaltyPage_Carousel_Trackings>>;
};

export type CNCmsLoyaltyPage_Carousel_Items = CNCmsHeroBannerBlock;

export type CNCmsLoyaltyPage_Carousel_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsLoyaltyPage_Sections = CNCmsPageNavigationBarBlock;

export type CNCmsMarketingPage = {
  __typename?: 'CNCmsMarketingPage';
  backgroundImage?: Maybe<CNCmsMedia>;
  bottomSheet?: Maybe<CNCmsMarketingPage_BottomSheet>;
  description?: Maybe<Scalars['String']['output']>;
  id: Scalars['Int']['output'];
  sections?: Maybe<Array<CNCmsMarketingPage_Sections>>;
  slug?: Maybe<Scalars['String']['output']>;
  slugLockInd?: Maybe<Scalars['Boolean']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};


export type CNCmsMarketingPagebackgroundImageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsMarketingPageNavigationItemBlock = {
  __typename?: 'CNCmsMarketingPageNavigationItemBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  name?: Maybe<Scalars['String']['output']>;
  page?: Maybe<CNCmsMarketingPage>;
  targetId?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsMarketingPageNavigationItemBlock_Trackings>>;
};


export type CNCmsMarketingPageNavigationItemBlockpageArgs = {
  draft?: InputMaybe<Scalars['Boolean']['input']>;
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsMarketingPageNavigationItemBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsMarketingPage_BottomSheet = {
  __typename?: 'CNCmsMarketingPage_BottomSheet';
  items?: Maybe<Array<CNCmsMarketingPage_BottomSheet_Items>>;
  termsAndCondition?: Maybe<CNCmsMarketingPage_BottomSheet_TermsAndCondition>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsMarketingPage_BottomSheet_Trackings>>;
};

export type CNCmsMarketingPage_BottomSheet_Items = {
  __typename?: 'CNCmsMarketingPage_BottomSheet_Items';
  body?: Maybe<Scalars['JSON']['output']>;
  cta?: Maybe<CNCmsMarketingPage_BottomSheet_Items_Cta>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
  redeemIdentifier?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};


export type CNCmsMarketingPage_BottomSheet_ItemsiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsMarketingPage_BottomSheet_Items_Cta = {
  __typename?: 'CNCmsMarketingPage_BottomSheet_Items_Cta';
  ctaType?: Maybe<CNCmsMarketingPage_BottomSheet_Items_Cta_ctaType>;
  disabled?: Maybe<Scalars['Boolean']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking>;
};

export type CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking = {
  __typename?: 'CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsMarketingPage_BottomSheet_Items_Cta_ctaType {
  button = 'button',
  link = 'link'
}

export type CNCmsMarketingPage_BottomSheet_TermsAndCondition = {
  __typename?: 'CNCmsMarketingPage_BottomSheet_TermsAndCondition';
  target?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};

export type CNCmsMarketingPage_BottomSheet_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsMarketingPage_Sections = CNCmsMarketingSectionBlock;

export type CNCmsMarketingSectionBlock = {
  __typename?: 'CNCmsMarketingSectionBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  description?: Maybe<Scalars['String']['output']>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
  subSections?: Maybe<Array<CNCmsMarketingSectionBlock_SubSections>>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsMarketingSectionBlock_Trackings>>;
};


export type CNCmsMarketingSectionBlockiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsMarketingSectionBlock_SubSections = {
  __typename?: 'CNCmsMarketingSectionBlock_SubSections';
  cardList?: Maybe<Array<CNCmsMarketingSectionBlock_SubSections_CardList>>;
  cta?: Maybe<CNCmsMarketingSectionBlock_SubSections_Cta>;
  id?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsMarketingSectionBlock_SubSections_Trackings>>;
};

export type CNCmsMarketingSectionBlock_SubSections_CardList = CNCmsCampaignCardBlock | CNCmsCircularCardBlock | CNCmsCobrandCardBlock | CNCmsHotelCardBlock | CNCmsMiniCardBlock | CNCmsOptionCardBlock | CNCmsPromotionCardBlock | CNCmsVerticalCardBlock;

export type CNCmsMarketingSectionBlock_SubSections_Cta = {
  __typename?: 'CNCmsMarketingSectionBlock_SubSections_Cta';
  ctaType?: Maybe<CNCmsMarketingSectionBlock_SubSections_Cta_ctaType>;
  disabled?: Maybe<Scalars['Boolean']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsMarketingSectionBlock_SubSections_Cta_Tracking>;
};

export type CNCmsMarketingSectionBlock_SubSections_Cta_Tracking = {
  __typename?: 'CNCmsMarketingSectionBlock_SubSections_Cta_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsMarketingSectionBlock_SubSections_Cta_ctaType {
  button = 'button',
  link = 'link'
}

export type CNCmsMarketingSectionBlock_SubSections_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsMarketingSectionBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsMedia = {
  __typename?: 'CNCmsMedia';
  _objectKey?: Maybe<Scalars['String']['output']>;
  alt?: Maybe<Scalars['String']['output']>;
  filename?: Maybe<Scalars['String']['output']>;
  filesize?: Maybe<Scalars['Float']['output']>;
  focalX?: Maybe<Scalars['Float']['output']>;
  focalY?: Maybe<Scalars['Float']['output']>;
  height?: Maybe<Scalars['Float']['output']>;
  id: Scalars['Int']['output'];
  mimeType?: Maybe<Scalars['String']['output']>;
  thumbnailURL?: Maybe<Scalars['String']['output']>;
  url?: Maybe<Scalars['String']['output']>;
  width?: Maybe<Scalars['Float']['output']>;
};

export type CNCmsMerchandiseTrackingBlock = {
  __typename?: 'CNCmsMerchandiseTrackingBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  lane?: Maybe<Scalars['String']['output']>;
  msg?: Maybe<Scalars['String']['output']>;
  type?: Maybe<Scalars['String']['output']>;
};

export type CNCmsMiniCardBlock = {
  __typename?: 'CNCmsMiniCardBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  body?: Maybe<Scalars['String']['output']>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
  style?: Maybe<CNCmsMiniCardBlock_style>;
  target?: Maybe<CNCmsMiniCardBlock_Target>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsMiniCardBlock_Trackings>>;
};


export type CNCmsMiniCardBlockiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsMiniCardBlock_Target = {
  __typename?: 'CNCmsMiniCardBlock_Target';
  type?: Maybe<CNCmsMiniCardBlock_Target_type>;
  value?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsMiniCardBlock_Target_type {
  openBottomSheet = 'openBottomSheet',
  openDeeplink = 'openDeeplink'
}

export type CNCmsMiniCardBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export enum CNCmsMiniCardBlock_style {
  blue = 'blue',
  coral = 'coral',
  green = 'green',
  white = 'white',
  yellow = 'yellow'
}

export type CNCmsMoreChoicesPage = {
  __typename?: 'CNCmsMoreChoicesPage';
  backgroundImage?: Maybe<CNCmsMedia>;
  description?: Maybe<Scalars['String']['output']>;
  id: Scalars['Int']['output'];
  sections?: Maybe<Array<CNCmsMoreChoicesPage_Sections>>;
  slug?: Maybe<Scalars['String']['output']>;
  slugLockInd?: Maybe<Scalars['Boolean']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};


export type CNCmsMoreChoicesPagebackgroundImageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsMoreChoicesPage_Sections = CNCmsOptionCardBlock;

export type CNCmsNavItmIcn = {
  __typename?: 'CNCmsNavItmIcn';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
};


export type CNCmsNavItmIcniconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsNavItmMainTtl = {
  __typename?: 'CNCmsNavItmMainTtl';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  mainTitle?: Maybe<Scalars['JSON']['output']>;
};


export type CNCmsNavItmMainTtlmainTitleArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsNavItmSubTtl = {
  __typename?: 'CNCmsNavItmSubTtl';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  subTitle?: Maybe<Scalars['JSON']['output']>;
};


export type CNCmsNavItmSubTtlsubTitleArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsNavItmTtls = {
  __typename?: 'CNCmsNavItmTtls';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  titles?: Maybe<Array<CNCmsNavItmTtls_Titles>>;
};

export type CNCmsNavItmTtls_Titles = CNCmsNavItmMainTtl | CNCmsNavItmSubTtl;

export type CNCmsNavItmUrl = {
  __typename?: 'CNCmsNavItmUrl';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  url?: Maybe<Scalars['String']['output']>;
};

export type CNCmsNavbarFtrNotes = {
  __typename?: 'CNCmsNavbarFtrNotes';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  notes?: Maybe<Scalars['JSON']['output']>;
};


export type CNCmsNavbarFtrNotesnotesArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsNavigationBanner = {
  __typename?: 'CNCmsNavigationBanner';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  footer?: Maybe<Array<CNCmsNavigationBanner_Footer>>;
  id?: Maybe<Scalars['String']['output']>;
  navItems?: Maybe<Array<CNCmsNavigationBanner_NavItems>>;
  title?: Maybe<Scalars['JSON']['output']>;
};


export type CNCmsNavigationBannertitleArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsNavigationBanner_Footer = CNCmsCta | CNCmsNavbarFtrNotes;

export type CNCmsNavigationBanner_NavItems = CNCmsNavigationItem;

export type CNCmsNavigationItem = {
  __typename?: 'CNCmsNavigationItem';
  anchorId?: Maybe<Scalars['String']['output']>;
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  navItemElements?: Maybe<Array<CNCmsNavigationItem_NavItemElements>>;
  tracking?: Maybe<CNCmsNavigationItem_Tracking>;
};

export type CNCmsNavigationItem_NavItemElements = CNCmsNavItmIcn | CNCmsNavItmTtls | CNCmsNavItmUrl;

export type CNCmsNavigationItem_Tracking = {
  __typename?: 'CNCmsNavigationItem_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export type CNCmsOptionCardBlock = {
  __typename?: 'CNCmsOptionCardBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsOptionCardBlock_Trackings>>;
};


export type CNCmsOptionCardBlockiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsOptionCardBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsPageNavigationBarBlock = {
  __typename?: 'CNCmsPageNavigationBarBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  items?: Maybe<Array<CNCmsPageNavigationBarBlock_Items>>;
  trackings?: Maybe<Array<CNCmsPageNavigationBarBlock_Trackings>>;
};

export type CNCmsPageNavigationBarBlock_Items = CNCmsCampaignPageNavigationItemBlock | CNCmsMarketingPageNavigationItemBlock;

export type CNCmsPageNavigationBarBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsPageTrackingBlock = {
  __typename?: 'CNCmsPageTrackingBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  pageName?: Maybe<Scalars['String']['output']>;
};

export type CNCmsPointsPerNightTagBlock = {
  __typename?: 'CNCmsPointsPerNightTagBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
  pointsPerNight?: Maybe<Scalars['Float']['output']>;
  trackings?: Maybe<Array<CNCmsPointsPerNightTagBlock_Trackings>>;
};


export type CNCmsPointsPerNightTagBlockiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsPointsPerNightTagBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsPrmCrdCnt = {
  __typename?: 'CNCmsPrmCrdCnt';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  description?: Maybe<Scalars['JSON']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};


export type CNCmsPrmCrdCntdescriptionArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsPrmCrdImg = {
  __typename?: 'CNCmsPrmCrdImg';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
};


export type CNCmsPrmCrdImgimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsPrmHdrSub = {
  __typename?: 'CNCmsPrmHdrSub';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  subtitleGroup?: Maybe<CNCmsPrmHdrSub_SubtitleGroup>;
};

export type CNCmsPrmHdrSub_SubtitleGroup = {
  __typename?: 'CNCmsPrmHdrSub_SubtitleGroup';
  icon?: Maybe<CNCmsMedia>;
  subtitle?: Maybe<Scalars['String']['output']>;
};


export type CNCmsPrmHdrSub_SubtitleGroupiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsPrmHdrTtl = {
  __typename?: 'CNCmsPrmHdrTtl';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  titleGroup?: Maybe<CNCmsPrmHdrTtl_TitleGroup>;
};

export type CNCmsPrmHdrTtl_TitleGroup = {
  __typename?: 'CNCmsPrmHdrTtl_TitleGroup';
  icon?: Maybe<CNCmsMedia>;
  title?: Maybe<Scalars['String']['output']>;
};


export type CNCmsPrmHdrTtl_TitleGroupiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsPrmTabsImg = {
  __typename?: 'CNCmsPrmTabsImg';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
};


export type CNCmsPrmTabsImgimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsPrmTabsRtxt = {
  __typename?: 'CNCmsPrmTabsRtxt';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  description?: Maybe<Scalars['JSON']['output']>;
  id?: Maybe<Scalars['String']['output']>;
};


export type CNCmsPrmTabsRtxtdescriptionArgs = {
  depth?: InputMaybe<Scalars['Int']['input']>;
};

export type CNCmsPromoBanner = {
  __typename?: 'CNCmsPromoBanner';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  promoBannerSections?: Maybe<Array<CNCmsPromoBanner_PromoBannerSections>>;
  tracking?: Maybe<CNCmsPromoBanner_Tracking>;
};

export type CNCmsPromoBanner_PromoBannerSections = CNCmsPromoContent | CNCmsPromoFooter | CNCmsPromoHeader;

export type CNCmsPromoBanner_Tracking = {
  __typename?: 'CNCmsPromoBanner_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export type CNCmsPromoCard = {
  __typename?: 'CNCmsPromoCard';
  backgroundImage?: Maybe<CNCmsMedia>;
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  cardSections?: Maybe<Array<CNCmsPromoCard_CardSections>>;
  id?: Maybe<Scalars['String']['output']>;
  variant?: Maybe<CNCmsPromoCard_variant>;
};


export type CNCmsPromoCardbackgroundImageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsPromoCard_CardSections = CNCmsCtaGroup | CNCmsPrmCrdCnt | CNCmsPrmCrdImg;

export enum CNCmsPromoCard_variant {
  horizontal = 'horizontal',
  vertical = 'vertical'
}

export type CNCmsPromoContent = {
  __typename?: 'CNCmsPromoContent';
  backgroundImage?: Maybe<CNCmsMedia>;
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  ctaGroup?: Maybe<Array<CNCmsPromoContent_CtaGroup>>;
  id?: Maybe<Scalars['String']['output']>;
  layoutType?: Maybe<CNCmsPromoContent_layoutType>;
  promoContentSections?: Maybe<Array<CNCmsPromoContent_PromoContentSections>>;
};


export type CNCmsPromoContentbackgroundImageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsPromoContent_CtaGroup = CNCmsCtaGroup;

export type CNCmsPromoContent_PromoContentSections = CNCmsAudioPlayerListBlock | CNCmsBenefitCard | CNCmsCouponCard | CNCmsDisclaimer | CNCmsPromoCard | CNCmsPromoImage | CNCmsPromoTabs;

export enum CNCmsPromoContent_layoutType {
  carousel = 'carousel',
  grid = 'grid'
}

export type CNCmsPromoFooter = {
  __typename?: 'CNCmsPromoFooter';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  promoFooterSections?: Maybe<Array<CNCmsPromoFooter_PromoFooterSections>>;
};

export type CNCmsPromoFooter_PromoFooterSections = CNCmsCtaGroup | CNCmsDisclaimer;

export type CNCmsPromoHeader = {
  __typename?: 'CNCmsPromoHeader';
  backgroundImage?: Maybe<CNCmsMedia>;
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  titleBlocks?: Maybe<Array<CNCmsPromoHeader_TitleBlocks>>;
};


export type CNCmsPromoHeaderbackgroundImageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsPromoHeader_TitleBlocks = CNCmsPrmHdrSub | CNCmsPrmHdrTtl;

export type CNCmsPromoImage = {
  __typename?: 'CNCmsPromoImage';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
};


export type CNCmsPromoImageimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsPromoTabs = {
  __typename?: 'CNCmsPromoTabs';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  tabs?: Maybe<Array<CNCmsPromoTabs_Tabs>>;
};

export type CNCmsPromoTabs_Tabs = {
  __typename?: 'CNCmsPromoTabs_Tabs';
  id?: Maybe<Scalars['String']['output']>;
  label?: Maybe<Scalars['String']['output']>;
  tabContainerSections?: Maybe<Array<CNCmsPromoTabs_Tabs_TabContainerSections>>;
  target?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsPromoTabs_Tabs_Tracking>;
};

export type CNCmsPromoTabs_Tabs_TabContainerSections = CNCmsBenefitCard | CNCmsPrmTabsImg | CNCmsPrmTabsRtxt | CNCmsPromoCard | CNCmsTabCntTtls;

export type CNCmsPromoTabs_Tabs_Tracking = {
  __typename?: 'CNCmsPromoTabs_Tabs_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export type CNCmsPromotionCardBlock = {
  __typename?: 'CNCmsPromotionCardBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  body?: Maybe<Scalars['String']['output']>;
  ctas?: Maybe<Array<CNCmsPromotionCardBlock_Ctas>>;
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
  loyaltyStripInd?: Maybe<Scalars['Boolean']['output']>;
  loyaltyStripText?: Maybe<Scalars['String']['output']>;
  overline?: Maybe<Scalars['String']['output']>;
  tags?: Maybe<Array<CNCmsPromotionCardBlock_Tags>>;
  target?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsPromotionCardBlock_Trackings>>;
};


export type CNCmsPromotionCardBlockimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsPromotionCardBlock_Ctas = {
  __typename?: 'CNCmsPromotionCardBlock_Ctas';
  ctaType?: Maybe<CNCmsPromotionCardBlock_Ctas_ctaType>;
  disabled?: Maybe<Scalars['Boolean']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  target?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['String']['output']>;
  tracking?: Maybe<CNCmsPromotionCardBlock_Ctas_Tracking>;
};

export type CNCmsPromotionCardBlock_Ctas_Tracking = {
  __typename?: 'CNCmsPromotionCardBlock_Ctas_Tracking';
  additionalMetadata?: Maybe<Scalars['JSON']['output']>;
  enabled?: Maybe<Scalars['Boolean']['output']>;
  eventName?: Maybe<Scalars['String']['output']>;
  scope?: Maybe<Scalars['String']['output']>;
  trackClick?: Maybe<Scalars['Boolean']['output']>;
  trackImpression?: Maybe<Scalars['Boolean']['output']>;
  trackingId?: Maybe<Scalars['String']['output']>;
};

export enum CNCmsPromotionCardBlock_Ctas_ctaType {
  button = 'button',
  link = 'link'
}

export type CNCmsPromotionCardBlock_Tags = CNCmsAuctionQualifierTagBlock | CNCmsPointsPerNightTagBlock | CNCmsRegularTagBlock;

export type CNCmsPromotionCardBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsQuery = {
  __typename?: 'CNCmsQuery';
  campaignTemplate?: Maybe<CNCmsCampTemplate>;
  jsonPage?: Maybe<CNCmsJsonPage>;
  legalPage?: Maybe<CNCmsLegalPage>;
  loyaltyPage?: Maybe<CNCmsLoyaltyPage>;
  marketingPage?: Maybe<CNCmsMarketingPage>;
  moreChoicesPage?: Maybe<CNCmsMoreChoicesPage>;
  serverTime: Scalars['DateTime']['output'];
  version: Scalars['String']['output'];
};


export type CNCmsQuerycampaignTemplateArgs = {
  audience?: InputMaybe<Scalars['JSON']['input']>;
  previewSecret?: InputMaybe<Scalars['String']['input']>;
  slug: Scalars['String']['input'];
};


export type CNCmsQueryjsonPageArgs = {
  slug: Scalars['String']['input'];
};


export type CNCmsQuerylegalPageArgs = {
  previewSecret?: InputMaybe<Scalars['String']['input']>;
  slug: Scalars['String']['input'];
};


export type CNCmsQueryloyaltyPageArgs = {
  audience?: InputMaybe<Scalars['JSON']['input']>;
  previewSecret?: InputMaybe<Scalars['String']['input']>;
  slug: Scalars['String']['input'];
};


export type CNCmsQuerymarketingPageArgs = {
  audience?: InputMaybe<Scalars['JSON']['input']>;
  previewSecret?: InputMaybe<Scalars['String']['input']>;
  slug: Scalars['String']['input'];
};


export type CNCmsQuerymoreChoicesPageArgs = {
  previewSecret?: InputMaybe<Scalars['String']['input']>;
  slug: Scalars['String']['input'];
};

export type CNCmsRegularTagBlock = {
  __typename?: 'CNCmsRegularTagBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  icon?: Maybe<CNCmsMedia>;
  id?: Maybe<Scalars['String']['output']>;
  text?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsRegularTagBlock_Trackings>>;
};


export type CNCmsRegularTagBlockiconArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsRegularTagBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type CNCmsTabCntTtls = {
  __typename?: 'CNCmsTabCntTtls';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  subtitle?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
};

export type CNCmsVerticalCardBlock = {
  __typename?: 'CNCmsVerticalCardBlock';
  blockName?: Maybe<Scalars['String']['output']>;
  blockType?: Maybe<Scalars['String']['output']>;
  id?: Maybe<Scalars['String']['output']>;
  image?: Maybe<CNCmsMedia>;
  overline?: Maybe<Scalars['String']['output']>;
  tags?: Maybe<Array<CNCmsVerticalCardBlock_Tags>>;
  target?: Maybe<Scalars['String']['output']>;
  title?: Maybe<Scalars['String']['output']>;
  trackings?: Maybe<Array<CNCmsVerticalCardBlock_Trackings>>;
};


export type CNCmsVerticalCardBlockimageArgs = {
  fallbackLocale?: InputMaybe<CNCmsFallbackLocaleInputType>;
  locale?: InputMaybe<CNCmsLocaleInputType>;
};

export type CNCmsVerticalCardBlock_Tags = CNCmsAuctionQualifierTagBlock | CNCmsPointsPerNightTagBlock | CNCmsRegularTagBlock;

export type CNCmsVerticalCardBlock_Trackings = CNCmsMerchandiseTrackingBlock | CNCmsPageTrackingBlock;

export type Query = {
  __typename?: 'Query';
  cncms: CNCmsQuery;
};

export type WithIndex<TObject> = TObject & Record<string, any>;
export type ResolversObject<TObject> = WithIndex<TObject>;

export type ResolverTypeWrapper<T> = Promise<T> | T;


export type ResolverWithResolve<TResult, TParent, TContext, TArgs> = {
  resolve: ResolverFn<TResult, TParent, TContext, TArgs>;
};
export type Resolver<TResult, TParent = Record<PropertyKey, never>, TContext = Record<PropertyKey, never>, TArgs = Record<PropertyKey, never>> = ResolverFn<TResult, TParent, TContext, TArgs> | ResolverWithResolve<TResult, TParent, TContext, TArgs>;

export type ResolverFn<TResult, TParent, TContext, TArgs> = (
  parent: TParent,
  args: TArgs,
  context: TContext,
  info: GraphQLResolveInfo
) => Promise<TResult> | TResult;

export type SubscriptionSubscribeFn<TResult, TParent, TContext, TArgs> = (
  parent: TParent,
  args: TArgs,
  context: TContext,
  info: GraphQLResolveInfo
) => AsyncIterable<TResult> | Promise<AsyncIterable<TResult>>;

export type SubscriptionResolveFn<TResult, TParent, TContext, TArgs> = (
  parent: TParent,
  args: TArgs,
  context: TContext,
  info: GraphQLResolveInfo
) => TResult | Promise<TResult>;

export interface SubscriptionSubscriberObject<TResult, TKey extends string, TParent, TContext, TArgs> {
  subscribe: SubscriptionSubscribeFn<{ [key in TKey]: TResult }, TParent, TContext, TArgs>;
  resolve?: SubscriptionResolveFn<TResult, { [key in TKey]: TResult }, TContext, TArgs>;
}

export interface SubscriptionResolverObject<TResult, TParent, TContext, TArgs> {
  subscribe: SubscriptionSubscribeFn<any, TParent, TContext, TArgs>;
  resolve: SubscriptionResolveFn<TResult, any, TContext, TArgs>;
}

export type SubscriptionObject<TResult, TKey extends string, TParent, TContext, TArgs> =
  | SubscriptionSubscriberObject<TResult, TKey, TParent, TContext, TArgs>
  | SubscriptionResolverObject<TResult, TParent, TContext, TArgs>;

export type SubscriptionResolver<TResult, TKey extends string, TParent = Record<PropertyKey, never>, TContext = Record<PropertyKey, never>, TArgs = Record<PropertyKey, never>> =
  | ((...args: any[]) => SubscriptionObject<TResult, TKey, TParent, TContext, TArgs>)
  | SubscriptionObject<TResult, TKey, TParent, TContext, TArgs>;

export type TypeResolveFn<TTypes, TParent = Record<PropertyKey, never>, TContext = Record<PropertyKey, never>> = (
  parent: TParent,
  context: TContext,
  info: GraphQLResolveInfo
) => Maybe<TTypes> | Promise<Maybe<TTypes>>;

export type IsTypeOfResolverFn<T = Record<PropertyKey, never>, TContext = Record<PropertyKey, never>> = (obj: T, context: TContext, info: GraphQLResolveInfo) => boolean | Promise<boolean>;

export type NextResolverFn<T> = () => Promise<T>;

export type DirectiveResolverFn<TResult = Record<PropertyKey, never>, TParent = Record<PropertyKey, never>, TContext = Record<PropertyKey, never>, TArgs = Record<PropertyKey, never>> = (
  next: NextResolverFn<TResult>,
  parent: TParent,
  args: TArgs,
  context: TContext,
  info: GraphQLResolveInfo
) => TResult | Promise<TResult>;



/** Mapping of union types */
export type ResolversUnionTypes<_RefType extends Record<string, unknown>> = ResolversObject<{
  CNCmsAuctionQualifierTagBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsAudioPlayerListBlock_Audios: ( Omit<CNCmsAudioPlayerBlock, 'audio'> & { audio?: Maybe<_RefType['CNCmsMedia']> } );
  CNCmsBenefitCard_Body_BodySections: ( Omit<CNCmsBnftCrdIcon, 'icon'> & { icon?: Maybe<_RefType['CNCmsMedia']> } );
  CNCmsCampTemplate_PageSections:
    | ( Omit<CNCmsCampaignInfoBar, 'content' | 'logo'> & { content?: Maybe<Array<_RefType['CNCmsCampaignInfoBar_Content']>>, logo?: Maybe<_RefType['CNCmsMedia']> } )
    | ( Omit<CNCmsFooter, 'footerSections'> & { footerSections?: Maybe<Array<_RefType['CNCmsFooter_FooterSections']>> } )
    | ( Omit<CNCmsHero, 'images'> & { images?: Maybe<Array<_RefType['CNCmsHero_Images']>> } )
    | ( Omit<CNCmsNavigationBanner, 'footer' | 'navItems'> & { footer?: Maybe<Array<_RefType['CNCmsNavigationBanner_Footer']>>, navItems?: Maybe<Array<_RefType['CNCmsNavigationBanner_NavItems']>> } )
    | ( Omit<CNCmsPromoBanner, 'promoBannerSections'> & { promoBannerSections?: Maybe<Array<_RefType['CNCmsPromoBanner_PromoBannerSections']>> } )
  ;
  CNCmsCampaignCardBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsCampaignInfoBar_Content:
    | ( CNCmsCampInfoBarCta )
    | ( CNCmsCampInfoBarText )
  ;
  CNCmsCampaignPageNavigationItemBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsCircularCardBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsCobrandCardBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsCouponCard_CouponCardContent:
    | ( CNCmsCpnCrdAmt )
    | ( CNCmsCpnCrdDesc )
    | ( CNCmsCpnCrdLbl )
  ;
  CNCmsCouponCard_Cta: ( CNCmsCtaGroup );
  CNCmsCta_CtaBlocks:
    | ( Omit<CNCmsCtaButton, 'icon'> & { icon?: Maybe<_RefType['CNCmsMedia']> } )
    | ( CNCmsCtaText )
  ;
  CNCmsFooter_FooterSections:
    | ( CNCmsCtaGroup )
    | ( Omit<CNCmsFooterBackgroundImage, 'backgroundImage'> & { backgroundImage?: Maybe<_RefType['CNCmsMedia']> } )
    | ( CNCmsFooterDisclaimerText )
    | ( Omit<CNCmsFooterImage, 'image'> & { image?: Maybe<_RefType['CNCmsMedia']> } )
  ;
  CNCmsHeroBannerBlock_Tags:
    | ( Omit<CNCmsAuctionQualifierTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsAuctionQualifierTagBlock_Trackings']>> } )
    | ( Omit<CNCmsPointsPerNightTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsPointsPerNightTagBlock_Trackings']>> } )
    | ( Omit<CNCmsRegularTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsRegularTagBlock_Trackings']>> } )
  ;
  CNCmsHeroBannerBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsHotelCardBlock_HotelCodes_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsLoyaltyPage_Carousel_Items: ( Omit<CNCmsHeroBannerBlock, 'image' | 'tags' | 'trackings'> & { image?: Maybe<_RefType['CNCmsMedia']>, tags?: Maybe<Array<_RefType['CNCmsHeroBannerBlock_Tags']>>, trackings?: Maybe<Array<_RefType['CNCmsHeroBannerBlock_Trackings']>> } );
  CNCmsLoyaltyPage_Carousel_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsLoyaltyPage_Sections: ( Omit<CNCmsPageNavigationBarBlock, 'items' | 'trackings'> & { items?: Maybe<Array<_RefType['CNCmsPageNavigationBarBlock_Items']>>, trackings?: Maybe<Array<_RefType['CNCmsPageNavigationBarBlock_Trackings']>> } );
  CNCmsMarketingPageNavigationItemBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsMarketingPage_BottomSheet_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsMarketingPage_Sections: ( Omit<CNCmsMarketingSectionBlock, 'icon' | 'subSections' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, subSections?: Maybe<Array<_RefType['CNCmsMarketingSectionBlock_SubSections']>>, trackings?: Maybe<Array<_RefType['CNCmsMarketingSectionBlock_Trackings']>> } );
  CNCmsMarketingSectionBlock_SubSections_CardList:
    | ( Omit<CNCmsCampaignCardBlock, 'icon' | 'image' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, image?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsCampaignCardBlock_Trackings']>> } )
    | ( Omit<CNCmsCircularCardBlock, 'icon' | 'image' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, image?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsCircularCardBlock_Trackings']>> } )
    | ( Omit<CNCmsCobrandCardBlock, 'image' | 'trackings'> & { image?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsCobrandCardBlock_Trackings']>> } )
    | ( Omit<CNCmsHotelCardBlock, 'hotelCodes'> & { hotelCodes?: Maybe<Array<_RefType['CNCmsHotelCardBlock_HotelCodes']>> } )
    | ( Omit<CNCmsMiniCardBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsMiniCardBlock_Trackings']>> } )
    | ( Omit<CNCmsOptionCardBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsOptionCardBlock_Trackings']>> } )
    | ( Omit<CNCmsPromotionCardBlock, 'image' | 'tags' | 'trackings'> & { image?: Maybe<_RefType['CNCmsMedia']>, tags?: Maybe<Array<_RefType['CNCmsPromotionCardBlock_Tags']>>, trackings?: Maybe<Array<_RefType['CNCmsPromotionCardBlock_Trackings']>> } )
    | ( Omit<CNCmsVerticalCardBlock, 'image' | 'tags' | 'trackings'> & { image?: Maybe<_RefType['CNCmsMedia']>, tags?: Maybe<Array<_RefType['CNCmsVerticalCardBlock_Tags']>>, trackings?: Maybe<Array<_RefType['CNCmsVerticalCardBlock_Trackings']>> } )
  ;
  CNCmsMarketingSectionBlock_SubSections_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsMarketingSectionBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsMiniCardBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsMoreChoicesPage_Sections: ( Omit<CNCmsOptionCardBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsOptionCardBlock_Trackings']>> } );
  CNCmsNavItmTtls_Titles:
    | ( CNCmsNavItmMainTtl )
    | ( CNCmsNavItmSubTtl )
  ;
  CNCmsNavigationBanner_Footer:
    | ( Omit<CNCmsCta, 'ctaBlocks'> & { ctaBlocks?: Maybe<Array<_RefType['CNCmsCta_CtaBlocks']>> } )
    | ( CNCmsNavbarFtrNotes )
  ;
  CNCmsNavigationBanner_NavItems: ( Omit<CNCmsNavigationItem, 'navItemElements'> & { navItemElements?: Maybe<Array<_RefType['CNCmsNavigationItem_NavItemElements']>> } );
  CNCmsNavigationItem_NavItemElements:
    | ( Omit<CNCmsNavItmIcn, 'icon'> & { icon?: Maybe<_RefType['CNCmsMedia']> } )
    | ( Omit<CNCmsNavItmTtls, 'titles'> & { titles?: Maybe<Array<_RefType['CNCmsNavItmTtls_Titles']>> } )
    | ( CNCmsNavItmUrl )
  ;
  CNCmsOptionCardBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsPageNavigationBarBlock_Items:
    | ( Omit<CNCmsCampaignPageNavigationItemBlock, 'page' | 'trackings'> & { page?: Maybe<_RefType['CNCmsCampTemplate']>, trackings?: Maybe<Array<_RefType['CNCmsCampaignPageNavigationItemBlock_Trackings']>> } )
    | ( Omit<CNCmsMarketingPageNavigationItemBlock, 'page' | 'trackings'> & { page?: Maybe<_RefType['CNCmsMarketingPage']>, trackings?: Maybe<Array<_RefType['CNCmsMarketingPageNavigationItemBlock_Trackings']>> } )
  ;
  CNCmsPageNavigationBarBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsPointsPerNightTagBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsPromoBanner_PromoBannerSections:
    | ( Omit<CNCmsPromoContent, 'backgroundImage' | 'ctaGroup' | 'promoContentSections'> & { backgroundImage?: Maybe<_RefType['CNCmsMedia']>, ctaGroup?: Maybe<Array<_RefType['CNCmsPromoContent_CtaGroup']>>, promoContentSections?: Maybe<Array<_RefType['CNCmsPromoContent_PromoContentSections']>> } )
    | ( Omit<CNCmsPromoFooter, 'promoFooterSections'> & { promoFooterSections?: Maybe<Array<_RefType['CNCmsPromoFooter_PromoFooterSections']>> } )
    | ( Omit<CNCmsPromoHeader, 'backgroundImage' | 'titleBlocks'> & { backgroundImage?: Maybe<_RefType['CNCmsMedia']>, titleBlocks?: Maybe<Array<_RefType['CNCmsPromoHeader_TitleBlocks']>> } )
  ;
  CNCmsPromoCard_CardSections:
    | ( CNCmsCtaGroup )
    | ( CNCmsPrmCrdCnt )
    | ( Omit<CNCmsPrmCrdImg, 'image'> & { image?: Maybe<_RefType['CNCmsMedia']> } )
  ;
  CNCmsPromoContent_CtaGroup: ( CNCmsCtaGroup );
  CNCmsPromoContent_PromoContentSections:
    | ( Omit<CNCmsAudioPlayerListBlock, 'audios'> & { audios: Array<_RefType['CNCmsAudioPlayerListBlock_Audios']> } )
    | ( Omit<CNCmsBenefitCard, 'body'> & { body?: Maybe<_RefType['CNCmsBenefitCard_Body']> } )
    | ( Omit<CNCmsCouponCard, 'couponCardContent' | 'cta'> & { couponCardContent?: Maybe<Array<_RefType['CNCmsCouponCard_CouponCardContent']>>, cta?: Maybe<Array<_RefType['CNCmsCouponCard_Cta']>> } )
    | ( CNCmsDisclaimer )
    | ( Omit<CNCmsPromoCard, 'backgroundImage' | 'cardSections'> & { backgroundImage?: Maybe<_RefType['CNCmsMedia']>, cardSections?: Maybe<Array<_RefType['CNCmsPromoCard_CardSections']>> } )
    | ( Omit<CNCmsPromoImage, 'image'> & { image?: Maybe<_RefType['CNCmsMedia']> } )
    | ( Omit<CNCmsPromoTabs, 'tabs'> & { tabs?: Maybe<Array<_RefType['CNCmsPromoTabs_Tabs']>> } )
  ;
  CNCmsPromoFooter_PromoFooterSections:
    | ( CNCmsCtaGroup )
    | ( CNCmsDisclaimer )
  ;
  CNCmsPromoHeader_TitleBlocks:
    | ( Omit<CNCmsPrmHdrSub, 'subtitleGroup'> & { subtitleGroup?: Maybe<_RefType['CNCmsPrmHdrSub_SubtitleGroup']> } )
    | ( Omit<CNCmsPrmHdrTtl, 'titleGroup'> & { titleGroup?: Maybe<_RefType['CNCmsPrmHdrTtl_TitleGroup']> } )
  ;
  CNCmsPromoTabs_Tabs_TabContainerSections:
    | ( Omit<CNCmsBenefitCard, 'body'> & { body?: Maybe<_RefType['CNCmsBenefitCard_Body']> } )
    | ( Omit<CNCmsPrmTabsImg, 'image'> & { image?: Maybe<_RefType['CNCmsMedia']> } )
    | ( CNCmsPrmTabsRtxt )
    | ( Omit<CNCmsPromoCard, 'backgroundImage' | 'cardSections'> & { backgroundImage?: Maybe<_RefType['CNCmsMedia']>, cardSections?: Maybe<Array<_RefType['CNCmsPromoCard_CardSections']>> } )
    | ( CNCmsTabCntTtls )
  ;
  CNCmsPromotionCardBlock_Tags:
    | ( Omit<CNCmsAuctionQualifierTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsAuctionQualifierTagBlock_Trackings']>> } )
    | ( Omit<CNCmsPointsPerNightTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsPointsPerNightTagBlock_Trackings']>> } )
    | ( Omit<CNCmsRegularTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsRegularTagBlock_Trackings']>> } )
  ;
  CNCmsPromotionCardBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsRegularTagBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
  CNCmsVerticalCardBlock_Tags:
    | ( Omit<CNCmsAuctionQualifierTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsAuctionQualifierTagBlock_Trackings']>> } )
    | ( Omit<CNCmsPointsPerNightTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsPointsPerNightTagBlock_Trackings']>> } )
    | ( Omit<CNCmsRegularTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<_RefType['CNCmsMedia']>, trackings?: Maybe<Array<_RefType['CNCmsRegularTagBlock_Trackings']>> } )
  ;
  CNCmsVerticalCardBlock_Trackings:
    | ( CNCmsMerchandiseTrackingBlock )
    | ( CNCmsPageTrackingBlock )
  ;
}>;


/** Mapping between all available schema types and the resolvers types */
export type ResolversTypes = ResolversObject<{
  CNCmsAuctionQualifierTagBlock: ResolverTypeWrapper<Omit<CNCmsAuctionQualifierTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversTypes['CNCmsAuctionQualifierTagBlock_Trackings']>> }>;
  String: ResolverTypeWrapper<Scalars['String']['output']>;
  Float: ResolverTypeWrapper<Scalars['Float']['output']>;
  CNCmsAuctionQualifierTagBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsAuctionQualifierTagBlock_Trackings']>;
  CNCmsAudioPlayerBlock: ResolverTypeWrapper<Omit<CNCmsAudioPlayerBlock, 'audio'> & { audio?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsAudioPlayerListBlock: ResolverTypeWrapper<Omit<CNCmsAudioPlayerListBlock, 'audios'> & { audios: Array<ResolversTypes['CNCmsAudioPlayerListBlock_Audios']> }>;
  CNCmsAudioPlayerListBlock_Audios: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsAudioPlayerListBlock_Audios']>;
  CNCmsBenefitCard: ResolverTypeWrapper<Omit<CNCmsBenefitCard, 'body'> & { body?: Maybe<ResolversTypes['CNCmsBenefitCard_Body']> }>;
  Int: ResolverTypeWrapper<Scalars['Int']['output']>;
  CNCmsBenefitCard_Body: ResolverTypeWrapper<Omit<CNCmsBenefitCard_Body, 'bodySections'> & { bodySections?: Maybe<Array<ResolversTypes['CNCmsBenefitCard_Body_BodySections']>> }>;
  Boolean: ResolverTypeWrapper<Scalars['Boolean']['output']>;
  CNCmsBenefitCard_Body_BodySections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsBenefitCard_Body_BodySections']>;
  CNCmsBenefitCard_Body_Cta: ResolverTypeWrapper<CNCmsBenefitCard_Body_Cta>;
  CNCmsBenefitCard_Body_Cta_Tracking: ResolverTypeWrapper<CNCmsBenefitCard_Body_Cta_Tracking>;
  CNCmsBenefitCard_Body_Cta_ctaType: CNCmsBenefitCard_Body_Cta_ctaType;
  CNCmsBenefitCard_Header: ResolverTypeWrapper<CNCmsBenefitCard_Header>;
  CNCmsBenefitCard_tagPlacement: CNCmsBenefitCard_tagPlacement;
  CNCmsBnftCrdIcon: ResolverTypeWrapper<Omit<CNCmsBnftCrdIcon, 'icon'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsCampInfoBarCta: ResolverTypeWrapper<CNCmsCampInfoBarCta>;
  CNCmsCampInfoBarCta_Tracking: ResolverTypeWrapper<CNCmsCampInfoBarCta_Tracking>;
  CNCmsCampInfoBarCta_ctaType: CNCmsCampInfoBarCta_ctaType;
  CNCmsCampInfoBarText: ResolverTypeWrapper<CNCmsCampInfoBarText>;
  CNCmsCampTemplate: ResolverTypeWrapper<PayloadCampTemplate>;
  CNCmsCampTemplate_PageSections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsCampTemplate_PageSections']>;
  CNCmsCampTemplate_Tracking: ResolverTypeWrapper<CNCmsCampTemplate_Tracking>;
  CNCmsCampaignCardBlock: ResolverTypeWrapper<Omit<CNCmsCampaignCardBlock, 'icon' | 'image' | 'trackings'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']>, image?: Maybe<ResolversTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversTypes['CNCmsCampaignCardBlock_Trackings']>> }>;
  CNCmsCampaignCardBlock_Ctas: ResolverTypeWrapper<CNCmsCampaignCardBlock_Ctas>;
  CNCmsCampaignCardBlock_Ctas_Tracking: ResolverTypeWrapper<CNCmsCampaignCardBlock_Ctas_Tracking>;
  CNCmsCampaignCardBlock_Ctas_ctaType: CNCmsCampaignCardBlock_Ctas_ctaType;
  CNCmsCampaignCardBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsCampaignCardBlock_Trackings']>;
  CNCmsCampaignCardBlock_descriptionLayout: CNCmsCampaignCardBlock_descriptionLayout;
  CNCmsCampaignCardBlock_imageLayout: CNCmsCampaignCardBlock_imageLayout;
  CNCmsCampaignInfoBar: ResolverTypeWrapper<Omit<CNCmsCampaignInfoBar, 'content' | 'logo'> & { content?: Maybe<Array<ResolversTypes['CNCmsCampaignInfoBar_Content']>>, logo?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsCampaignInfoBar_Content: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsCampaignInfoBar_Content']>;
  CNCmsCampaignPageNavigationItemBlock: ResolverTypeWrapper<Omit<CNCmsCampaignPageNavigationItemBlock, 'page' | 'trackings'> & { page?: Maybe<ResolversTypes['CNCmsCampTemplate']>, trackings?: Maybe<Array<ResolversTypes['CNCmsCampaignPageNavigationItemBlock_Trackings']>> }>;
  CNCmsCampaignPageNavigationItemBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsCampaignPageNavigationItemBlock_Trackings']>;
  CNCmsCircularCardBlock: ResolverTypeWrapper<Omit<CNCmsCircularCardBlock, 'icon' | 'image' | 'trackings'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']>, image?: Maybe<ResolversTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversTypes['CNCmsCircularCardBlock_Trackings']>> }>;
  CNCmsCircularCardBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsCircularCardBlock_Trackings']>;
  CNCmsCobrandCardBlock: ResolverTypeWrapper<Omit<CNCmsCobrandCardBlock, 'image' | 'trackings'> & { image?: Maybe<ResolversTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversTypes['CNCmsCobrandCardBlock_Trackings']>> }>;
  CNCmsCobrandCardBlock_Cta: ResolverTypeWrapper<CNCmsCobrandCardBlock_Cta>;
  CNCmsCobrandCardBlock_Cta_Tracking: ResolverTypeWrapper<CNCmsCobrandCardBlock_Cta_Tracking>;
  CNCmsCobrandCardBlock_Cta_ctaType: CNCmsCobrandCardBlock_Cta_ctaType;
  CNCmsCobrandCardBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsCobrandCardBlock_Trackings']>;
  CNCmsCouponCard: ResolverTypeWrapper<Omit<CNCmsCouponCard, 'couponCardContent' | 'cta'> & { couponCardContent?: Maybe<Array<ResolversTypes['CNCmsCouponCard_CouponCardContent']>>, cta?: Maybe<Array<ResolversTypes['CNCmsCouponCard_Cta']>> }>;
  CNCmsCouponCard_CouponCardContent: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsCouponCard_CouponCardContent']>;
  CNCmsCouponCard_Cta: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsCouponCard_Cta']>;
  CNCmsCpnCrdAmt: ResolverTypeWrapper<CNCmsCpnCrdAmt>;
  CNCmsCpnCrdAmt_currency: CNCmsCpnCrdAmt_currency;
  CNCmsCpnCrdDesc: ResolverTypeWrapper<CNCmsCpnCrdDesc>;
  CNCmsCpnCrdLbl: ResolverTypeWrapper<CNCmsCpnCrdLbl>;
  CNCmsCta: ResolverTypeWrapper<Omit<CNCmsCta, 'ctaBlocks'> & { ctaBlocks?: Maybe<Array<ResolversTypes['CNCmsCta_CtaBlocks']>> }>;
  CNCmsCtaButton: ResolverTypeWrapper<Omit<CNCmsCtaButton, 'icon'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsCtaGroup: ResolverTypeWrapper<CNCmsCtaGroup>;
  CNCmsCtaGroup_Ctas: ResolverTypeWrapper<CNCmsCtaGroup_Ctas>;
  CNCmsCtaGroup_Ctas_Tracking: ResolverTypeWrapper<CNCmsCtaGroup_Ctas_Tracking>;
  CNCmsCtaGroup_Ctas_ctaType: CNCmsCtaGroup_Ctas_ctaType;
  CNCmsCtaText: ResolverTypeWrapper<CNCmsCtaText>;
  CNCmsCta_CtaBlocks: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsCta_CtaBlocks']>;
  CNCmsDisclaimer: ResolverTypeWrapper<CNCmsDisclaimer>;
  CNCmsDisclaimer_display: CNCmsDisclaimer_display;
  CNCmsDisclaimer_semanticRole: CNCmsDisclaimer_semanticRole;
  CNCmsFallbackLocaleInputType: CNCmsFallbackLocaleInputType;
  CNCmsFooter: ResolverTypeWrapper<Omit<CNCmsFooter, 'footerSections'> & { footerSections?: Maybe<Array<ResolversTypes['CNCmsFooter_FooterSections']>> }>;
  CNCmsFooterBackgroundImage: ResolverTypeWrapper<Omit<CNCmsFooterBackgroundImage, 'backgroundImage'> & { backgroundImage?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsFooterDisclaimerText: ResolverTypeWrapper<CNCmsFooterDisclaimerText>;
  CNCmsFooterImage: ResolverTypeWrapper<Omit<CNCmsFooterImage, 'image'> & { image?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsFooter_FooterSections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsFooter_FooterSections']>;
  CNCmsHero: ResolverTypeWrapper<Omit<CNCmsHero, 'images'> & { images?: Maybe<Array<ResolversTypes['CNCmsHero_Images']>> }>;
  CNCmsHeroBannerBlock: ResolverTypeWrapper<Omit<CNCmsHeroBannerBlock, 'image' | 'tags' | 'trackings'> & { image?: Maybe<ResolversTypes['CNCmsMedia']>, tags?: Maybe<Array<ResolversTypes['CNCmsHeroBannerBlock_Tags']>>, trackings?: Maybe<Array<ResolversTypes['CNCmsHeroBannerBlock_Trackings']>> }>;
  CNCmsHeroBannerBlock_Cta: ResolverTypeWrapper<CNCmsHeroBannerBlock_Cta>;
  CNCmsHeroBannerBlock_Cta_Tracking: ResolverTypeWrapper<CNCmsHeroBannerBlock_Cta_Tracking>;
  CNCmsHeroBannerBlock_Cta_ctaType: CNCmsHeroBannerBlock_Cta_ctaType;
  CNCmsHeroBannerBlock_Tags: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsHeroBannerBlock_Tags']>;
  CNCmsHeroBannerBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsHeroBannerBlock_Trackings']>;
  CNCmsHero_Images: ResolverTypeWrapper<Omit<CNCmsHero_Images, 'image'> & { image?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsHero_Tracking: ResolverTypeWrapper<CNCmsHero_Tracking>;
  CNCmsHero_variant: CNCmsHero_variant;
  CNCmsHotelCardBlock: ResolverTypeWrapper<Omit<CNCmsHotelCardBlock, 'hotelCodes'> & { hotelCodes?: Maybe<Array<ResolversTypes['CNCmsHotelCardBlock_HotelCodes']>> }>;
  CNCmsHotelCardBlock_HotelCodes: ResolverTypeWrapper<Omit<CNCmsHotelCardBlock_HotelCodes, 'trackings'> & { trackings?: Maybe<Array<ResolversTypes['CNCmsHotelCardBlock_HotelCodes_Trackings']>> }>;
  CNCmsHotelCardBlock_HotelCodes_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsHotelCardBlock_HotelCodes_Trackings']>;
  CNCmsJsonPage: ResolverTypeWrapper<PayloadJsonPage>;
  CNCmsLegalPage: ResolverTypeWrapper<PayloadLegalPage>;
  CNCmsLocaleInputType: CNCmsLocaleInputType;
  CNCmsLoyaltyPage: ResolverTypeWrapper<PayloadLoyaltyPage>;
  CNCmsLoyaltyPage_Carousel: ResolverTypeWrapper<Omit<CNCmsLoyaltyPage_Carousel, 'items' | 'trackings'> & { items?: Maybe<Array<ResolversTypes['CNCmsLoyaltyPage_Carousel_Items']>>, trackings?: Maybe<Array<ResolversTypes['CNCmsLoyaltyPage_Carousel_Trackings']>> }>;
  CNCmsLoyaltyPage_Carousel_Items: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsLoyaltyPage_Carousel_Items']>;
  CNCmsLoyaltyPage_Carousel_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsLoyaltyPage_Carousel_Trackings']>;
  CNCmsLoyaltyPage_Sections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsLoyaltyPage_Sections']>;
  CNCmsMarketingPage: ResolverTypeWrapper<PayloadMarketingPage>;
  CNCmsMarketingPageNavigationItemBlock: ResolverTypeWrapper<Omit<CNCmsMarketingPageNavigationItemBlock, 'page' | 'trackings'> & { page?: Maybe<ResolversTypes['CNCmsMarketingPage']>, trackings?: Maybe<Array<ResolversTypes['CNCmsMarketingPageNavigationItemBlock_Trackings']>> }>;
  CNCmsMarketingPageNavigationItemBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsMarketingPageNavigationItemBlock_Trackings']>;
  CNCmsMarketingPage_BottomSheet: ResolverTypeWrapper<Omit<CNCmsMarketingPage_BottomSheet, 'items' | 'termsAndCondition' | 'trackings'> & { items?: Maybe<Array<ResolversTypes['CNCmsMarketingPage_BottomSheet_Items']>>, termsAndCondition?: Maybe<ResolversTypes['CNCmsMarketingPage_BottomSheet_TermsAndCondition']>, trackings?: Maybe<Array<ResolversTypes['CNCmsMarketingPage_BottomSheet_Trackings']>> }>;
  CNCmsMarketingPage_BottomSheet_Items: ResolverTypeWrapper<Omit<CNCmsMarketingPage_BottomSheet_Items, 'icon'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsMarketingPage_BottomSheet_Items_Cta: ResolverTypeWrapper<CNCmsMarketingPage_BottomSheet_Items_Cta>;
  CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking: ResolverTypeWrapper<CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking>;
  CNCmsMarketingPage_BottomSheet_Items_Cta_ctaType: CNCmsMarketingPage_BottomSheet_Items_Cta_ctaType;
  CNCmsMarketingPage_BottomSheet_TermsAndCondition: ResolverTypeWrapper<CNCmsMarketingPage_BottomSheet_TermsAndCondition>;
  CNCmsMarketingPage_BottomSheet_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsMarketingPage_BottomSheet_Trackings']>;
  CNCmsMarketingPage_Sections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsMarketingPage_Sections']>;
  CNCmsMarketingSectionBlock: ResolverTypeWrapper<Omit<CNCmsMarketingSectionBlock, 'icon' | 'subSections' | 'trackings'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']>, subSections?: Maybe<Array<ResolversTypes['CNCmsMarketingSectionBlock_SubSections']>>, trackings?: Maybe<Array<ResolversTypes['CNCmsMarketingSectionBlock_Trackings']>> }>;
  CNCmsMarketingSectionBlock_SubSections: ResolverTypeWrapper<Omit<CNCmsMarketingSectionBlock_SubSections, 'cardList' | 'trackings'> & { cardList?: Maybe<Array<ResolversTypes['CNCmsMarketingSectionBlock_SubSections_CardList']>>, trackings?: Maybe<Array<ResolversTypes['CNCmsMarketingSectionBlock_SubSections_Trackings']>> }>;
  CNCmsMarketingSectionBlock_SubSections_CardList: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsMarketingSectionBlock_SubSections_CardList']>;
  CNCmsMarketingSectionBlock_SubSections_Cta: ResolverTypeWrapper<CNCmsMarketingSectionBlock_SubSections_Cta>;
  CNCmsMarketingSectionBlock_SubSections_Cta_Tracking: ResolverTypeWrapper<CNCmsMarketingSectionBlock_SubSections_Cta_Tracking>;
  CNCmsMarketingSectionBlock_SubSections_Cta_ctaType: CNCmsMarketingSectionBlock_SubSections_Cta_ctaType;
  CNCmsMarketingSectionBlock_SubSections_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsMarketingSectionBlock_SubSections_Trackings']>;
  CNCmsMarketingSectionBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsMarketingSectionBlock_Trackings']>;
  CNCmsMedia: ResolverTypeWrapper<PayloadMedia>;
  CNCmsMerchandiseTrackingBlock: ResolverTypeWrapper<CNCmsMerchandiseTrackingBlock>;
  CNCmsMiniCardBlock: ResolverTypeWrapper<Omit<CNCmsMiniCardBlock, 'icon' | 'trackings'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversTypes['CNCmsMiniCardBlock_Trackings']>> }>;
  CNCmsMiniCardBlock_Target: ResolverTypeWrapper<CNCmsMiniCardBlock_Target>;
  CNCmsMiniCardBlock_Target_type: CNCmsMiniCardBlock_Target_type;
  CNCmsMiniCardBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsMiniCardBlock_Trackings']>;
  CNCmsMiniCardBlock_style: CNCmsMiniCardBlock_style;
  CNCmsMoreChoicesPage: ResolverTypeWrapper<PayloadMoreChoicesPage>;
  CNCmsMoreChoicesPage_Sections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsMoreChoicesPage_Sections']>;
  CNCmsNavItmIcn: ResolverTypeWrapper<Omit<CNCmsNavItmIcn, 'icon'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsNavItmMainTtl: ResolverTypeWrapper<CNCmsNavItmMainTtl>;
  CNCmsNavItmSubTtl: ResolverTypeWrapper<CNCmsNavItmSubTtl>;
  CNCmsNavItmTtls: ResolverTypeWrapper<Omit<CNCmsNavItmTtls, 'titles'> & { titles?: Maybe<Array<ResolversTypes['CNCmsNavItmTtls_Titles']>> }>;
  CNCmsNavItmTtls_Titles: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsNavItmTtls_Titles']>;
  CNCmsNavItmUrl: ResolverTypeWrapper<CNCmsNavItmUrl>;
  CNCmsNavbarFtrNotes: ResolverTypeWrapper<CNCmsNavbarFtrNotes>;
  CNCmsNavigationBanner: ResolverTypeWrapper<Omit<CNCmsNavigationBanner, 'footer' | 'navItems'> & { footer?: Maybe<Array<ResolversTypes['CNCmsNavigationBanner_Footer']>>, navItems?: Maybe<Array<ResolversTypes['CNCmsNavigationBanner_NavItems']>> }>;
  CNCmsNavigationBanner_Footer: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsNavigationBanner_Footer']>;
  CNCmsNavigationBanner_NavItems: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsNavigationBanner_NavItems']>;
  CNCmsNavigationItem: ResolverTypeWrapper<Omit<CNCmsNavigationItem, 'navItemElements'> & { navItemElements?: Maybe<Array<ResolversTypes['CNCmsNavigationItem_NavItemElements']>> }>;
  CNCmsNavigationItem_NavItemElements: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsNavigationItem_NavItemElements']>;
  CNCmsNavigationItem_Tracking: ResolverTypeWrapper<CNCmsNavigationItem_Tracking>;
  CNCmsOptionCardBlock: ResolverTypeWrapper<Omit<CNCmsOptionCardBlock, 'icon' | 'trackings'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversTypes['CNCmsOptionCardBlock_Trackings']>> }>;
  CNCmsOptionCardBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsOptionCardBlock_Trackings']>;
  CNCmsPageNavigationBarBlock: ResolverTypeWrapper<Omit<CNCmsPageNavigationBarBlock, 'items' | 'trackings'> & { items?: Maybe<Array<ResolversTypes['CNCmsPageNavigationBarBlock_Items']>>, trackings?: Maybe<Array<ResolversTypes['CNCmsPageNavigationBarBlock_Trackings']>> }>;
  CNCmsPageNavigationBarBlock_Items: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPageNavigationBarBlock_Items']>;
  CNCmsPageNavigationBarBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPageNavigationBarBlock_Trackings']>;
  CNCmsPageTrackingBlock: ResolverTypeWrapper<CNCmsPageTrackingBlock>;
  CNCmsPointsPerNightTagBlock: ResolverTypeWrapper<Omit<CNCmsPointsPerNightTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversTypes['CNCmsPointsPerNightTagBlock_Trackings']>> }>;
  CNCmsPointsPerNightTagBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPointsPerNightTagBlock_Trackings']>;
  CNCmsPrmCrdCnt: ResolverTypeWrapper<CNCmsPrmCrdCnt>;
  CNCmsPrmCrdImg: ResolverTypeWrapper<Omit<CNCmsPrmCrdImg, 'image'> & { image?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsPrmHdrSub: ResolverTypeWrapper<Omit<CNCmsPrmHdrSub, 'subtitleGroup'> & { subtitleGroup?: Maybe<ResolversTypes['CNCmsPrmHdrSub_SubtitleGroup']> }>;
  CNCmsPrmHdrSub_SubtitleGroup: ResolverTypeWrapper<Omit<CNCmsPrmHdrSub_SubtitleGroup, 'icon'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsPrmHdrTtl: ResolverTypeWrapper<Omit<CNCmsPrmHdrTtl, 'titleGroup'> & { titleGroup?: Maybe<ResolversTypes['CNCmsPrmHdrTtl_TitleGroup']> }>;
  CNCmsPrmHdrTtl_TitleGroup: ResolverTypeWrapper<Omit<CNCmsPrmHdrTtl_TitleGroup, 'icon'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsPrmTabsImg: ResolverTypeWrapper<Omit<CNCmsPrmTabsImg, 'image'> & { image?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsPrmTabsRtxt: ResolverTypeWrapper<CNCmsPrmTabsRtxt>;
  CNCmsPromoBanner: ResolverTypeWrapper<Omit<CNCmsPromoBanner, 'promoBannerSections'> & { promoBannerSections?: Maybe<Array<ResolversTypes['CNCmsPromoBanner_PromoBannerSections']>> }>;
  CNCmsPromoBanner_PromoBannerSections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPromoBanner_PromoBannerSections']>;
  CNCmsPromoBanner_Tracking: ResolverTypeWrapper<CNCmsPromoBanner_Tracking>;
  CNCmsPromoCard: ResolverTypeWrapper<Omit<CNCmsPromoCard, 'backgroundImage' | 'cardSections'> & { backgroundImage?: Maybe<ResolversTypes['CNCmsMedia']>, cardSections?: Maybe<Array<ResolversTypes['CNCmsPromoCard_CardSections']>> }>;
  CNCmsPromoCard_CardSections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPromoCard_CardSections']>;
  CNCmsPromoCard_variant: CNCmsPromoCard_variant;
  CNCmsPromoContent: ResolverTypeWrapper<Omit<CNCmsPromoContent, 'backgroundImage' | 'ctaGroup' | 'promoContentSections'> & { backgroundImage?: Maybe<ResolversTypes['CNCmsMedia']>, ctaGroup?: Maybe<Array<ResolversTypes['CNCmsPromoContent_CtaGroup']>>, promoContentSections?: Maybe<Array<ResolversTypes['CNCmsPromoContent_PromoContentSections']>> }>;
  CNCmsPromoContent_CtaGroup: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPromoContent_CtaGroup']>;
  CNCmsPromoContent_PromoContentSections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPromoContent_PromoContentSections']>;
  CNCmsPromoContent_layoutType: CNCmsPromoContent_layoutType;
  CNCmsPromoFooter: ResolverTypeWrapper<Omit<CNCmsPromoFooter, 'promoFooterSections'> & { promoFooterSections?: Maybe<Array<ResolversTypes['CNCmsPromoFooter_PromoFooterSections']>> }>;
  CNCmsPromoFooter_PromoFooterSections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPromoFooter_PromoFooterSections']>;
  CNCmsPromoHeader: ResolverTypeWrapper<Omit<CNCmsPromoHeader, 'backgroundImage' | 'titleBlocks'> & { backgroundImage?: Maybe<ResolversTypes['CNCmsMedia']>, titleBlocks?: Maybe<Array<ResolversTypes['CNCmsPromoHeader_TitleBlocks']>> }>;
  CNCmsPromoHeader_TitleBlocks: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPromoHeader_TitleBlocks']>;
  CNCmsPromoImage: ResolverTypeWrapper<Omit<CNCmsPromoImage, 'image'> & { image?: Maybe<ResolversTypes['CNCmsMedia']> }>;
  CNCmsPromoTabs: ResolverTypeWrapper<Omit<CNCmsPromoTabs, 'tabs'> & { tabs?: Maybe<Array<ResolversTypes['CNCmsPromoTabs_Tabs']>> }>;
  CNCmsPromoTabs_Tabs: ResolverTypeWrapper<Omit<CNCmsPromoTabs_Tabs, 'tabContainerSections'> & { tabContainerSections?: Maybe<Array<ResolversTypes['CNCmsPromoTabs_Tabs_TabContainerSections']>> }>;
  CNCmsPromoTabs_Tabs_TabContainerSections: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPromoTabs_Tabs_TabContainerSections']>;
  CNCmsPromoTabs_Tabs_Tracking: ResolverTypeWrapper<CNCmsPromoTabs_Tabs_Tracking>;
  CNCmsPromotionCardBlock: ResolverTypeWrapper<Omit<CNCmsPromotionCardBlock, 'image' | 'tags' | 'trackings'> & { image?: Maybe<ResolversTypes['CNCmsMedia']>, tags?: Maybe<Array<ResolversTypes['CNCmsPromotionCardBlock_Tags']>>, trackings?: Maybe<Array<ResolversTypes['CNCmsPromotionCardBlock_Trackings']>> }>;
  CNCmsPromotionCardBlock_Ctas: ResolverTypeWrapper<CNCmsPromotionCardBlock_Ctas>;
  CNCmsPromotionCardBlock_Ctas_Tracking: ResolverTypeWrapper<CNCmsPromotionCardBlock_Ctas_Tracking>;
  CNCmsPromotionCardBlock_Ctas_ctaType: CNCmsPromotionCardBlock_Ctas_ctaType;
  CNCmsPromotionCardBlock_Tags: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPromotionCardBlock_Tags']>;
  CNCmsPromotionCardBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsPromotionCardBlock_Trackings']>;
  CNCmsQuery: ResolverTypeWrapper<Omit<CNCmsQuery, 'campaignTemplate' | 'jsonPage' | 'legalPage' | 'loyaltyPage' | 'marketingPage' | 'moreChoicesPage'> & { campaignTemplate?: Maybe<ResolversTypes['CNCmsCampTemplate']>, jsonPage?: Maybe<ResolversTypes['CNCmsJsonPage']>, legalPage?: Maybe<ResolversTypes['CNCmsLegalPage']>, loyaltyPage?: Maybe<ResolversTypes['CNCmsLoyaltyPage']>, marketingPage?: Maybe<ResolversTypes['CNCmsMarketingPage']>, moreChoicesPage?: Maybe<ResolversTypes['CNCmsMoreChoicesPage']> }>;
  CNCmsRegularTagBlock: ResolverTypeWrapper<Omit<CNCmsRegularTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<ResolversTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversTypes['CNCmsRegularTagBlock_Trackings']>> }>;
  CNCmsRegularTagBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsRegularTagBlock_Trackings']>;
  CNCmsTabCntTtls: ResolverTypeWrapper<CNCmsTabCntTtls>;
  CNCmsVerticalCardBlock: ResolverTypeWrapper<Omit<CNCmsVerticalCardBlock, 'image' | 'tags' | 'trackings'> & { image?: Maybe<ResolversTypes['CNCmsMedia']>, tags?: Maybe<Array<ResolversTypes['CNCmsVerticalCardBlock_Tags']>>, trackings?: Maybe<Array<ResolversTypes['CNCmsVerticalCardBlock_Trackings']>> }>;
  CNCmsVerticalCardBlock_Tags: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsVerticalCardBlock_Tags']>;
  CNCmsVerticalCardBlock_Trackings: ResolverTypeWrapper<ResolversUnionTypes<ResolversTypes>['CNCmsVerticalCardBlock_Trackings']>;
  DateTime: ResolverTypeWrapper<Scalars['DateTime']['output']>;
  EmailAddress: ResolverTypeWrapper<Scalars['EmailAddress']['output']>;
  JSON: ResolverTypeWrapper<Scalars['JSON']['output']>;
  Query: ResolverTypeWrapper<Record<PropertyKey, never>>;
}>;

/** Mapping between all available schema types and the resolvers parents */
export type ResolversParentTypes = ResolversObject<{
  CNCmsAuctionQualifierTagBlock: Omit<CNCmsAuctionQualifierTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsAuctionQualifierTagBlock_Trackings']>> };
  String: Scalars['String']['output'];
  Float: Scalars['Float']['output'];
  CNCmsAuctionQualifierTagBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsAuctionQualifierTagBlock_Trackings'];
  CNCmsAudioPlayerBlock: Omit<CNCmsAudioPlayerBlock, 'audio'> & { audio?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsAudioPlayerListBlock: Omit<CNCmsAudioPlayerListBlock, 'audios'> & { audios: Array<ResolversParentTypes['CNCmsAudioPlayerListBlock_Audios']> };
  CNCmsAudioPlayerListBlock_Audios: ResolversUnionTypes<ResolversParentTypes>['CNCmsAudioPlayerListBlock_Audios'];
  CNCmsBenefitCard: Omit<CNCmsBenefitCard, 'body'> & { body?: Maybe<ResolversParentTypes['CNCmsBenefitCard_Body']> };
  Int: Scalars['Int']['output'];
  CNCmsBenefitCard_Body: Omit<CNCmsBenefitCard_Body, 'bodySections'> & { bodySections?: Maybe<Array<ResolversParentTypes['CNCmsBenefitCard_Body_BodySections']>> };
  Boolean: Scalars['Boolean']['output'];
  CNCmsBenefitCard_Body_BodySections: ResolversUnionTypes<ResolversParentTypes>['CNCmsBenefitCard_Body_BodySections'];
  CNCmsBenefitCard_Body_Cta: CNCmsBenefitCard_Body_Cta;
  CNCmsBenefitCard_Body_Cta_Tracking: CNCmsBenefitCard_Body_Cta_Tracking;
  CNCmsBenefitCard_Header: CNCmsBenefitCard_Header;
  CNCmsBnftCrdIcon: Omit<CNCmsBnftCrdIcon, 'icon'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsCampInfoBarCta: CNCmsCampInfoBarCta;
  CNCmsCampInfoBarCta_Tracking: CNCmsCampInfoBarCta_Tracking;
  CNCmsCampInfoBarText: CNCmsCampInfoBarText;
  CNCmsCampTemplate: PayloadCampTemplate;
  CNCmsCampTemplate_PageSections: ResolversUnionTypes<ResolversParentTypes>['CNCmsCampTemplate_PageSections'];
  CNCmsCampTemplate_Tracking: CNCmsCampTemplate_Tracking;
  CNCmsCampaignCardBlock: Omit<CNCmsCampaignCardBlock, 'icon' | 'image' | 'trackings'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']>, image?: Maybe<ResolversParentTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsCampaignCardBlock_Trackings']>> };
  CNCmsCampaignCardBlock_Ctas: CNCmsCampaignCardBlock_Ctas;
  CNCmsCampaignCardBlock_Ctas_Tracking: CNCmsCampaignCardBlock_Ctas_Tracking;
  CNCmsCampaignCardBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsCampaignCardBlock_Trackings'];
  CNCmsCampaignInfoBar: Omit<CNCmsCampaignInfoBar, 'content' | 'logo'> & { content?: Maybe<Array<ResolversParentTypes['CNCmsCampaignInfoBar_Content']>>, logo?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsCampaignInfoBar_Content: ResolversUnionTypes<ResolversParentTypes>['CNCmsCampaignInfoBar_Content'];
  CNCmsCampaignPageNavigationItemBlock: Omit<CNCmsCampaignPageNavigationItemBlock, 'page' | 'trackings'> & { page?: Maybe<ResolversParentTypes['CNCmsCampTemplate']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsCampaignPageNavigationItemBlock_Trackings']>> };
  CNCmsCampaignPageNavigationItemBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsCampaignPageNavigationItemBlock_Trackings'];
  CNCmsCircularCardBlock: Omit<CNCmsCircularCardBlock, 'icon' | 'image' | 'trackings'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']>, image?: Maybe<ResolversParentTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsCircularCardBlock_Trackings']>> };
  CNCmsCircularCardBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsCircularCardBlock_Trackings'];
  CNCmsCobrandCardBlock: Omit<CNCmsCobrandCardBlock, 'image' | 'trackings'> & { image?: Maybe<ResolversParentTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsCobrandCardBlock_Trackings']>> };
  CNCmsCobrandCardBlock_Cta: CNCmsCobrandCardBlock_Cta;
  CNCmsCobrandCardBlock_Cta_Tracking: CNCmsCobrandCardBlock_Cta_Tracking;
  CNCmsCobrandCardBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsCobrandCardBlock_Trackings'];
  CNCmsCouponCard: Omit<CNCmsCouponCard, 'couponCardContent' | 'cta'> & { couponCardContent?: Maybe<Array<ResolversParentTypes['CNCmsCouponCard_CouponCardContent']>>, cta?: Maybe<Array<ResolversParentTypes['CNCmsCouponCard_Cta']>> };
  CNCmsCouponCard_CouponCardContent: ResolversUnionTypes<ResolversParentTypes>['CNCmsCouponCard_CouponCardContent'];
  CNCmsCouponCard_Cta: ResolversUnionTypes<ResolversParentTypes>['CNCmsCouponCard_Cta'];
  CNCmsCpnCrdAmt: CNCmsCpnCrdAmt;
  CNCmsCpnCrdDesc: CNCmsCpnCrdDesc;
  CNCmsCpnCrdLbl: CNCmsCpnCrdLbl;
  CNCmsCta: Omit<CNCmsCta, 'ctaBlocks'> & { ctaBlocks?: Maybe<Array<ResolversParentTypes['CNCmsCta_CtaBlocks']>> };
  CNCmsCtaButton: Omit<CNCmsCtaButton, 'icon'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsCtaGroup: CNCmsCtaGroup;
  CNCmsCtaGroup_Ctas: CNCmsCtaGroup_Ctas;
  CNCmsCtaGroup_Ctas_Tracking: CNCmsCtaGroup_Ctas_Tracking;
  CNCmsCtaText: CNCmsCtaText;
  CNCmsCta_CtaBlocks: ResolversUnionTypes<ResolversParentTypes>['CNCmsCta_CtaBlocks'];
  CNCmsDisclaimer: CNCmsDisclaimer;
  CNCmsFooter: Omit<CNCmsFooter, 'footerSections'> & { footerSections?: Maybe<Array<ResolversParentTypes['CNCmsFooter_FooterSections']>> };
  CNCmsFooterBackgroundImage: Omit<CNCmsFooterBackgroundImage, 'backgroundImage'> & { backgroundImage?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsFooterDisclaimerText: CNCmsFooterDisclaimerText;
  CNCmsFooterImage: Omit<CNCmsFooterImage, 'image'> & { image?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsFooter_FooterSections: ResolversUnionTypes<ResolversParentTypes>['CNCmsFooter_FooterSections'];
  CNCmsHero: Omit<CNCmsHero, 'images'> & { images?: Maybe<Array<ResolversParentTypes['CNCmsHero_Images']>> };
  CNCmsHeroBannerBlock: Omit<CNCmsHeroBannerBlock, 'image' | 'tags' | 'trackings'> & { image?: Maybe<ResolversParentTypes['CNCmsMedia']>, tags?: Maybe<Array<ResolversParentTypes['CNCmsHeroBannerBlock_Tags']>>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsHeroBannerBlock_Trackings']>> };
  CNCmsHeroBannerBlock_Cta: CNCmsHeroBannerBlock_Cta;
  CNCmsHeroBannerBlock_Cta_Tracking: CNCmsHeroBannerBlock_Cta_Tracking;
  CNCmsHeroBannerBlock_Tags: ResolversUnionTypes<ResolversParentTypes>['CNCmsHeroBannerBlock_Tags'];
  CNCmsHeroBannerBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsHeroBannerBlock_Trackings'];
  CNCmsHero_Images: Omit<CNCmsHero_Images, 'image'> & { image?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsHero_Tracking: CNCmsHero_Tracking;
  CNCmsHotelCardBlock: Omit<CNCmsHotelCardBlock, 'hotelCodes'> & { hotelCodes?: Maybe<Array<ResolversParentTypes['CNCmsHotelCardBlock_HotelCodes']>> };
  CNCmsHotelCardBlock_HotelCodes: Omit<CNCmsHotelCardBlock_HotelCodes, 'trackings'> & { trackings?: Maybe<Array<ResolversParentTypes['CNCmsHotelCardBlock_HotelCodes_Trackings']>> };
  CNCmsHotelCardBlock_HotelCodes_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsHotelCardBlock_HotelCodes_Trackings'];
  CNCmsJsonPage: PayloadJsonPage;
  CNCmsLegalPage: PayloadLegalPage;
  CNCmsLoyaltyPage: PayloadLoyaltyPage;
  CNCmsLoyaltyPage_Carousel: Omit<CNCmsLoyaltyPage_Carousel, 'items' | 'trackings'> & { items?: Maybe<Array<ResolversParentTypes['CNCmsLoyaltyPage_Carousel_Items']>>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsLoyaltyPage_Carousel_Trackings']>> };
  CNCmsLoyaltyPage_Carousel_Items: ResolversUnionTypes<ResolversParentTypes>['CNCmsLoyaltyPage_Carousel_Items'];
  CNCmsLoyaltyPage_Carousel_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsLoyaltyPage_Carousel_Trackings'];
  CNCmsLoyaltyPage_Sections: ResolversUnionTypes<ResolversParentTypes>['CNCmsLoyaltyPage_Sections'];
  CNCmsMarketingPage: PayloadMarketingPage;
  CNCmsMarketingPageNavigationItemBlock: Omit<CNCmsMarketingPageNavigationItemBlock, 'page' | 'trackings'> & { page?: Maybe<ResolversParentTypes['CNCmsMarketingPage']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsMarketingPageNavigationItemBlock_Trackings']>> };
  CNCmsMarketingPageNavigationItemBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsMarketingPageNavigationItemBlock_Trackings'];
  CNCmsMarketingPage_BottomSheet: Omit<CNCmsMarketingPage_BottomSheet, 'items' | 'termsAndCondition' | 'trackings'> & { items?: Maybe<Array<ResolversParentTypes['CNCmsMarketingPage_BottomSheet_Items']>>, termsAndCondition?: Maybe<ResolversParentTypes['CNCmsMarketingPage_BottomSheet_TermsAndCondition']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsMarketingPage_BottomSheet_Trackings']>> };
  CNCmsMarketingPage_BottomSheet_Items: Omit<CNCmsMarketingPage_BottomSheet_Items, 'icon'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsMarketingPage_BottomSheet_Items_Cta: CNCmsMarketingPage_BottomSheet_Items_Cta;
  CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking: CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking;
  CNCmsMarketingPage_BottomSheet_TermsAndCondition: CNCmsMarketingPage_BottomSheet_TermsAndCondition;
  CNCmsMarketingPage_BottomSheet_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsMarketingPage_BottomSheet_Trackings'];
  CNCmsMarketingPage_Sections: ResolversUnionTypes<ResolversParentTypes>['CNCmsMarketingPage_Sections'];
  CNCmsMarketingSectionBlock: Omit<CNCmsMarketingSectionBlock, 'icon' | 'subSections' | 'trackings'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']>, subSections?: Maybe<Array<ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections']>>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsMarketingSectionBlock_Trackings']>> };
  CNCmsMarketingSectionBlock_SubSections: Omit<CNCmsMarketingSectionBlock_SubSections, 'cardList' | 'trackings'> & { cardList?: Maybe<Array<ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections_CardList']>>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections_Trackings']>> };
  CNCmsMarketingSectionBlock_SubSections_CardList: ResolversUnionTypes<ResolversParentTypes>['CNCmsMarketingSectionBlock_SubSections_CardList'];
  CNCmsMarketingSectionBlock_SubSections_Cta: CNCmsMarketingSectionBlock_SubSections_Cta;
  CNCmsMarketingSectionBlock_SubSections_Cta_Tracking: CNCmsMarketingSectionBlock_SubSections_Cta_Tracking;
  CNCmsMarketingSectionBlock_SubSections_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsMarketingSectionBlock_SubSections_Trackings'];
  CNCmsMarketingSectionBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsMarketingSectionBlock_Trackings'];
  CNCmsMedia: PayloadMedia;
  CNCmsMerchandiseTrackingBlock: CNCmsMerchandiseTrackingBlock;
  CNCmsMiniCardBlock: Omit<CNCmsMiniCardBlock, 'icon' | 'trackings'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsMiniCardBlock_Trackings']>> };
  CNCmsMiniCardBlock_Target: CNCmsMiniCardBlock_Target;
  CNCmsMiniCardBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsMiniCardBlock_Trackings'];
  CNCmsMoreChoicesPage: PayloadMoreChoicesPage;
  CNCmsMoreChoicesPage_Sections: ResolversUnionTypes<ResolversParentTypes>['CNCmsMoreChoicesPage_Sections'];
  CNCmsNavItmIcn: Omit<CNCmsNavItmIcn, 'icon'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsNavItmMainTtl: CNCmsNavItmMainTtl;
  CNCmsNavItmSubTtl: CNCmsNavItmSubTtl;
  CNCmsNavItmTtls: Omit<CNCmsNavItmTtls, 'titles'> & { titles?: Maybe<Array<ResolversParentTypes['CNCmsNavItmTtls_Titles']>> };
  CNCmsNavItmTtls_Titles: ResolversUnionTypes<ResolversParentTypes>['CNCmsNavItmTtls_Titles'];
  CNCmsNavItmUrl: CNCmsNavItmUrl;
  CNCmsNavbarFtrNotes: CNCmsNavbarFtrNotes;
  CNCmsNavigationBanner: Omit<CNCmsNavigationBanner, 'footer' | 'navItems'> & { footer?: Maybe<Array<ResolversParentTypes['CNCmsNavigationBanner_Footer']>>, navItems?: Maybe<Array<ResolversParentTypes['CNCmsNavigationBanner_NavItems']>> };
  CNCmsNavigationBanner_Footer: ResolversUnionTypes<ResolversParentTypes>['CNCmsNavigationBanner_Footer'];
  CNCmsNavigationBanner_NavItems: ResolversUnionTypes<ResolversParentTypes>['CNCmsNavigationBanner_NavItems'];
  CNCmsNavigationItem: Omit<CNCmsNavigationItem, 'navItemElements'> & { navItemElements?: Maybe<Array<ResolversParentTypes['CNCmsNavigationItem_NavItemElements']>> };
  CNCmsNavigationItem_NavItemElements: ResolversUnionTypes<ResolversParentTypes>['CNCmsNavigationItem_NavItemElements'];
  CNCmsNavigationItem_Tracking: CNCmsNavigationItem_Tracking;
  CNCmsOptionCardBlock: Omit<CNCmsOptionCardBlock, 'icon' | 'trackings'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsOptionCardBlock_Trackings']>> };
  CNCmsOptionCardBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsOptionCardBlock_Trackings'];
  CNCmsPageNavigationBarBlock: Omit<CNCmsPageNavigationBarBlock, 'items' | 'trackings'> & { items?: Maybe<Array<ResolversParentTypes['CNCmsPageNavigationBarBlock_Items']>>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsPageNavigationBarBlock_Trackings']>> };
  CNCmsPageNavigationBarBlock_Items: ResolversUnionTypes<ResolversParentTypes>['CNCmsPageNavigationBarBlock_Items'];
  CNCmsPageNavigationBarBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsPageNavigationBarBlock_Trackings'];
  CNCmsPageTrackingBlock: CNCmsPageTrackingBlock;
  CNCmsPointsPerNightTagBlock: Omit<CNCmsPointsPerNightTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsPointsPerNightTagBlock_Trackings']>> };
  CNCmsPointsPerNightTagBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsPointsPerNightTagBlock_Trackings'];
  CNCmsPrmCrdCnt: CNCmsPrmCrdCnt;
  CNCmsPrmCrdImg: Omit<CNCmsPrmCrdImg, 'image'> & { image?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsPrmHdrSub: Omit<CNCmsPrmHdrSub, 'subtitleGroup'> & { subtitleGroup?: Maybe<ResolversParentTypes['CNCmsPrmHdrSub_SubtitleGroup']> };
  CNCmsPrmHdrSub_SubtitleGroup: Omit<CNCmsPrmHdrSub_SubtitleGroup, 'icon'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsPrmHdrTtl: Omit<CNCmsPrmHdrTtl, 'titleGroup'> & { titleGroup?: Maybe<ResolversParentTypes['CNCmsPrmHdrTtl_TitleGroup']> };
  CNCmsPrmHdrTtl_TitleGroup: Omit<CNCmsPrmHdrTtl_TitleGroup, 'icon'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsPrmTabsImg: Omit<CNCmsPrmTabsImg, 'image'> & { image?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsPrmTabsRtxt: CNCmsPrmTabsRtxt;
  CNCmsPromoBanner: Omit<CNCmsPromoBanner, 'promoBannerSections'> & { promoBannerSections?: Maybe<Array<ResolversParentTypes['CNCmsPromoBanner_PromoBannerSections']>> };
  CNCmsPromoBanner_PromoBannerSections: ResolversUnionTypes<ResolversParentTypes>['CNCmsPromoBanner_PromoBannerSections'];
  CNCmsPromoBanner_Tracking: CNCmsPromoBanner_Tracking;
  CNCmsPromoCard: Omit<CNCmsPromoCard, 'backgroundImage' | 'cardSections'> & { backgroundImage?: Maybe<ResolversParentTypes['CNCmsMedia']>, cardSections?: Maybe<Array<ResolversParentTypes['CNCmsPromoCard_CardSections']>> };
  CNCmsPromoCard_CardSections: ResolversUnionTypes<ResolversParentTypes>['CNCmsPromoCard_CardSections'];
  CNCmsPromoContent: Omit<CNCmsPromoContent, 'backgroundImage' | 'ctaGroup' | 'promoContentSections'> & { backgroundImage?: Maybe<ResolversParentTypes['CNCmsMedia']>, ctaGroup?: Maybe<Array<ResolversParentTypes['CNCmsPromoContent_CtaGroup']>>, promoContentSections?: Maybe<Array<ResolversParentTypes['CNCmsPromoContent_PromoContentSections']>> };
  CNCmsPromoContent_CtaGroup: ResolversUnionTypes<ResolversParentTypes>['CNCmsPromoContent_CtaGroup'];
  CNCmsPromoContent_PromoContentSections: ResolversUnionTypes<ResolversParentTypes>['CNCmsPromoContent_PromoContentSections'];
  CNCmsPromoFooter: Omit<CNCmsPromoFooter, 'promoFooterSections'> & { promoFooterSections?: Maybe<Array<ResolversParentTypes['CNCmsPromoFooter_PromoFooterSections']>> };
  CNCmsPromoFooter_PromoFooterSections: ResolversUnionTypes<ResolversParentTypes>['CNCmsPromoFooter_PromoFooterSections'];
  CNCmsPromoHeader: Omit<CNCmsPromoHeader, 'backgroundImage' | 'titleBlocks'> & { backgroundImage?: Maybe<ResolversParentTypes['CNCmsMedia']>, titleBlocks?: Maybe<Array<ResolversParentTypes['CNCmsPromoHeader_TitleBlocks']>> };
  CNCmsPromoHeader_TitleBlocks: ResolversUnionTypes<ResolversParentTypes>['CNCmsPromoHeader_TitleBlocks'];
  CNCmsPromoImage: Omit<CNCmsPromoImage, 'image'> & { image?: Maybe<ResolversParentTypes['CNCmsMedia']> };
  CNCmsPromoTabs: Omit<CNCmsPromoTabs, 'tabs'> & { tabs?: Maybe<Array<ResolversParentTypes['CNCmsPromoTabs_Tabs']>> };
  CNCmsPromoTabs_Tabs: Omit<CNCmsPromoTabs_Tabs, 'tabContainerSections'> & { tabContainerSections?: Maybe<Array<ResolversParentTypes['CNCmsPromoTabs_Tabs_TabContainerSections']>> };
  CNCmsPromoTabs_Tabs_TabContainerSections: ResolversUnionTypes<ResolversParentTypes>['CNCmsPromoTabs_Tabs_TabContainerSections'];
  CNCmsPromoTabs_Tabs_Tracking: CNCmsPromoTabs_Tabs_Tracking;
  CNCmsPromotionCardBlock: Omit<CNCmsPromotionCardBlock, 'image' | 'tags' | 'trackings'> & { image?: Maybe<ResolversParentTypes['CNCmsMedia']>, tags?: Maybe<Array<ResolversParentTypes['CNCmsPromotionCardBlock_Tags']>>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsPromotionCardBlock_Trackings']>> };
  CNCmsPromotionCardBlock_Ctas: CNCmsPromotionCardBlock_Ctas;
  CNCmsPromotionCardBlock_Ctas_Tracking: CNCmsPromotionCardBlock_Ctas_Tracking;
  CNCmsPromotionCardBlock_Tags: ResolversUnionTypes<ResolversParentTypes>['CNCmsPromotionCardBlock_Tags'];
  CNCmsPromotionCardBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsPromotionCardBlock_Trackings'];
  CNCmsQuery: Omit<CNCmsQuery, 'campaignTemplate' | 'jsonPage' | 'legalPage' | 'loyaltyPage' | 'marketingPage' | 'moreChoicesPage'> & { campaignTemplate?: Maybe<ResolversParentTypes['CNCmsCampTemplate']>, jsonPage?: Maybe<ResolversParentTypes['CNCmsJsonPage']>, legalPage?: Maybe<ResolversParentTypes['CNCmsLegalPage']>, loyaltyPage?: Maybe<ResolversParentTypes['CNCmsLoyaltyPage']>, marketingPage?: Maybe<ResolversParentTypes['CNCmsMarketingPage']>, moreChoicesPage?: Maybe<ResolversParentTypes['CNCmsMoreChoicesPage']> };
  CNCmsRegularTagBlock: Omit<CNCmsRegularTagBlock, 'icon' | 'trackings'> & { icon?: Maybe<ResolversParentTypes['CNCmsMedia']>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsRegularTagBlock_Trackings']>> };
  CNCmsRegularTagBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsRegularTagBlock_Trackings'];
  CNCmsTabCntTtls: CNCmsTabCntTtls;
  CNCmsVerticalCardBlock: Omit<CNCmsVerticalCardBlock, 'image' | 'tags' | 'trackings'> & { image?: Maybe<ResolversParentTypes['CNCmsMedia']>, tags?: Maybe<Array<ResolversParentTypes['CNCmsVerticalCardBlock_Tags']>>, trackings?: Maybe<Array<ResolversParentTypes['CNCmsVerticalCardBlock_Trackings']>> };
  CNCmsVerticalCardBlock_Tags: ResolversUnionTypes<ResolversParentTypes>['CNCmsVerticalCardBlock_Tags'];
  CNCmsVerticalCardBlock_Trackings: ResolversUnionTypes<ResolversParentTypes>['CNCmsVerticalCardBlock_Trackings'];
  DateTime: Scalars['DateTime']['output'];
  EmailAddress: Scalars['EmailAddress']['output'];
  JSON: Scalars['JSON']['output'];
  Query: Record<PropertyKey, never>;
}>;

export type CNCmsAuctionQualifierTagBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsAuctionQualifierTagBlock'] = ResolversParentTypes['CNCmsAuctionQualifierTagBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  entryPoints?: Resolver<Maybe<ResolversTypes['Float']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsAuctionQualifierTagBlockiconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsAuctionQualifierTagBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsAuctionQualifierTagBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsAuctionQualifierTagBlock_Trackings'] = ResolversParentTypes['CNCmsAuctionQualifierTagBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsAudioPlayerBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsAudioPlayerBlock'] = ResolversParentTypes['CNCmsAudioPlayerBlock']> = ResolversObject<{
  audio?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsAudioPlayerBlockaudioArgs>>;
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  duration?: Resolver<Maybe<ResolversTypes['Float']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  subtitle?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsAudioPlayerListBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsAudioPlayerListBlock'] = ResolversParentTypes['CNCmsAudioPlayerListBlock']> = ResolversObject<{
  audios?: Resolver<Array<ResolversTypes['CNCmsAudioPlayerListBlock_Audios']>, ParentType, ContextType>;
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  description?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsAudioPlayerListBlock_AudiosResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsAudioPlayerListBlock_Audios'] = ResolversParentTypes['CNCmsAudioPlayerListBlock_Audios']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsAudioPlayerBlock', ParentType, ContextType>;
}>;

export type CNCmsBenefitCardResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsBenefitCard'] = ResolversParentTypes['CNCmsBenefitCard']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  body?: Resolver<Maybe<ResolversTypes['CNCmsBenefitCard_Body']>, ParentType, ContextType>;
  header?: Resolver<Maybe<ResolversTypes['CNCmsBenefitCard_Header']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tag?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsBenefitCardtagArgs>>;
  tagPlacement?: Resolver<Maybe<ResolversTypes['CNCmsBenefitCard_tagPlacement']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsBenefitCard_BodyResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsBenefitCard_Body'] = ResolversParentTypes['CNCmsBenefitCard_Body']> = ResolversObject<{
  bodySections?: Resolver<Maybe<Array<ResolversTypes['CNCmsBenefitCard_Body_BodySections']>>, ParentType, ContextType>;
  collapsible?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  content?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsBenefitCard_BodycontentArgs>>;
  cta?: Resolver<Maybe<ResolversTypes['CNCmsBenefitCard_Body_Cta']>, ParentType, ContextType>;
  defaultExpanded?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
}>;

export type CNCmsBenefitCard_Body_BodySectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsBenefitCard_Body_BodySections'] = ResolversParentTypes['CNCmsBenefitCard_Body_BodySections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsBnftCrdIcon', ParentType, ContextType>;
}>;

export type CNCmsBenefitCard_Body_CtaResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsBenefitCard_Body_Cta'] = ResolversParentTypes['CNCmsBenefitCard_Body_Cta']> = ResolversObject<{
  ctaType?: Resolver<Maybe<ResolversTypes['CNCmsBenefitCard_Body_Cta_ctaType']>, ParentType, ContextType>;
  disabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsBenefitCard_Body_Cta_Tracking']>, ParentType, ContextType>;
}>;

export type CNCmsBenefitCard_Body_Cta_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsBenefitCard_Body_Cta_Tracking'] = ResolversParentTypes['CNCmsBenefitCard_Body_Cta_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsBenefitCard_HeaderResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsBenefitCard_Header'] = ResolversParentTypes['CNCmsBenefitCard_Header']> = ResolversObject<{
  eyebrow?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsBenefitCard_HeadereyebrowArgs>>;
  subtitle?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsBenefitCard_HeadersubtitleArgs>>;
  title?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsBenefitCard_HeadertitleArgs>>;
}>;

export type CNCmsBnftCrdIconResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsBnftCrdIcon'] = ResolversParentTypes['CNCmsBnftCrdIcon']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsBnftCrdIconiconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCampInfoBarCtaResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampInfoBarCta'] = ResolversParentTypes['CNCmsCampInfoBarCta']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  ctaType?: Resolver<Maybe<ResolversTypes['CNCmsCampInfoBarCta_ctaType']>, ParentType, ContextType>;
  disabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsCampInfoBarCta_Tracking']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCampInfoBarCta_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampInfoBarCta_Tracking'] = ResolversParentTypes['CNCmsCampInfoBarCta_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsCampInfoBarTextResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampInfoBarText'] = ResolversParentTypes['CNCmsCampInfoBarText']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsCampInfoBarTexttextArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCampTemplateResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampTemplate'] = ResolversParentTypes['CNCmsCampTemplate']> = ResolversObject<{
  backgroundColor?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  backgroundImage?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsCampTemplatebackgroundImageArgs>>;
  description?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  endDate?: Resolver<Maybe<ResolversTypes['DateTime']>, ParentType, ContextType>;
  id?: Resolver<ResolversTypes['Int'], ParentType, ContextType>;
  pageSections?: Resolver<Maybe<Array<ResolversTypes['CNCmsCampTemplate_PageSections']>>, ParentType, ContextType>;
  slug?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  slugLockInd?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  startDate?: Resolver<Maybe<ResolversTypes['DateTime']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsCampTemplate_Tracking']>, ParentType, ContextType>;
}>;

export type CNCmsCampTemplate_PageSectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampTemplate_PageSections'] = ResolversParentTypes['CNCmsCampTemplate_PageSections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCampaignInfoBar' | 'CNCmsFooter' | 'CNCmsHero' | 'CNCmsNavigationBanner' | 'CNCmsPromoBanner', ParentType, ContextType>;
}>;

export type CNCmsCampTemplate_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampTemplate_Tracking'] = ResolversParentTypes['CNCmsCampTemplate_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsCampaignCardBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampaignCardBlock'] = ResolversParentTypes['CNCmsCampaignCardBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  ctas?: Resolver<Maybe<Array<ResolversTypes['CNCmsCampaignCardBlock_Ctas']>>, ParentType, ContextType>;
  description?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  descriptionLayout?: Resolver<Maybe<ResolversTypes['CNCmsCampaignCardBlock_descriptionLayout']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsCampaignCardBlockiconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsCampaignCardBlockimageArgs>>;
  imageLayout?: Resolver<Maybe<ResolversTypes['CNCmsCampaignCardBlock_imageLayout']>, ParentType, ContextType>;
  subtitle?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsCampaignCardBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCampaignCardBlock_CtasResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampaignCardBlock_Ctas'] = ResolversParentTypes['CNCmsCampaignCardBlock_Ctas']> = ResolversObject<{
  ctaType?: Resolver<Maybe<ResolversTypes['CNCmsCampaignCardBlock_Ctas_ctaType']>, ParentType, ContextType>;
  disabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsCampaignCardBlock_Ctas_Tracking']>, ParentType, ContextType>;
}>;

export type CNCmsCampaignCardBlock_Ctas_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampaignCardBlock_Ctas_Tracking'] = ResolversParentTypes['CNCmsCampaignCardBlock_Ctas_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsCampaignCardBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampaignCardBlock_Trackings'] = ResolversParentTypes['CNCmsCampaignCardBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsCampaignInfoBarResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampaignInfoBar'] = ResolversParentTypes['CNCmsCampaignInfoBar']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  content?: Resolver<Maybe<Array<ResolversTypes['CNCmsCampaignInfoBar_Content']>>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  logo?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsCampaignInfoBarlogoArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCampaignInfoBar_ContentResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampaignInfoBar_Content'] = ResolversParentTypes['CNCmsCampaignInfoBar_Content']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCampInfoBarCta' | 'CNCmsCampInfoBarText', ParentType, ContextType>;
}>;

export type CNCmsCampaignPageNavigationItemBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampaignPageNavigationItemBlock'] = ResolversParentTypes['CNCmsCampaignPageNavigationItemBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  name?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  page?: Resolver<Maybe<ResolversTypes['CNCmsCampTemplate']>, ParentType, ContextType, Partial<CNCmsCampaignPageNavigationItemBlockpageArgs>>;
  targetId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsCampaignPageNavigationItemBlock_Trackings']>>, ParentType, ContextType>;
  url?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCampaignPageNavigationItemBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCampaignPageNavigationItemBlock_Trackings'] = ResolversParentTypes['CNCmsCampaignPageNavigationItemBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsCircularCardBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCircularCardBlock'] = ResolversParentTypes['CNCmsCircularCardBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsCircularCardBlockiconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsCircularCardBlockimageArgs>>;
  overline?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsCircularCardBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCircularCardBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCircularCardBlock_Trackings'] = ResolversParentTypes['CNCmsCircularCardBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsCobrandCardBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCobrandCardBlock'] = ResolversParentTypes['CNCmsCobrandCardBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  body?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  cta?: Resolver<Maybe<ResolversTypes['CNCmsCobrandCardBlock_Cta']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsCobrandCardBlockimageArgs>>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsCobrandCardBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCobrandCardBlock_CtaResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCobrandCardBlock_Cta'] = ResolversParentTypes['CNCmsCobrandCardBlock_Cta']> = ResolversObject<{
  ctaType?: Resolver<Maybe<ResolversTypes['CNCmsCobrandCardBlock_Cta_ctaType']>, ParentType, ContextType>;
  disabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsCobrandCardBlock_Cta_Tracking']>, ParentType, ContextType>;
}>;

export type CNCmsCobrandCardBlock_Cta_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCobrandCardBlock_Cta_Tracking'] = ResolversParentTypes['CNCmsCobrandCardBlock_Cta_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsCobrandCardBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCobrandCardBlock_Trackings'] = ResolversParentTypes['CNCmsCobrandCardBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsCouponCardResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCouponCard'] = ResolversParentTypes['CNCmsCouponCard']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  code?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  couponCardContent?: Resolver<Maybe<Array<ResolversTypes['CNCmsCouponCard_CouponCardContent']>>, ParentType, ContextType>;
  cta?: Resolver<Maybe<Array<ResolversTypes['CNCmsCouponCard_Cta']>>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCouponCard_CouponCardContentResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCouponCard_CouponCardContent'] = ResolversParentTypes['CNCmsCouponCard_CouponCardContent']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCpnCrdAmt' | 'CNCmsCpnCrdDesc' | 'CNCmsCpnCrdLbl', ParentType, ContextType>;
}>;

export type CNCmsCouponCard_CtaResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCouponCard_Cta'] = ResolversParentTypes['CNCmsCouponCard_Cta']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCtaGroup', ParentType, ContextType>;
}>;

export type CNCmsCpnCrdAmtResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCpnCrdAmt'] = ResolversParentTypes['CNCmsCpnCrdAmt']> = ResolversObject<{
  amount?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  currency?: Resolver<Maybe<ResolversTypes['CNCmsCpnCrdAmt_currency']>, ParentType, ContextType>;
  description?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsCpnCrdAmtdescriptionArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCpnCrdDescResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCpnCrdDesc'] = ResolversParentTypes['CNCmsCpnCrdDesc']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  description?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsCpnCrdDescdescriptionArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCpnCrdLblResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCpnCrdLbl'] = ResolversParentTypes['CNCmsCpnCrdLbl']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  label?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsCpnCrdLbllabelArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCtaResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCta'] = ResolversParentTypes['CNCmsCta']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  ctaBlocks?: Resolver<Maybe<Array<ResolversTypes['CNCmsCta_CtaBlocks']>>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCtaButtonResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCtaButton'] = ResolversParentTypes['CNCmsCtaButton']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  ctaText?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsCtaButtoniconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  url?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCtaGroupResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCtaGroup'] = ResolversParentTypes['CNCmsCtaGroup']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  ctas?: Resolver<Maybe<Array<ResolversTypes['CNCmsCtaGroup_Ctas']>>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCtaGroup_CtasResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCtaGroup_Ctas'] = ResolversParentTypes['CNCmsCtaGroup_Ctas']> = ResolversObject<{
  ctaType?: Resolver<Maybe<ResolversTypes['CNCmsCtaGroup_Ctas_ctaType']>, ParentType, ContextType>;
  disabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsCtaGroup_Ctas_Tracking']>, ParentType, ContextType>;
}>;

export type CNCmsCtaGroup_Ctas_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCtaGroup_Ctas_Tracking'] = ResolversParentTypes['CNCmsCtaGroup_Ctas_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsCtaTextResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCtaText'] = ResolversParentTypes['CNCmsCtaText']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsCtaTexttextArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsCta_CtaBlocksResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsCta_CtaBlocks'] = ResolversParentTypes['CNCmsCta_CtaBlocks']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCtaButton' | 'CNCmsCtaText', ParentType, ContextType>;
}>;

export type CNCmsDisclaimerResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsDisclaimer'] = ResolversParentTypes['CNCmsDisclaimer']> = ResolversObject<{
  anchorId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  body?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsDisclaimerbodyArgs>>;
  collapsible?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  defaultExpanded?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  display?: Resolver<Maybe<ResolversTypes['CNCmsDisclaimer_display']>, ParentType, ContextType>;
  heading?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  lastUpdated?: Resolver<Maybe<ResolversTypes['DateTime']>, ParentType, ContextType>;
  semanticRole?: Resolver<Maybe<ResolversTypes['CNCmsDisclaimer_semanticRole']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsFooterResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsFooter'] = ResolversParentTypes['CNCmsFooter']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  footerSections?: Resolver<Maybe<Array<ResolversTypes['CNCmsFooter_FooterSections']>>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsFooterBackgroundImageResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsFooterBackgroundImage'] = ResolversParentTypes['CNCmsFooterBackgroundImage']> = ResolversObject<{
  backgroundImage?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsFooterBackgroundImagebackgroundImageArgs>>;
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsFooterDisclaimerTextResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsFooterDisclaimerText'] = ResolversParentTypes['CNCmsFooterDisclaimerText']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  disclaimerText?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsFooterDisclaimerTextdisclaimerTextArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsFooterImageResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsFooterImage'] = ResolversParentTypes['CNCmsFooterImage']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsFooterImageimageArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsFooter_FooterSectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsFooter_FooterSections'] = ResolversParentTypes['CNCmsFooter_FooterSections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCtaGroup' | 'CNCmsFooterBackgroundImage' | 'CNCmsFooterDisclaimerText' | 'CNCmsFooterImage', ParentType, ContextType>;
}>;

export type CNCmsHeroResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHero'] = ResolversParentTypes['CNCmsHero']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  headline?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  images?: Resolver<Maybe<Array<ResolversTypes['CNCmsHero_Images']>>, ParentType, ContextType>;
  subHeadline?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsHero_Tracking']>, ParentType, ContextType>;
  variant?: Resolver<Maybe<ResolversTypes['CNCmsHero_variant']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsHeroBannerBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHeroBannerBlock'] = ResolversParentTypes['CNCmsHeroBannerBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  body?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  cta?: Resolver<Maybe<ResolversTypes['CNCmsHeroBannerBlock_Cta']>, ParentType, ContextType>;
  endDateTime?: Resolver<Maybe<ResolversTypes['DateTime']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsHeroBannerBlockimageArgs>>;
  tags?: Resolver<Maybe<Array<ResolversTypes['CNCmsHeroBannerBlock_Tags']>>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsHeroBannerBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsHeroBannerBlock_CtaResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHeroBannerBlock_Cta'] = ResolversParentTypes['CNCmsHeroBannerBlock_Cta']> = ResolversObject<{
  ctaType?: Resolver<Maybe<ResolversTypes['CNCmsHeroBannerBlock_Cta_ctaType']>, ParentType, ContextType>;
  disabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsHeroBannerBlock_Cta_Tracking']>, ParentType, ContextType>;
}>;

export type CNCmsHeroBannerBlock_Cta_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHeroBannerBlock_Cta_Tracking'] = ResolversParentTypes['CNCmsHeroBannerBlock_Cta_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsHeroBannerBlock_TagsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHeroBannerBlock_Tags'] = ResolversParentTypes['CNCmsHeroBannerBlock_Tags']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsAuctionQualifierTagBlock' | 'CNCmsPointsPerNightTagBlock' | 'CNCmsRegularTagBlock', ParentType, ContextType>;
}>;

export type CNCmsHeroBannerBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHeroBannerBlock_Trackings'] = ResolversParentTypes['CNCmsHeroBannerBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsHero_ImagesResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHero_Images'] = ResolversParentTypes['CNCmsHero_Images']> = ResolversObject<{
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsHero_ImagesimageArgs>>;
}>;

export type CNCmsHero_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHero_Tracking'] = ResolversParentTypes['CNCmsHero_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsHotelCardBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHotelCardBlock'] = ResolversParentTypes['CNCmsHotelCardBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  hotelCodes?: Resolver<Maybe<Array<ResolversTypes['CNCmsHotelCardBlock_HotelCodes']>>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsHotelCardBlock_HotelCodesResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHotelCardBlock_HotelCodes'] = ResolversParentTypes['CNCmsHotelCardBlock_HotelCodes']> = ResolversObject<{
  code?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsHotelCardBlock_HotelCodes_Trackings']>>, ParentType, ContextType>;
}>;

export type CNCmsHotelCardBlock_HotelCodes_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsHotelCardBlock_HotelCodes_Trackings'] = ResolversParentTypes['CNCmsHotelCardBlock_HotelCodes_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsJsonPageResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsJsonPage'] = ResolversParentTypes['CNCmsJsonPage']> = ResolversObject<{
  content?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  description?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<ResolversTypes['Int'], ParentType, ContextType>;
  slug?: Resolver<ResolversTypes['String'], ParentType, ContextType>;
  slugLockInd?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsLegalPageResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsLegalPage'] = ResolversParentTypes['CNCmsLegalPage']> = ResolversObject<{
  backgroundImage?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsLegalPagebackgroundImageArgs>>;
  content?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsLegalPagecontentArgs>>;
  description?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<ResolversTypes['Int'], ParentType, ContextType>;
  slug?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  slugLockInd?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsLoyaltyPageResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsLoyaltyPage'] = ResolversParentTypes['CNCmsLoyaltyPage']> = ResolversObject<{
  backgroundImage?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsLoyaltyPagebackgroundImageArgs>>;
  carousel?: Resolver<Maybe<ResolversTypes['CNCmsLoyaltyPage_Carousel']>, ParentType, ContextType>;
  description?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<ResolversTypes['Int'], ParentType, ContextType>;
  sections?: Resolver<Maybe<Array<ResolversTypes['CNCmsLoyaltyPage_Sections']>>, ParentType, ContextType>;
  slug?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  slugLockInd?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsLoyaltyPage_CarouselResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsLoyaltyPage_Carousel'] = ResolversParentTypes['CNCmsLoyaltyPage_Carousel']> = ResolversObject<{
  items?: Resolver<Maybe<Array<ResolversTypes['CNCmsLoyaltyPage_Carousel_Items']>>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsLoyaltyPage_Carousel_Trackings']>>, ParentType, ContextType>;
}>;

export type CNCmsLoyaltyPage_Carousel_ItemsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsLoyaltyPage_Carousel_Items'] = ResolversParentTypes['CNCmsLoyaltyPage_Carousel_Items']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsHeroBannerBlock', ParentType, ContextType>;
}>;

export type CNCmsLoyaltyPage_Carousel_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsLoyaltyPage_Carousel_Trackings'] = ResolversParentTypes['CNCmsLoyaltyPage_Carousel_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsLoyaltyPage_SectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsLoyaltyPage_Sections'] = ResolversParentTypes['CNCmsLoyaltyPage_Sections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsPageNavigationBarBlock', ParentType, ContextType>;
}>;

export type CNCmsMarketingPageResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingPage'] = ResolversParentTypes['CNCmsMarketingPage']> = ResolversObject<{
  backgroundImage?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsMarketingPagebackgroundImageArgs>>;
  bottomSheet?: Resolver<Maybe<ResolversTypes['CNCmsMarketingPage_BottomSheet']>, ParentType, ContextType>;
  description?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<ResolversTypes['Int'], ParentType, ContextType>;
  sections?: Resolver<Maybe<Array<ResolversTypes['CNCmsMarketingPage_Sections']>>, ParentType, ContextType>;
  slug?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  slugLockInd?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsMarketingPageNavigationItemBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingPageNavigationItemBlock'] = ResolversParentTypes['CNCmsMarketingPageNavigationItemBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  name?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  page?: Resolver<Maybe<ResolversTypes['CNCmsMarketingPage']>, ParentType, ContextType, Partial<CNCmsMarketingPageNavigationItemBlockpageArgs>>;
  targetId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsMarketingPageNavigationItemBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsMarketingPageNavigationItemBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingPageNavigationItemBlock_Trackings'] = ResolversParentTypes['CNCmsMarketingPageNavigationItemBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsMarketingPage_BottomSheetResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingPage_BottomSheet'] = ResolversParentTypes['CNCmsMarketingPage_BottomSheet']> = ResolversObject<{
  items?: Resolver<Maybe<Array<ResolversTypes['CNCmsMarketingPage_BottomSheet_Items']>>, ParentType, ContextType>;
  termsAndCondition?: Resolver<Maybe<ResolversTypes['CNCmsMarketingPage_BottomSheet_TermsAndCondition']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsMarketingPage_BottomSheet_Trackings']>>, ParentType, ContextType>;
}>;

export type CNCmsMarketingPage_BottomSheet_ItemsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingPage_BottomSheet_Items'] = ResolversParentTypes['CNCmsMarketingPage_BottomSheet_Items']> = ResolversObject<{
  body?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  cta?: Resolver<Maybe<ResolversTypes['CNCmsMarketingPage_BottomSheet_Items_Cta']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsMarketingPage_BottomSheet_ItemsiconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  redeemIdentifier?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsMarketingPage_BottomSheet_Items_CtaResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingPage_BottomSheet_Items_Cta'] = ResolversParentTypes['CNCmsMarketingPage_BottomSheet_Items_Cta']> = ResolversObject<{
  ctaType?: Resolver<Maybe<ResolversTypes['CNCmsMarketingPage_BottomSheet_Items_Cta_ctaType']>, ParentType, ContextType>;
  disabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking']>, ParentType, ContextType>;
}>;

export type CNCmsMarketingPage_BottomSheet_Items_Cta_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking'] = ResolversParentTypes['CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsMarketingPage_BottomSheet_TermsAndConditionResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingPage_BottomSheet_TermsAndCondition'] = ResolversParentTypes['CNCmsMarketingPage_BottomSheet_TermsAndCondition']> = ResolversObject<{
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsMarketingPage_BottomSheet_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingPage_BottomSheet_Trackings'] = ResolversParentTypes['CNCmsMarketingPage_BottomSheet_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsMarketingPage_SectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingPage_Sections'] = ResolversParentTypes['CNCmsMarketingPage_Sections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMarketingSectionBlock', ParentType, ContextType>;
}>;

export type CNCmsMarketingSectionBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingSectionBlock'] = ResolversParentTypes['CNCmsMarketingSectionBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  description?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsMarketingSectionBlockiconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  subSections?: Resolver<Maybe<Array<ResolversTypes['CNCmsMarketingSectionBlock_SubSections']>>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsMarketingSectionBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsMarketingSectionBlock_SubSectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections'] = ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections']> = ResolversObject<{
  cardList?: Resolver<Maybe<Array<ResolversTypes['CNCmsMarketingSectionBlock_SubSections_CardList']>>, ParentType, ContextType>;
  cta?: Resolver<Maybe<ResolversTypes['CNCmsMarketingSectionBlock_SubSections_Cta']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsMarketingSectionBlock_SubSections_Trackings']>>, ParentType, ContextType>;
}>;

export type CNCmsMarketingSectionBlock_SubSections_CardListResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections_CardList'] = ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections_CardList']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCampaignCardBlock' | 'CNCmsCircularCardBlock' | 'CNCmsCobrandCardBlock' | 'CNCmsHotelCardBlock' | 'CNCmsMiniCardBlock' | 'CNCmsOptionCardBlock' | 'CNCmsPromotionCardBlock' | 'CNCmsVerticalCardBlock', ParentType, ContextType>;
}>;

export type CNCmsMarketingSectionBlock_SubSections_CtaResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections_Cta'] = ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections_Cta']> = ResolversObject<{
  ctaType?: Resolver<Maybe<ResolversTypes['CNCmsMarketingSectionBlock_SubSections_Cta_ctaType']>, ParentType, ContextType>;
  disabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsMarketingSectionBlock_SubSections_Cta_Tracking']>, ParentType, ContextType>;
}>;

export type CNCmsMarketingSectionBlock_SubSections_Cta_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections_Cta_Tracking'] = ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections_Cta_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsMarketingSectionBlock_SubSections_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections_Trackings'] = ResolversParentTypes['CNCmsMarketingSectionBlock_SubSections_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsMarketingSectionBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMarketingSectionBlock_Trackings'] = ResolversParentTypes['CNCmsMarketingSectionBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsMediaResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMedia'] = ResolversParentTypes['CNCmsMedia']> = ResolversObject<{
  _objectKey?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  alt?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  filename?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  filesize?: Resolver<Maybe<ResolversTypes['Float']>, ParentType, ContextType>;
  focalX?: Resolver<Maybe<ResolversTypes['Float']>, ParentType, ContextType>;
  focalY?: Resolver<Maybe<ResolversTypes['Float']>, ParentType, ContextType>;
  height?: Resolver<Maybe<ResolversTypes['Float']>, ParentType, ContextType>;
  id?: Resolver<ResolversTypes['Int'], ParentType, ContextType>;
  mimeType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  thumbnailURL?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  url?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  width?: Resolver<Maybe<ResolversTypes['Float']>, ParentType, ContextType>;
}>;

export type CNCmsMerchandiseTrackingBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMerchandiseTrackingBlock'] = ResolversParentTypes['CNCmsMerchandiseTrackingBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  lane?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  msg?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  type?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsMiniCardBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMiniCardBlock'] = ResolversParentTypes['CNCmsMiniCardBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  body?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsMiniCardBlockiconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  style?: Resolver<Maybe<ResolversTypes['CNCmsMiniCardBlock_style']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['CNCmsMiniCardBlock_Target']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsMiniCardBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsMiniCardBlock_TargetResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMiniCardBlock_Target'] = ResolversParentTypes['CNCmsMiniCardBlock_Target']> = ResolversObject<{
  type?: Resolver<Maybe<ResolversTypes['CNCmsMiniCardBlock_Target_type']>, ParentType, ContextType>;
  value?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsMiniCardBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMiniCardBlock_Trackings'] = ResolversParentTypes['CNCmsMiniCardBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsMoreChoicesPageResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMoreChoicesPage'] = ResolversParentTypes['CNCmsMoreChoicesPage']> = ResolversObject<{
  backgroundImage?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsMoreChoicesPagebackgroundImageArgs>>;
  description?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<ResolversTypes['Int'], ParentType, ContextType>;
  sections?: Resolver<Maybe<Array<ResolversTypes['CNCmsMoreChoicesPage_Sections']>>, ParentType, ContextType>;
  slug?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  slugLockInd?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsMoreChoicesPage_SectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsMoreChoicesPage_Sections'] = ResolversParentTypes['CNCmsMoreChoicesPage_Sections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsOptionCardBlock', ParentType, ContextType>;
}>;

export type CNCmsNavItmIcnResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavItmIcn'] = ResolversParentTypes['CNCmsNavItmIcn']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsNavItmIcniconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsNavItmMainTtlResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavItmMainTtl'] = ResolversParentTypes['CNCmsNavItmMainTtl']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  mainTitle?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsNavItmMainTtlmainTitleArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsNavItmSubTtlResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavItmSubTtl'] = ResolversParentTypes['CNCmsNavItmSubTtl']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  subTitle?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsNavItmSubTtlsubTitleArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsNavItmTtlsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavItmTtls'] = ResolversParentTypes['CNCmsNavItmTtls']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  titles?: Resolver<Maybe<Array<ResolversTypes['CNCmsNavItmTtls_Titles']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsNavItmTtls_TitlesResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavItmTtls_Titles'] = ResolversParentTypes['CNCmsNavItmTtls_Titles']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsNavItmMainTtl' | 'CNCmsNavItmSubTtl', ParentType, ContextType>;
}>;

export type CNCmsNavItmUrlResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavItmUrl'] = ResolversParentTypes['CNCmsNavItmUrl']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  url?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsNavbarFtrNotesResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavbarFtrNotes'] = ResolversParentTypes['CNCmsNavbarFtrNotes']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  notes?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsNavbarFtrNotesnotesArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsNavigationBannerResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavigationBanner'] = ResolversParentTypes['CNCmsNavigationBanner']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  footer?: Resolver<Maybe<Array<ResolversTypes['CNCmsNavigationBanner_Footer']>>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  navItems?: Resolver<Maybe<Array<ResolversTypes['CNCmsNavigationBanner_NavItems']>>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsNavigationBannertitleArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsNavigationBanner_FooterResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavigationBanner_Footer'] = ResolversParentTypes['CNCmsNavigationBanner_Footer']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCta' | 'CNCmsNavbarFtrNotes', ParentType, ContextType>;
}>;

export type CNCmsNavigationBanner_NavItemsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavigationBanner_NavItems'] = ResolversParentTypes['CNCmsNavigationBanner_NavItems']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsNavigationItem', ParentType, ContextType>;
}>;

export type CNCmsNavigationItemResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavigationItem'] = ResolversParentTypes['CNCmsNavigationItem']> = ResolversObject<{
  anchorId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  navItemElements?: Resolver<Maybe<Array<ResolversTypes['CNCmsNavigationItem_NavItemElements']>>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsNavigationItem_Tracking']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsNavigationItem_NavItemElementsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavigationItem_NavItemElements'] = ResolversParentTypes['CNCmsNavigationItem_NavItemElements']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsNavItmIcn' | 'CNCmsNavItmTtls' | 'CNCmsNavItmUrl', ParentType, ContextType>;
}>;

export type CNCmsNavigationItem_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsNavigationItem_Tracking'] = ResolversParentTypes['CNCmsNavigationItem_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsOptionCardBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsOptionCardBlock'] = ResolversParentTypes['CNCmsOptionCardBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsOptionCardBlockiconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsOptionCardBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsOptionCardBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsOptionCardBlock_Trackings'] = ResolversParentTypes['CNCmsOptionCardBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsPageNavigationBarBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPageNavigationBarBlock'] = ResolversParentTypes['CNCmsPageNavigationBarBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  items?: Resolver<Maybe<Array<ResolversTypes['CNCmsPageNavigationBarBlock_Items']>>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsPageNavigationBarBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPageNavigationBarBlock_ItemsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPageNavigationBarBlock_Items'] = ResolversParentTypes['CNCmsPageNavigationBarBlock_Items']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCampaignPageNavigationItemBlock' | 'CNCmsMarketingPageNavigationItemBlock', ParentType, ContextType>;
}>;

export type CNCmsPageNavigationBarBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPageNavigationBarBlock_Trackings'] = ResolversParentTypes['CNCmsPageNavigationBarBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsPageTrackingBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPageTrackingBlock'] = ResolversParentTypes['CNCmsPageTrackingBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  pageName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPointsPerNightTagBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPointsPerNightTagBlock'] = ResolversParentTypes['CNCmsPointsPerNightTagBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsPointsPerNightTagBlockiconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  pointsPerNight?: Resolver<Maybe<ResolversTypes['Float']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsPointsPerNightTagBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPointsPerNightTagBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPointsPerNightTagBlock_Trackings'] = ResolversParentTypes['CNCmsPointsPerNightTagBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsPrmCrdCntResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPrmCrdCnt'] = ResolversParentTypes['CNCmsPrmCrdCnt']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  description?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsPrmCrdCntdescriptionArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPrmCrdImgResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPrmCrdImg'] = ResolversParentTypes['CNCmsPrmCrdImg']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsPrmCrdImgimageArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPrmHdrSubResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPrmHdrSub'] = ResolversParentTypes['CNCmsPrmHdrSub']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  subtitleGroup?: Resolver<Maybe<ResolversTypes['CNCmsPrmHdrSub_SubtitleGroup']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPrmHdrSub_SubtitleGroupResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPrmHdrSub_SubtitleGroup'] = ResolversParentTypes['CNCmsPrmHdrSub_SubtitleGroup']> = ResolversObject<{
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsPrmHdrSub_SubtitleGroupiconArgs>>;
  subtitle?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsPrmHdrTtlResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPrmHdrTtl'] = ResolversParentTypes['CNCmsPrmHdrTtl']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  titleGroup?: Resolver<Maybe<ResolversTypes['CNCmsPrmHdrTtl_TitleGroup']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPrmHdrTtl_TitleGroupResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPrmHdrTtl_TitleGroup'] = ResolversParentTypes['CNCmsPrmHdrTtl_TitleGroup']> = ResolversObject<{
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsPrmHdrTtl_TitleGroupiconArgs>>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsPrmTabsImgResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPrmTabsImg'] = ResolversParentTypes['CNCmsPrmTabsImg']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsPrmTabsImgimageArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPrmTabsRtxtResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPrmTabsRtxt'] = ResolversParentTypes['CNCmsPrmTabsRtxt']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  description?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType, Partial<CNCmsPrmTabsRtxtdescriptionArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPromoBannerResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoBanner'] = ResolversParentTypes['CNCmsPromoBanner']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  promoBannerSections?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromoBanner_PromoBannerSections']>>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsPromoBanner_Tracking']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPromoBanner_PromoBannerSectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoBanner_PromoBannerSections'] = ResolversParentTypes['CNCmsPromoBanner_PromoBannerSections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsPromoContent' | 'CNCmsPromoFooter' | 'CNCmsPromoHeader', ParentType, ContextType>;
}>;

export type CNCmsPromoBanner_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoBanner_Tracking'] = ResolversParentTypes['CNCmsPromoBanner_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsPromoCardResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoCard'] = ResolversParentTypes['CNCmsPromoCard']> = ResolversObject<{
  backgroundImage?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsPromoCardbackgroundImageArgs>>;
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  cardSections?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromoCard_CardSections']>>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  variant?: Resolver<Maybe<ResolversTypes['CNCmsPromoCard_variant']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPromoCard_CardSectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoCard_CardSections'] = ResolversParentTypes['CNCmsPromoCard_CardSections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCtaGroup' | 'CNCmsPrmCrdCnt' | 'CNCmsPrmCrdImg', ParentType, ContextType>;
}>;

export type CNCmsPromoContentResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoContent'] = ResolversParentTypes['CNCmsPromoContent']> = ResolversObject<{
  backgroundImage?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsPromoContentbackgroundImageArgs>>;
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  ctaGroup?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromoContent_CtaGroup']>>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  layoutType?: Resolver<Maybe<ResolversTypes['CNCmsPromoContent_layoutType']>, ParentType, ContextType>;
  promoContentSections?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromoContent_PromoContentSections']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPromoContent_CtaGroupResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoContent_CtaGroup'] = ResolversParentTypes['CNCmsPromoContent_CtaGroup']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCtaGroup', ParentType, ContextType>;
}>;

export type CNCmsPromoContent_PromoContentSectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoContent_PromoContentSections'] = ResolversParentTypes['CNCmsPromoContent_PromoContentSections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsAudioPlayerListBlock' | 'CNCmsBenefitCard' | 'CNCmsCouponCard' | 'CNCmsDisclaimer' | 'CNCmsPromoCard' | 'CNCmsPromoImage' | 'CNCmsPromoTabs', ParentType, ContextType>;
}>;

export type CNCmsPromoFooterResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoFooter'] = ResolversParentTypes['CNCmsPromoFooter']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  promoFooterSections?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromoFooter_PromoFooterSections']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPromoFooter_PromoFooterSectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoFooter_PromoFooterSections'] = ResolversParentTypes['CNCmsPromoFooter_PromoFooterSections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsCtaGroup' | 'CNCmsDisclaimer', ParentType, ContextType>;
}>;

export type CNCmsPromoHeaderResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoHeader'] = ResolversParentTypes['CNCmsPromoHeader']> = ResolversObject<{
  backgroundImage?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsPromoHeaderbackgroundImageArgs>>;
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  titleBlocks?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromoHeader_TitleBlocks']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPromoHeader_TitleBlocksResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoHeader_TitleBlocks'] = ResolversParentTypes['CNCmsPromoHeader_TitleBlocks']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsPrmHdrSub' | 'CNCmsPrmHdrTtl', ParentType, ContextType>;
}>;

export type CNCmsPromoImageResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoImage'] = ResolversParentTypes['CNCmsPromoImage']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsPromoImageimageArgs>>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPromoTabsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoTabs'] = ResolversParentTypes['CNCmsPromoTabs']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tabs?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromoTabs_Tabs']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPromoTabs_TabsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoTabs_Tabs'] = ResolversParentTypes['CNCmsPromoTabs_Tabs']> = ResolversObject<{
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  label?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tabContainerSections?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromoTabs_Tabs_TabContainerSections']>>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsPromoTabs_Tabs_Tracking']>, ParentType, ContextType>;
}>;

export type CNCmsPromoTabs_Tabs_TabContainerSectionsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoTabs_Tabs_TabContainerSections'] = ResolversParentTypes['CNCmsPromoTabs_Tabs_TabContainerSections']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsBenefitCard' | 'CNCmsPrmTabsImg' | 'CNCmsPrmTabsRtxt' | 'CNCmsPromoCard' | 'CNCmsTabCntTtls', ParentType, ContextType>;
}>;

export type CNCmsPromoTabs_Tabs_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromoTabs_Tabs_Tracking'] = ResolversParentTypes['CNCmsPromoTabs_Tabs_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsPromotionCardBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromotionCardBlock'] = ResolversParentTypes['CNCmsPromotionCardBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  body?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  ctas?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromotionCardBlock_Ctas']>>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsPromotionCardBlockimageArgs>>;
  loyaltyStripInd?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  loyaltyStripText?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  overline?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tags?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromotionCardBlock_Tags']>>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsPromotionCardBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsPromotionCardBlock_CtasResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromotionCardBlock_Ctas'] = ResolversParentTypes['CNCmsPromotionCardBlock_Ctas']> = ResolversObject<{
  ctaType?: Resolver<Maybe<ResolversTypes['CNCmsPromotionCardBlock_Ctas_ctaType']>, ParentType, ContextType>;
  disabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tracking?: Resolver<Maybe<ResolversTypes['CNCmsPromotionCardBlock_Ctas_Tracking']>, ParentType, ContextType>;
}>;

export type CNCmsPromotionCardBlock_Ctas_TrackingResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromotionCardBlock_Ctas_Tracking'] = ResolversParentTypes['CNCmsPromotionCardBlock_Ctas_Tracking']> = ResolversObject<{
  additionalMetadata?: Resolver<Maybe<ResolversTypes['JSON']>, ParentType, ContextType>;
  enabled?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  eventName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  scope?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackClick?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackImpression?: Resolver<Maybe<ResolversTypes['Boolean']>, ParentType, ContextType>;
  trackingId?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
}>;

export type CNCmsPromotionCardBlock_TagsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromotionCardBlock_Tags'] = ResolversParentTypes['CNCmsPromotionCardBlock_Tags']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsAuctionQualifierTagBlock' | 'CNCmsPointsPerNightTagBlock' | 'CNCmsRegularTagBlock', ParentType, ContextType>;
}>;

export type CNCmsPromotionCardBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsPromotionCardBlock_Trackings'] = ResolversParentTypes['CNCmsPromotionCardBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsQueryResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsQuery'] = ResolversParentTypes['CNCmsQuery']> = ResolversObject<{
  campaignTemplate?: Resolver<Maybe<ResolversTypes['CNCmsCampTemplate']>, ParentType, ContextType, RequireFields<CNCmsQuerycampaignTemplateArgs, 'slug'>>;
  jsonPage?: Resolver<Maybe<ResolversTypes['CNCmsJsonPage']>, ParentType, ContextType, RequireFields<CNCmsQueryjsonPageArgs, 'slug'>>;
  legalPage?: Resolver<Maybe<ResolversTypes['CNCmsLegalPage']>, ParentType, ContextType, RequireFields<CNCmsQuerylegalPageArgs, 'slug'>>;
  loyaltyPage?: Resolver<Maybe<ResolversTypes['CNCmsLoyaltyPage']>, ParentType, ContextType, RequireFields<CNCmsQueryloyaltyPageArgs, 'slug'>>;
  marketingPage?: Resolver<Maybe<ResolversTypes['CNCmsMarketingPage']>, ParentType, ContextType, RequireFields<CNCmsQuerymarketingPageArgs, 'slug'>>;
  moreChoicesPage?: Resolver<Maybe<ResolversTypes['CNCmsMoreChoicesPage']>, ParentType, ContextType, RequireFields<CNCmsQuerymoreChoicesPageArgs, 'slug'>>;
  serverTime?: Resolver<ResolversTypes['DateTime'], ParentType, ContextType>;
  version?: Resolver<ResolversTypes['String'], ParentType, ContextType>;
}>;

export type CNCmsRegularTagBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsRegularTagBlock'] = ResolversParentTypes['CNCmsRegularTagBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  icon?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsRegularTagBlockiconArgs>>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  text?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsRegularTagBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsRegularTagBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsRegularTagBlock_Trackings'] = ResolversParentTypes['CNCmsRegularTagBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export type CNCmsTabCntTtlsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsTabCntTtls'] = ResolversParentTypes['CNCmsTabCntTtls']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  subtitle?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsVerticalCardBlockResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsVerticalCardBlock'] = ResolversParentTypes['CNCmsVerticalCardBlock']> = ResolversObject<{
  blockName?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  blockType?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  id?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  image?: Resolver<Maybe<ResolversTypes['CNCmsMedia']>, ParentType, ContextType, Partial<CNCmsVerticalCardBlockimageArgs>>;
  overline?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  tags?: Resolver<Maybe<Array<ResolversTypes['CNCmsVerticalCardBlock_Tags']>>, ParentType, ContextType>;
  target?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  title?: Resolver<Maybe<ResolversTypes['String']>, ParentType, ContextType>;
  trackings?: Resolver<Maybe<Array<ResolversTypes['CNCmsVerticalCardBlock_Trackings']>>, ParentType, ContextType>;
  __isTypeOf?: IsTypeOfResolverFn<ParentType, ContextType>;
}>;

export type CNCmsVerticalCardBlock_TagsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsVerticalCardBlock_Tags'] = ResolversParentTypes['CNCmsVerticalCardBlock_Tags']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsAuctionQualifierTagBlock' | 'CNCmsPointsPerNightTagBlock' | 'CNCmsRegularTagBlock', ParentType, ContextType>;
}>;

export type CNCmsVerticalCardBlock_TrackingsResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['CNCmsVerticalCardBlock_Trackings'] = ResolversParentTypes['CNCmsVerticalCardBlock_Trackings']> = ResolversObject<{
  __resolveType: TypeResolveFn<'CNCmsMerchandiseTrackingBlock' | 'CNCmsPageTrackingBlock', ParentType, ContextType>;
}>;

export interface DateTimeScalarConfig extends GraphQLScalarTypeConfig<ResolversTypes['DateTime'], any> {
  name: 'DateTime';
}

export interface EmailAddressScalarConfig extends GraphQLScalarTypeConfig<ResolversTypes['EmailAddress'], any> {
  name: 'EmailAddress';
}

export interface JSONScalarConfig extends GraphQLScalarTypeConfig<ResolversTypes['JSON'], any> {
  name: 'JSON';
}

export type QueryResolvers<ContextType = SubgraphContext, ParentType extends ResolversParentTypes['Query'] = ResolversParentTypes['Query']> = ResolversObject<{
  cncms?: Resolver<ResolversTypes['CNCmsQuery'], ParentType, ContextType>;
}>;

export type Resolvers<ContextType = SubgraphContext> = ResolversObject<{
  CNCmsAuctionQualifierTagBlock?: CNCmsAuctionQualifierTagBlockResolvers<ContextType>;
  CNCmsAuctionQualifierTagBlock_Trackings?: CNCmsAuctionQualifierTagBlock_TrackingsResolvers<ContextType>;
  CNCmsAudioPlayerBlock?: CNCmsAudioPlayerBlockResolvers<ContextType>;
  CNCmsAudioPlayerListBlock?: CNCmsAudioPlayerListBlockResolvers<ContextType>;
  CNCmsAudioPlayerListBlock_Audios?: CNCmsAudioPlayerListBlock_AudiosResolvers<ContextType>;
  CNCmsBenefitCard?: CNCmsBenefitCardResolvers<ContextType>;
  CNCmsBenefitCard_Body?: CNCmsBenefitCard_BodyResolvers<ContextType>;
  CNCmsBenefitCard_Body_BodySections?: CNCmsBenefitCard_Body_BodySectionsResolvers<ContextType>;
  CNCmsBenefitCard_Body_Cta?: CNCmsBenefitCard_Body_CtaResolvers<ContextType>;
  CNCmsBenefitCard_Body_Cta_Tracking?: CNCmsBenefitCard_Body_Cta_TrackingResolvers<ContextType>;
  CNCmsBenefitCard_Header?: CNCmsBenefitCard_HeaderResolvers<ContextType>;
  CNCmsBnftCrdIcon?: CNCmsBnftCrdIconResolvers<ContextType>;
  CNCmsCampInfoBarCta?: CNCmsCampInfoBarCtaResolvers<ContextType>;
  CNCmsCampInfoBarCta_Tracking?: CNCmsCampInfoBarCta_TrackingResolvers<ContextType>;
  CNCmsCampInfoBarText?: CNCmsCampInfoBarTextResolvers<ContextType>;
  CNCmsCampTemplate?: CNCmsCampTemplateResolvers<ContextType>;
  CNCmsCampTemplate_PageSections?: CNCmsCampTemplate_PageSectionsResolvers<ContextType>;
  CNCmsCampTemplate_Tracking?: CNCmsCampTemplate_TrackingResolvers<ContextType>;
  CNCmsCampaignCardBlock?: CNCmsCampaignCardBlockResolvers<ContextType>;
  CNCmsCampaignCardBlock_Ctas?: CNCmsCampaignCardBlock_CtasResolvers<ContextType>;
  CNCmsCampaignCardBlock_Ctas_Tracking?: CNCmsCampaignCardBlock_Ctas_TrackingResolvers<ContextType>;
  CNCmsCampaignCardBlock_Trackings?: CNCmsCampaignCardBlock_TrackingsResolvers<ContextType>;
  CNCmsCampaignInfoBar?: CNCmsCampaignInfoBarResolvers<ContextType>;
  CNCmsCampaignInfoBar_Content?: CNCmsCampaignInfoBar_ContentResolvers<ContextType>;
  CNCmsCampaignPageNavigationItemBlock?: CNCmsCampaignPageNavigationItemBlockResolvers<ContextType>;
  CNCmsCampaignPageNavigationItemBlock_Trackings?: CNCmsCampaignPageNavigationItemBlock_TrackingsResolvers<ContextType>;
  CNCmsCircularCardBlock?: CNCmsCircularCardBlockResolvers<ContextType>;
  CNCmsCircularCardBlock_Trackings?: CNCmsCircularCardBlock_TrackingsResolvers<ContextType>;
  CNCmsCobrandCardBlock?: CNCmsCobrandCardBlockResolvers<ContextType>;
  CNCmsCobrandCardBlock_Cta?: CNCmsCobrandCardBlock_CtaResolvers<ContextType>;
  CNCmsCobrandCardBlock_Cta_Tracking?: CNCmsCobrandCardBlock_Cta_TrackingResolvers<ContextType>;
  CNCmsCobrandCardBlock_Trackings?: CNCmsCobrandCardBlock_TrackingsResolvers<ContextType>;
  CNCmsCouponCard?: CNCmsCouponCardResolvers<ContextType>;
  CNCmsCouponCard_CouponCardContent?: CNCmsCouponCard_CouponCardContentResolvers<ContextType>;
  CNCmsCouponCard_Cta?: CNCmsCouponCard_CtaResolvers<ContextType>;
  CNCmsCpnCrdAmt?: CNCmsCpnCrdAmtResolvers<ContextType>;
  CNCmsCpnCrdDesc?: CNCmsCpnCrdDescResolvers<ContextType>;
  CNCmsCpnCrdLbl?: CNCmsCpnCrdLblResolvers<ContextType>;
  CNCmsCta?: CNCmsCtaResolvers<ContextType>;
  CNCmsCtaButton?: CNCmsCtaButtonResolvers<ContextType>;
  CNCmsCtaGroup?: CNCmsCtaGroupResolvers<ContextType>;
  CNCmsCtaGroup_Ctas?: CNCmsCtaGroup_CtasResolvers<ContextType>;
  CNCmsCtaGroup_Ctas_Tracking?: CNCmsCtaGroup_Ctas_TrackingResolvers<ContextType>;
  CNCmsCtaText?: CNCmsCtaTextResolvers<ContextType>;
  CNCmsCta_CtaBlocks?: CNCmsCta_CtaBlocksResolvers<ContextType>;
  CNCmsDisclaimer?: CNCmsDisclaimerResolvers<ContextType>;
  CNCmsFooter?: CNCmsFooterResolvers<ContextType>;
  CNCmsFooterBackgroundImage?: CNCmsFooterBackgroundImageResolvers<ContextType>;
  CNCmsFooterDisclaimerText?: CNCmsFooterDisclaimerTextResolvers<ContextType>;
  CNCmsFooterImage?: CNCmsFooterImageResolvers<ContextType>;
  CNCmsFooter_FooterSections?: CNCmsFooter_FooterSectionsResolvers<ContextType>;
  CNCmsHero?: CNCmsHeroResolvers<ContextType>;
  CNCmsHeroBannerBlock?: CNCmsHeroBannerBlockResolvers<ContextType>;
  CNCmsHeroBannerBlock_Cta?: CNCmsHeroBannerBlock_CtaResolvers<ContextType>;
  CNCmsHeroBannerBlock_Cta_Tracking?: CNCmsHeroBannerBlock_Cta_TrackingResolvers<ContextType>;
  CNCmsHeroBannerBlock_Tags?: CNCmsHeroBannerBlock_TagsResolvers<ContextType>;
  CNCmsHeroBannerBlock_Trackings?: CNCmsHeroBannerBlock_TrackingsResolvers<ContextType>;
  CNCmsHero_Images?: CNCmsHero_ImagesResolvers<ContextType>;
  CNCmsHero_Tracking?: CNCmsHero_TrackingResolvers<ContextType>;
  CNCmsHotelCardBlock?: CNCmsHotelCardBlockResolvers<ContextType>;
  CNCmsHotelCardBlock_HotelCodes?: CNCmsHotelCardBlock_HotelCodesResolvers<ContextType>;
  CNCmsHotelCardBlock_HotelCodes_Trackings?: CNCmsHotelCardBlock_HotelCodes_TrackingsResolvers<ContextType>;
  CNCmsJsonPage?: CNCmsJsonPageResolvers<ContextType>;
  CNCmsLegalPage?: CNCmsLegalPageResolvers<ContextType>;
  CNCmsLoyaltyPage?: CNCmsLoyaltyPageResolvers<ContextType>;
  CNCmsLoyaltyPage_Carousel?: CNCmsLoyaltyPage_CarouselResolvers<ContextType>;
  CNCmsLoyaltyPage_Carousel_Items?: CNCmsLoyaltyPage_Carousel_ItemsResolvers<ContextType>;
  CNCmsLoyaltyPage_Carousel_Trackings?: CNCmsLoyaltyPage_Carousel_TrackingsResolvers<ContextType>;
  CNCmsLoyaltyPage_Sections?: CNCmsLoyaltyPage_SectionsResolvers<ContextType>;
  CNCmsMarketingPage?: CNCmsMarketingPageResolvers<ContextType>;
  CNCmsMarketingPageNavigationItemBlock?: CNCmsMarketingPageNavigationItemBlockResolvers<ContextType>;
  CNCmsMarketingPageNavigationItemBlock_Trackings?: CNCmsMarketingPageNavigationItemBlock_TrackingsResolvers<ContextType>;
  CNCmsMarketingPage_BottomSheet?: CNCmsMarketingPage_BottomSheetResolvers<ContextType>;
  CNCmsMarketingPage_BottomSheet_Items?: CNCmsMarketingPage_BottomSheet_ItemsResolvers<ContextType>;
  CNCmsMarketingPage_BottomSheet_Items_Cta?: CNCmsMarketingPage_BottomSheet_Items_CtaResolvers<ContextType>;
  CNCmsMarketingPage_BottomSheet_Items_Cta_Tracking?: CNCmsMarketingPage_BottomSheet_Items_Cta_TrackingResolvers<ContextType>;
  CNCmsMarketingPage_BottomSheet_TermsAndCondition?: CNCmsMarketingPage_BottomSheet_TermsAndConditionResolvers<ContextType>;
  CNCmsMarketingPage_BottomSheet_Trackings?: CNCmsMarketingPage_BottomSheet_TrackingsResolvers<ContextType>;
  CNCmsMarketingPage_Sections?: CNCmsMarketingPage_SectionsResolvers<ContextType>;
  CNCmsMarketingSectionBlock?: CNCmsMarketingSectionBlockResolvers<ContextType>;
  CNCmsMarketingSectionBlock_SubSections?: CNCmsMarketingSectionBlock_SubSectionsResolvers<ContextType>;
  CNCmsMarketingSectionBlock_SubSections_CardList?: CNCmsMarketingSectionBlock_SubSections_CardListResolvers<ContextType>;
  CNCmsMarketingSectionBlock_SubSections_Cta?: CNCmsMarketingSectionBlock_SubSections_CtaResolvers<ContextType>;
  CNCmsMarketingSectionBlock_SubSections_Cta_Tracking?: CNCmsMarketingSectionBlock_SubSections_Cta_TrackingResolvers<ContextType>;
  CNCmsMarketingSectionBlock_SubSections_Trackings?: CNCmsMarketingSectionBlock_SubSections_TrackingsResolvers<ContextType>;
  CNCmsMarketingSectionBlock_Trackings?: CNCmsMarketingSectionBlock_TrackingsResolvers<ContextType>;
  CNCmsMedia?: CNCmsMediaResolvers<ContextType>;
  CNCmsMerchandiseTrackingBlock?: CNCmsMerchandiseTrackingBlockResolvers<ContextType>;
  CNCmsMiniCardBlock?: CNCmsMiniCardBlockResolvers<ContextType>;
  CNCmsMiniCardBlock_Target?: CNCmsMiniCardBlock_TargetResolvers<ContextType>;
  CNCmsMiniCardBlock_Trackings?: CNCmsMiniCardBlock_TrackingsResolvers<ContextType>;
  CNCmsMoreChoicesPage?: CNCmsMoreChoicesPageResolvers<ContextType>;
  CNCmsMoreChoicesPage_Sections?: CNCmsMoreChoicesPage_SectionsResolvers<ContextType>;
  CNCmsNavItmIcn?: CNCmsNavItmIcnResolvers<ContextType>;
  CNCmsNavItmMainTtl?: CNCmsNavItmMainTtlResolvers<ContextType>;
  CNCmsNavItmSubTtl?: CNCmsNavItmSubTtlResolvers<ContextType>;
  CNCmsNavItmTtls?: CNCmsNavItmTtlsResolvers<ContextType>;
  CNCmsNavItmTtls_Titles?: CNCmsNavItmTtls_TitlesResolvers<ContextType>;
  CNCmsNavItmUrl?: CNCmsNavItmUrlResolvers<ContextType>;
  CNCmsNavbarFtrNotes?: CNCmsNavbarFtrNotesResolvers<ContextType>;
  CNCmsNavigationBanner?: CNCmsNavigationBannerResolvers<ContextType>;
  CNCmsNavigationBanner_Footer?: CNCmsNavigationBanner_FooterResolvers<ContextType>;
  CNCmsNavigationBanner_NavItems?: CNCmsNavigationBanner_NavItemsResolvers<ContextType>;
  CNCmsNavigationItem?: CNCmsNavigationItemResolvers<ContextType>;
  CNCmsNavigationItem_NavItemElements?: CNCmsNavigationItem_NavItemElementsResolvers<ContextType>;
  CNCmsNavigationItem_Tracking?: CNCmsNavigationItem_TrackingResolvers<ContextType>;
  CNCmsOptionCardBlock?: CNCmsOptionCardBlockResolvers<ContextType>;
  CNCmsOptionCardBlock_Trackings?: CNCmsOptionCardBlock_TrackingsResolvers<ContextType>;
  CNCmsPageNavigationBarBlock?: CNCmsPageNavigationBarBlockResolvers<ContextType>;
  CNCmsPageNavigationBarBlock_Items?: CNCmsPageNavigationBarBlock_ItemsResolvers<ContextType>;
  CNCmsPageNavigationBarBlock_Trackings?: CNCmsPageNavigationBarBlock_TrackingsResolvers<ContextType>;
  CNCmsPageTrackingBlock?: CNCmsPageTrackingBlockResolvers<ContextType>;
  CNCmsPointsPerNightTagBlock?: CNCmsPointsPerNightTagBlockResolvers<ContextType>;
  CNCmsPointsPerNightTagBlock_Trackings?: CNCmsPointsPerNightTagBlock_TrackingsResolvers<ContextType>;
  CNCmsPrmCrdCnt?: CNCmsPrmCrdCntResolvers<ContextType>;
  CNCmsPrmCrdImg?: CNCmsPrmCrdImgResolvers<ContextType>;
  CNCmsPrmHdrSub?: CNCmsPrmHdrSubResolvers<ContextType>;
  CNCmsPrmHdrSub_SubtitleGroup?: CNCmsPrmHdrSub_SubtitleGroupResolvers<ContextType>;
  CNCmsPrmHdrTtl?: CNCmsPrmHdrTtlResolvers<ContextType>;
  CNCmsPrmHdrTtl_TitleGroup?: CNCmsPrmHdrTtl_TitleGroupResolvers<ContextType>;
  CNCmsPrmTabsImg?: CNCmsPrmTabsImgResolvers<ContextType>;
  CNCmsPrmTabsRtxt?: CNCmsPrmTabsRtxtResolvers<ContextType>;
  CNCmsPromoBanner?: CNCmsPromoBannerResolvers<ContextType>;
  CNCmsPromoBanner_PromoBannerSections?: CNCmsPromoBanner_PromoBannerSectionsResolvers<ContextType>;
  CNCmsPromoBanner_Tracking?: CNCmsPromoBanner_TrackingResolvers<ContextType>;
  CNCmsPromoCard?: CNCmsPromoCardResolvers<ContextType>;
  CNCmsPromoCard_CardSections?: CNCmsPromoCard_CardSectionsResolvers<ContextType>;
  CNCmsPromoContent?: CNCmsPromoContentResolvers<ContextType>;
  CNCmsPromoContent_CtaGroup?: CNCmsPromoContent_CtaGroupResolvers<ContextType>;
  CNCmsPromoContent_PromoContentSections?: CNCmsPromoContent_PromoContentSectionsResolvers<ContextType>;
  CNCmsPromoFooter?: CNCmsPromoFooterResolvers<ContextType>;
  CNCmsPromoFooter_PromoFooterSections?: CNCmsPromoFooter_PromoFooterSectionsResolvers<ContextType>;
  CNCmsPromoHeader?: CNCmsPromoHeaderResolvers<ContextType>;
  CNCmsPromoHeader_TitleBlocks?: CNCmsPromoHeader_TitleBlocksResolvers<ContextType>;
  CNCmsPromoImage?: CNCmsPromoImageResolvers<ContextType>;
  CNCmsPromoTabs?: CNCmsPromoTabsResolvers<ContextType>;
  CNCmsPromoTabs_Tabs?: CNCmsPromoTabs_TabsResolvers<ContextType>;
  CNCmsPromoTabs_Tabs_TabContainerSections?: CNCmsPromoTabs_Tabs_TabContainerSectionsResolvers<ContextType>;
  CNCmsPromoTabs_Tabs_Tracking?: CNCmsPromoTabs_Tabs_TrackingResolvers<ContextType>;
  CNCmsPromotionCardBlock?: CNCmsPromotionCardBlockResolvers<ContextType>;
  CNCmsPromotionCardBlock_Ctas?: CNCmsPromotionCardBlock_CtasResolvers<ContextType>;
  CNCmsPromotionCardBlock_Ctas_Tracking?: CNCmsPromotionCardBlock_Ctas_TrackingResolvers<ContextType>;
  CNCmsPromotionCardBlock_Tags?: CNCmsPromotionCardBlock_TagsResolvers<ContextType>;
  CNCmsPromotionCardBlock_Trackings?: CNCmsPromotionCardBlock_TrackingsResolvers<ContextType>;
  CNCmsQuery?: CNCmsQueryResolvers<ContextType>;
  CNCmsRegularTagBlock?: CNCmsRegularTagBlockResolvers<ContextType>;
  CNCmsRegularTagBlock_Trackings?: CNCmsRegularTagBlock_TrackingsResolvers<ContextType>;
  CNCmsTabCntTtls?: CNCmsTabCntTtlsResolvers<ContextType>;
  CNCmsVerticalCardBlock?: CNCmsVerticalCardBlockResolvers<ContextType>;
  CNCmsVerticalCardBlock_Tags?: CNCmsVerticalCardBlock_TagsResolvers<ContextType>;
  CNCmsVerticalCardBlock_Trackings?: CNCmsVerticalCardBlock_TrackingsResolvers<ContextType>;
  DateTime?: GraphQLScalarType;
  EmailAddress?: GraphQLScalarType;
  JSON?: GraphQLScalarType;
  Query?: QueryResolvers<ContextType>;
}>;

