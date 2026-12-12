'use client';

import { useEffect } from 'react';

type HtmlLangProps = {
  readonly locale: string;
};

export function HtmlLang({ locale }: HtmlLangProps) {
  useEffect(() => {
    document.documentElement.lang = locale;
  }, [locale]);

  return null;
}
