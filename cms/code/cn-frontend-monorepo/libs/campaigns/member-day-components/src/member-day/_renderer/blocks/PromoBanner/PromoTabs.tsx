'use client';

import React, { useEffect, useMemo, useRef, useState } from 'react';

import { renderPreviewText } from '../../primitives/PreviewText';

import type { MemberDayPromoTabsBlock } from '../../model/types';
import { MemberDayTrackedBlock } from '../../components/MemberDayImpressionTracker';
import {
  trackMemberDayClick,
  trackMemberDayImpression,
} from '../../model/tracking';
import { useMemberDayTrackingPageName } from '../../components/MemberDayTrackingProvider';
import styles from '../../styles/member-day.module.scss';
import { PromoCard } from './PromoCard';

type Props = {
  block: MemberDayPromoTabsBlock;
};

export const PromoTabs: React.FC<Props> = ({ block }) => (
  <PromoTabsContent block={block} />
);

const PromoTabsContent: React.FC<Props> = ({ block }) => {
  const [activeTabId, setActiveTabId] = useState(block.tabs[0]?.id ?? null);
  const trackedTabImpressionsRef = useRef<Set<string>>(new Set());
  const pageName = useMemberDayTrackingPageName();
  const activeTab = useMemo(
    () => block.tabs.find((tab) => tab.id === activeTabId) ?? block.tabs[0],
    [activeTabId, block.tabs]
  );
  const activeCards = activeTab?.cards?.length ? activeTab.cards : block.cards;

  useEffect(() => {
    if (!activeTab || activeTab.tracking?.enabled !== true) return;
    if (trackedTabImpressionsRef.current.has(activeTab.id)) return;

    trackedTabImpressionsRef.current.add(activeTab.id);
    trackMemberDayImpression(activeTab.tracking, pageName);
  }, [activeTab, pageName]);

  const handleTabPanelClick = (event: React.MouseEvent<HTMLDivElement>) => {
    const target = event.target instanceof Element ? event.target : null;
    if (target?.closest('a, button')) return;

    trackMemberDayClick(activeTab?.tracking, pageName);
  };

  return (
    <>
      {block.tabs.length ? (
        <div
          aria-label={block.title ?? 'Member Day sections'}
          className={styles.destinationTabs}
          role="tablist"
        >
          {block.tabs.map((tab) => {
            const isActive = tab.id === activeTab?.id;

            return (
              <button
                aria-controls={`${block.id}-${tab.id}-panel`}
                aria-selected={isActive}
                className={`${styles.destinationTabButton} ${
                  isActive ? styles.destinationTabActive : ''
                }`}
                id={`${block.id}-${tab.id}-tab`}
                key={tab.id}
                onClick={() => setActiveTabId(tab.id)}
                role="tab"
                type="button"
              >
                {tab.label ? renderPreviewText(tab.label) : null}
              </button>
            );
          })}
        </div>
      ) : null}
      <div
        aria-labelledby={
          activeTab ? `${block.id}-${activeTab.id}-tab` : undefined
        }
        className={styles.destinationCards}
        id={activeTab ? `${block.id}-${activeTab.id}-panel` : undefined}
        onClick={handleTabPanelClick}
        role={block.tabs.length ? 'tabpanel' : undefined}
      >
        {activeCards.map((card) => (
          <MemberDayTrackedBlock block={card} key={card.id}>
            <PromoCard
              block={card}
              contentLink={
                activeTab?.target
                  ? {
                      href: activeTab.target,
                      tracking: activeTab.tracking,
                    }
                  : undefined
              }
              presentation="destination"
            />
          </MemberDayTrackedBlock>
        ))}
      </div>
    </>
  );
};
