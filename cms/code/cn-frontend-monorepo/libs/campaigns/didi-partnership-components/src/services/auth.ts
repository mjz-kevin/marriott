import { AccessTokenPayload, tokenManager } from './token-manager';
import NextAuth, { NextAuthRequest, Session, User } from 'next-auth';
import {
  exchangeToken,
  queryMemberTier,
  queryRelationship,
} from './api-client';

import Credentials from 'next-auth/providers/credentials';
import { JWT } from 'next-auth/jwt';
import { MarriottTierCode } from './member';
import { MemberTier } from '../utils';
import { NextRequest } from 'next/server';
import { jwtDecode } from 'jwt-decode';
import { logger } from './logger';
import { refreshMemberProfile } from './member-profile';

export interface AuthUser extends User {
  tier: MemberTier;
  tierCode: MarriottTierCode;
  id?: string;
  isLinked?: boolean;
  sessionId?: string;
  accessToken?: string;
  entityId?: string;
  unionLevel?: string; // marriottTierCode
  memberTierAPIError?: boolean;
  relationshipAPIError?: boolean;
  tokenExp?: number;
}

export type SignInPayload = {
  code: string;
  state: string;
  clientId: string;
  redirectTo: string;
};
type AuthToken = JWT & AuthUser;

export interface AuthSession extends Session {
  user: AuthUser;
  expires: string;
}

type NextAuthExports = {
  handlers: {
    GET: (req: NextRequest) => Promise<Response>;
    POST: (req: NextRequest) => Promise<Response>;
  };
  auth: (...args: unknown[]) => Promise<AuthSession | null>;
  signIn: (providerId: string, payload: SignInPayload) => Promise<void>;
  signOut: () => Promise<void>;
  unstable_update: (data: Partial<AuthSession>) => Promise<AuthSession | null>;
};

export type AuthRequest = NextAuthRequest;

export const { handlers, auth, signIn, signOut, unstable_update } = NextAuth({
  pages: {
    error: '/didi/auth-error',
  },

  session: {
    strategy: 'jwt',
    maxAge: Number(process.env.SESSION_MAX_AGE_SECONDS) || 60 * 30, // 30min, but token expiry is enforced by auth callback
  },
  basePath: '/didi/api/auth',
  providers: [
    Credentials({
      credentials: {
        code: { label: 'auth_code', type: 'text' },
        state: { label: 'state', type: 'text' },
        clientId: { label: 'client_id', type: 'text' },
      },
      authorize: async (credentials) => {
        if (!credentials?.code) return null;
        const tokenPair = await exchangeToken({
          code: credentials.code as string,
          state: credentials.state as string,
          clientId: credentials.clientId as string,
        });
        if (!tokenPair) {
          return null;
        }

        const sessionId = crypto.randomUUID().toString();
        await tokenManager.setTokenPair(sessionId, tokenPair);
        const tokenPayload = jwtDecode<AccessTokenPayload>(
          tokenPair.accessToken
        );
        const memberId = tokenPayload.AltCustID;
        const tokenExp = tokenPayload.exp;

        const user = {
          id: memberId,
          tier: '',
          tierCode: '',
          unionLevel: '',
          isLinked: false,
          entityId: '',
          sessionId,
          accessToken: tokenPair.accessToken,
          tokenExp,
          memberTierAPIError: false,
          relationshipAPIError: false,
        };
        const [memberTier, relationship] = await Promise.all([
          queryMemberTier(memberId, tokenPair.accessToken),
          queryRelationship(memberId, tokenPair.accessToken),
        ]);

        if (memberTier === null) {
          user.memberTierAPIError = true;
        } else {
          user.tier = memberTier?.tier || '';
          user.tierCode = memberTier?.marriottTierLevelTypeCode || '';
          user.unionLevel = memberTier?.marriottTierCode || '';
        }

        if (relationship === null) {
          user.relationshipAPIError = true;
        } else {
          user.isLinked = relationship?.linkStatus === 'LINKED';
          user.entityId = relationship?.entityId || '';
        }
        return user;
      },
    }),
  ],

  callbacks: {
    async jwt({ token, user, trigger }) {
      if (user) {
        token.tokenExp = (user as { tokenExp?: number }).tokenExp;
        token.tier = (user as { tier?: string }).tier;
        token.id = (user as { id?: string }).id;
        token.sessionId = (user as { sessionId?: string }).sessionId;
        token.isLinked = (user as { isLinked?: boolean }).isLinked;
        token.entityId = (user as { entityId?: string }).entityId;
        token.unionLevel = (user as { unionLevel?: string }).unionLevel;
        token.tierCode = (user as { tierCode?: string }).tierCode;
        token.memberTierAPIError = (
          user as { memberTierAPIError?: boolean }
        ).memberTierAPIError;
        token.relationshipAPIError = (
          user as {
            relationshipAPIError?: boolean;
          }
        ).relationshipAPIError;
      }
      // Handle expired auth token and trusted member profile updates.
      const t = token as AuthToken;
      if (t.sessionId) {
        if (t.tokenExp && t.tokenExp < Math.floor(Date.now() / 1000)) {
          logger.warn(
            {
              sessionId: t.sessionId,
              tokenExpiredAt: new Date(t.tokenExp * 1000).toISOString(),
            },
            'Access token expired'
          );
          return null;
        }
        const accessToken = await tokenManager.getAccessToken(t.sessionId);
        if (!accessToken) {
          logger.warn({ sessionId: t.sessionId }, 'Access token expired');
          return null;
        }

        // when unstable_update() is called
        if (trigger === 'update') {
          const result = await refreshMemberProfile(
            t.sessionId,
            t.id as string,
            {
              memberTier: t.memberTierAPIError === true,
              relationship: t.relationshipAPIError === true,
            }
          );
          if (result.status === 'refreshed') {
            Object.assign(t, result.patch);
          }
        }
      }

      return token;
    },
    async session({ session, token }) {
      const authToken = token as AuthToken;
      const user = session.user as unknown as AuthUser;
      user.tokenExp = authToken.tokenExp;
      user.tier = authToken.tier as MemberTier;
      user.id = authToken.id as string;
      user.isLinked = authToken.isLinked as boolean;
      user.sessionId = authToken.sessionId as string;
      user.entityId = authToken.entityId as string;
      user.unionLevel = authToken.unionLevel as string;
      user.tierCode = authToken.tierCode as MarriottTierCode;
      user.memberTierAPIError = authToken.memberTierAPIError as boolean;
      user.relationshipAPIError = authToken.relationshipAPIError as boolean;
      return session;
    },
    // Used by proxy.ts: any valid JWT = authorized
    authorized({ auth: session }) {
      return !!session;
    },
  },
}) as NextAuthExports;
