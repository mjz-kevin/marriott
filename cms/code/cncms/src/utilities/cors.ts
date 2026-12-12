const DEFAULT_ALLOWED_HEADERS = [
  'Content-Type',
  'Authorization',
  'apollographql-client-name',
  'apollographql-client-version',
  'x-apollo-operation-name',
]

/**
 * Parses `CORS_ALLOWED_HOSTS` into the format expected by Payload and custom routes.
 *
 * Accepts a comma-separated list of origins such as
 * `http://localhost:3000,https://studio.apollographql.com`.
 * If the list contains `*`, wildcard CORS is enabled.
 *
 * Also auto-includes `http://localhost:${PORT}` (Next.js's `PORT` env, default
 * 3000) so the server's own bind URL is always trusted for both CORS and CSRF.
 * Without this, a worktree launched on a non-3000 port silently 403s cookie
 * auth from its own browser tab because the Origin isn't in the allowlist.
 * In production the injected localhost entry is dead weight (no real browser
 * sends `Origin: http://localhost:N` to a public host).
 *
 * @returns `'*'` when wildcard CORS is configured, otherwise the trimmed list of allowed origins.
 */
export function getAllowedCorsOrigins(): '*' | string[] {
  const rawValue = process.env.CORS_ALLOWED_HOSTS?.trim()

  const configured = rawValue
    ? rawValue
        .split(',')
        .map((origin) => origin.trim())
        .filter(Boolean)
    : []

  if (configured.includes('*')) {
    return '*'
  }

  const bindOrigin = `http://localhost:${process.env.PORT || '3000'}`
  return configured.includes(bindOrigin) ? configured : [...configured, bindOrigin]
}

/**
 * Returns the allowed CORS headers for a request.
 *
 * For preflight requests, this mirrors `Access-Control-Request-Headers` so the
 * server explicitly allows the headers requested by the browser. For other
 * requests, it falls back to the default header allowlist used by this project.
 *
 * @param request - The incoming request being evaluated for CORS.
 * @returns A comma-separated header list suitable for `Access-Control-Allow-Headers`.
 */
export function getAllowedCorsHeaders(request: Request): string {
  const requestedHeaders = request.headers.get('Access-Control-Request-Headers')?.trim()

  if (requestedHeaders) {
    return requestedHeaders
  }

  return DEFAULT_ALLOWED_HEADERS.join(', ')
}

/**
 * Resolves the `Access-Control-Allow-Origin` value for a request.
 *
 * Returns `'*'` when wildcard CORS is configured. Otherwise it compares the
 * request `Origin` header against the configured allowlist and returns the
 * matching origin only when it is explicitly allowed.
 *
 * @param request - The incoming request being evaluated for CORS.
 * @returns The origin value to emit in `Access-Control-Allow-Origin`, or `null` when the request origin is not allowed.
 */
export function resolveCorsAllowOrigin(request: Request): string | null {
  const allowedOrigins = getAllowedCorsOrigins()

  if (allowedOrigins === '*') {
    return '*'
  }

  const requestOrigin = request.headers.get('Origin')

  if (!requestOrigin) {
    return null
  }

  return allowedOrigins.includes(requestOrigin) ? requestOrigin : null
}

export const payloadCorsHeaders = DEFAULT_ALLOWED_HEADERS
