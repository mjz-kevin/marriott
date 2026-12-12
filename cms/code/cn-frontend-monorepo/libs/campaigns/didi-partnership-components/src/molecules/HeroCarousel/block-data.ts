import type { BlockBase, MemberTier } from '@marriott/shared-cms-renderer';

/** Payload-style media field on layout blocks */
export type CmsMediaImage = {
  readonly id?: number;
  readonly alt?: string | null;
  readonly url?: string | null;
  readonly width?: number | null;
  readonly height?: number | null;
  readonly focalX?: number | null;
  readonly focalY?: number | null;
};

export type HeroBannerAudience = {
  readonly memberTiers?: readonly MemberTier[];
  readonly loggedInOnly?: boolean;
  readonly fallback?: boolean;
};

export type HeroBannerCta = {
  readonly label?: string | null;
  readonly url?: string | null;
  readonly leftIcon?: unknown;
  readonly rightIcon?: unknown;
};

/** CMS payload for `blockType: hero-banner` (see `didi-partnership-app` `cms-page` mock). */
export type HeroBannerCarouselBlock = BlockBase & {
  readonly blockName?: string | null;
  readonly slides?: CmsMediaImage[];
  readonly audience?: HeroBannerAudience;
  readonly tag?: unknown;
  readonly trackings?: unknown;
};
