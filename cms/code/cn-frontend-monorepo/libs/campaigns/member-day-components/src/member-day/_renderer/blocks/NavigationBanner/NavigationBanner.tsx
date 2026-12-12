'use client';

import React from 'react';

import { renderPreviewText } from '../../primitives/PreviewText';

import type { MemberDayNavigationBannerBlock } from '../../model/types';
import { useMemberDayAppChannel } from '../../hooks/useMemberDayAppChannel';
import { MemberDayLink } from '../../primitives/MemberDayLink';
import { MemberDayImageView } from '../../primitives/MemberDayImage';
import styles from '../../styles/member-day.module.scss';

type Props = {
  block: MemberDayNavigationBannerBlock;
};

export const NavigationBanner: React.FC<Props> = ({ block }) => {
  const isAppChannel = useMemberDayAppChannel();

  if (!block.items.length) return null;

  return (
    <nav
      aria-label={block.title ?? 'Member Day sections'}
      className={styles.navigationBanner}
    >
      {block.items.map((item) => (
        <MemberDayLink
          className={
            isAppChannel
              ? `${styles.navigationBannerItem} ${styles.navigationBannerItemInactive}`
              : styles.navigationBannerItem
          }
          disabled={isAppChannel}
          href={item.target ?? '#'}
          key={item.id}
          tracking={item.tracking}
        >
          <MemberDayImageView
            className={styles.navigationBannerIcon}
            image={item.icon}
          />
          <span>{item.label ? renderPreviewText(item.label) : null}</span>
        </MemberDayLink>
      ))}
    </nav>
  );
};
