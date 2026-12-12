import { CredentialsSignin } from 'next-auth';
import { NextRequest } from 'next/server';
import { handlers } from '@marriott/didi-partnership-components/services';
import { isRedirectError } from 'next/dist/client/components/redirect-error';
import { redirect } from 'next/navigation';
import { signIn } from '@marriott/didi-partnership-components/services';

export const { POST } = handlers;

export async function GET(request: NextRequest) {
  const { nextUrl } = request;

  if (nextUrl.pathname == '/api/auth/callback/didi') {
    try {
      const code = nextUrl.searchParams.get('code');
      const state = nextUrl.searchParams.get('state');
      const clientId = nextUrl.searchParams.get('client_id');
      if (!code || !state || !clientId) {
        return redirect('/didi/auth-error');
      }
      const callbackUrl = nextUrl.searchParams.get('callback') || '/didi';
      await signIn('credentials', {
        code,
        state,
        clientId,
        redirectTo: callbackUrl,
      });
      return;
    } catch (error) {
      // redirector error must be thrown
      if (isRedirectError(error)) {
        throw error;
      }
      // credentials failed redirect to error page
      if (error instanceof CredentialsSignin) {
        return redirect('/didi/auth-error');
      }
      throw error;
    }
  }
  return handlers.GET(request);
}
