import type {
  PreviewBlockLike,
  PreviewFieldSummary,
  PreviewLabel,
  PreviewRegistry,
  PreviewRenderContext,
} from './types'

const SKIPPED_SUMMARY_FIELDS = new Set([
  'id',
  'blockName',
  'blockType',
  'audienceTargeting',
  'headlineAudVar',
  'sectionsAudVar',
])

export const getBlockType = (block: unknown): string => {
  if (!block || typeof block !== 'object') return 'unknown'
  const blockType = (block as PreviewBlockLike).blockType
  return typeof blockType === 'string' && blockType.trim() ? blockType : 'unknown'
}

export const getBlockLabel = (blockType: string, registry: PreviewRegistry): PreviewLabel => {
  return registry[blockType]?.label ?? formatLabel(blockType)
}

export const getPreviewBlockKey = (
  block: PreviewBlockLike,
  path: Array<string | number>,
): string => {
  if (typeof block.id === 'string' && block.id.trim()) return block.id
  return path.map(String).join('.')
}

export const createChildContext = (
  context: PreviewRenderContext,
  options: {
    parentSlug?: string
    path: Array<string | number>
    blockName?: string | null
    chrome?: PreviewRenderContext['chrome']
  },
): PreviewRenderContext => ({
  ...context,
  blockName: options.blockName,
  parentSlug: options.parentSlug,
  path: options.path,
  depth: context.depth + 1,
  chrome: options.chrome ?? 'compact',
})

export const resolveMediaURL = (value: unknown): string | null => {
  if (!value || typeof value !== 'object') return null
  const url = (value as { url?: unknown }).url
  return typeof url === 'string' && url.trim() ? url : null
}

export const extractPlainText = (value: unknown): string | null => {
  if (!value || typeof value !== 'object') return null

  const root = (value as { root?: { children?: unknown[] } }).root
  if (!root || !Array.isArray(root.children)) return null

  const collect = (nodes: unknown[]): string[] =>
    nodes.flatMap((node) => {
      if (!node || typeof node !== 'object') return []

      const nodeValue = node as { text?: unknown; children?: unknown[] }
      const currentText = typeof nodeValue.text === 'string' ? [nodeValue.text] : []
      const nestedText = Array.isArray(nodeValue.children) ? collect(nodeValue.children) : []

      return [...currentText, ...nestedText]
    })

  const text = collect(root.children).join(' ').replace(/\s+/g, ' ').trim()
  return text || null
}

export const formatLabel = (value: string): string => {
  return value
    .replace(/([a-z])([A-Z])/g, '$1 $2')
    .replace(/[-_]+/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
    .replace(/^./, (char) => char.toUpperCase())
}

export const summarizeBlockFields = (block: PreviewBlockLike): PreviewFieldSummary[] => {
  return Object.entries(block)
    .filter(([key]) => !SKIPPED_SUMMARY_FIELDS.has(key))
    .map(([key, value]) => {
      const summary = summarizeValue(value)
      if (!summary) return null
      return {
        label: formatLabel(key),
        value: summary,
      }
    })
    .filter((row): row is PreviewFieldSummary => row !== null)
}

export const summarizeValue = (value: unknown): string | null => {
  if (value === null || value === undefined || value === '') return null

  if (typeof value === 'string') return value
  if (typeof value === 'number' || typeof value === 'boolean') return String(value)

  if (Array.isArray(value)) {
    if (!value.length) return '0 items'

    const blockTypes = value
      .map((item) =>
        item && typeof item === 'object' ? (item as PreviewBlockLike).blockType : null,
      )
      .filter(
        (blockType): blockType is string => typeof blockType === 'string' && blockType.length > 0,
      )

    if (blockTypes.length) {
      const counts = blockTypes.reduce<Record<string, number>>((acc, blockType) => {
        acc[blockType] = (acc[blockType] ?? 0) + 1
        return acc
      }, {})
      return Object.entries(counts)
        .map(([blockType, count]) => `${count} ${blockType}`)
        .join(', ')
    }

    return `${value.length} item${value.length === 1 ? '' : 's'}`
  }

  if (typeof value === 'object') {
    const plainText = extractPlainText(value)
    if (plainText) return plainText

    const mediaUrl = resolveMediaURL(value)
    if (mediaUrl) return `Media URL ${mediaUrl}`

    if ('id' in value && typeof (value as { id?: unknown }).id === 'number') {
      return `Linked ID ${(value as { id: number }).id}`
    }

    const keys = Object.keys(value).filter((key) => !SKIPPED_SUMMARY_FIELDS.has(key))
    if (!keys.length) return null
    return `Configured (${keys.map(formatLabel).join(', ')})`
  }

  return null
}
