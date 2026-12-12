import type { BlockBase, MemberTier } from '@marriott/shared-cms-renderer';

export type PromoProgressAudience = {
  readonly memberTiers?: readonly MemberTier[];
  readonly loggedInOnly?: boolean;
  readonly fallback?: boolean;
};

export type PromoProgressItem = {
  readonly id: string;
  readonly maxGoal: string;
  readonly offer: string;
  readonly goalbalance?: string | null;
  readonly endDate?: string;
};

export type PromoProgressSection = {
  readonly id?: string;
  readonly blockType: string;
  readonly blockName?: string | null;
  readonly layout?: readonly unknown[];
  readonly layoutType?: string | null;
  readonly title?: string;
  readonly description?: any;
  readonly backgroundImage?: unknown;
  readonly image?: unknown;
  readonly cta?: any;
};

export type PromoProgressBlock = BlockBase & {
  readonly blockName: string;
  readonly layout: PromoProgressSection[];
  readonly anchor?: string;

  readonly title?: string;
  readonly audience?: PromoProgressAudience;
};
