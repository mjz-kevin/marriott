'use client';

import { Link } from 'react-scroll';
import type { NavigationItemBlock } from './block-data';
import { TrackingEvent } from '../../types';
import clsx from 'clsx';
import { parseBannerBlackItemAnchor } from './utils';
import { pushTrackingBlock } from '../../atoms/Tracking/Component';
import styles from './Component.module.scss';
import { useCallback } from 'react';

export const StickyNavBannerItemRender = ({
  item,
  offset,
  isActive,
}: {
  item: NavigationItemBlock & { tracking?: TrackingEvent };
  offset: number;
  onActive: (item: NavigationItemBlock) => void;
  isActive?: boolean;
}) => {
  const anchorItem = parseBannerBlackItemAnchor(item);
  if (!anchorItem) return null;
  const { label, anchorUrl } = anchorItem;
  const onAnchorClick = useCallback(() => {
    if (item.tracking) {
      pushTrackingBlock({ ...item.tracking, label });
    }
  }, [item, label]);
  return (
    <div key={item.id ?? label} className={clsx({ [styles.active]: isActive })}>
      {anchorUrl ? (
        <Link
          to={anchorUrl}
          offset={offset}
          smooth={true}
          duration={200}
          spy={true}
          onClick={onAnchorClick}
        >
          {label}
        </Link>
      ) : (
        <span className={styles.itemInactive}>{label}</span>
      )}
    </div>
  );
};
