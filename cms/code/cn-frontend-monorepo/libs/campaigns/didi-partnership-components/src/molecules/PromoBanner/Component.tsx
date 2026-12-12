import type { CmsPageRenderingContext } from '@marriott/shared-cms-renderer';
import { DidiRelationship } from '../../utils';
import type { PromoBannerBlock, PromoBannerSection } from './block-data';
import styles from './Component.module.scss';
import { Divider } from '../../atoms/Divider/Component';
import { PromoContentBody } from './PromoContentBody';
import { PromoFooter } from './PromoFooter';
import { ScrollElement } from '../../atoms/Scroller';
import { parseFooterCta } from '../../services';
import { RefreshButtonWrapper } from './RefreshButtonWrapper';
import { UNLINK_DIVIDER_PROMO_BANNER } from '../../constants';
import { PromoHeader } from './PromoHeader';
import { PromoText } from './PromoText';

function firstSection(
  sections: readonly PromoBannerSection[] | undefined,
  blockType: string
) {
  return sections?.find((s) => s.blockType === blockType);
}

/** Renders CMS `promo-banner` (header, carousel/stack content, footer CTA). */
export default async function PromoBannerBlock({
  layout,
  blockName,
  condition,
  anchor,
  refreshBtnCondition,
  pageContext,
}: PromoBannerBlock & { pageContext: CmsPageRenderingContext }) {
  const session = pageContext?.session;
  const linkedState = session?.user?.isLinked
    ? DidiRelationship.Linked
    : DidiRelationship.Unlinked;
  if (condition && condition !== linkedState) return null;
  const sections = layout ?? [];
  const header = firstSection(sections, 'promo-header');
  const content = firstSection(sections, 'promo-content');
  const ctaSection = firstSection(sections, 'cta');
  const textSection = firstSection(sections, 'promo-text');
  const { ctaText, ctaButton } = await parseFooterCta(ctaSection);
  const hasContent = Boolean(content?.layout?.length);
  const hasFooter = Boolean(ctaText || ctaButton);

  if (!header && !hasContent && !hasFooter) {
    return null;
  }
  return (
    <>
      <ScrollElement name={anchor || ''}>
        <Divider />
        <section
          className={styles.banner}
          data-block="promo-banner"
          aria-label={blockName ?? 'Promotion'}
        >
          {header && <PromoHeader block={header} />}
          {content && hasContent ? (
            <PromoContentBody section={content} />
          ) : null}
          {textSection && (
            <div className={styles.text}>
              <PromoText block={textSection} />
            </div>
          )}
          {hasFooter && <PromoFooter ctaText={ctaText} ctaButton={ctaButton} />}
          {!!refreshBtnCondition && (
            <RefreshButtonWrapper condition={refreshBtnCondition} />
          )}
        </section>
        {linkedState === DidiRelationship.Unlinked &&
        blockName === UNLINK_DIVIDER_PROMO_BANNER ? (
          <Divider />
        ) : null}
      </ScrollElement>
    </>
  );
}
