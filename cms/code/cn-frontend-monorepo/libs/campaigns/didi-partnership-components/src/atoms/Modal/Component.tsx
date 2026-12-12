'use client';
import { useEffect, useCallback, type ReactNode } from 'react';
import styles from './Component.module.scss';
import clsx from 'clsx';

export interface ModalProps {
  isOpen: boolean;
  onClose: (e?: any) => void;
  onIconClose?: (e?: any) => void;
  children: ReactNode;
  closeLabel?: string;
  closeIconLabel?: string;
  contentClassName?: string;
}

export function Modal({
  isOpen,
  onClose,
  onIconClose,
  children,
  closeLabel = '我知道了',
  closeIconLabel = '关闭',
  contentClassName,
}: ModalProps) {
  const handleKeyDown = useCallback(
    (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onClose();
      }
    },
    [onClose]
  );

  useEffect(() => {
    if (isOpen) {
      document.addEventListener('keydown', handleKeyDown);
      document.body.style.overflow = 'hidden';
    } else {
      document.body.style.overflow = '';
    }

    return () => {
      document.removeEventListener('keydown', handleKeyDown);
      document.body.style.overflow = '';
    };
  }, [isOpen, handleKeyDown]);

  return (
    <div
      className={clsx(styles.overlay, isOpen && styles.open)}
      onClick={onClose}
      aria-hidden={!isOpen}
    >
      <div
        className={clsx(styles.modal, contentClassName)}
        onClick={(e) => e.stopPropagation()}
        role="dialog"
        aria-modal="true"
      >
        <button
          type="button"
          className={styles.closeIcon}
          onClick={onIconClose || onClose}
          tracking-label={closeIconLabel}
        >
          <svg
            width="14"
            height="14"
            viewBox="0 0 14 14"
            fill="none"
            xmlns="http://www.w3.org/2000/svg"
          >
            <path
              d="M14 1.41L12.59 0L7 5.59L1.41 0L0 1.41L5.59 7L0 12.59L1.41 14L7 8.41L12.59 14L14 12.59L8.41 7L14 1.41Z"
              fill="#1C1C1C"
            />
          </svg>
        </button>
        <div className={styles.content}>{children}</div>
        <div className={styles.divider} />
        <div className={styles.footer}>
          <button
            type="button"
            className={styles.closeButton}
            onClick={onClose}
            tracking-label={closeLabel}
          >
            {closeLabel}
          </button>
        </div>
      </div>
    </div>
  );
}
