'use client';

import { Divider } from '../../atoms/Divider/Component';
import { ErrorReloadButton } from './ErrorReloadButton';
import styles from './Component.module.scss';
import { useEffect } from 'react';
import { usePromoProgressBannerStore } from '../../stores';

export const PromoProgressErrorHandler = (props: {
  error: { message: string; code?: string } | null;
}) => {
  const { setError } = usePromoProgressBannerStore((state) => state);
  useEffect(() => {
    if (props.error) {
      setError({ ...props.error });
    }
    return () => {
      setError(null);
    };
  }, [props.error]);

  return <></>;
};

export const ErrorSection = () => {
  const error = usePromoProgressBannerStore((state) => state.error);
  if (!error) {
    return null;
  }
  return (
    <section className={styles.progressBanner}>
      <Divider />
      <ErrorReloadButton
        message={
          <>
            <p>当前页面可能有内容未能完全显示，</p>
            <p>请尝试重新加载</p>
          </>
        }
      />
    </section>
  );
};
