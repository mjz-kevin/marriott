import type { CmsPageRenderingContext } from '@marriott/shared-cms-renderer';
import type { CampaignInfoBarBlock } from './block-data';
import { audienceMatches } from './audience';
import BrandLogo from '../../atoms/BrandLogo/MarriottBonvoy';
import Tick from '../../atoms/BrandLogo/Tick';
import ForwardedArrow from '../../atoms/ForwardedArrow';

import styles from './Component.module.scss';
import { fetchMemberTier, tierToLabel } from '../../data';
import DidiLogo from '../../atoms/BrandLogo/Didi';
import { LinkageDrawer } from '../../molecules/LinkageDrawer/Component';
import { RefreshButton } from '../../atoms/RefreshButton';
import { getContentById } from '../../services/cms-page';
import { TrackingButton } from '../../atoms/Tracking/Component';
import { refreshMemberProfileAction } from '../../actions';

/** Props are flattened CMS fields plus `pageContext` from the block registry wrapper. */
export default async function CampaignInfoBarBlock({
  audience,
  label,
  pageContext,
  ...rest
}: CampaignInfoBarBlock & { pageContext?: CmsPageRenderingContext }) {
  if (!audienceMatches(audience, pageContext)) return null;
  const tier = await fetchMemberTier(pageContext?.session);
  const isLinked = pageContext?.session?.user?.isLinked ?? false;
  const memberTierAPIError =
    pageContext?.session?.user?.memberTierAPIError ?? false;
  const relationshipAPIError =
    pageContext?.session?.user?.relationshipAPIError ?? false;

  /** Bar background gradient — swap for another class from `Component.module.scss` (e.g. tier surfaces). */
  const barSurfaceClass = styles[`navBarSurface_${tier}`] || styles.defaultTier;

  const bodyText = label?.template?.replace(/{{tier}}/g, tierToLabel(tier));
  const ctaText = rest?.cta?.label || '立即绑定会籍直通';
  const ctaContentId = new URLSearchParams(rest?.cta?.url || '').get('id');
  const ctaContent = await getContentById(ctaContentId || '');
  return (
    <section
      className={`${styles.root} ${barSurfaceClass}`}
      data-block="campaign-info-bar"
      aria-label="Campaign message"
    >
      <div className={styles.inner}>
        <div className={styles.brand}>
          <BrandLogo width={40} height={19} />
          <span className={styles.brand__divider} aria-hidden="true" />
          <DidiLogo width={40} height={19} />
        </div>
        <div className={styles.content}>
          {!isLinked &&
          ctaContent &&
          !memberTierAPIError &&
          !relationshipAPIError ? (
            <LinkageDrawer
              section={ctaContent}
              tracking={rest?.tracking}
              label={
                <TrackingButton
                  tracking={rest?.tracking}
                  label={ctaText}
                  className={styles.bindBtn}
                >
                  <label>{ctaText}</label>
                  <ForwardedArrow />
                </TrackingButton>
              }
            ></LinkageDrawer>
          ) : memberTierAPIError || relationshipAPIError ? (
            <RefreshButton onClick={refreshMemberProfileAction} />
          ) : (
            <>
              <p className={styles.message}>{bodyText}</p>
              <Tick width={40} height={19} />
            </>
          )}
        </div>
      </div>
    </section>
  );
}
