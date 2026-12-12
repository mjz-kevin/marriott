'use client';
import { useEffect } from 'react';
import styles from './Component.module.scss';
import clsx from 'clsx';

interface ToastProps {
  isOpen: boolean;
  message: string;
  duration?: number;
  onClose: () => void;
}

export function Toast({
  isOpen,
  message,
  duration = 3000,
  onClose,
}: ToastProps) {
  useEffect(() => {
    if (!isOpen) return;

    const timer = setTimeout(() => {
      onClose();
    }, duration);

    return () => clearTimeout(timer);
  }, [isOpen, duration, onClose]);
  return (
    <div
      className={clsx(styles.overlay, isOpen && styles.visible)}
      aria-hidden={!isOpen}
    >
      <div className={styles.toast}>{message}</div>
    </div>
  );
}
