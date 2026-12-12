import type { BlockBase, MemberTier } from '@marriott/shared-cms-renderer';

import { TrackingEvent } from '../../types';

export type CampaignInfoBarAudience = {
  readonly memberTiers?: readonly MemberTier[];
  readonly loggedInOnly?: boolean;
  /** When true, shown for guests (not logged in). Mutually exclusive with member-only bars in typical layouts. */
  readonly fallback?: boolean;
};

export type CampaignInfoBarCta = {
  readonly label?: string | null;
  readonly url?: string | null;
};
export type TemplatedLabel = {
  readonly id?: string;
  readonly template?: string | null;
  readonly blockName?: string | null;
  readonly allowedTokens?: readonly string[];
  readonly fallbacks?: readonly TemplatedLabelFallback[];
};
export type TemplatedLabelFallback = {
  readonly id?: string;
  readonly token?: string | null;
  readonly value?: unknown;
};
/** CMS payload for `blockType: campaign-info-bar` (generic content model; Didi-specific UI lives in this component). */
export type CampaignInfoBarBlock = BlockBase & {
  readonly messageType?: 'text' | 'cta' | string;
  readonly text?: unknown;
  readonly cta?: CampaignInfoBarCta;
  readonly audience?: CampaignInfoBarAudience;
  readonly logo?: string | null;
  readonly label?: TemplatedLabel;
  readonly tracking?: TrackingEvent;
};
