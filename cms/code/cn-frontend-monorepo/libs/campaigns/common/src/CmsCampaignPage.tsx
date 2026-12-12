import {
  RenderBlocks,
  type BlockRegistry,
  type CmsPageDocument,
  type CmsPageRenderingContext,
} from '@marriott/shared-cms-renderer';

export type CmsCampaignPageProps = {
  readonly cmsPage: CmsPageDocument; // The overall CMS page content document
  readonly registry?: BlockRegistry; // Campaign block registry (as opposed to the default one)
  /**
   * When set, skips {@link resolveMemberPageContext} (e.g. app already read cookies on the edge).
   */
  readonly pageContext?: CmsPageRenderingContext;
};

/**
 * Page-level organism: loads server context (member/session) and renders the CMS layout via {@link RenderBlocks}.
 * Didi `campaign-info-bar` UI is registered in {@link didiPartnershipBlockRegistry}.
 */
export function CmsCampaignPage({
  cmsPage,
  registry,
  pageContext: pageContextProp,
}: CmsCampaignPageProps) {
  const pageContext = pageContextProp;
  const blocks = cmsPage.layout ?? [];

  return (
    <RenderBlocks
      blocks={blocks}
      registry={registry as BlockRegistry}
      pageContext={pageContext}
    />
  );
}
