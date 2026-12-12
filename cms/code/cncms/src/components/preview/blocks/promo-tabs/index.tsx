import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

type PromoTab = PreviewBlockLike & {
  label?: unknown
  tabContainerSections?: unknown
  sections?: unknown
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const tabs = Array.isArray(block.tabs) ? (block.tabs as PromoTab[]) : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Tabs"
      path={context.path}
      slug="promo-tabs"
    >
      {tabs.length ? (
        <div aria-label="Promo tabs layout" className={styles.promoTabsPreview}>
          <div className={styles.promoTabsTabList} role="tablist">
            {tabs.map((tab, index) => {
              const label =
                typeof tab.label === 'string' && tab.label.trim()
                  ? tab.label.trim()
                  : `Tab ${index + 1}`
              const key = typeof tab.id === 'string' && tab.id.trim() ? tab.id : index

              return (
                <button
                  aria-selected={index === 0}
                  className={[styles.promoTabsTab, index === 0 ? styles.promoTabsTabActive : null]
                    .filter(Boolean)
                    .join(' ')}
                  key={key}
                  role="tab"
                  type="button"
                >
                  {renderPreviewText(label)}
                </button>
              )
            })}
          </div>
          {tabs.map((tab, index) => {
            const label =
              typeof tab.label === 'string' && tab.label.trim() ? tab.label.trim() : null
            const sections = Array.isArray(tab.tabContainerSections)
              ? tab.tabContainerSections
              : Array.isArray(tab.sections)
                ? tab.sections
                : []
            const key = typeof tab.id === 'string' && tab.id.trim() ? tab.id : index

            return (
              <div
                aria-label={`${label ?? `Tab ${index + 1}`} panel`}
                className={styles.promoTabsPanel}
                key={key}
                role="tabpanel"
              >
                <PreviewBlockList
                  blocks={sections}
                  context={{
                    ...context,
                    path: [...context.path, 'tabs', index, 'tabContainerSections'],
                    chrome: 'embedded',
                  }}
                  emptyMessage="No promo tab sections configured."
                  registry={context.registry}
                />
              </div>
            )
          })}
        </div>
      ) : (
        <div className={styles.emptyState}>No promo tabs configured.</div>
      )}
    </PreviewBlockFrame>
  )
}

export const promoTabsPreviewModule: PreviewBlockModule = {
  slug: 'promo-tabs',
  label: 'Promo Tabs',
  category: 'Campaign',
  status: 'specific',
  Component,
}
