/**
 * Next.js proxy (formerly "middleware"; renamed in Next 16, always Node.js
 * runtime). This is CMS's edge: it guarantees every request carries a
 * correlation-id and an x-request-id, generating a conforming correlation-id
 * when traffic arrives directly (Tencent CDN + load balancer) rather than
 * through the UXL gateway. Both ids are forwarded to the route handler and
 * echoed on the response so callers can reference them.
 */
import { NextResponse, type NextRequest } from 'next/server'
import { HEADER, generateCorrelationId } from '@/utilities/observability/headers'

/** Derive a coarse capability for the generated correlation-id prefix. */
const capabilityFromPath = (pathname: string): string => {
  const segments = pathname.split('/').filter(Boolean)
  if (segments[0] === 'api') return segments[1] ?? 'api'
  return segments[0] ?? 'root'
}

export const proxy = (request: NextRequest): NextResponse => {
  const correlationId =
    request.headers.get(HEADER.correlationId)?.trim() ||
    generateCorrelationId(capabilityFromPath(request.nextUrl.pathname))
  const requestId = request.headers.get(HEADER.requestId)?.trim() || correlationId

  const forwardedHeaders = new Headers(request.headers)
  forwardedHeaders.set(HEADER.correlationId, correlationId)
  forwardedHeaders.set(HEADER.requestId, requestId)

  const response = NextResponse.next({ request: { headers: forwardedHeaders } })
  response.headers.set(HEADER.correlationId, correlationId)
  response.headers.set(HEADER.requestId, requestId)
  return response
}

export const config = {
  // Run on every request except Next internals and static assets.
  matcher: [
    '/((?!_next/static|_next/image|favicon.ico|.*\\.(?:png|jpg|jpeg|gif|svg|ico|webp|css|js|map|woff2?)$).*)',
  ],
}
