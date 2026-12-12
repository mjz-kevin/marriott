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
  const imageUrl = resolveMediaURL(block.image)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Footer Image"
      path={context.path}
      slug="footer-image"
    >
      <div className={styles.footerImagePreview}>
        {imageUrl ? (
          <PreviewImage alt="Footer" src={imageUrl} />
        ) : (
          <span>No footer image configured.</span>
        )}
      </div>
    </PreviewBlockFrame>
  )
}

export const footerImagePreviewModule: PreviewBlockModule = {
  slug: 'footer-image',
  label: 'Footer Image',
  category: 'Common Layout',
  status: 'specific',
  Component,
}
