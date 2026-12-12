'use client'

import { useCallback, useEffect, useRef, useState } from 'react'

const DEFAULT_INTERVAL_MS = 3000

type UsePollOptions<T> = {
  /**
   * Async fetcher that returns parsed data or null on failure.
   * Pass `null` to disable polling (e.g., when preconditions aren't met).
   */
  fetcher: (() => Promise<T | null>) | null
  /** Target interval in ms between start of consecutive fetches. Default: 3000 */
  intervalMs?: number
}

type UsePollResult<T> = {
  data: T | null
  /** Increments on each successful fetch — lets consumers detect freshness */
  fetchCount: number
}

/**
 * Generic polling hook using a setTimeout chain.
 * Guarantees at most one in-flight request at a time — under slow networks the
 * effective interval stretches rather than piling up concurrent requests.
 */
export function usePoll<T>({
  fetcher,
  intervalMs = DEFAULT_INTERVAL_MS,
}: UsePollOptions<T>): UsePollResult<T> {
  const [data, setData] = useState<T | null>(null)
  const [fetchCount, setFetchCount] = useState(0)
  const mountedRef = useRef(true)

  // Stable reference to the latest fetcher to avoid re-triggering the effect
  const fetcherRef = useRef(fetcher)
  useEffect(() => {
    fetcherRef.current = fetcher
  })

  const poll = useCallback(async () => {
    if (!mountedRef.current || !fetcherRef.current) return
    const result = await fetcherRef.current()
    if (mountedRef.current && result !== null) {
      setData(result)
      setFetchCount((c) => c + 1)
    }
  }, [])

  useEffect(() => {
    mountedRef.current = true
    if (!fetcher) return

    let timeoutId: ReturnType<typeof setTimeout>

    const run = async () => {
      const start = Date.now()
      await poll()
      if (mountedRef.current && fetcherRef.current) {
        const elapsed = Date.now() - start
        timeoutId = setTimeout(run, Math.max(0, intervalMs - elapsed))
      }
    }

    void run()

    return () => {
      mountedRef.current = false
      clearTimeout(timeoutId)
    }
    // Re-start polling when fetcher identity changes (null ↔ function) or interval changes
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [fetcher === null, intervalMs, poll])

  return { data, fetchCount }
}
