'use client';

import { useEffect } from 'react';

const parseSpacing = (value: string | null) => {
  if (!value) {
    return undefined;
  }

  const values = value.split(',').map((item) => item.trim());

  if (
    values.length > 2 ||
    values.some((item) => !/^\d+(?:\.\d+)?$/.test(item))
  ) {
    return undefined;
  }

  return values.map((item) => `${Number(item)}px`).join(' ');
};

export function BodyStyleOverrides() {
  useEffect(() => {
    const searchParams = new URLSearchParams(window.location.search);
    const margin = parseSpacing(searchParams.get('overrideMargin'));
    const padding = parseSpacing(searchParams.get('overridePadding'));
    const previousMargin = document.body.style.margin;
    const previousPadding = document.body.style.padding;

    if (margin) {
      document.body.style.margin = margin;
    }

    if (padding) {
      document.body.style.padding = padding;
    }

    return () => {
      document.body.style.margin = previousMargin;
      document.body.style.padding = previousPadding;
    };
  }, []);

  return null;
}
