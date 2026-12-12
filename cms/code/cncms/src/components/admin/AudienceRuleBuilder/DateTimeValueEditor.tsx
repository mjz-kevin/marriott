'use client'

import React, { useState } from 'react'
import { ReactSelect, type ReactSelectOption } from '@payloadcms/ui'

import { toEpochMilliseconds } from '@/federation/audiences/dateTime'
import { formatDateTimeInput, parseDateTimeInput } from './dateTimeInput'

// Fixed offsets are display choices and are never persisted.
const TZ_OPTIONS = [
  { value: -600, label: 'UTC-10 (Honolulu)' },
  { value: -540, label: 'UTC-9 (Anchorage)' },
  { value: -480, label: 'UTC-8 (Los Angeles)' },
  { value: -420, label: 'UTC-7 (Denver)' },
  { value: -360, label: 'UTC-6 (Chicago)' },
  { value: -300, label: 'UTC-5 (New York)' },
  { value: -240, label: 'UTC-4 (Santiago)' },
  { value: -180, label: 'UTC-3 (São Paulo)' },
  { value: -60, label: 'UTC-1 (Azores)' },
  { value: 0, label: 'UTC (London)' },
  { value: 60, label: 'UTC+1 (Paris)' },
  { value: 120, label: 'UTC+2 (Cairo)' },
  { value: 180, label: 'UTC+3 (Moscow)' },
  { value: 240, label: 'UTC+4 (Dubai)' },
  { value: 300, label: 'UTC+5 (Karachi)' },
  { value: 330, label: 'UTC+5:30 (Mumbai)' },
  { value: 360, label: 'UTC+6 (Dhaka)' },
  { value: 420, label: 'UTC+7 (Bangkok)' },
  { value: 480, label: 'UTC+8 (Shanghai)' },
  { value: 540, label: 'UTC+9 (Tokyo)' },
  { value: 570, label: 'UTC+9:30 (Adelaide)' },
  { value: 600, label: 'UTC+10 (Sydney)' },
  { value: 660, label: 'UTC+11 (Nouméa)' },
  { value: 720, label: 'UTC+12 (Auckland)' },
  { value: 780, label: 'UTC+13 (Nukuʻalofa)' },
] as const

export const DateTimeValueEditor: React.FC<{
  value: unknown
  onChange: (value: number | '') => void
  disabled?: boolean
  wrapperClass: string
}> = ({ value, onChange, disabled, wrapperClass }) => {
  const timestamp = toEpochMilliseconds(value)
  const [timezone, setTimezone] = useState(
    () => -new Date(timestamp ?? Date.now()).getTimezoneOffset(),
  )
  const options: Array<{ value: string; label: string }> = TZ_OPTIONS.map((option) => ({
    value: String(option.value),
    label: option.label,
  }))
  // Include browser offsets outside the preset list, such as Nepal's UTC+5:45.
  if (!options.some((option) => option.value === String(timezone))) {
    const sign = timezone >= 0 ? '+' : '-'
    const hours = Math.floor(Math.abs(timezone) / 60)
    const minutes = String(Math.abs(timezone) % 60).padStart(2, '0')
    options.push({ value: String(timezone), label: `UTC${sign}${hours}:${minutes}` })
    options.sort((a, b) => Number(a.value) - Number(b.value))
  }

  return (
    <div className={`${wrapperClass} audience-rule-value--datetime`}>
      <div className="field-type text">
        {/* A wall-clock string avoids the browser timezone conversion built into DatePicker. */}
        <input
          aria-label="Date and time"
          type="datetime-local"
          step="1"
          value={timestamp === undefined ? '' : formatDateTimeInput(timestamp, timezone)}
          disabled={disabled}
          onChange={(event) => onChange(parseDateTimeInput(event.target.value, timezone) ?? '')}
        />
      </div>
      <ReactSelect
        options={options}
        value={options.find((option) => option.value === String(timezone))}
        isClearable={false}
        isSearchable
        disabled={disabled}
        onChange={(selected) => {
          const option = selected as ReactSelectOption | null
          if (option) setTimezone(Number(option.value))
        }}
      />
    </div>
  )
}
