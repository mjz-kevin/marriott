import React from 'react';

import { renderPreviewText } from '../../primitives/PreviewText';

import type { MemberDayPromoFooterBlock } from '../../model/types';
import { CtaButton } from '../../primitives/CtaButton';
import styles from '../../styles/member-day.module.scss';

type Props = {
  block: MemberDayPromoFooterBlock;
};

export const PromoFooter: React.FC<Props> = ({ block }) => (
  <>
    {block.ctas?.length ? (
      <div className={styles.buttonRow}>
        {block.ctas.map((cta) => (
          <CtaButton cta={cta} key={cta.id} />
        ))}
      </div>
    ) : null}
    {block.heading ? (
      <p className={styles.finePrintHeading}>
        {renderPreviewText(block.heading)}
      </p>
    ) : null}
    {block.note ? (
      <p className={styles.finePrint}>{renderPreviewText(block.note)}</p>
    ) : null}
  </>
);
