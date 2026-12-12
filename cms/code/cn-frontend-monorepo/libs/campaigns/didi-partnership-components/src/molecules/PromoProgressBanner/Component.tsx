import type { PromoProgressBlock, PromoProgressSection } from './block-data';
import { findBlock, isEmpty, richTextToHtml } from '../../utils';

import { AppendTrackingData } from '../../atoms/Tracking/Component';
import type { CmsPageRenderingContext } from '@marriott/shared-cms-renderer';
import { Divider } from '../../atoms/Divider/Component';
import { MemberPromotionData } from '../../services/api.interfaces';
import { Progress } from '../../atoms/Progress';
import { PromoFooter } from '../PromoBanner/PromoFooter';
import { PromoProgressErrorHandler } from './ErrorHandler';
import { PromoStatus } from '../../constants';
import { ScrollElement } from '../../atoms/Scroller';
import { StarIcon } from '../../atoms/Icons/Star';
import { TwinkleIcon } from '../../atoms/Icons/Twinkle';
import dayjs from 'dayjs';
import { getMemberPromotions } from '../../actions';
import { parseFooterCta } from '../../services';
import styles from './Component.module.scss';

export async function PromoProgressBanner({
  layout,
  anchor,
  pageContext,
}: PromoProgressBlock & { pageContext?: CmsPageRenderingContext }) {
  const session = pageContext?.session;
  if (!session?.user?.isLinked) {
    return null;
  }
  const promotions = await getMemberPromotions();
  if (promotions.error?.message) {
    return <PromoProgressErrorHandler error={promotions.error} />;
  }
  const challengeData = promotions?.data as MemberPromotionData;
  if (isEmpty(challengeData)) {
    return (
      <AppendTrackingData
        data={[
          {
            action: 'aplus.appendMetaInfo',
            payload: ['globalproperty', { promotion_name: '无' }],
          },
        ]}
      />
    );
  }
  const sections: PromoProgressSection[] = layout ?? [];
  const header = findBlock<PromoProgressSection>(sections, 'header');
  const ctaSection = findBlock<PromoProgressSection>(sections, 'cta');
  const description = richTextToHtml(header?.description || {});
  const { ctaText, ctaButton } = await parseFooterCta(ctaSection);
  const hasFooter = ctaText || ctaButton;
  return (
    <ScrollElement name={anchor || ''}>
      <Divider />
      <section className={styles.progressBanner}>
        <div className={styles.title}>{header?.title}</div>
        <div className={styles.description}>{description || ''}</div>
        <div className={styles.progressWrapper}>
          <Progress
            label={`${challengeData.goalBalance}晚`}
            current={challengeData.goalBalance}
            total={challengeData.maxGoal}
          />
          <div className={styles.progressRemain}>
            {challengeData.maxGoal}
            {challengeData.promoName ? `晚升至${challengeData.promoName}` : ''}
          </div>
        </div>
        <div className={styles.endDate}>
          {challengeData.promoStatus === PromoStatus.Ended ? (
            <>
              <StarIcon />
              <span>挑战已结束：</span>
              {challengeData.endDate && (
                <span>{dayjs(challengeData.endDate).format('YYYY-MM-DD')}</span>
              )}
            </>
          ) : challengeData.promoStatus === PromoStatus.Complete ? (
            <>
              <TwinkleIcon />
              <span>已成功完成{challengeData.promoName || ''}挑战</span>
            </>
          ) : (
            challengeData.endDate && (
              <>
                <StarIcon />
                <span>挑战结束时间：</span>
                <span>{dayjs(challengeData.endDate).format('YYYY-MM-DD')}</span>
              </>
            )
          )}
        </div>

        {hasFooter ? (
          <PromoFooter ctaText={ctaText} ctaButton={ctaButton} />
        ) : null}
      </section>
      <AppendTrackingData
        data={[
          {
            action: 'aplus.appendMetaInfo',
            payload: ['globalproperty', { promotion_name: '住享升阶' }],
          },
        ]}
      />
    </ScrollElement>
  );
}
