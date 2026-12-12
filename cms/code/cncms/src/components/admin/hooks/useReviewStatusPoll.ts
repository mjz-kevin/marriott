'use client'

import { useConfig, useDocumentInfo } from '@payloadcms/ui'
import { useCallback } from 'react'

import { usePoll } from './usePoll'

type ReviewStatusData = {
  reviewStatus: string
  feedback: Array<{ topic: string }>
}

/**
 * Polls the review REST API for reviewStatus and feedback.
 * Uses setTimeout chain to prevent request pileup under slow networks.
 */
export function useReviewStatusPoll() {
  const { collectionSlug, id } = useDocumentInfo()
  const {
    config: {
      routes: { api },
    },
  } = useConfig()

  const fetcher = useCallback(async (): Promise<ReviewStatusData | null> => {
    if (!collectionSlug || !id) return null
    try {
      const res = await fetch(`${api}/reviews/related/${collectionSlug}/${id}`, {
        credentials: 'include',
      })
      if (!res.ok) return null

      const review = await res.json()
      const reviewStatus: string = review?.reviewStatus ?? review?.status ?? ''
      const feedback: Array<{ topic: string }> = Array.isArray(review?.feedback)
        ? review.feedback
        : []

      return { reviewStatus, feedback }
    } catch {
      return null
    }
  }, [collectionSlug, id, api])

  const isEnabled = !!collectionSlug && !!id
  const { data } = usePoll<ReviewStatusData>({
    fetcher: isEnabled ? fetcher : null,
  })

  return {
    reviewStatus: data?.reviewStatus ?? '',
    feedback: data?.feedback ?? [],
  }
}
