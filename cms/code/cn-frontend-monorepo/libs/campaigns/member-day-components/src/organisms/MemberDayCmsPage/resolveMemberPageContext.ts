import type { CmsPageRenderingContext } from '@marriott/shared-cms-renderer';

/**
 * Resolve member/session fields for CMS personalization (server-only).
 * Replace with cookies/session service or BFF call when wired.
 */
export async function resolveMemberPageContext(): Promise<
  Partial<CmsPageRenderingContext>
> {
  return {
    session: undefined,
    locale: undefined,
  };
}
