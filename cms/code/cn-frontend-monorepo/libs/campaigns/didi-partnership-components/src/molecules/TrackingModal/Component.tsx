import { Modal, ModalProps } from '../../atoms/Modal/Component';
import { MouseEvent, useCallback, useEffect, useState } from 'react';

import { ApiErrorCodes } from '../../services/api-errors';
import { BlockBase } from '@marriott/shared-cms-renderer';
import { PopupContentBlock } from '../PopupContent/block-data';
import { TrackingEvent } from '../../types';
import { getModalBlock } from '../../services/cms-page';
import { pushTrackingBlock } from '../../atoms/Tracking/Component';

export const popupName = {
  [ApiErrorCodes[2001]]: '领取卡-操作风险高',
  [ApiErrorCodes[2002]]: '领取卡-操作风险高',
  [ApiErrorCodes[2050]]: '领取卡-滴滴等级过高',
  [ApiErrorCodes[2051]]: '领取卡-不符合领取条件',
  default: '领取卡-系统报错',
};

export const ErrorTrackingModal = (
  props: ModalProps & { error: { code?: string; message?: string } | null }
) => {
  const [block, setBlock] = useState<PopupContentBlock | null>(null);
  useEffect(() => {
    getModalBlock().then((item) => {
      setBlock(item || null);
    });
  }, []);
  const [iconBlock, buttonBlock] = block?.layout || [];
  const onClose = (
    ev: MouseEvent | TouchEvent,
    b: BlockBase & { label?: string; tracking?: TrackingEvent }
  ) => {
    if (b.tracking) {
      const errCode = props.error?.code || '';
      pushTrackingBlock({
        ...b.tracking,
        label: b?.label || '',
        eventName: 'ap_popup_clk',
        popupName: popupName[errCode] || popupName.default,
      });
    }

    props.onClose(ev);
  };
  const onIconClose = useCallback(
    (e: MouseEvent) => {
      if (!iconBlock) {
        return;
      }
      onClose(e, iconBlock);
    },
    [iconBlock]
  );

  const onButtonClose = useCallback(
    (e: MouseEvent) => {
      if (!buttonBlock) {
        return;
      }
      onClose(e, buttonBlock);
    },
    [buttonBlock]
  );

  return <Modal {...props} onClose={onButtonClose} onIconClose={onIconClose} />;
};
