'use client'

import React, { useMemo, useState } from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type { CampaignPromoTabsBlock } from '../../model/types'
import styles from '../../styles/campaign-page.module.css'
import { PromoCard } from './PromoCard'

type Props = {
  block: CampaignPromoTabsBlock
}

export const PromoTabs: React.FC<Props> = ({ block }) => <PromoTabsContent block={block} />

const PromoTabsContent: React.FC<Props> = ({ block }) => {
  const [activeTabId, setActiveTabId] = useState(block.tabs[0]?.id ?? null)
  const activeTab = useMemo(
    () => block.tabs.find((tab) => tab.id === activeTabId) ?? block.tabs[0],
    [activeTabId, block.tabs],
  )
  const activeCards = activeTab?.cards?.length ? activeTab.cards : block.cards

  return (
    <>
      {block.tabs.length ? (
        <div
          aria-label={block.title ?? 'Campaign sections'}
          className={styles.destinationTabs}
          role="tablist"
        >
          {block.tabs.map((tab) => {
            const isActive = tab.id === activeTab?.id
            const className = `${styles.destinationTabButton} ${
              isActive ? styles.destinationTabActive : ''
            }`
            const tabId = `${block.id}-${tab.id}-tab`
            const panelId = `${block.id}-${tab.id}-panel`
            const label = renderPreviewText(tab.label)
            const target =
              typeof tab.target === 'string' && tab.target.trim() ? tab.target.trim() : null

            if (target) {
              return (
                <a
                  aria-controls={panelId}
                  aria-selected={isActive}
                  className={className}
                  href={target}
                  id={tabId}
                  key={tab.id}
                  role="tab"
                >
                  {label}
                </a>
              )
            }

            return (
              <button
                aria-controls={panelId}
                aria-selected={isActive}
                className={className}
                id={tabId}
                key={tab.id}
                onClick={() => setActiveTabId(tab.id)}
                role="tab"
                type="button"
              >
                {label}
              </button>
            )
          })}
        </div>
      ) : null}
      <div
        aria-labelledby={activeTab ? `${block.id}-${activeTab.id}-tab` : undefined}
        className={styles.destinationCards}
        id={activeTab ? `${block.id}-${activeTab.id}-panel` : undefined}
        role={block.tabs.length ? 'tabpanel' : undefined}
      >
        {activeCards.map((card) => (
          <PromoCard block={card} key={card.id} presentation="destination" />
        ))}
      </div>
    </>
  )
}
