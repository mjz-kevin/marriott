'use client';

import * as React from 'react';

import { trackMemberDayImpression } from '../model/tracking';
import { useMemberDayTrackingPageName } from './MemberDayTrackingProvider';

import type { MemberDayTracking } from '../model/types';

type Props = {
  children: React.ReactNode;
  tracking?: MemberDayTracking | null;
};

type TrackableMemberDayBlock = {
  tracking?: MemberDayTracking | null;
};

export const MemberDayImpressionTracker: React.FC<Props> = ({
  children,
  tracking,
}) => {
  const ref = React.useRef<HTMLDivElement | null>(null);
  const trackedRef = React.useRef(false);
  const pageName = useMemberDayTrackingPageName();

  React.useEffect(() => {
    trackedRef.current = false;
    const element = ref.current;
    if (!element || tracking?.enabled !== true) return;

    const trackOnce = () => {
      if (trackedRef.current) return;
      trackedRef.current = true;
      trackMemberDayImpression(tracking, pageName);
    };

    if (typeof window.IntersectionObserver !== 'function') {
      trackOnce();
      return;
    }

    const observer = new IntersectionObserver((entries) => {
      if (!entries.some((entry) => entry.isIntersecting)) return;
      trackOnce();
      observer.disconnect();
    });

    observer.observe(element);
    return () => observer.disconnect();
  }, [pageName, tracking]);

  return (
    <div data-member-day-tracked-impression="" ref={ref}>
      {children}
    </div>
  );
};

export const MemberDayTrackedBlock: React.FC<
  React.PropsWithChildren<{ block: TrackableMemberDayBlock }>
> = ({ block, children }) => (
  <MemberDayImpressionTracker tracking={block.tracking}>
    {children}
  </MemberDayImpressionTracker>
);
