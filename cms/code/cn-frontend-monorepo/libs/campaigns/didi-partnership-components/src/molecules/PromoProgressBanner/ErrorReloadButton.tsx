'use client';

import { Divider } from '../../atoms/Divider/Component';
import { ReactNode } from 'react';
import { ServerError } from '../ServiceError/Component';
import { useRouter } from 'next/navigation';

export function ErrorReloadButton({
  message,
  onRefresh,
}: {
  message: ReactNode | string;
  onRefresh?: () => void;
}) {
  const router = useRouter();

  return (
    <>
      <ServerError
        message={message}
        onClick={() => (onRefresh ? onRefresh() : router.refresh())}
      />
      <Divider />
    </>
  );
}
