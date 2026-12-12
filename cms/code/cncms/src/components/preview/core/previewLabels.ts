import { blockCategories } from '@/blocks'
import { previewBlockMetadata } from '@/components/preview/registries/blockMetadata'
import { resolveI18nLabel } from '@/utilities/resolveI18nLabel'

import type { PreviewLabel } from './types'

type RecordValue = Record<string, unknown>

const labelAliases: Record<string, string> = {
  'coupon-card-amount': 'cpn-crd-amt',
  'coupon-card-description': 'cpn-crd-desc',
  'coupon-card-label': 'cpn-crd-lbl',
  'promo-card-content': 'prm-crd-cnt',
  'promo-card-image': 'prm-crd-img',
  'promo-header-subtitle': 'prm-hdr-sub',
  'promo-header-title': 'prm-hdr-ttl',
  'promo-tab-title': 'tab-cnt-ttls',
  'promo-tabs-image': 'prm-tabs-img',
  'promo-tabs-rich-text': 'prm-tabs-rtxt',
}

const isRecord = (value: unknown): value is RecordValue =>
  Boolean(value) && typeof value === 'object' && !Array.isArray(value)

const isPreviewLabel = (value: unknown): value is PreviewLabel => {
  if (typeof value === 'string') return value.trim().length > 0
  if (!isRecord(value)) return false

  return Object.values(value).some((label) => typeof label === 'string' && label.trim().length > 0)
}

const getBlockLabel = (block: unknown): PreviewLabel | null => {
  if (!isRecord(block)) return null

  const labels = block.labels
  if (!isRecord(labels)) return null

  return isPreviewLabel(labels.singular) ? labels.singular : null
}

const getBlockSlug = (block: unknown): string | null => {
  if (!isRecord(block)) return null
  return typeof block.slug === 'string' && block.slug.trim() ? block.slug.trim() : null
}

const collectFieldBlocks = (fields: unknown, labelsBySlug: Map<string, PreviewLabel>) => {
  if (!Array.isArray(fields)) return

  for (const field of fields) {
    if (!isRecord(field)) continue

    if (Array.isArray(field.blocks)) {
      collectBlockLabels(field.blocks, labelsBySlug)
    }

    if (Array.isArray(field.fields)) {
      collectFieldBlocks(field.fields, labelsBySlug)
    }

    if (Array.isArray(field.tabs)) {
      for (const tab of field.tabs) {
        if (isRecord(tab)) {
          collectFieldBlocks(tab.fields, labelsBySlug)
        }
      }
    }
  }
}

const collectBlockLabels = (blocks: unknown[], labelsBySlug: Map<string, PreviewLabel>) => {
  for (const block of blocks) {
    const slug = getBlockSlug(block)
    const label = getBlockLabel(block)

    if (slug && label) {
      labelsBySlug.set(slug, label)
    }

    if (isRecord(block)) {
      collectFieldBlocks(block.fields, labelsBySlug)
    }
  }
}

const blockLabelsBySlug = new Map<string, PreviewLabel>()
collectBlockLabels(
  blockCategories.flatMap((category) => category.blocks),
  blockLabelsBySlug,
)

const metadataLabelsBySlug = new Map<string, PreviewLabel>(
  previewBlockMetadata.map((metadata) => [metadata.slug, metadata.label]),
)

const previewOnlyLabelsBySlug = new Map<string, PreviewLabel>([
  ['bottom-sheet', { en: 'Bottom Sheet', zh: '底部弹窗' }],
  ['bottom-sheet-item', { en: 'Bottom Sheet Item', zh: '底部弹窗条目' }],
  ['card-list', { en: 'Card List', zh: '卡片列表' }],
  ['carousel', { en: 'Carousel', zh: '轮播组件' }],
  ['promo-card-icon', { en: 'Promo Card Icon', zh: '促销卡片图标' }],
  ['section-header', { en: 'Section Header', zh: '区块标题' }],
  ['sub-section-header', { en: 'Sub-section Header', zh: '子区块标题' }],
  ['terms-and-conditions', { en: 'Terms And Conditions', zh: '条款说明' }],
])

const normalizeLocale = (locale?: string | null): string => {
  if (!locale?.trim()) return 'en'
  return locale.trim().split('-')[0] || 'en'
}

export const resolvePreviewBlockLabel = ({
  fallback,
  locale,
  slug,
}: {
  fallback: PreviewLabel
  locale?: string | null
  slug: string
}): string => {
  const aliasedSlug = labelAliases[slug]
  const label =
    blockLabelsBySlug.get(slug) ??
    (aliasedSlug ? blockLabelsBySlug.get(aliasedSlug) : undefined) ??
    previewOnlyLabelsBySlug.get(slug) ??
    metadataLabelsBySlug.get(slug) ??
    fallback

  return resolveI18nLabel(label, normalizeLocale(locale)) || slug
}
