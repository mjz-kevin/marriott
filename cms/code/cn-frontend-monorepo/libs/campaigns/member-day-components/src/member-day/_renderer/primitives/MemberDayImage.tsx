import React from 'react';

import type { MemberDayImage } from '../model/types';
import styles from '../styles/member-day.module.scss';

type Props = {
  className?: string;
  image?: MemberDayImage | null;
};

export const MemberDayImageView: React.FC<Props> = ({ className, image }) => {
  if (!image?.src) {
    return (
      <span
        aria-hidden="true"
        className={`${styles.imagePlaceholder} ${className ?? ''}`}
      />
    );
  }

  return <img alt={image.alt ?? ''} className={className} src={image.src} />;
};
