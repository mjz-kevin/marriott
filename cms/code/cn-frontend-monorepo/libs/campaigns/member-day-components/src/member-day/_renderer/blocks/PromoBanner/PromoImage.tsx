import React from 'react';

import type { MemberDayPromoImageBlock } from '../../model/types';
import { MemberDayImageView } from '../../primitives/MemberDayImage';
import styles from '../../styles/member-day.module.scss';

type Props = {
  block: MemberDayPromoImageBlock;
};

export const PromoImage: React.FC<Props> = ({ block }) => (
  <div className={styles.promoImageFrame}>
    <MemberDayImageView className={styles.promoImage} image={block.image} />
  </div>
);
