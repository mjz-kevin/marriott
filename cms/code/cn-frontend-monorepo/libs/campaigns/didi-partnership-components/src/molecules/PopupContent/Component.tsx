'use client';

import type { PopupContentBlock } from './block-data';
import { RichText } from '../RichText/Component';
import { TrackingButton } from '../../atoms/Tracking/Component';
import { TrackingEvent } from '../../types';
import clsx from 'clsx';
import styles from './PopupContent.module.scss';

export const PopupContent = (props: {
  readonly section: PopupContentBlock | null;
  readonly onClose?: () => void;
  readonly className?: string;
  tracking?: TrackingEvent;
}) => {
  const section = props.section;
  if (section?.blockType !== 'pop-content' || section?.layout?.length === 0) {
    return null;
  }
  const { title } = section;
  const layout = section.layout || [];
  const content = layout.find((item) => item.blockType === 'content-text');
  const cta = layout.find((item) => item.blockType === 'cta-button');
  return (
    <>
      <div className={clsx(styles.popupContent, props.className)}>
        <div className={styles.title}>{title}</div>
        <div className={styles.description}>
          {content && <RichText data={content.description} />}
        </div>
      </div>
      <div className={styles.buttonContainer}>
        <TrackingButton
          tracking={cta?.tracking}
          label={cta?.label}
          className={styles.gotchaBtn}
          onClick={() => props.onClose && props.onClose()}
        ></TrackingButton>
      </div>
    </>
  );
};
