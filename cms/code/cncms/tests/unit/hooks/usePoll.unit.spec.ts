import { renderHook, waitFor, act } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'

import { usePoll } from '@/components/admin/hooks/usePoll'

describe('usePoll', () => {
  afterEach(() => {
    vi.useRealTimers()
  })

  it('calls fetcher immediately on mount', async () => {
    const fetcher = vi.fn().mockResolvedValue({ value: 'first' })

    const { result } = renderHook(() => usePoll({ fetcher, intervalMs: 100_000 }))

    await waitFor(() => {
      expect(result.current.data).toEqual({ value: 'first' })
    })
    expect(fetcher).toHaveBeenCalledTimes(1)
    expect(result.current.fetchCount).toBe(1)
  })

  it('schedules next poll only after current fetch completes (setTimeout chain)', async () => {
    vi.useFakeTimers()

    let resolveFirst!: (val: { count: number }) => void
    const fetcher = vi
      .fn()
      .mockImplementationOnce(
        () =>
          new Promise<{ count: number }>((r) => {
            resolveFirst = r
          }),
      )
      .mockResolvedValue({ count: 2 })

    renderHook(() => usePoll({ fetcher, intervalMs: 1000 }))

    // First call happens immediately
    await vi.advanceTimersByTimeAsync(0)
    expect(fetcher).toHaveBeenCalledTimes(1)

    // Advance time well past interval — second call should NOT fire (first still pending)
    await vi.advanceTimersByTimeAsync(3000)
    expect(fetcher).toHaveBeenCalledTimes(1)

    // Resolve the first call (was pending for 3000ms, longer than intervalMs of 1000)
    await act(async () => {
      resolveFirst({ count: 1 })
    })

    // Since elapsed (3000ms) > intervalMs (1000ms), next poll fires immediately (delay = 0)
    await vi.advanceTimersByTimeAsync(0)
    expect(fetcher).toHaveBeenCalledTimes(2)
  })

  it('does not update state when fetcher returns null', async () => {
    const fetcher = vi.fn().mockResolvedValue(null)

    const { result } = renderHook(() => usePoll({ fetcher, intervalMs: 100_000 }))

    await waitFor(() => {
      expect(fetcher).toHaveBeenCalledTimes(1)
    })
    expect(result.current.data).toBeNull()
    expect(result.current.fetchCount).toBe(0)
  })

  it('disables polling when fetcher is null', async () => {
    vi.useFakeTimers()

    const { result } = renderHook(() => usePoll<{ v: number }>({ fetcher: null }))

    await vi.advanceTimersByTimeAsync(10000)

    expect(result.current.data).toBeNull()
    expect(result.current.fetchCount).toBe(0)
  })

  it('stops polling on unmount', async () => {
    vi.useFakeTimers()

    const fetcher = vi.fn().mockResolvedValue({ ok: true })

    const { unmount } = renderHook(() => usePoll({ fetcher, intervalMs: 1000 }))

    await vi.advanceTimersByTimeAsync(0)
    expect(fetcher).toHaveBeenCalledTimes(1)

    unmount()

    await vi.advanceTimersByTimeAsync(5000)
    expect(fetcher).toHaveBeenCalledTimes(1)
  })

  it('uses custom intervalMs', async () => {
    vi.useFakeTimers()

    const fetcher = vi.fn().mockResolvedValue({ v: 1 })

    renderHook(() => usePoll({ fetcher, intervalMs: 5000 }))

    // First call immediate
    await vi.advanceTimersByTimeAsync(0)
    expect(fetcher).toHaveBeenCalledTimes(1)

    // Advance 3s — not enough for next poll
    await vi.advanceTimersByTimeAsync(3000)
    expect(fetcher).toHaveBeenCalledTimes(1)

    // Advance past 5s
    await vi.advanceTimersByTimeAsync(2100)
    expect(fetcher).toHaveBeenCalledTimes(2)
  })

  it('subtracts fetch duration from wait to maintain target cadence', async () => {
    vi.useFakeTimers()

    // Simulate a fetch that takes 800ms
    const fetcher = vi.fn().mockImplementation(
      () =>
        new Promise((resolve) => {
          setTimeout(() => resolve({ v: 1 }), 800)
        }),
    )

    renderHook(() => usePoll({ fetcher, intervalMs: 3000 }))

    // First call fires immediately
    await vi.advanceTimersByTimeAsync(0)
    expect(fetcher).toHaveBeenCalledTimes(1)

    // Advance 800ms to complete the fetch
    await vi.advanceTimersByTimeAsync(800)

    // Next poll should be scheduled for 3000 - 800 = 2200ms after fetch completes
    // Advance 2100ms — not yet
    await vi.advanceTimersByTimeAsync(2100)
    expect(fetcher).toHaveBeenCalledTimes(1)

    // Advance 200ms more (total 2300ms after fetch) — should fire
    await vi.advanceTimersByTimeAsync(200)
    expect(fetcher).toHaveBeenCalledTimes(2)
  })
})
