import clsx from 'clsx';
import styles from './Component.module.scss';

export interface ButtonProps
  extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  children?: React.ReactNode;
}

export function Button({ children, className, ...rest }: ButtonProps) {
  const cx = clsx(styles.button, className);
  return (
    <button {...rest} className={cx}>
      {children}
    </button>
  );
}
