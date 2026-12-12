import type { NavigationItemBlock } from './block-data';
import { TrackingEvent } from '../../types';

export function navigationTargetUrl(
  url: string | null | undefined
): string | null {
  const trimmed = url?.trim();
  if (!trimmed) return null;
  return trimmed;
}

export const parseBannerBlackItemAnchor = (item: NavigationItemBlock) => {
  const label = item.label?.trim();
  if (!label) return null;
  const href = navigationTargetUrl(item.url);
  const anchorUrl = href?.startsWith('anchor:')
    ? href?.slice('anchor:'.length)
    : href;
  return {
    label,
    href,
    anchorUrl,
  };
};

export type NavigationBannerItem = NavigationItemBlock & {
  tracking?: TrackingEvent;
};

export enum NavAnchorName {
  MembershipMapping = 'anchor:membership-mapping',
  EarnWithRide = 'anchor:earn-with-ride',
  ClaimBenefits = 'anchor:didi-benefits',
  PromotionProgress = 'anchor:promotion-progress',
}
