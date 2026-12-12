import type { CmsPageRenderingContext } from '@marriott/shared-cms-renderer';

/**
 * Resolve member/session fields for CMS personalization (server-only).
 * Replace with cookies/session service or BFF call (e.g. `next/headers` in the app) when wired.
 */
export async function resolveMemberPageContext(): Promise<
  Partial<CmsPageRenderingContext>
> {
  // TODO request member info from partnership BFF
  return {
    session: undefined,
    locale: undefined,
  };
}
