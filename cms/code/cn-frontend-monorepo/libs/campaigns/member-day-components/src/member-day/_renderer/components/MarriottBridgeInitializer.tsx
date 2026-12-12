'use client';

import { useEffect } from 'react';

import { installMarriottJSBridge } from '../../../services/h5-bridge';

export const MarriottBridgeInitializer = () => {
  useEffect(() => {
    installMarriottJSBridge();
  }, []);

  return null;
};
