import React from 'react';

import { renderPreviewText } from '../../primitives/PreviewText';

import type {
  MemberDayCouponCardBlock,
  MemberDayCta,
  MemberDayDisclaimerBlock,
  MemberDayPromoCardBlock,
  MemberDayPromoContentBlock,
  MemberDayPromoImageBlock,
  MemberDayPromoTabsBlock,
} from '../../model/types';
import { MemberDayTrackedBlock } from '../../components/MemberDayImpressionTracker';
import { MemberDayImageView } from '../../primitives/MemberDayImage';
import { CtaButton } from '../../primitives/CtaButton';
import styles from '../../styles/member-day.module.scss';
import { CouponCard } from './CouponCard';
import { PromoCard } from './PromoCard';
import { PromoImage } from './PromoImage';
import { PromoTabs } from './PromoTabs';

type Props = {
  block: MemberDayPromoContentBlock;
};

const isCouponCard = (
  block: MemberDayPromoContentBlock['sections'][number]
): block is MemberDayCouponCardBlock => block.kind === 'coupon-card';

const isDisclaimer = (
  block: MemberDayPromoContentBlock['sections'][number]
): block is MemberDayDisclaimerBlock => block.kind === 'disclaimer';

const isPromoCard = (
  block: MemberDayPromoContentBlock['sections'][number]
): block is MemberDayPromoCardBlock =>
  block.kind === 'promo-card' || block.kind === 'benefit-card';

const isPromoImage = (
  block: MemberDayPromoContentBlock['sections'][number]
): block is MemberDayPromoImageBlock => block.kind === 'promo-image';

const isPromoTabs = (
  block: MemberDayPromoContentBlock['sections'][number]
): block is MemberDayPromoTabsBlock => block.kind === 'promo-tabs';

const isStackContent = (
  block: MemberDayPromoContentBlock['sections'][number]
): block is MemberDayPromoCardBlock | MemberDayPromoImageBlock =>
  isPromoCard(block) || isPromoImage(block);

const renderDisclaimers = (disclaimers: MemberDayDisclaimerBlock[]) =>
  disclaimers.map((disclaimer) =>
    disclaimer.heading || disclaimer.body ? (
      <MemberDayTrackedBlock block={disclaimer} key={disclaimer.id}>
        {disclaimer.heading ? (
          <p className={styles.finePrintHeading}>
            {renderPreviewText(disclaimer.heading)}
          </p>
        ) : null}
        {disclaimer.body ? (
          <p className={styles.finePrint}>
            {renderPreviewText(disclaimer.body)}
          </p>
        ) : null}
      </MemberDayTrackedBlock>
    ) : null
  );

const renderCtaGroup = (ctas: MemberDayCta[]) => (
  <div className={styles.promoContentCtas}>
    {ctas.map((cta) => (
      <CtaButton cta={cta} key={cta.id} kind="pill" />
    ))}
  </div>
);

const renderContentWithCtas = (
  content: React.ReactNode,
  ctas: MemberDayCta[] | undefined,
  hasContentSections: boolean
) => {
  if (!ctas?.length) return content;
  if (!hasContentSections) return renderCtaGroup(ctas);

  return (
    <div className={styles.promoContentStack}>
      <div className={styles.promoContentBody}>{content}</div>
      {renderCtaGroup(ctas)}
    </div>
  );
};

const renderBackgroundImage = (block: MemberDayPromoContentBlock) =>
  block.backgroundImage?.src ? (
    <div className={styles.promoContentBackgroundMedia}>
      <MemberDayImageView
        className={styles.promoContentBackgroundImage}
        image={block.backgroundImage}
      />
    </div>
  ) : null;

export const PromoContent: React.FC<Props> = ({ block }) => {
  const disclaimers = block.sections.filter(isDisclaimer);
  const backgroundImage = renderBackgroundImage(block);

  if (block.layout === 'destination-guide') {
    const tabs = block.sections.find(isPromoTabs);

    return (
      <>
        {backgroundImage}
        {tabs ? (
          <MemberDayTrackedBlock block={tabs}>
            <PromoTabs block={tabs} />
          </MemberDayTrackedBlock>
        ) : null}
      </>
    );
  }

  if (block.layout === 'feature') {
    const image = block.sections.find(isPromoImage);
    const coupon = block.sections.find(isCouponCard);
    const featureImage = image?.image ?? block.backgroundImage;

    return (
      <>
        <div className={styles.featureCard}>
          {image ? (
            <MemberDayTrackedBlock block={image}>
              <MemberDayImageView
                className={styles.featureImage}
                image={featureImage}
              />
            </MemberDayTrackedBlock>
          ) : (
            <MemberDayImageView
              className={styles.featureImage}
              image={featureImage}
            />
          )}
          {block.ctas?.length ? (
            <div className={styles.featureCtaGroup}>
              {block.ctas.map((cta) => (
                <CtaButton cta={cta} key={cta.id} kind="pill" />
              ))}
            </div>
          ) : null}
          {coupon ? (
            <MemberDayTrackedBlock block={coupon}>
              <CouponCard block={coupon} className={styles.featureCoupon} />
            </MemberDayTrackedBlock>
          ) : null}
        </div>
        {renderDisclaimers(disclaimers)}
      </>
    );
  }

  if (block.layout === 'coupon-grid') {
    const coupons = block.sections.filter(isCouponCard);

    return (
      <>
        {renderContentWithCtas(
          <>
            {backgroundImage}
            {coupons.length ? (
              <div className={styles.couponGrid}>
                {coupons.map((coupon) => (
                  <MemberDayTrackedBlock block={coupon} key={coupon.id}>
                    <CouponCard block={coupon} />
                  </MemberDayTrackedBlock>
                ))}
              </div>
            ) : null}
          </>,
          block.ctas,
          Boolean(backgroundImage || coupons.length)
        )}
        {renderDisclaimers(disclaimers)}
      </>
    );
  }

  const stackContent = block.sections.filter(isStackContent);

  return (
    <>
      {renderContentWithCtas(
        <>
          {backgroundImage}
          {stackContent.length ? (
            <div className={styles.offerStack}>
              {stackContent.map((content) =>
                content.kind === 'promo-image' ? (
                  <MemberDayTrackedBlock block={content} key={content.id}>
                    <PromoImage block={content} />
                  </MemberDayTrackedBlock>
                ) : (
                  <MemberDayTrackedBlock block={content} key={content.id}>
                    <PromoCard block={content} />
                  </MemberDayTrackedBlock>
                )
              )}
            </div>
          ) : null}
        </>,
        block.ctas,
        Boolean(backgroundImage || stackContent.length)
      )}
      {renderDisclaimers(disclaimers)}
    </>
  );
};
