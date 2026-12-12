import { CSSProperties } from 'react';

export default function ArrowDown(props: {
  className?: string;
  style?: CSSProperties;
  fill?: string;
}) {
  return (
    <div className={props.className}>
      <svg
        width="10"
        height="7"
        viewBox="0 0 10 7"
        style={{ ...props.style }}
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
      >
        <mask
          id="mask0_56_3238"
          maskUnits="userSpaceOnUse"
          x="0"
          y="0"
          width="10"
          height="7"
        >
          <path
            d="M1.175 5.13608e-08L5 3.81667L8.825 3.85753e-07L10 1.175L5 6.175L2.18557e-07 1.175L1.175 5.13608e-08Z"
            fill="white"
          />
        </mask>
        <g mask="url(#mask0_56_3238)">
          <path
            d="M1.175 5.13608e-08L5 3.81667L8.825 3.85753e-07L10 1.175L5 6.175L2.18557e-07 1.175L1.175 5.13608e-08Z"
            fill={props.fill ?? '#707070'}
          />
        </g>
      </svg>
    </div>
  );
}
