import type { SanitizedConfig } from 'payload'
import type { TypedUser } from 'payload'

import { redirect } from 'next/navigation'
import { formatAdminURL } from 'payload/shared'

/**
 * Redirect unauthenticated or unauthorized users away from a custom admin view.
 *
 * Payload does NOT protect custom views registered in `admin.components.views`
 * (its `isCustomAdminView()` check explicitly exempts them from the auth gate
 * in `RootPage`). Call this at the top of every custom admin view that requires
 * a logged-in user.
 *
 * Logic mirrors Payload's internal `handleAuthRedirect` utility
 * (see docs/payload_src/packages/next/src/utilities/handleAuthRedirect.ts).
 * That utility is not part of the public API (`@payloadcms/next` `exports`
 * field blocks direct access), so we reimplement it here. If Payload exposes
 * it in a future version, replace this with a direct import.
 */
export function handleAdminAuthRedirect({
  config,
  route,
  searchParams,
  user,
}: {
  config: SanitizedConfig
  route: string
  searchParams: { [key: string]: string | string[] }
  user?: TypedUser | null
}): never {
  // Extract configured route paths from Payload config
  const {
    admin: {
      routes: { login: loginRoute, unauthorized: unauthorizedRoute },
    },
    routes: { admin: adminRoute },
  } = config

  // Strip any existing `redirect` param to avoid redirect loops
  const cleanedParams = { ...searchParams }
  delete cleanedParams.redirect

  // Serialize remaining search params into a query string
  const params = new URLSearchParams()
  for (const [k, v] of Object.entries(cleanedParams)) {
    if (Array.isArray(v)) {
      v.forEach((item) => params.append(k, item))
    } else {
      params.append(k, v)
    }
  }
  const paramString = params.size > 0 ? `?${params.toString()}` : ''

  // Build the route to redirect back to after login.
  // If the user is on the admin root, don't append a redirect (they'll land on dashboard).
  const redirectRoute = (route !== adminRoute ? route : '') + paramString

  // Logged-in but lacking admin access → unauthorized page; otherwise → login page
  const targetPath = formatAdminURL({
    adminRoute,
    path: user ? unauthorizedRoute : loginRoute,
  })

  // Merge any existing query params from the target path (e.g. from a custom login route)
  // with our `redirect` param so the user returns to the original page after login
  const [targetBase, targetQuery] = targetPath.split('?')
  const redirectParam = redirectRoute ? `redirect=${encodeURIComponent(redirectRoute)}` : ''
  const allParams = [targetQuery, redirectParam].filter(Boolean).join('&')

  redirect(allParams ? `${targetBase}?${allParams}` : targetBase)
}
