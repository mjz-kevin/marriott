import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const imageUrl = resolveMediaURL(block.backgroundImage)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Footer Background Image"
      path={context.path}
      slug="footer-background-image"
    >
      <div className={styles.footerBackgroundPreview}>
        {imageUrl ? (
          <PreviewImage alt="Footer background" src={imageUrl} />
        ) : (
          <span>No footer background image configured.</span>
        )}
      </div>
    </PreviewBlockFrame>
  )
}

export const footerBackgroundImagePreviewModule: PreviewBlockModule = {
  slug: 'footer-background-image',
  label: 'Footer Background Image',
  category: 'Common Layout',
  status: 'specific',
  Component,
}
