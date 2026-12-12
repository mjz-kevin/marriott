import { draftMode } from 'next/headers'
import { redirect } from 'next/navigation'
import { NextRequest } from 'next/server'
import type { CollectionSlug, PayloadRequest } from 'payload'

import getCMS from '@/utilities/getCMS'
import { getPreviewSecret } from '@/utilities/getPreviewSecret'

export async function GET(req: NextRequest): Promise<Response> {
  const payload = await getCMS()

  const { searchParams } = new URL(req.url)
  const path = searchParams.get('path')
  const collection = searchParams.get('collection') as CollectionSlug
  const slug = searchParams.get('slug')
  const previewSecret = searchParams.get('previewSecret')
  const locale = searchParams.get('locale')

  if (!path || !collection || !slug) {
    return new Response('Insufficient search params', { status: 404 })
  }

  if (previewSecret !== getPreviewSecret()) {
    return new Response('Invalid preview secret used for live preview attempt', { status: 403 })
  }

  if (!path.startsWith('/')) {
    return new Response('This endpoint can only be used for relative previews', { status: 500 })
  }

  let user

  try {
    user = await payload.auth({
      req: req as unknown as PayloadRequest,
      headers: req.headers,
    })
  } catch (error) {
    payload.logger.error({ err: error }, 'Error verifying token for live preview')
    return new Response('You are not allowed to preview this page', { status: 403 })
  }

  const draft = await draftMode()

  if (!user) {
    draft.disable()
    payload.logger.warn('Unauthenticated live preview attempt')
    return new Response('You are not allowed to preview this page', { status: 403 })
  }

  // Enable draft mode, then draftMode() in pages will return enabled: true.
  draft.enable()
  // Redirect to the actual path for draft mode handling
  const redirectParams = new URLSearchParams()
  if (locale?.trim()) {
    redirectParams.set('locale', locale.trim())
  }
  const redirectQuery = redirectParams.toString()

  redirect(redirectQuery ? `${path}${path.includes('?') ? '&' : '?'}${redirectQuery}` : path)
}
