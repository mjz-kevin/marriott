import { NavigationBannerBlock, NavigationItemBlock } from './block-data';

import { CmsPageRenderingContext } from '@marriott/shared-cms-renderer';
import { DidiRelationship } from '../../utils';
import { NavAnchorName } from './utils';
import { NavBannerBlock } from './NavBannerBlock';
import { PopupContentBlock } from '../PopupContent/block-data';
import { getContentById } from '../../services';
import { getMemberPromotions } from '../../actions';

const getPopupContents = async (items: NavigationItemBlock[]) => {
  const popupContent: PopupContentBlock[] = [];
  for (const item of items) {
    const url = new URLSearchParams(item.url || '');
    const id = url.get('id');
    if (!id) {
      continue;
    }
    const content = await getContentById(id);
    if (!content) {
      continue;
    }
    const has = popupContent.some((item) => item.id === id);
    if (has) {
      continue;
    }
    popupContent.push({
      ...content,
    });
  }
  return popupContent;
};
export default async (
  props: NavigationBannerBlock & { pageContext?: CmsPageRenderingContext }
) => {
  const { navigationLinks, layout = [], pageContext } = props;
  const user = pageContext?.session?.user;
  if (!user) {
    return null;
  }
  const isLinked = user?.isLinked ?? false;
  const relationCondition = user?.isLinked
    ? DidiRelationship.Linked
    : DidiRelationship.Unlinked;
  const title = layout.find(
    (item) =>
      item.blockType === 'navigation-header' &&
      item.condition === relationCondition
  );
  const promoProgress = await getMemberPromotions();
  const hasChallenge = promoProgress?.data && !promoProgress?.error;
  const navLinks = navigationLinks?.filter((item) => item.label?.trim()) ?? [];
  const links = navLinks
    .filter((item) => {
      if (isLinked) {
        return item.url?.trim() !== NavAnchorName.MembershipMapping;
      }
      return true;
    })
    .filter((item) => {
      // must be linked and has challenge user
      if (!isLinked || !hasChallenge) {
        return item.url?.trim() !== NavAnchorName.PromotionProgress;
      }
      return true;
    });
  const ctaTexts = layout.filter((item) => item.blockType === 'cta-text');
  const popupContents = await getPopupContents(ctaTexts);
  return (
    <NavBannerBlock
      title={title}
      links={links}
      ctaTexts={ctaTexts}
      blockName={props.blockName as string}
      popupContents={popupContents}
    />
  );
};
