import { ErrorIcon } from '../../atoms/Icons/Error';
import styles from './Component.module.scss';

export const ErrorComponent = (props: {
  title: string;
  description: string;
}) => (
  <main className={styles.errorPage}>
    <div className={styles.pageContent}>
      <div className={styles.icon}>
        <ErrorIcon />
      </div>
      <div className={styles.title}>{props.title}</div>
      <p className={styles.description}>{props.description}</p>
    </div>
  </main>
);
