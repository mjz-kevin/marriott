import React from 'react'

import { extractPlainText } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const text = extractPlainText(block.disclaimerText) ?? 'No disclaimer text configured.'

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Footer Disclaimer Text"
      path={context.path}
      slug="footer-disclaimer-text"
    >
      <p className={styles.footerDisclaimerPreview}>{renderPreviewText(text)}</p>
    </PreviewBlockFrame>
  )
}

export const footerDisclaimerTextPreviewModule: PreviewBlockModule = {
  slug: 'footer-disclaimer-text',
  label: 'Footer Disclaimer Text',
  category: 'Common Layout',
  status: 'specific',
  Component,
}
