'use client';

import {
  BenefitCardStatus,
  BenefitStoreState,
  useBenefitStore,
} from '../../stores';
import { MemberTier, applyTemplate, isRecord } from '../../utils';

import { ArrowDown } from '../../atoms/Icons/ArrowDown';
import { CmsPageRenderingContext } from '@marriott/shared-cms-renderer';
import { PromoBannerBlock } from './block-data';
import clsx from 'clsx';
import { pushTrackingBlock } from '../../atoms/Tracking/Component';
import styles from './BenefitCard.module.scss';
import { useEffect } from 'react';

export type TemplatedLabelBlock = {
  blockType?: string;
  template?: string;
  fallbacks?: readonly { token?: string; value?: string | null }[];
};

function benefitCardHeaderSurfaceClass(tier: MemberTier | undefined): string {
  const style = styles[`${tier}Tier`];
  if (style) {
    return style;
  }
  return styles.defaultTier;
}

export function BenefitCardView({
  remain,
  cardStatus,
  item,
  isCurrentTier,
  headerClassname,
  cardTierName,
  cardLevel,
}: {
  item: PromoBannerBlock;
  cardStatus: BenefitCardStatus;
  remain: number | null;
  headerClassname: string;
  isCurrentTier: boolean;
  cardTierName: string;
  cardLevel: string;
  pageContext?: CmsPageRenderingContext;
}) {
  const store = useBenefitStore<BenefitStoreState>((state) => state);

  useEffect(() => {
    if (
      cardStatus === BenefitCardStatus.None ||
      item.blockType !== 'benefit-card'
    ) {
      return;
    }
    store.setClaimedCardInfo({
      status: cardStatus,
      remainDays: remain,
      cardLevel: cardLevel,
    });
  }, [cardStatus, item.blockType]);
  if (!isRecord(item) || item.blockType !== 'benefit-card') return null;
  const nested = item.layout;
  if (!Array.isArray(nested)) return null;
  let eyebrow = '';
  let cardTitle = '';
  const lines: string[] = [];
  for (const row of nested) {
    if (!isRecord(row)) continue;
    if (row.blockType === 'card-header') {
      cardTitle = typeof row.title === 'string' ? row.title : '';
      eyebrow = typeof row.eyebrow === 'string' ? row.eyebrow : '';
    }
    if (row.blockType === 'card-content' && Array.isArray(row.content)) {
      for (const cell of row.content) {
        if (!isRecord(cell) || cell.blockType !== 'templated-label') continue;
        const tl = cell as TemplatedLabelBlock;
        const template = typeof tl.template === 'string' ? tl.template : '';
        if (template) lines.push(applyTemplate(template, tl.fallbacks));
      }
    }
  }

  const ctaRaw = item.cta as Record<string, any>;
  const hasCardHeader = Boolean(eyebrow || cardTitle);
  const isExpanded = store.isExpanded;
  const claimedCard = store.claimedCardInfo;
  const headerCls = benefitCardHeaderSurfaceClass(
    headerClassname as MemberTier
  );

  const onExpandClick = (label: string) => {
    store.setExpanded(!isExpanded);
    if (item.tracking) {
      pushTrackingBlock({
        ...item.tracking,
        label: label || '',
      });
    }
  };
  return (
    <article className={styles.card}>
      {hasCardHeader ? (
        <div className={clsx(styles.cardHeader, headerCls)}>
          <div className={styles.pickWrap}>
            {cardStatus !== BenefitCardStatus.None && (
              <>
                {claimedCard?.status === BenefitCardStatus.Eligible ? (
                  <span className={styles.pickable}>可领取</span>
                ) : claimedCard?.status === BenefitCardStatus.Claimed ? (
                  <span className={styles.pickable}>已领取</span>
                ) : null}
              </>
            )}
          </div>

          <div className={styles.cardHeaderContent}>
            <div className={styles.cardEyebrow}>
              {isCurrentTier
                ? `当前等级 尊贵${cardTierName}会员`
                : `尊贵${cardTierName}会员`}
            </div>
            <div className={styles.cardTitleBox}>
              <div className={styles.cardTitle}>{cardTitle}</div>
              {claimedCard?.status === BenefitCardStatus.Claimed &&
              claimedCard?.cardLevel === cardLevel ? (
                <div className={styles.benefitRemain}>
                  剩余{claimedCard?.remainDays}天
                </div>
              ) : null}
            </div>
          </div>
        </div>
      ) : null}
      <div className={styles.cardMain}>
        <ul
          className={`${styles.cardBody} ${
            !isExpanded ? styles.cardBodyCollapsed : ''
          }`}
        >
          {lines.map((line, i) => (
            <li key={`${line}-${i}`}>{line}</li>
          ))}
        </ul>
        {
          <div
            className={styles.cardCta}
            onClick={() => onExpandClick(ctaRaw?.label || '')}
          >
            <div className={styles.cardCtaLink}>
              <span className={styles.cardCtaLabel}>
                {ctaRaw?.label}
                <span className={isExpanded ? styles.arrowUp : ''}>
                  <ArrowDown />
                </span>
              </span>
            </div>
          </div>
        }
      </div>
    </article>
  );
}
