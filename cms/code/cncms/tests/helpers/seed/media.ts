import path from 'node:path'
import type { Payload } from 'payload'

const SLUG_NS = 'seed-media'
const TEST_IMAGE = path.resolve(__dirname, '../fixtures/test-image.png')

/** Create a media document from the 1x1 test fixture. */
export async function seedMedia(payload: Payload, alt?: string) {
  return payload.create({
    collection: 'media',
    data: { alt: alt ?? `${SLUG_NS}-image` },
    filePath: TEST_IMAGE,
    overrideAccess: true,
  })
}

/** Delete media whose alt matches the given namespace prefix (defaults to this module's own). */
export async function cleanupMedia(payload: Payload, ns: string = SLUG_NS) {
  await payload.delete({
    collection: 'media',
    where: { alt: { like: `${ns}%` } },
    overrideAccess: true,
  })
}
