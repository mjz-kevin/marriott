/**
 * CORS utilities for custom Next.js App Router API routes.
 * Payload's built-in CORS config only applies to its own routes,
 * so custom routes need to handle CORS manually.
 */

import { getAllowedCorsHeaders, resolveCorsAllowOrigin } from '@/utilities/cors'

const toTrue = () => true

/**
 * Creates CORS utilities conditionally based on enabled function.
 *
 * @param options - Optional config for conditional CORS handling.
 * @param options.enabled - Function that receives request and returns boolean to enable/disable CORS
 * @returns Object with methods to apply CORS headers and handle preflight
 *
 * @example
 * const cors = withCors()
 *
 * const handler = async (request: Request) => {
 *   const response = await someHandler(request)
 *   return cors.wrap(request, response)
 * }
 *
 * export const POST = handler
 * export const GET = handler
 * export const OPTIONS = cors.preflight
 */
export function withCors({ enabled = toTrue }: { enabled?: (request: Request) => boolean } = {}) {
  const getCorsHeaders = (request: Request): HeadersInit | null => {
    if (!enabled(request)) {
      return null
    }

    const allowOrigin = resolveCorsAllowOrigin(request)

    if (!allowOrigin) {
      return null
    }

    return {
      'Access-Control-Allow-Origin': allowOrigin,
      'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
      'Access-Control-Allow-Headers': getAllowedCorsHeaders(request),
      Vary: 'Origin, Access-Control-Request-Headers',
    }
  }

  return {
    /**
     * Wraps a Response with CORS headers if enabled.
     */
    wrap: (request: Request, response: Response): Response => {
      const corsHeaders = getCorsHeaders(request)

      if (corsHeaders) {
        Object.entries(corsHeaders).forEach(([key, value]) => {
          response.headers.set(key, value)
        })
      }

      return response
    },

    /**
     * Handles OPTIONS preflight requests for CORS.
     */
    preflight: async (request: Request): Promise<Response> => {
      const corsHeaders = getCorsHeaders(request)

      if (!corsHeaders) {
        return new Response(null, { status: 403 })
      }

      return new Response(null, {
        status: 204,
        headers: corsHeaders,
      })
    },
  }
}
