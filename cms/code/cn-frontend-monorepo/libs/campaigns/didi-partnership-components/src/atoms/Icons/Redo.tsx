export const Redo = (props: {
  width?: number;
  height?: number;
  fill?: string;
  className?: string;
  style?: React.CSSProperties;
}) => {
  const width = props.width || 10;
  const height = props.height || 12;
  const fill = props.fill || '#1C1C1C';
  return (
    <svg
      width={width}
      height={height}
      viewBox={`0 0 ${width} ${height}`}
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={props.className}
      style={props.style}
    >
      <path
        d="M5 0L8 1.5L5 3V2C2.79086 2 1 3.79086 1 6C1 8.20915 2.79086 10 5 10C7.20915 10 9 8.20915 9 6C9 5.167 8.7454 4.39348 8.3097 3.75302L9.0789 3.10752C9.65895 3.92401 10 4.9222 10 6C10 8.7614 7.7614 11 5 11C2.23858 11 0 8.7614 0 6C0 3.23857 2.23858 1 5 1V0Z"
        fill={fill}
      />
    </svg>
  );
};
