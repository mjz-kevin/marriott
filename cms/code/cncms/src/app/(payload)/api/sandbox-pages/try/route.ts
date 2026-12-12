import { headers as nextHeaders } from 'next/headers'
import { NextRequest, NextResponse } from 'next/server'

import type { SandboxPage } from '@/generated/payload-types'
import { blockCategories } from '@/blocks'
import getCMS from '@/utilities/getCMS'
import { generateBlockDefaults } from '@/utilities/generateBlockDefaults'
import { resolveI18nLabel } from '@/utilities/resolveI18nLabel'

const resolveBlockLabel = (label: unknown, fallback: string, lang: string): string => {
  if (typeof label === 'string') return label
  if (label && typeof label === 'object') {
    return resolveI18nLabel(label as Record<string, string>, lang) || fallback
  }

  return fallback
}

/**
 * POST /api/sandbox-pages/try
 *
 * Creates a sandbox document pre-populated with a single block and
 * sample default values, then returns the new document ID.
 * Called by the ComponentCatalog when an editor clicks "Try it".
 */
export async function POST(req: NextRequest) {
  const payload = await getCMS()

  const headers = await nextHeaders()
  const { user } = await payload.auth({ headers })
  if (!user) {
    return NextResponse.json({ error: 'Unauthorized' }, { status: 401 })
  }

  let body: { blockSlug?: string; locale?: string }
  try {
    body = await req.json()
  } catch {
    return NextResponse.json({ error: 'Invalid JSON body' }, { status: 400 })
  }

  const { blockSlug } = body
  if (!blockSlug) {
    return NextResponse.json({ error: 'blockSlug is required' }, { status: 400 })
  }

  const allBlocks = blockCategories.flatMap((cat) => cat.blocks)
  const block = allBlocks.find((b) => b.slug === blockSlug)
  if (!block) {
    return NextResponse.json({ error: `Block "${blockSlug}" not found` }, { status: 404 })
  }

  const locale = typeof body.locale === 'string' && body.locale.trim() ? body.locale.trim() : 'zh'
  const blockLabel = resolveBlockLabel(block.labels?.singular, blockSlug.replace(/-/g, ' '), locale)
  const blockData = {
    blockType: block.slug,
    ...generateBlockDefaults(block),
  }

  const doc = await payload.create({
    collection: 'sandbox-pages',
    data: {
      title: `Sandbox Page – ${blockLabel} – ${new Date().toISOString().slice(0, 16).replace('T', ' ')}`,
      // Dynamic block data — shape depends on the block slug at runtime
      blocks: [blockData] as unknown as SandboxPage['blocks'],
    },
    draft: true,
    user,
    overrideAccess: false,
  })

  return NextResponse.json({ id: doc.id })
}
