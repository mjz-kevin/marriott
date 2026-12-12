'use client';

import { Fragment, useState } from 'react';

import { Drawer } from '../../atoms/Drawer';
import type { NavigationBannerItem } from './utils';
import { PopupContent } from '../PopupContent/Component';
import { PopupContentBlock } from '../PopupContent/block-data';
import { pushTrackingBlock } from '../../atoms/Tracking/Component';
import styles from './Component.module.scss';

export const CtaTexts = ({
  items,
  popupContents,
}: {
  items: NavigationBannerItem[];
  popupContents?: PopupContentBlock[];
}) => {
  const [drawerContent, setDrawerContent] = useState<PopupContentBlock | null>(
    popupContents?.[0] || null
  );
  const [popCta, setPopCta] = useState<NavigationBannerItem | null>(null);
  const showPopup = (item: NavigationBannerItem) => {
    const urlParams = new URLSearchParams(item.url || '');
    const id = urlParams.get('id');
    const popContent = popupContents?.find((item) => item.id === id);
    if (!popContent) {
      return;
    }
    setPopCta(item);
    setDrawerContent(popContent);
  };

  if (items.length === 0) return null;
  const onCtaClick = (item: NavigationBannerItem) => {
    showPopup(item);
    if (item.tracking) {
      pushTrackingBlock({ ...item.tracking, label: item.label || '' });
    }
  };

  const onClose = () => {
    const closeIcon = drawerContent?.layout?.find(
      (item) => item.blockType === 'icon-close'
    );
    if (closeIcon?.tracking) {
      pushTrackingBlock({ ...closeIcon?.tracking, label: '关闭' });
    }
    setPopCta(null);
  };

  return (
    <>
      <div className={styles.detail}>
        {items.map((item, index) => (
          <Fragment key={item.label}>
            <span className={styles.terms} onClick={() => onCtaClick(item)}>
              {item.label}
            </span>
            {index % 2 === 0 && <span className={styles.opConnector}>与</span>}
          </Fragment>
        ))}
      </div>
      <Drawer isOpen={popCta !== null} onClose={onClose}>
        <PopupContent section={drawerContent} onClose={onClose} />
      </Drawer>
    </>
  );
};
