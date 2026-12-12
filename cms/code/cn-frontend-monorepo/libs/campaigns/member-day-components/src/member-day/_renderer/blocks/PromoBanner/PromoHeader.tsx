import React from 'react';

import { renderPreviewText } from '../../primitives/PreviewText';

import type { MemberDayPromoHeaderBlock } from '../../model/types';
import { MemberDayImageView } from '../../primitives/MemberDayImage';
import styles from '../../styles/member-day.module.scss';

type Props = {
  block: MemberDayPromoHeaderBlock;
};

export const PromoHeader: React.FC<Props> = ({ block }) => (
  <div className={styles.sectionHeading}>
    <MemberDayImageView className={styles.sectionIcon} image={block.icon} />
    <div>
      {block.title ? <h2>{renderPreviewText(block.title)}</h2> : null}
      {block.subtitle ? <p>{renderPreviewText(block.subtitle)}</p> : null}
    </div>
  </div>
);
