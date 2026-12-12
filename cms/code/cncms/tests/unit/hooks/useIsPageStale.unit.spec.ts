import { renderHook } from '@testing-library/react'
import { describe, expect, it } from 'vitest'

import { useIsPageStale } from '@/components/admin/hooks/useIsPageStale'

describe('useIsPageStale', () => {
  it('returns false when workflowStatus is empty (initial)', () => {
    const { result } = renderHook(() => useIsPageStale(''))
    expect(result.current).toBe(false)
  })

  it('returns false when initial status is draft', () => {
    const { result, rerender } = renderHook(({ status }) => useIsPageStale(status), {
      initialProps: { status: 'draft' },
    })
    expect(result.current).toBe(false)

    // Even if it transitions to something else, not stale (started editable)
    rerender({ status: 'awaitingReview' })
    expect(result.current).toBe(false)
  })

  it('returns false when initial status is awaitingReview and stays there', () => {
    const { result } = renderHook(() => useIsPageStale('awaitingReview'))
    expect(result.current).toBe(false)
  })

  it('returns true when awaitingReview transitions to draft', () => {
    const { result, rerender } = renderHook(({ status }) => useIsPageStale(status), {
      initialProps: { status: 'awaitingReview' },
    })
    expect(result.current).toBe(false)

    rerender({ status: 'draft' })
    expect(result.current).toBe(true)
  })

  it('returns true when inReview transitions to draft', () => {
    const { result, rerender } = renderHook(({ status }) => useIsPageStale(status), {
      initialProps: { status: 'inReview' },
    })
    expect(result.current).toBe(false)

    rerender({ status: 'draft' })
    expect(result.current).toBe(true)
  })

  it('returns true when awaitingReview transitions to inReview', () => {
    const { result, rerender } = renderHook(({ status }) => useIsPageStale(status), {
      initialProps: { status: 'awaitingReview' },
    })
    expect(result.current).toBe(false)

    rerender({ status: 'inReview' })
    expect(result.current).toBe(true)
  })

  it('returns true when awaitingReview transitions to approved', () => {
    const { result, rerender } = renderHook(({ status }) => useIsPageStale(status), {
      initialProps: { status: 'awaitingReview' },
    })
    expect(result.current).toBe(false)

    rerender({ status: 'approved' })
    expect(result.current).toBe(true)
  })

  it('returns true when inReview transitions to approved', () => {
    const { result, rerender } = renderHook(({ status }) => useIsPageStale(status), {
      initialProps: { status: 'inReview' },
    })
    expect(result.current).toBe(false)

    rerender({ status: 'approved' })
    expect(result.current).toBe(true)
  })

  it('returns false when inReview transitions to unhandled state', () => {
    const { result, rerender } = renderHook(({ status }) => useIsPageStale(status), {
      initialProps: { status: 'inReview' },
    })
    expect(result.current).toBe(false)

    rerender({ status: 'published' })
    expect(result.current).toBe(false)
  })

  it('captures only the first non-empty status as initial', () => {
    const { result, rerender } = renderHook(({ status }) => useIsPageStale(status), {
      initialProps: { status: '' },
    })
    expect(result.current).toBe(false)

    // First non-empty status captured
    rerender({ status: 'awaitingReview' })
    expect(result.current).toBe(false)

    // Transition to draft → stale
    rerender({ status: 'draft' })
    expect(result.current).toBe(true)
  })
})
