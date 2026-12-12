import {
  type BlockRegistry,
  type CmsPageDocument,
  type CmsPageRenderingContext,
} from '@marriott/shared-cms-renderer';
import { CmsCampaignPage as CmsPage } from '@marriott/campaigns-common';
import { memberDayBlockRegistry } from '../../member-day-block-registry';
import { resolveMemberPageContext } from './resolveMemberPageContext';

export type MemberDayCmsPageProps = {
  readonly cmsPage: CmsPageDocument;
  readonly registry?: BlockRegistry;
  readonly pageContext?: CmsPageRenderingContext;
};

export async function MemberDayCmsPage({
  cmsPage,
  registry = memberDayBlockRegistry,
  pageContext: pageContextProp,
}: MemberDayCmsPageProps) {
  const pageContext = pageContextProp ?? (await resolveMemberPageContext());

  return (
    <section data-organism="member-day-cms-page">
      <CmsPage
        cmsPage={cmsPage}
        registry={registry as BlockRegistry}
        pageContext={pageContext as CmsPageRenderingContext}
      />
    </section>
  );
}
