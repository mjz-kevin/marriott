'use client'

import { useEffect, useRef, useState } from 'react'

/**
 * Tracks whether the page is stale based on workflowStatus transitions.
 *
 * Returns true when the page was loaded in a read-only workflow state
 * (awaitingReview or inReview) and has since transitioned externally:
 * - awaitingReview → draft (recall from another tab)
 * - awaitingReview → inReview (reviewer started)
 * - inReview → draft (reviewer requested changes)
 * - inReview → approved (reviewer approved)
 */
export function useIsPageStale(workflowStatus: string): boolean {
  const [initialStatus, setInitialStatus] = useState<string>('')
  const capturedRef = useRef(false)

  // Capture the first non-empty polled status
  useEffect(() => {
    if (!capturedRef.current && workflowStatus) {
      capturedRef.current = true
      setInitialStatus(workflowStatus)
    }
  }, [workflowStatus])

  // Not stale if we haven't captured initial status yet, or status hasn't changed
  if (!initialStatus || initialStatus === workflowStatus) return false

  // Stale when loaded at a read-only state and status changed externally
  if (initialStatus === 'awaitingReview') {
    return (
      workflowStatus === 'draft' || workflowStatus === 'inReview' || workflowStatus === 'approved'
    )
  }
  if (initialStatus === 'inReview') {
    return workflowStatus === 'draft' || workflowStatus === 'approved'
  }

  return false
}
