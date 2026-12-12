'use client'

import React, { useEffect, useState } from 'react'
import { useRowLabel } from '@payloadcms/ui'
import { useI18nLabel } from '@/components/admin/hooks/useI18nLabel'

type AudienceRef = string | number | { id?: string | number; name?: string; slug?: string }

type RowData = {
  audiences?: AudienceRef[] | null
}

/**
 * Resolve audience ids to human-readable names for the row label.
 *
 * Form state for a `hasMany` relationship is an array of ids — not populated
 * docs — so we fetch names on demand. All row labels mounting in the same
 * microtask coalesce into a single `?where[id][in]=...` request; resolved
 * names are cached at module scope and reused.
 */
const audienceNameById = new Map<number | string, string>()
const pendingIds = new Set<number | string>()
let pendingFetch: Promise<void> | null = null

const flushPendingIds = async (): Promise<void> => {
  if (pendingIds.size === 0) return
  const ids = [...pendingIds]
  pendingIds.clear()
  try {
    const params = new URLSearchParams()
    params.set('limit', String(ids.length))
    params.set('depth', '0')
    for (const id of ids) params.append('where[id][in][]', String(id))
    const res = await fetch(`/api/audiences?${params.toString()}`, { credentials: 'include' })
    if (!res.ok) return
    const data = (await res.json()) as { docs?: Array<Record<string, unknown>> }
    for (const doc of data.docs ?? []) {
      const id = doc.id as number | string | undefined
      if (id === undefined) continue
      const name =
        (typeof doc.name === 'string' && doc.name) ||
        (typeof doc.slug === 'string' && doc.slug) ||
        `#${id}`
      audienceNameById.set(id, name)
    }
  } catch {
    // Swallow — next render will fall back to `#id` and retry when the row re-mounts.
  }
}

const requestAudienceNames = (ids: Array<number | string>): Promise<void> => {
  const missing = ids.filter((id) => !audienceNameById.has(id))
  if (missing.length === 0) return Promise.resolve()
  for (const id of missing) pendingIds.add(id)
  if (!pendingFetch) {
    pendingFetch = new Promise<void>((resolve) => {
      queueMicrotask(() => {
        void flushPendingIds().finally(() => {
          pendingFetch = null
          resolve()
        })
      })
    })
  }
  return pendingFetch
}

const idOf = (ref: AudienceRef): number | string | null => {
  if (typeof ref === 'number' || typeof ref === 'string') return ref
  return ref.id ?? null
}

const populatedName = (ref: AudienceRef): string | null => {
  if (typeof ref === 'object' && ref) {
    return (
      (typeof ref.name === 'string' && ref.name) ||
      (typeof ref.slug === 'string' && ref.slug) ||
      null
    )
  }
  return null
}

const labelFor = (ref: AudienceRef): string => {
  const inline = populatedName(ref)
  if (inline) return inline
  const id = idOf(ref)
  if (id !== null) return audienceNameById.get(id) ?? `#${id}`
  return 'audience'
}

/**
 * Custom row label for `<name>AudVar` arrays. Renders the audiences targeted
 * by the row so the collapsed list reads like a switch/case ladder.
 */
export const AudienceVariantRowLabel: React.FC = () => {
  const { data, rowNumber } = useRowLabel<RowData>()
  // TODO(react-hooks): fresh array each render re-fires the effect below — wrap in useMemo after confirming
  // eslint-disable-next-line react-hooks/exhaustive-deps
  const audiences = Array.isArray(data?.audiences) ? data.audiences : []
  const index = (rowNumber ?? 0) + 1
  const [, bump] = useState(0)

  const overrideLabel = useI18nLabel({ en: 'Override', zh: '配置规则' })
  const noAudiencesLabel = useI18nLabel({ en: '(no audiences)', zh: '（未配置任何人群包）' })

  useEffect(() => {
    const needed = audiences
      .map(idOf)
      .filter((id): id is number | string => id !== null && !audienceNameById.has(id))
    if (needed.length === 0) return
    void requestAudienceNames(needed).then(() => bump((v) => v + 1))
  }, [audiences])

  if (audiences.length === 0) {
    return <span>{`${overrideLabel} ${index}: ${noAudiencesLabel}`}</span>
  }

  const names = audiences.map(labelFor).join(', ')
  return <span>{`${overrideLabel} ${index}: ${names}`}</span>
}
