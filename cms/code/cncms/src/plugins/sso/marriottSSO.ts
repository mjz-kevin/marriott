import crypto from 'node:crypto'

import type { VerifyFunction } from '@payloadcms/plugin-oauth2/types'
import type { CollectionAfterLoginHook, CollectionRefreshHook } from 'payload'

import { getFieldsToSign, jwtSign } from 'payload'

import { MARRIOTT_SSO_STRATEGY_NAME } from './constants'

const getAuthTokenExpirationSeconds = (): number =>
  Number(process.env.AUTH_TOKEN_EXPIRATION_SECONDS) || 900

/**
 * Replaces @payloadcms/plugin-oauth2@4.15.4 `getRefreshHook` for `usePayloadJWT: true`:
 * the plugin's hook re-signs the JWT and returns it in the JSON body, but omits
 * `setCookie: true`, so refreshHandler never updates the `payload-token` cookie.
 * The browser keeps the original login cookie, refreshes succeed only within
 * its initial window, then every subsequent refresh-token 403s and the admin
 * UI bounces to /admin/logout-inactivity.
 *
 * Registering this on the user collection's `hooks.refresh` short-circuits the
 * plugin's hook (refreshOperation breaks on the first truthy hookResult), so
 * Payload's refreshHandler observes `setCookie: true` and updates the cookie.
 */
export const refreshTokenHook: CollectionRefreshHook = async ({ args, user }) => {
  const reqUser = args.req.user as ({ _sid?: string; _strategy?: string } | null) | undefined
  const fieldsToSign = getFieldsToSign({
    collectionConfig: args.collection.config,
    email: (user?.email as string | undefined) ?? '',
    sid: reqUser?._sid,
    user: args.req.user,
  })
  const { exp, token: refreshedToken } = await jwtSign({
    fieldsToSign,
    secret: args.req.payload.secret,
    tokenExpiration: args.collection.config.auth.tokenExpiration,
  })
  return {
    exp,
    refreshedToken,
    setCookie: true,
    strategy: reqUser?._strategy,
    user,
  }
}

type SessionRow = { id: string; createdAt?: string | null; expiresAt: string }

/**
 * Writes a Payload session row keyed by the id_token's `sid` claim so the local
 * JWT strategy will accept subsequent requests. usePayloadJWT carries `sid`
 * forward into the re-signed cookie; without a matching session row Payload's
 * session gate (and refresh.js's existingSession lookup) crashes. Runs once per
 * SSO login. Registered on Users.hooks.afterLogin (not the OAuth2 plugin's
 * collectionOptions.hooks.afterLogin), because that one fires before the plugin
 * sets req.user — and the standard collection afterLogin runs *after*, with the
 * resolved user already in args.
 */
export const writeSessionAfterSSOLogin: CollectionAfterLoginHook = async ({
  req,
  token,
  user, // comes from verifyMarriottSSO
}) => {
  const strategy = (user as { _strategy?: string } | null | undefined)?._strategy
  if (strategy !== MARRIOTT_SSO_STRATEGY_NAME) return user
  if (!token || !user) return user

  const claims = decodeJwtPayload(token)
  const sid = typeof claims?.sid === 'string' ? claims.sid : null
  if (!sid) return user

  const typedUser = user as { id: number; sessions?: SessionRow[] | null }
  const now = new Date()
  const existing = Array.isArray(typedUser.sessions) ? typedUser.sessions : []
  // Drop expired rows (Payload's addSessionToUser does this for local logins,
  // but never runs for SSO) and any prior row with the same sid (idempotent
  // re-login) before appending, so the stored array stays ~active-sessions.
  const sessions: SessionRow[] = [
    ...existing.filter((s) => s.id !== sid && new Date(s.expiresAt).getTime() > now.getTime()),
    {
      id: sid,
      createdAt: now.toISOString(),
      expiresAt: new Date(now.getTime() + getAuthTokenExpirationSeconds() * 1000).toISOString(),
    },
  ]

  await req.payload.update({
    collection: 'users',
    id: typedUser.id,
    data: { sessions },
    overrideAccess: true,
  })

  return user
}

const decodeJwtPayload = (token: string): Record<string, unknown> | null => {
  const part = token.split('.')[1]
  if (!part) return null
  try {
    return JSON.parse(Buffer.from(part, 'base64url').toString('utf-8'))
  } catch {
    return null
  }
}

const SYNTHETIC_EMAIL_DOMAIN = 'marriott.com'
const VIEWER_ROLE_SLUG = 'viewer'

const buildSyntheticEmail = (eid: string): string => `${eid}@${SYNTHETIC_EMAIL_DOMAIN}`

/**
 * Resolves a Payload user from a Marriott SSO id_token.
 *
 * Marriott's id_token uses `eid` (== `sub`) as the identifier and exposes
 * `firstname` / `lastname` claims. It does not include an `email` claim, so
 * for new users we synthesize one to satisfy Payload's auth-collection
 * requirement; existing rows keep whatever email they already have.
 *
 * Runs on every authenticated request — keep the lookup cheap.
 */
export const verifyMarriottSSO: VerifyFunction = async ({ payload, token }) => {
  const eid = (token.eid ?? token.sub) as string | undefined
  if (!eid) return { user: null }

  const firstName = token.firstname as string | undefined
  const lastName = token.lastname as string | undefined

  const existing = await payload.find({
    collection: 'users',
    where: { eid: { equals: eid } },
    limit: 1,
    pagination: false,
    depth: 0,
  })
  let user = existing.docs[0] ?? null

  if (!user) {
    const email = (token.email as string | undefined) ?? buildSyntheticEmail(eid)

    // Look up the Viewer role to assign as default for new SSO users
    const viewerRole = await payload.find({
      collection: 'rbac-roles',
      where: { slug: { equals: VIEWER_ROLE_SLUG } },
      limit: 1,
      depth: 0,
    })
    const viewerRoleId = viewerRole.docs[0]?.id

    user = await payload.create({
      collection: 'users',
      data: {
        eid,
        email,
        firstName,
        lastName,
        password: crypto.randomUUID(),
        ...(viewerRoleId ? { roles: [viewerRoleId] } : {}),
      },
    })
  } else if (!user.email) {
    const email = (token.email as string | undefined) ?? buildSyntheticEmail(eid)
    user = await payload.update({
      collection: 'users',
      id: user.id,
      data: { email },
      depth: 0,
    })
  }

  const authedUser = user as typeof user & {
    _strategy?: string
    _sid?: string
    collection?: string
    exp?: number
  }
  authedUser.collection = 'users'
  authedUser._strategy = MARRIOTT_SSO_STRATEGY_NAME
  authedUser.exp = token.exp as number | undefined
  // Propagate sid so refresh.js can match the session row written at login and
  // logout.js can remove just this row instead of trying req.user._sid = undefined.
  if (typeof token.sid === 'string') authedUser._sid = token.sid
  return { user: authedUser }
}
