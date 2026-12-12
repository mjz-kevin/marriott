import type { BlockBase } from '@marriott/shared-cms-renderer';
import type { CampaignInfoBarAudience } from '../../organisms/CampaignInfoBar/block-data';
import { DidiRelationship } from '../../utils';
import { TrackingEvent } from '../../types';

export type HotelPromoImage = {
  readonly id?: number;
  readonly alt?: string;
  readonly url?: string;
  readonly thumbnailURL?: string | null;
  readonly filename?: string;
  readonly mimeType?: string;
  readonly filesize?: number;
  readonly width?: number;
  readonly height?: number;
  readonly focalX?: number;
  readonly focalY?: number;
};

export type PromoImage = HotelPromoImage;

/** Section rows under `promo-banner.layout` (`promo-header`, `promo-content`, `cta`, …). */
export type PromoBannerSection = {
  readonly id?: string;
  readonly blockType?: string;
  readonly blockName?: string | null;
  readonly layout?: readonly unknown[];
  readonly layoutType?: string | null;
  readonly title?: string;
  readonly description?: unknown;
  readonly backgroundImage?: unknown;
  readonly image?: unknown;
  readonly cta?: unknown;
  readonly slides?: HotelPromoImage[];
  readonly autoPlay?: boolean;
  readonly condition?: DidiRelationship;
};

/** CMS payload for `blockType: promo-banner` (nested promo header / content / CTA). */
export type PromoBannerBlock = BlockBase & {
  readonly blockName?: string | null;
  readonly anchor?: string | null;
  readonly readonly?: string | null;
  readonly layout?: readonly PromoBannerSection[];
  readonly audience?: CampaignInfoBarAudience;
  readonly condition?: DidiRelationship;
  readonly refreshBtnCondition?: string;
  readonly tracking?: TrackingEvent;
  cta?: { label: string; url: string };
};
