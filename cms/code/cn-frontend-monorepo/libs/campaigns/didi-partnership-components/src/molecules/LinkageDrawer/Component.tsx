'use client';

import { ReactNode, useState } from 'react';

import { Drawer } from '../../atoms/Drawer/Component';
import { PopupContent } from '../PopupContent/Component';
import { PopupContentBlock } from '../PopupContent/block-data';
import { TrackingEvent } from '../../types';
import { pushTrackingBlock } from '../../atoms/Tracking/Component';

export const LinkageDrawer = (props: {
  className?: string;
  label: ReactNode;
  tracking?: TrackingEvent;
  section: PopupContentBlock;
}) => {
  const [isOpen, setIsOpen] = useState(false);
  const layout = props.section?.layout ?? [];
  const closeIcon = layout.find((item) => item.blockType === 'icon-close');
  const onClose = () => {
    if (closeIcon?.tracking) {
      pushTrackingBlock({ ...closeIcon?.tracking, label: '关闭' });
    }

    setIsOpen(false);
  };
  const onBackgroundClick = () => {
    setIsOpen(false);
  };
  const onOpen = () => {
    setIsOpen(true);
  };
  return (
    <>
      <div className={props.className} onClick={onOpen}>
        {props.label}
      </div>
      <Drawer
        isOpen={isOpen}
        onClose={onClose}
        onBackgroundClick={onBackgroundClick}
      >
        <PopupContent section={props.section} onClose={onClose} />
      </Drawer>
    </>
  );
};
