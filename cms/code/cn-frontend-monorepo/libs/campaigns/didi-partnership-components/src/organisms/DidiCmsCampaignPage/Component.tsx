import {
  RenderBlocks,
  type BlockRegistry,
  type CmsPageDocument,
  type CmsPageRenderingContext,
} from '@marriott/shared-cms-renderer';
import { CmsCampaignPage } from '@marriott/campaigns-common';
import { didiPartnershipBlockRegistry } from '../../didi-block-registry';
import { resolveMemberPageContext } from './resolveMemberPageContext';

export type CmsCampaignPageProps = {
  readonly cmsPage: CmsPageDocument; // The overall CMS page content document
  readonly registry?: BlockRegistry; // Didi campaign block registry (as opposed to the default one)
  /**
   * When set, skips {@link resolveMemberPageContext} (e.g. app already read cookies on the edge).
   */
  readonly pageContext?: CmsPageRenderingContext;
};

/**
 * Page-level organism: loads server context (member/session) and renders the CMS layout via {@link RenderBlocks}.
 * Didi `campaign-info-bar` UI is registered in {@link didiPartnershipBlockRegistry}.
 */
export async function DidiCmsCampaignPage({
  cmsPage,
  registry = didiPartnershipBlockRegistry,
  pageContext: pageContextProp,
}: CmsCampaignPageProps) {
  const pageContext = pageContextProp ?? (await resolveMemberPageContext());

  return (
    <section data-organism="cms-campaign-page">
      {/* <RenderBlocks blocks={blocks} registry={registry} pageContext={pageContext} /> */}
      <CmsCampaignPage
        cmsPage={cmsPage}
        registry={registry as BlockRegistry}
        pageContext={pageContext as CmsPageRenderingContext}
      />
    </section>
  );
}
