import { renderHook, waitFor, act } from '@testing-library/react'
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

// Mock window.location.reload
const mockReload = vi.fn()
Object.defineProperty(window, 'location', {
  value: { reload: mockReload },
  writable: true,
})

import { useWorkflowStatusPoll } from '@/components/admin/hooks/useWorkflowStatusPoll'

describe('useWorkflowStatusPoll', () => {
  beforeEach(() => {
    mockFetch.mockReset()
    mockReload.mockReset()
    mockUseDocumentInfo.mockReturnValue({ collectionSlug: 'pages', id: 42 })
    mockUseConfig.mockReturnValue({ config: { routes: { api: '/api' } } })
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  it('returns workflowStatus and submittedById from the document API', async () => {
    mockFetch.mockResolvedValue({
      ok: true,
      json: async () => ({ workflowStatus: 'awaitingReview', submittedBy: 7 }),
    })

    const { result } = renderHook(() => useWorkflowStatusPoll())

    await waitFor(() => {
      expect(result.current.workflowStatus).toBe('awaitingReview')
    })
    expect(result.current.submittedById).toBe(7)
    expect(mockFetch).toHaveBeenCalledWith('/api/pages/42?depth=0&draft=true', {
      credentials: 'include',
    })
  })

  it('extracts submittedById from nested object', async () => {
    mockFetch.mockResolvedValue({
      ok: true,
      json: async () => ({ workflowStatus: 'draft', submittedBy: { id: 15 } }),
    })

    const { result } = renderHook(() => useWorkflowStatusPoll())

    await waitFor(() => {
      expect(result.current.submittedById).toBe(15)
    })
  })

  it('calls onTransition and reloads when transition matches', async () => {
    vi.useFakeTimers()

    // First call returns 'draft'
    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: async () => ({ workflowStatus: 'draft', submittedBy: null }),
    })

    const onTransition = vi.fn((prev: string, next: string) => {
      return prev === 'draft' && next === 'awaitingReview'
    })

    renderHook(() => useWorkflowStatusPoll({ onTransition }))

    // Flush initial fetch
    await vi.advanceTimersByTimeAsync(0)

    // Second call returns 'awaitingReview' — should trigger reload
    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: async () => ({ workflowStatus: 'awaitingReview', submittedBy: null }),
    })

    await vi.advanceTimersByTimeAsync(3100)

    expect(onTransition).toHaveBeenCalledWith('draft', 'awaitingReview')
    expect(mockReload).toHaveBeenCalled()
  })

  it('does not reload when onTransition returns false', async () => {
    vi.useFakeTimers()

    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: async () => ({ workflowStatus: 'draft', submittedBy: null }),
    })

    const onTransition = vi.fn(() => false)

    const { result } = renderHook(() => useWorkflowStatusPoll({ onTransition }))

    // Flush initial fetch + state update
    await act(async () => {
      await vi.advanceTimersByTimeAsync(10)
    })

    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: async () => ({ workflowStatus: 'inReview', submittedBy: null }),
    })

    // Advance past interval and flush state updates
    await act(async () => {
      await vi.advanceTimersByTimeAsync(3100)
    })

    expect(result.current.workflowStatus).toBe('inReview')
    expect(mockReload).not.toHaveBeenCalled()
  })

  it('does not poll when collectionSlug or id is missing', async () => {
    vi.useFakeTimers()
    mockUseDocumentInfo.mockReturnValue({ collectionSlug: null, id: null })

    const { result } = renderHook(() => useWorkflowStatusPoll())

    await vi.advanceTimersByTimeAsync(5000)

    expect(mockFetch).not.toHaveBeenCalled()
    expect(result.current.workflowStatus).toBe('')
  })

  it('handles fetch errors gracefully', async () => {
    mockFetch.mockRejectedValue(new Error('Network error'))

    const { result } = renderHook(() => useWorkflowStatusPoll())

    await waitFor(() => {
      expect(mockFetch).toHaveBeenCalledTimes(1)
    })

    expect(result.current.workflowStatus).toBe('')
    expect(result.current.submittedById).toBeNull()
  })
})
