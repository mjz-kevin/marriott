import React from 'react';

import { renderPreviewText } from '../primitives/PreviewText';

import type { MemberDaySection, MemberDayViewModel } from '../model/types';
import { Footer } from '../blocks/Footer/Footer';
import { Hero } from '../blocks/Hero/Hero';
import { MarriottBridgeInitializer } from './MarriottBridgeInitializer';
import { MemberDayTrackedBlock } from './MemberDayImpressionTracker';
import { MemberDayTrackingProvider } from './MemberDayTrackingProvider';
import { NavigationBanner } from '../blocks/NavigationBanner/NavigationBanner';
import { PromoBanner } from '../blocks/PromoBanner/PromoBanner';
import styles from '../styles/member-day.module.scss';

type Props = {
  page: MemberDayViewModel;
  showDiagnostics?: boolean;
};

const renderSection = (section: MemberDaySection, showDiagnostics: boolean) => {
  switch (section.kind) {
    case 'campaign-info-bar':
      return null;
    case 'footer':
      return <Footer block={section} key={section.id} />;
    case 'hero':
      return <Hero block={section} key={section.id} />;
    case 'navigation-banner':
      return <NavigationBanner block={section} key={section.id} />;
    case 'promo-banner':
      return <PromoBanner block={section} key={section.id} />;
    case 'unsupported':
      return showDiagnostics ? (
        <section className={styles.unsupportedSection} key={section.id}>
          {renderPreviewText(
            `Unmapped Member Day section: ${section.sourceBlockType}`
          )}
        </section>
      ) : null;
  }
};

export const MemberDayRenderer: React.FC<Props> = ({
  page,
  showDiagnostics = false,
}) => {
  const pageBackgroundColor = page.theme.pageBackgroundColor ?? '#fb9476';

  const pageStyle = {
    '--member-day-page-bg': pageBackgroundColor,
    '--member-day-section-bg':
      page.theme.sectionBackgroundColor ?? pageBackgroundColor,
    '--member-day-content-bg': page.theme.contentBackgroundColor ?? '#ffffff',
    '--member-day-card-bg': page.theme.cardBackgroundColor ?? '#fff6ee',
    '--member-day-accent': page.theme.accentColor ?? '#ff7956',
    '--member-day-text': page.theme.primaryTextColor ?? '#ffffff',
  } as React.CSSProperties;

  return (
    <main className={styles.pageRoot} style={pageStyle}>
      <MarriottBridgeInitializer />
      <div className={styles.mobileCanvas} data-member-day-page={page.slug}>
        <MemberDayTrackingProvider
          pageName={page.title || page.slug || 'Member Day'}
          pageTracking={page.tracking}
        >
          {page.sections.map((section) => {
            const renderedSection = renderSection(section, showDiagnostics);
            if (!renderedSection) return null;

            return (
              <MemberDayTrackedBlock block={section} key={section.id}>
                {renderedSection}
              </MemberDayTrackedBlock>
            );
          })}
        </MemberDayTrackingProvider>
      </div>
      {showDiagnostics && page.diagnostics?.length ? (
        <aside className={styles.diagnostics}>
          {page.diagnostics.map((item) => (
            <p key={`${item.code}:${item.path.join('.')}`}>
              {renderPreviewText(item.message)}
            </p>
          ))}
        </aside>
      ) : null}
    </main>
  );
};
