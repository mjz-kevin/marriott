import type { ComponentType } from 'react';
import {
  defaultBlockRegistry,
  type BlockBase,
  type BlockRegistry,
  type BlockRendererProps,
} from '@marriott/shared-cms-renderer';
import CampaignInfoBarBlock from './organisms/CampaignInfoBar/Component';
import HeroCarouselBlock from './molecules/HeroCarousel/Component';
import PromoBannerBlock from './molecules/PromoBanner/Component';
import NavigationBannerBlock from './molecules/NavigationBanner/Component';
import { PromoProgressBanner } from './molecules/PromoProgressBanner/Component';
import PageFooter from './molecules/Footer/Component';

function wrapBlock<T extends BlockBase>(
  // eslint-disable-next-line @typescript-eslint/no-explicit-any -- heterogeneous CMS block components
  Comp: ComponentType<any>
): ComponentType<BlockRendererProps<T>> {
  return function BlockRenderer({ block, pageContext }: BlockRendererProps<T>) {
    return (
      <Comp {...(block as Record<string, unknown>)} pageContext={pageContext} />
    );
  };
}

/** Shared renderer blocks plus Didi-owned `campaign-info-bar` implementation. */
export const didiPartnershipBlockRegistry: BlockRegistry = {
  ...defaultBlockRegistry,
  'hero-carousel': wrapBlock(HeroCarouselBlock),
  'campaign-info-bar': wrapBlock(CampaignInfoBarBlock),
  'promo-banner': wrapBlock(PromoBannerBlock),
  'navigation-banner': wrapBlock(NavigationBannerBlock),
  'promotion-progress-banner': wrapBlock(PromoProgressBanner),
  'page-footer': wrapBlock(PageFooter),
};
