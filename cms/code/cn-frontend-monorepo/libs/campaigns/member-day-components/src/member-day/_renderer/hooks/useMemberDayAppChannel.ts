'use client';

import { useSyncExternalStore } from 'react';

const isMemberDayAppChannel = () => {
  if (typeof window === 'undefined') return false;

  return new URLSearchParams(window.location.search).get('channel') === 'app';
};

const subscribe = (onStoreChange: () => void) => {
  window.addEventListener('popstate', onStoreChange);

  return () => window.removeEventListener('popstate', onStoreChange);
};

export const useMemberDayAppChannel = () =>
  useSyncExternalStore(subscribe, isMemberDayAppChannel, () => false);
