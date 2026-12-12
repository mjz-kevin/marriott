import React from 'react';

import { renderPreviewText } from '../../primitives/PreviewText';

import type {
  MemberDayPromoBannerBlock,
  MemberDayPromoContentBlock,
  MemberDayPromoFooterBlock,
  MemberDayPromoHeaderBlock,
} from '../../model/types';
import { MemberDayTrackedBlock } from '../../components/MemberDayImpressionTracker';
import styles from '../../styles/member-day.module.scss';
import { PromoContent } from './PromoContent';
import { PromoFooter } from './PromoFooter';
import { PromoHeader } from './PromoHeader';

type Props = {
  block: MemberDayPromoBannerBlock;
};

const isPromoHeader = (
  block: MemberDayPromoBannerBlock['sections'][number]
): block is MemberDayPromoHeaderBlock => block.kind === 'promo-header';

const isPromoContent = (
  block: MemberDayPromoBannerBlock['sections'][number]
): block is MemberDayPromoContentBlock => block.kind === 'promo-content';

const isPromoFooter = (
  block: MemberDayPromoBannerBlock['sections'][number]
): block is MemberDayPromoFooterBlock => block.kind === 'promo-footer';

export const PromoBanner: React.FC<Props> = ({ block }) => {
  const headers = block.sections.filter(isPromoHeader);
  const contents = block.sections.filter(isPromoContent);
  const footers = block.sections.filter(isPromoFooter);
  const isDestinationGuide = contents.some(
    (content) => content.layout === 'destination-guide'
  );
  const hasContentBackgroundImage = contents.some(
    (content) => content.layout !== 'feature' && content.backgroundImage?.src
  );

  if (isDestinationGuide) {
    const heading = headers[0];

    return (
      <section
        className={styles.destinationSection}
        id={block.anchorId ?? block.id}
      >
        {heading?.title ? (
          <MemberDayTrackedBlock block={heading}>
            <h2>{renderPreviewText(heading.title)}</h2>
          </MemberDayTrackedBlock>
        ) : null}
        {contents.map((content) => (
          <MemberDayTrackedBlock block={content} key={content.id}>
            <PromoContent block={content} />
          </MemberDayTrackedBlock>
        ))}
      </section>
    );
  }

  return (
    <section
      className={`${styles.peachSection} ${
        hasContentBackgroundImage ? styles.mediaPromoSection : ''
      }`}
      id={block.anchorId ?? block.id}
    >
      {headers.map((header) => (
        <MemberDayTrackedBlock block={header} key={header.id}>
          <PromoHeader block={header} />
        </MemberDayTrackedBlock>
      ))}
      {contents.map((content) => (
        <MemberDayTrackedBlock block={content} key={content.id}>
          <PromoContent block={content} />
        </MemberDayTrackedBlock>
      ))}
      {footers.map((footer) => (
        <MemberDayTrackedBlock block={footer} key={footer.id}>
          <PromoFooter block={footer} />
        </MemberDayTrackedBlock>
      ))}
    </section>
  );
};
