'use client';

import { useEffect, useRef } from 'react';
import { useBenefitStore } from './index';

/**
 * Hydrates the Zustand benefit store with error state from the server fetch.
 * Place this inside the server component that calls `getBenefitCards()`.
 */
export const BenefitsHydrator = ({
  didiBenefitAPIError,
}: {
  didiBenefitAPIError: boolean;
}) => {
  const setDidiBenefitAPIError = useBenefitStore(
    (s) => s.setDidiBenefitAPIError
  );
  const prevRef = useRef<boolean>(false);

  useEffect(() => {
    if (prevRef.current !== didiBenefitAPIError) {
      prevRef.current = didiBenefitAPIError;
      setDidiBenefitAPIError(didiBenefitAPIError);
    }
  }, [didiBenefitAPIError, setDidiBenefitAPIError]);

  return null;
};
