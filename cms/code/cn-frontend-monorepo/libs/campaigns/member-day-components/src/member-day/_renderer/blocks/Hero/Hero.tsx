import React from 'react';

import { renderPreviewText } from '../../primitives/PreviewText';

import type { MemberDayHeroBlock } from '../../model/types';
import { MemberDayImageView } from '../../primitives/MemberDayImage';
import styles from '../../styles/member-day.module.scss';

type Props = {
  block: MemberDayHeroBlock;
};

export const Hero: React.FC<Props> = ({ block }) => (
  <section className={styles.hero}>
    <MemberDayImageView
      className={styles.heroImage}
      image={block.backgroundImage}
    />
    <div className={styles.heroShade} />
    <div className={styles.heroContent}>
      <MemberDayImageView className={styles.heroLogo} image={block.logo} />
      {block.headline ? (
        <h1 className={styles.heroHeadline}>
          {renderPreviewText(block.headline)}
        </h1>
      ) : null}
      {block.dateLabel ? (
        <p className={styles.heroDate}>{renderPreviewText(block.dateLabel)}</p>
      ) : null}
      {block.subtitle ? (
        <p className={styles.heroSubtitle}>
          {renderPreviewText(block.subtitle)}
        </p>
      ) : null}
    </div>
  </section>
);
