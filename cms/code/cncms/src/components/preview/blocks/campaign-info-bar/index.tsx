import React from 'react'

import { extractPlainText, resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const logoUrl = resolveMediaURL(block.logo)
  const content = Array.isArray(block.content) ? (block.content as PreviewBlockLike[]) : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Campaign Info Bar"
      path={context.path}
      slug="campaign-info-bar"
    >
      <div aria-label="Campaign info bar" className={styles.campaignInfoBar} role="group">
        <span className={styles.campaignInfoBarLogo}>
          {logoUrl ? (
            <PreviewImage alt="Campaign info logo" src={logoUrl} />
          ) : (
            <span
              aria-label="No campaign info logo configured"
              className={styles.campaignInfoBarLogoFallback}
              role="img"
            />
          )}
        </span>
        {content.length === 0 ? (
          <span className={styles.campaignInfoBarText}>No content configured</span>
        ) : (
          content.map((item, index) => {
            if (item.blockType === 'camp-info-bar-text') {
              const text = extractPlainText(item.text)
              return (
                <span className={styles.campaignInfoBarText} key={item.id ?? index}>
                  {renderPreviewText(text ?? 'No text configured')}
                </span>
              )
            }

            if (item.blockType === 'camp-info-bar-cta') {
              const label =
                typeof item.text === 'string' && item.text.trim()
                  ? item.text.trim()
                  : typeof item.label === 'string' && item.label.trim()
                    ? item.label.trim()
                    : null
              const url =
                typeof item.target === 'string' && item.target.trim()
                  ? item.target.trim()
                  : typeof item.url === 'string' && item.url.trim()
                    ? item.url.trim()
                    : null
              return (
                <span className={styles.campaignInfoBarTooltipWrap} key={item.id ?? index}>
                  <button
                    className={styles.campaignInfoBarCta}
                    title={url ?? undefined}
                    type="button"
                  >
                    {renderPreviewText(label ?? 'CTA button')}
                  </button>
                  {url ? (
                    <span className={styles.campaignInfoBarTooltip}>{renderPreviewText(url)}</span>
                  ) : null}
                </span>
              )
            }

            return null
          })
        )}
      </div>
    </PreviewBlockFrame>
  )
}

export const campaignInfoBarPreviewModule: PreviewBlockModule = {
  slug: 'campaign-info-bar',
  label: 'Campaign Info Bar',
  category: 'Campaign',
  status: 'specific',
  Component,
}
