import type { CampaignInfoBarAudience } from './block-data';
import type { CmsPageRenderingContext } from '@marriott/shared-cms-renderer';

/**
 * Whether this bar should render for the current server-resolved member context.
 * Semantics align with typical Payload audience fields: `loggedInOnly`, optional `memberTiers`, and `fallback` for guest CTAs.
 */
export function audienceMatches(
  audience: CampaignInfoBarAudience | undefined,
  pageContext: CmsPageRenderingContext | undefined
): boolean {
  if (!audience) return true;

  const isLoggedIn = Boolean(pageContext?.session);
  const tier = pageContext?.session?.user?.tier;

  if (audience.loggedInOnly && !isLoggedIn) return false;

  if (audience.fallback && isLoggedIn) return false;

  const tiers = audience.memberTiers;
  if (tiers?.length) {
    if (!tier || !(tiers as readonly string[]).includes(tier)) return false;
  }

  return true;
}
