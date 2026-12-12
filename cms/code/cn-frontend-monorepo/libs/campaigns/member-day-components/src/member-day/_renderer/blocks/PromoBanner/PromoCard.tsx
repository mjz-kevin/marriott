import React from 'react';

import { renderPreviewText } from '../../primitives/PreviewText';

import type { MemberDayPromoCardBlock } from '../../model/types';
import { MemberDayImageView } from '../../primitives/MemberDayImage';
import { CtaButton } from '../../primitives/CtaButton';
import { MemberDayLink } from '../../primitives/MemberDayLink';
import styles from '../../styles/member-day.module.scss';

import type { MemberDayTracking } from '../../model/types';

type Props = {
  block: MemberDayPromoCardBlock;
  contentLink?: {
    href?: string | null;
    tracking?: MemberDayTracking | null;
  };
  presentation?: 'destination' | 'offer';
};

export const PromoCard: React.FC<Props> = ({
  block,
  contentLink,
  presentation = 'offer',
}) => {
  if (presentation === 'destination') {
    const cardContent = (
      <>
        <MemberDayImageView
          className={styles.destinationImage}
          image={block.image}
        />
        {block.title ? <h3>{renderPreviewText(block.title)}</h3> : null}
        {block.description ? (
          <p>{renderPreviewText(block.description)}</p>
        ) : null}
      </>
    );

    return (
      <article className={styles.destinationCard}>
        {contentLink?.href ? (
          <MemberDayLink
            className={styles.destinationCardLink}
            href={contentLink.href}
            tracking={contentLink.tracking}
          >
            {cardContent}
          </MemberDayLink>
        ) : (
          cardContent
        )}
        {block.ctas?.[0] ? (
          <CtaButton cta={block.ctas[0]} kind="destination" />
        ) : null}
      </article>
    );
  }

  return (
    <article className={styles.offerCard}>
      <div className={styles.offerMediaWrap}>
        <MemberDayImageView className={styles.offerMedia} image={block.image} />
        {block.limitLabel ? (
          <span className={styles.limitBadge}>
            {renderPreviewText(block.limitLabel)}
          </span>
        ) : null}
      </div>
      <div className={styles.offerContent}>
        {block.title ? <h3>{renderPreviewText(block.title)}</h3> : null}
        {block.subtitle ? (
          <p className={styles.offerSubtitle}>
            {renderPreviewText(block.subtitle)}
          </p>
        ) : null}
        {block.ctas?.length ? (
          <div className={styles.buttonRow}>
            {block.ctas.map((cta) => (
              <CtaButton cta={cta} key={cta.id} />
            ))}
          </div>
        ) : null}
        {block.description ? (
          <p className={styles.finePrint}>
            {renderPreviewText(block.description)}
          </p>
        ) : null}
      </div>
    </article>
  );
};
