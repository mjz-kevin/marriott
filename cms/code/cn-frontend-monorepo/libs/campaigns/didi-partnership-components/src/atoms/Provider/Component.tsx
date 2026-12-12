'use client';

import { createContext, useContext, type ReactNode } from 'react';
import type { AuthUser } from '../../services/auth';

export type SessionContextValue = {
  user: AuthUser | null;
};

export type SessionResult = {
  data: SessionContextValue | null;
};

const SessionContext = createContext<SessionContextValue | null>(null);

export function useSession(): SessionResult {
  const ctx = useContext(SessionContext);
  return {
    data: ctx,
  };
}

export function SessionProvider({
  session,
  children,
}: {
  session: SessionContextValue;
  children: ReactNode;
}) {
  return <SessionContext value={session}>{children}</SessionContext>;
}
