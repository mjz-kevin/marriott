'use client'

import { useConfig, useDocumentInfo } from '@payloadcms/ui'
import { useCallback, useEffect, useRef } from 'react'

import { usePoll } from './usePoll'

type DocumentStatusData = {
  workflowStatus: string
  submittedById: number | null
}

type UseDocumentStatusPollOptions = {
  /**
   * Called with (prevStatus, newStatus) before state update.
   * Return true to trigger window.location.reload() and skip the state update.
   */
  onTransition?: (prev: string, next: string) => boolean
}

/**
 * Polls the document REST API for workflowStatus and submittedBy.
 * Uses setTimeout chain to prevent request pileup under slow networks.
 */
export function useWorkflowStatusPoll(options?: UseDocumentStatusPollOptions) {
  const { collectionSlug, id } = useDocumentInfo()
  const {
    config: {
      routes: { api },
    },
  } = useConfig()

  const prevStatusRef = useRef<string>('')
  const onTransitionRef = useRef(options?.onTransition)
  useEffect(() => {
    onTransitionRef.current = options?.onTransition
  })

  const fetcher = useCallback(async (): Promise<DocumentStatusData | null> => {
    if (!collectionSlug || !id) return null
    try {
      const res = await fetch(`${api}/${collectionSlug}/${id}?depth=0&draft=true`, {
        credentials: 'include',
      })
      if (!res.ok) return null

      const doc = await res.json()
      const newStatus: string = doc.workflowStatus ?? ''

      // Check transition before updating state — allows reload without flash
      if (onTransitionRef.current?.(prevStatusRef.current, newStatus)) {
        prevStatusRef.current = newStatus
        window.location.reload()
        // Return null to skip state update (page is reloading)
        return null
      }

      prevStatusRef.current = newStatus

      const sb = doc.submittedBy
      const submittedById = typeof sb === 'number' ? sb : (sb?.id ?? null)

      return { workflowStatus: newStatus, submittedById }
    } catch {
      return null
    }
  }, [collectionSlug, id, api])

  const isEnabled = !!collectionSlug && !!id
  const { data } = usePoll<DocumentStatusData>({
    fetcher: isEnabled ? fetcher : null,
  })

  // Sync prevStatusRef when data arrives (handles initial mount)
  useEffect(() => {
    if (data) {
      prevStatusRef.current = data.workflowStatus
    }
  }, [data])

  return {
    workflowStatus: data?.workflowStatus ?? '',
    submittedById: data?.submittedById ?? null,
  }
}
