import type { ReactNode } from 'react'

export type PreviewPageType =
  | 'camp-templates'
  | 'marketing-pages'
  | 'loyalty-pages'
  | 'more-choices-pages'
  | 'sandbox-pages'
export type PreviewMode = 'page-preview' | 'catalog' | 'sandbox'
export type PreviewChrome = 'full' | 'compact' | 'embedded'
export type PreviewLabel = string | Record<string, string>

export type PreviewBlockLike = {
  id?: string | null
  blockName?: string | null
  blockType?: string | null
  [key: string]: unknown
}

export type PreviewBlockMetadata = {
  slug: string
  label: PreviewLabel
  category: string
}

export type PreviewRenderContext = {
  pageType: PreviewPageType
  mode: PreviewMode
  registry: PreviewRegistry
  path: Array<string | number>
  blockName?: string | null
  depth: number
  chrome: PreviewChrome
  parentSlug?: string
  maxDepth: number
  locale?: string | null
}

export type PreviewBlockComponentProps<TBlock = PreviewBlockLike, TViewModel = unknown> = {
  block: TBlock
  viewModel: TViewModel
  context: PreviewRenderContext
}

export type PreviewBlockModule<
  TBlock = PreviewBlockLike,
  TViewModel = unknown,
> = PreviewBlockMetadata & {
  status: 'specific' | 'generic'
  Component?: (props: PreviewBlockComponentProps<TBlock, TViewModel>) => ReactNode
  toViewModel?: (block: TBlock, context: PreviewRenderContext) => TViewModel
}

export type PreviewRegistry = Record<string, PreviewBlockModule>

export type PreviewFieldSummary = {
  label: string
  value: string
}
