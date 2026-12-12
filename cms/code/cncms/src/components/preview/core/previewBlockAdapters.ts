import type { PreviewBlockLike } from './types'

const STRUCTURAL_KEYS = new Set(['id', 'blockName', 'blockType'])

export const previewFieldBlockTypes = {
  bottomSheet: 'bottom-sheet',
  bottomSheetItem: 'bottom-sheet-item',
  cardList: 'card-list',
  carousel: 'carousel',
  marketingSubSection: 'sub-section-header',
  termsAndCondition: 'terms-and-conditions',
} as const

type PreviewFieldName = keyof typeof previewFieldBlockTypes

type MarketingPreviewInput = {
  sections?: unknown[] | null
  bottomSheet?: unknown
}

type LoyaltyPreviewInput = {
  carousel?: unknown
  sections?: unknown[] | null
}

type CampaignPreviewInput = {
  pageSections?: unknown[] | null
}

type BottomSheetPreviewInput = {
  items?: unknown[] | null
  termsAndCondition?: unknown
}

export const toPreviewBlock = (blockType: string, value: unknown): PreviewBlockLike | null => {
  if (!isRecord(value) || !hasConfiguredValue(value)) return null

  return {
    ...value,
    blockType,
  }
}

export const toPreviewBlocks = (blockType: string, values?: unknown[] | null): PreviewBlockLike[] =>
  (values ?? [])
    .map((value) => toPreviewBlock(blockType, value))
    .filter((block): block is PreviewBlockLike => block !== null)

export const toPreviewFieldBlock = (
  fieldName: PreviewFieldName,
  value: unknown,
): PreviewBlockLike | null => toPreviewBlock(previewFieldBlockTypes[fieldName], value)

export const toPreviewFieldBlocks = (
  fieldName: PreviewFieldName,
  values?: unknown[] | null,
): PreviewBlockLike[] => toPreviewBlocks(previewFieldBlockTypes[fieldName], values)

export const toExistingPreviewBlocks = (values?: unknown[] | null): PreviewBlockLike[] =>
  (values ?? []).filter(
    (value): value is PreviewBlockLike =>
      isRecord(value) && typeof value.blockType === 'string' && value.blockType.trim().length > 0,
  )

export const buildMarketingPreviewBlocks = ({
  sections,
  bottomSheet,
}: MarketingPreviewInput): PreviewBlockLike[] => {
  const blocks = toExistingPreviewBlocks(sections)
  const bottomSheetBlock = toPreviewFieldBlock('bottomSheet', bottomSheet)

  return bottomSheetBlock ? [...blocks, bottomSheetBlock] : blocks
}

export const buildLoyaltyPreviewBlocks = ({
  carousel,
  sections,
}: LoyaltyPreviewInput): PreviewBlockLike[] => {
  const carouselBlock = toPreviewFieldBlock('carousel', carousel)
  const blocks = toExistingPreviewBlocks(sections)

  return carouselBlock ? [carouselBlock, ...blocks] : blocks
}

export const buildCampaignPreviewBlocks = ({
  pageSections,
}: CampaignPreviewInput): PreviewBlockLike[] => toExistingPreviewBlocks(pageSections)

export const buildBottomSheetPreviewBlocks = ({
  items,
  termsAndCondition,
}: BottomSheetPreviewInput): PreviewBlockLike[] => {
  const termsAndConditionBlock = toPreviewFieldBlock('termsAndCondition', termsAndCondition)

  return [...toPreviewFieldBlocks('bottomSheetItem', items), termsAndConditionBlock].filter(
    (block): block is PreviewBlockLike => block !== null,
  )
}

export const buildMarketingSubSectionPreviewBlocks = (
  subSections?: unknown[] | null,
): PreviewBlockLike[] =>
  (subSections ?? []).flatMap((subSection) => {
    if (!isRecord(subSection)) return []

    const headerBlock = toPreviewFieldBlock('marketingSubSection', subSection)
    const cardListBlock = toPreviewFieldBlock('cardList', {
      items: Array.isArray(subSection.cardList) ? subSection.cardList : [],
    })

    return [headerBlock, cardListBlock].filter((block): block is PreviewBlockLike => block !== null)
  })

const isRecord = (value: unknown): value is Record<string, unknown> =>
  Boolean(value) && typeof value === 'object' && !Array.isArray(value)

const hasConfiguredValue = (value: Record<string, unknown>): boolean =>
  Object.entries(value).some(([key, nestedValue]) => {
    if (STRUCTURAL_KEYS.has(key)) return false
    return isConfiguredValue(nestedValue)
  })

const isConfiguredValue = (value: unknown): boolean => {
  if (value === null || value === undefined) return false
  if (typeof value === 'string') return value.trim().length > 0
  if (Array.isArray(value)) return value.length > 0
  if (typeof value === 'object') return Object.keys(value).length > 0

  return true
}
