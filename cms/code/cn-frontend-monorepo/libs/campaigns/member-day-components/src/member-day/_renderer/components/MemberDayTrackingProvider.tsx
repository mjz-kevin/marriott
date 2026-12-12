'use client';

import * as React from 'react';

import { trackMemberDayImpression } from '../model/tracking';

import type { MemberDayTracking } from '../model/types';

const MemberDayTrackingPageNameContext = React.createContext('Member Day');

type Props = {
  children: React.ReactNode;
  pageName: string;
  pageTracking?: MemberDayTracking | null;
};

export const MemberDayTrackingProvider: React.FC<Props> = ({
  children,
  pageName,
  pageTracking,
}) => {
  React.useEffect(() => {
    trackMemberDayImpression(pageTracking, pageName);
  }, [pageName, pageTracking]);

  return (
    <MemberDayTrackingPageNameContext.Provider value={pageName}>
      {children}
    </MemberDayTrackingPageNameContext.Provider>
  );
};

export const useMemberDayTrackingPageName = () =>
  React.useContext(MemberDayTrackingPageNameContext);
