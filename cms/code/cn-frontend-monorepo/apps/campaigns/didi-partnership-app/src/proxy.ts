import {
  AuthRequest,
  auth,
} from '@marriott/didi-partnership-components/services';

import { NextResponse } from 'next/server';
import { TRANSACTION_ID_NAME } from '@marriott/didi-partnership-components';

/**
 * Next.js 16+ proxy (replaces middleware.ts).
 * Redirects unauthenticated users to /error, preserving the original URL
 * Returning undefined means "pass through" to the requested route.
 */
export const proxy = auth(async (req: AuthRequest) => {
  if (!req.auth && req.nextUrl.pathname !== '/didi/auth-error') {
    const newUrl = new URL('/didi/auth-error', req.nextUrl.origin);
    return Response.redirect(newUrl);
  }
  const txIdName = TRANSACTION_ID_NAME;
  const newHeader = new Headers(req.headers);
  newHeader.set(txIdName, crypto.randomUUID());

  return NextResponse.next({ request: { headers: newHeader } });
});

/**
 * Only run the proxy on navigable pages.
 * Excludes: Next.js internals, static assets, the auth API itself,
 * and the public health-check route.
 */
export const config = {
  matcher: [
    '/',
    '/((?!api|_next/static|_next/image|favicon.ico|scripts|config).*)',
  ],
};
