import { renderHook, waitFor } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

// Mock @payloadcms/ui hooks
const mockUseDocumentInfo = vi.fn()
const mockUseConfig = vi.fn()

vi.mock('@payloadcms/ui', () => ({
  useDocumentInfo: () => mockUseDocumentInfo(),
  useConfig: () => mockUseConfig(),
}))

// Mock global fetch
const mockFetch = vi.fn()
vi.stubGlobal('fetch', mockFetch)

import { useReviewStatusPoll } from '@/components/admin/hooks/useReviewStatusPoll'

describe('useReviewStatusPoll', () => {
  beforeEach(() => {
    mockFetch.mockReset()
    mockUseDocumentInfo.mockReturnValue({ collectionSlug: 'pages', id: 42 })
    mockUseConfig.mockReturnValue({ config: { routes: { api: '/api' } } })
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  it('returns reviewStatus and feedback from the review API', async () => {
    mockFetch.mockResolvedValue({
      ok: true,
      json: async () => ({
        reviewStatus: 'changesRequested',
        feedback: [{ topic: 'Fix typo' }, { topic: 'Add image' }],
      }),
    })

    const { result } = renderHook(() => useReviewStatusPoll())

    await waitFor(() => {
      expect(result.current.reviewStatus).toBe('changesRequested')
    })
    expect(result.current.feedback).toEqual([{ topic: 'Fix typo' }, { topic: 'Add image' }])
    expect(mockFetch).toHaveBeenCalledWith('/api/reviews/related/pages/42', {
      credentials: 'include',
    })
  })

  it('falls back to status field if reviewStatus is missing', async () => {
    mockFetch.mockResolvedValue({
      ok: true,
      json: async () => ({ status: 'initialized', feedback: [] }),
    })

    const { result } = renderHook(() => useReviewStatusPoll())

    await waitFor(() => {
      expect(result.current.reviewStatus).toBe('initialized')
    })
  })

  it('returns empty feedback when not an array', async () => {
    mockFetch.mockResolvedValue({
      ok: true,
      json: async () => ({ reviewStatus: 'approved', feedback: null }),
    })

    const { result } = renderHook(() => useReviewStatusPoll())

    await waitFor(() => {
      expect(result.current.reviewStatus).toBe('approved')
    })
    expect(result.current.feedback).toEqual([])
  })

  it('does not poll when collectionSlug or id is missing', async () => {
    vi.useFakeTimers()
    mockUseDocumentInfo.mockReturnValue({ collectionSlug: null, id: null })

    const { result } = renderHook(() => useReviewStatusPoll())

    await vi.advanceTimersByTimeAsync(5000)

    expect(mockFetch).not.toHaveBeenCalled()
    expect(result.current.reviewStatus).toBe('')
    expect(result.current.feedback).toEqual([])
  })

  it('handles fetch errors gracefully', async () => {
    mockFetch.mockRejectedValue(new Error('Network error'))

    const { result } = renderHook(() => useReviewStatusPoll())

    await waitFor(() => {
      expect(mockFetch).toHaveBeenCalledTimes(1)
    })

    expect(result.current.reviewStatus).toBe('')
    expect(result.current.feedback).toEqual([])
  })

  it('polls repeatedly with setTimeout chain', async () => {
    vi.useFakeTimers()

    mockFetch.mockResolvedValue({
      ok: true,
      json: async () => ({ reviewStatus: 'initialized', feedback: [] }),
    })

    renderHook(() => useReviewStatusPoll())

    await vi.advanceTimersByTimeAsync(0)
    expect(mockFetch).toHaveBeenCalledTimes(1)

    await vi.advanceTimersByTimeAsync(3100)
    expect(mockFetch).toHaveBeenCalledTimes(2)

    await vi.advanceTimersByTimeAsync(3100)
    expect(mockFetch).toHaveBeenCalledTimes(3)
  })
})
