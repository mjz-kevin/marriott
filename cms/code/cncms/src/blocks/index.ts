import type { Block } from 'payload'

import type { I18nLabel } from '@/utilities/resolveI18nLabel'
import { HeroBannerBlock } from './common/banners/HeroBanner'
import { CampaignCardBlock } from './common/cards/CampaignCard'
import { CircularCardBlock } from './common/cards/CircularCard'
import { CobrandCardBlock } from './common/cards/CobrandCard'
import { HotelCardBlock } from './common/cards/HotelCard'
import { MiniCardBlock } from './common/cards/MiniCard'
import { PromotionCardBlock } from './common/cards/PromotionCard'
import { VerticalCardBlock } from './common/cards/VerticalCard'
import { PageNavigationBarBlock } from './common/containers/PageNavigationBar'
import { CampaignPageNavigationItemBlock } from './common/items/CampaignPageNavigationItem'
import { MarketingPageNavigationItemBlock } from './common/items/MarketingPageNavigationItem'
import { OptionCardBlock } from './common/cards/OptionCard'
import { MarketingSectionBlock } from './common/sections/MarketingSection'
import { AuctionQualifierTagBlock } from './common/tags/AuctionQualifierTag'
import { PointsPerNightTagBlock } from './common/tags/PointsPerNightTag'
import { RegularTagBlock } from './common/tags/RegularTag'
import { AudioPlayer } from './common/AudioPlayer/config'
import { CtaGroup } from './common/CtaGroup/config'
import { Disclaimer } from './common/Disclaimer/config'
import { Footer } from './common/Footer/config'
import { Hero } from './common/Hero/config'
import { AudioPlayerList } from './campaign/AudioPlayerList/config'
import { BenefitCard } from './campaign/BenefitCard/config'
import { CampaignInfoBar } from './campaign/CampaignInfoBar/config'
import { CouponCard } from './campaign/CouponCard/config'
import { NavigationBanner } from './campaign/NavigationBanner/config'
import { NavigationItem } from './campaign/NavigationItem/config'
import { PromoBanner } from './campaign/PromoBanner/config'
import { PromoCard } from './campaign/PromoCard/config'
import { PromoContent } from './campaign/PromoContent/config'
import { PromoFooter } from './campaign/PromoFooter/config'
import { PromoHeader } from './campaign/PromoHeader/config'
import { PromoTabs } from './campaign/PromoTabs/config'

export interface BlockCategory {
  label: I18nLabel
  blocks: Block[]
}

/**
 * All shared block definitions from src/blocks/, grouped for the Component Catalog admin view.
 * Categories follow the PO's two-axis taxonomy (MLC-16): platform (App / H5) crossed with
 * granularity (单一组件 single component / 区块组件 block component).
 */
export const blockCategories: BlockCategory[] = [
  {
    label: { en: 'App Single Component', zh: 'App 单一组件' },
    blocks: [
      CampaignCardBlock,
      PromotionCardBlock,
      HotelCardBlock,
      MiniCardBlock,
      VerticalCardBlock,
      CircularCardBlock,
      CobrandCardBlock,
      OptionCardBlock,
      RegularTagBlock,
      PointsPerNightTagBlock,
      AuctionQualifierTagBlock,
      CampaignPageNavigationItemBlock,
      MarketingPageNavigationItemBlock,
    ],
  },
  {
    label: { en: 'App Block Component', zh: 'App 区块组件' },
    blocks: [HeroBannerBlock, PageNavigationBarBlock, MarketingSectionBlock],
  },
  {
    label: { en: 'H5 Single Component', zh: 'H5 单一组件' },
    blocks: [Hero, CtaGroup, Disclaimer, AudioPlayer],
  },
  {
    label: { en: 'H5 Block Component', zh: 'H5 区块组件' },
    blocks: [
      CampaignInfoBar,
      AudioPlayerList,
      NavigationBanner,
      NavigationItem,
      PromoBanner,
      PromoHeader,
      PromoContent,
      PromoCard,
      BenefitCard,
      PromoTabs,
      CouponCard,
      PromoFooter,
      Footer,
    ],
  },
]
