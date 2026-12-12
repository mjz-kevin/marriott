'use client';

import { Button } from '../Button/Component';
import { Redo } from '../Icons/Redo';
import { Spinner } from '../Icons/Spinning';
import clsx from 'clsx';
import styles from './../Button/Component.module.scss';
import { useRouter } from 'next/navigation';
import { useTransition } from 'react';

interface RefreshButtonProps {
  children?: React.ReactNode;
  className?: string;
  showSpinner?: boolean;
  onClick?: () => unknown | Promise<unknown>;
  color?: string;
  loadingColor?: string;
}

export function RefreshButton({
  children,
  className,
  showSpinner = true,
  onClick,
  color = '#fff',
  loadingColor = '#fff',
}: RefreshButtonProps) {
  const router = useRouter();
  const [isLoading, setIsLoading] = useTransition();

  const onRefresh = () =>
    setIsLoading(async () => {
      await onClick?.();
      router.refresh();
    });

  return (
    <Button
      className={clsx(className, { [styles['btn-disabled']]: isLoading })}
      onClick={onRefresh}
      disabled={isLoading}
      style={{ color: isLoading ? loadingColor : color }}
    >
      {children || <span>网络异常，请重试</span>}
      {showSpinner && isLoading ? (
        <Spinner />
      ) : (
        <Redo
          fill={isLoading ? loadingColor : color}
          style={{ marginLeft: 4 }}
        />
      )}
    </Button>
  );
}
