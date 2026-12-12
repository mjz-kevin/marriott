import type { LogoProps } from './BrandLogo/type';

export default function ForwardedArrow({
  width = 14,
  height = 14,
  fill = 'white',
}: LogoProps & { fill?: string }) {
  return (
    <svg
      width={width}
      height={height}
      viewBox={`0 0 ${width} ${height}`}
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
    >
      <path
        d="M1.75 6.41667H10.0158L7.9275 4.3225L8.75 3.5L12.25 7L8.75 10.5L7.9275 9.6775L10.0158 7.58333H1.75V6.41667Z"
        fill={fill}
      />
    </svg>
  );
}
