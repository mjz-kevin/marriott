import { randomBytes } from 'node:crypto'
import path from 'node:path'

const DEFAULT_BASENAME = 'file'

/** Generates an 8-char base64url id with 48 bits of entropy; collision odds stay negligible for upload naming. 0.00000018% for 1,000 same filename files */
export function createShortId(): string {
  return randomBytes(6).toString('base64url')
}

function cleanSegment(value: string): string {
  return value
    .normalize('NFKD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-zA-Z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '')
    .replace(/-{2,}/g, '-')
    .toLowerCase()
}

export function buildUrlSafeFilename(filename: string, id = createShortId()): string {
  const parsed = path.posix.parse(filename)
  const rawBasename = parsed.name || parsed.base
  const rawExtension = parsed.ext.length > 1 ? parsed.ext.slice(1) : ''

  const basename = cleanSegment(rawBasename) || DEFAULT_BASENAME
  const shortId = cleanSegment(id) || createShortId()
  const extension = rawExtension ? cleanSegment(rawExtension) : ''

  return `${basename}-${shortId}${extension ? `.${extension}` : ''}`
}
