'use client';

import { useEffect, useState } from 'react';

interface Options {
  sentinelRef: React.RefObject<HTMLElement | null>;
  offset?: number;
  root?: Element | null;
}

export const useStickyObserver = (options: Options) => {
  const { sentinelRef, offset = 0, root = null } = options;
  const [isSticky, setIsSticky] = useState(false);

  useEffect(() => {
    const el = sentinelRef.current;
    if (!el) return;

    const observer = new IntersectionObserver(
      ([entry]) => {
        setIsSticky(!entry.isIntersecting);
      },
      {
        root,
        threshold: 0,
        rootMargin: `-${offset}px 0px 0px 0px`,
      }
    );

    observer.observe(el);

    return () => {
      observer.disconnect();
    };
  }, [sentinelRef, offset, root]);

  return {
    isSticky,
  };
};
