'use client'

import React, { useState } from 'react'
import { usePathname, useRouter, useSearchParams } from 'next/navigation'
import { resolveI18nLabel } from '@/utilities/resolveI18nLabel'

export type AudienceOption = {
  id: number | string
  label: string
}

const NO_AUDIENCE_VALUE = ''
const AUD_PARAM = 'aud'
const SKIP_PARAM = 'skipAud'

const i18n = {
  skipAudienceMatching: { en: 'Skip audience matching', zh: '忽略匹配人群包' },
  noAudienceMatched: { en: '(No audience matched)', zh: '（无匹配人群包）' },
  previewAsAudience: { en: 'Preview as audience', zh: '以人群包身份预览' },
  addAudience: { en: 'Add audience', zh: '添加人群包' },
  removeAudience: { en: 'Remove audience', zh: '移除人群包' },
}

const t = (label: Record<string, string>) => resolveI18nLabel(label)

const parseUrlAud = (raw: string | null): string[] => {
  if (!raw) return ['']
  const parts = raw
    .split(',')
    .map((s) => s.trim())
    .filter((s) => s.length > 0)
  return parts.length > 0 ? parts : ['']
}

const parseUrlSkip = (raw: string | null): boolean => raw === '1' || raw === 'true'

export const PreviewAudiencePicker: React.FC<{ audiences: AudienceOption[] }> = ({ audiences }) => {
  const router = useRouter()
  const pathname = usePathname()
  const searchParams = useSearchParams()

  const [rows, setRows] = useState<string[]>(() => parseUrlAud(searchParams.get(AUD_PARAM)))
  const [skip, setSkip] = useState<boolean>(() => parseUrlSkip(searchParams.get(SKIP_PARAM)))

  const pushUrl = (nextRows: string[], nextSkip: boolean): void => {
    const params = new URLSearchParams(searchParams.toString())
    const joined = nextRows.filter((v) => v !== '').join(',')
    if (joined) params.set(AUD_PARAM, joined)
    else params.delete(AUD_PARAM)
    if (nextSkip) params.set(SKIP_PARAM, '1')
    else params.delete(SKIP_PARAM)
    const qs = params.toString()
    router.replace(qs ? `${pathname}?${qs}` : pathname)
  }

  const updateRow = (index: number, value: string): void => {
    const next = rows.map((v, i) => (i === index ? value : v))
    setRows(next)
    pushUrl(next, skip)
  }

  const addRow = (): void => {
    setRows([...rows, ''])
    // No URL push — an empty row contributes nothing until the user picks.
  }

  const removeRow = (index: number): void => {
    const next = rows.filter((_, i) => i !== index)
    const ensured = next.length > 0 ? next : ['']
    setRows(ensured)
    pushUrl(ensured, skip)
  }

  const toggleSkip = (nextSkip: boolean): void => {
    setSkip(nextSkip)
    pushUrl(rows, nextSkip)
  }

  return (
    <div className="flex items-center gap-3">
      <label className="flex items-center gap-1.5 text-xs text-white/80">
        <input
          type="checkbox"
          checked={skip}
          onChange={(e) => toggleSkip(e.target.checked)}
          className="h-3.5 w-3.5 accent-amber-400"
        />
        {t(i18n.skipAudienceMatching)}
      </label>
      <div className="flex flex-col gap-1">
        {rows.map((value, index) => {
          const isLast = index === rows.length - 1
          return (
            <div key={index} className="flex items-center gap-1">
              <select
                value={value}
                onChange={(e) => updateRow(index, e.target.value)}
                disabled={skip}
                className="min-w-[100px] max-w-[350px] rounded border border-white/25 bg-white/10 px-2 py-1 text-sm text-white outline-none hover:border-white/50 focus:border-white/70 disabled:cursor-not-allowed disabled:border-white/10 disabled:bg-white/5 disabled:text-white/40 disabled:hover:border-white/10"
                aria-label={t(i18n.previewAsAudience)}
              >
                <option value={NO_AUDIENCE_VALUE} className="bg-neutral-900 text-white">
                  {t(i18n.noAudienceMatched)}
                </option>
                {audiences.map((opt) => (
                  <option key={opt.id} value={String(opt.id)} className="bg-neutral-900 text-white">
                    {opt.label}
                  </option>
                ))}
              </select>
              <button
                type="button"
                onClick={() => (isLast ? addRow() : removeRow(index))}
                disabled={skip}
                className="flex h-6 w-6 items-center justify-center rounded border border-white/25 bg-white/10 text-sm leading-none text-white hover:border-white/50 disabled:cursor-not-allowed disabled:border-white/10 disabled:bg-white/5 disabled:text-white/40 disabled:hover:border-white/10"
                aria-label={isLast ? t(i18n.addAudience) : t(i18n.removeAudience)}
              >
                {isLast ? '+' : '−'}
              </button>
            </div>
          )
        })}
      </div>
    </div>
  )
}

export default PreviewAudiencePicker
