import React from 'react';

const PREVIEW_LINE_BREAK_PATTERN = /\r\n|\r|\n|\\n/g;

export const renderPreviewText = (value: React.ReactNode): React.ReactNode => {
  if (typeof value !== 'string') return value;

  const parts = value.split(PREVIEW_LINE_BREAK_PATTERN);
  if (parts.length === 1) return value;

  return parts.map((part, index) => (
    <React.Fragment key={index}>
      {index > 0 ? <br /> : null}
      {part}
    </React.Fragment>
  ));
};
