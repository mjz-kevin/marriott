import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'

import type { CampaignPageSection, CampaignPageViewModel } from '../model/types'
import { Footer } from '../blocks/Footer/Footer'
import { Hero } from '../blocks/Hero/Hero'
import { NavigationBanner } from '../blocks/NavigationBanner/NavigationBanner'
import { PromoBanner } from '../blocks/PromoBanner/PromoBanner'
import styles from '../styles/campaign-page.module.css'

type Props = {
  page: CampaignPageViewModel
  showDiagnostics?: boolean
}

const renderSection = (section: CampaignPageSection, showDiagnostics: boolean) => {
  switch (section.kind) {
    case 'campaign-info-bar':
      return null
    case 'footer':
      return <Footer block={section} key={section.id} />
    case 'hero':
      return <Hero block={section} key={section.id} />
    case 'navigation-banner':
      return <NavigationBanner block={section} key={section.id} />
    case 'promo-banner':
      return <PromoBanner block={section} key={section.id} />
    case 'unsupported':
      return showDiagnostics ? (
        <section className={styles.unsupportedSection} key={section.id}>
          {renderPreviewText(`Unmapped campaign section: ${section.sourceBlockType}`)}
        </section>
      ) : null
  }
}

export const CampaignPageRenderer: React.FC<Props> = ({ page, showDiagnostics = false }) => {
  const pageStyle = {
    '--campaign-page-bg': page.theme.pageBackgroundColor ?? '#fb9476',
    '--campaign-section-bg': page.theme.sectionBackgroundColor ?? '#ffa282',
    '--campaign-content-bg': page.theme.contentBackgroundColor ?? '#ffffff',
    '--campaign-card-bg': page.theme.cardBackgroundColor ?? '#fff6ee',
    '--campaign-accent': page.theme.accentColor ?? '#ff7956',
    '--campaign-text': page.theme.primaryTextColor ?? '#ffffff',
  } as React.CSSProperties

  return (
    <main className={styles.pageRoot} style={pageStyle}>
      <div className={styles.mobileCanvas} data-campaign-page={page.slug}>
        {page.sections.map((section) => renderSection(section, showDiagnostics))}
      </div>
      {showDiagnostics && page.diagnostics?.length ? (
        <aside className={styles.diagnostics}>
          {page.diagnostics.map((item) => (
            <p key={`${item.code}:${item.path.join('.')}`}>{renderPreviewText(item.message)}</p>
          ))}
        </aside>
      ) : null}
    </main>
  )
}
