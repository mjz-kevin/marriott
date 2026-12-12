'use client';

import React from 'react';

import { MemberDayLink } from './MemberDayLink';
import { renderPreviewText } from './PreviewText';

import type { MemberDayCta } from '../model/types';
import styles from '../styles/member-day.module.scss';

type Props = {
  cta: MemberDayCta;
  kind?: 'destination' | 'pill' | 'standard';
};

export const CtaButton: React.FC<Props> = ({ cta, kind = 'standard' }) => {
  if (!cta.label) return null;

  const className =
    kind === 'destination'
      ? styles.destinationCta
      : kind === 'pill'
      ? styles.ctaPill
      : cta.variant === 'secondary'
      ? styles.buttonSecondary
      : styles.buttonPrimary;

  return (
    <MemberDayLink
      className={className}
      disabled={cta.disabled}
      href={cta.target}
      tracking={cta.tracking}
    >
      {renderPreviewText(cta.label)}
      {kind === 'pill' ? <span aria-hidden="true">→</span> : null}
    </MemberDayLink>
  );
};
