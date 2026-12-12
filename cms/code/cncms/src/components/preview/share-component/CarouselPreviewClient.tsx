'use client'

import React from 'react'

import { usePreviewInteraction } from '@/components/preview/core/PreviewInteractionProvider'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'

type Props = {
  children: React.ReactNode[]
  stateKey: string
}

export const CarouselPreviewClient: React.FC<Props> = ({ children, stateKey }) => {
  const { getValue, setValue } = usePreviewInteraction()
  const slideCount = children.length
  const storedIndex = getValue(stateKey, 0)
  const activeIndex = slideCount ? Math.min(storedIndex, slideCount - 1) : 0
  const activeSlide = children[activeIndex]
  const canGoPrevious = activeIndex > 0
  const canGoNext = activeIndex < slideCount - 1

  const goToPrevious = () => {
    if (canGoPrevious) setValue(stateKey, activeIndex - 1)
  }

  const goToNext = () => {
    if (canGoNext) setValue(stateKey, activeIndex + 1)
  }

  if (!activeSlide) return null

  return (
    <div className={styles.carouselPreview}>
      <div className={styles.carouselViewport}>{activeSlide}</div>
      <div className={styles.carouselControls}>
        <button
          aria-label="Previous slide"
          className={styles.carouselButton}
          disabled={!canGoPrevious}
          onClick={goToPrevious}
          type="button"
        >
          Previous
        </button>
        <span className={styles.carouselIndicator}>
          {renderPreviewText(`Slide ${activeIndex + 1} of ${slideCount}`)}
        </span>
        <button
          aria-label="Next slide"
          className={styles.carouselButton}
          disabled={!canGoNext}
          onClick={goToNext}
          type="button"
        >
          Next
        </button>
      </div>
    </div>
  )
}
