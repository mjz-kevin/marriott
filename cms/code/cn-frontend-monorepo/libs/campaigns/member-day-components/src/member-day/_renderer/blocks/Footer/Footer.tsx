import React from 'react';

import type { MemberDayFooterBlock } from '../../model/types';
import { MemberDayImageView } from '../../primitives/MemberDayImage';
import styles from '../../styles/member-day.module.scss';

type Props = {
  block: MemberDayFooterBlock;
};

export const Footer: React.FC<Props> = ({ block }) => (
  <footer className={styles.footer}>
    <MemberDayImageView className={styles.footerMark} image={block.mark} />
    <MemberDayImageView className={styles.footerLogo} image={block.logo} />
  </footer>
);
