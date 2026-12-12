import React from 'react';

import { renderPreviewText } from '../../primitives/PreviewText';

import type { MemberDayCouponCardBlock } from '../../model/types';
import styles from '../../styles/member-day.module.scss';

type Props = {
  block: MemberDayCouponCardBlock;
  className?: string;
};

export const CouponCard: React.FC<Props> = ({ block, className }) => (
  <article className={[styles.couponCard, className].filter(Boolean).join(' ')}>
    <div className={styles.couponCardMain}>
      {block.amount ? (
        <strong className={styles.couponCardAmount}>
          {block.currencySymbol ? (
            <span className={styles.couponCardCurrency}>
              {renderPreviewText(block.currencySymbol)}
            </span>
          ) : null}
          <span className={styles.couponCardValue}>
            {renderPreviewText(block.amount)}
          </span>
        </strong>
      ) : null}
      {block.threshold ? (
        <p className={styles.couponCardThreshold}>
          {renderPreviewText(block.threshold)}
        </p>
      ) : null}
    </div>
    <span aria-hidden="true" className={styles.couponCardDivider} />
    {block.label ? (
      <p className={styles.couponCardLabel}>{renderPreviewText(block.label)}</p>
    ) : null}
  </article>
);
