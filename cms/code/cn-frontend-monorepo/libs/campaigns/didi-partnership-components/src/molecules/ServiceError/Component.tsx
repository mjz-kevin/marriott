import { ReactNode } from 'react';
import { RefreshButton } from '../../atoms/RefreshButton/Component';
import styles from './Component.module.scss';

export const ServerError = (props: {
  message: ReactNode | string;
  onClick?: () => void;
}) => {
  return (
    <div className={styles.errorContainer}>
      <div>{props.message}</div>
      <RefreshButton
        color="#1c1c1c"
        className={styles.button}
        showSpinner={false}
        onClick={() => props.onClick?.()}
      >
        重新加载
      </RefreshButton>
    </div>
  );
};
