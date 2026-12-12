import { useId } from 'react';
import type { LogoProps } from './type';

export default function BrandLogo({ width = 40, height = 19 }: LogoProps) {
  const uid = useId();

  return (
    <svg
      id={uid}
      width="16"
      height="16"
      viewBox="0 0 16 16"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
    >
      <path
        d="M5.85997 10.5867L3.07997 7.80666L2.1333 8.74666L5.85997 12.4733L13.86 4.47333L12.92 3.53333L5.85997 10.5867Z"
        fill="white"
      />
    </svg>
  );
}
