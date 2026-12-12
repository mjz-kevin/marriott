import styles from './Component.module.scss';

export interface ProgressProps {
  label: string;
  current: number;
  total: number;
}
const DOT_RADIUS = 5;
export function Progress({ label, current, total }: ProgressProps) {
  const progress = (current || 0) / total;
  const translatex = [0, 1].includes(progress)
    ? `${progress * 2 * DOT_RADIUS - DOT_RADIUS}px`
    : `50%`;
  return (
    <div className={styles.progressBox}>
      <div
        className={styles.progressLabel}
        style={{
          width: `${progress * 100}%`,
        }}
      >
        <span
          className={styles.progressLabelText}
          style={{ transform: `translateX(${translatex})` }}
        >
          {label}
        </span>
      </div>
      <div className={styles.progressBarContainer}>
        <div className={styles.progressTrack} />
        <div
          className={styles.progressFill}
          style={{ width: `${progress * 100}%` }}
        />
        <div
          className={styles.progressDot}
          style={{ left: `${progress * 100}%` }}
        ></div>
      </div>
    </div>
  );
}
