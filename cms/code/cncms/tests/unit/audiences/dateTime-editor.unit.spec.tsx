import React, { useState } from 'react'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'

import { DateTimeValueEditor } from '@/components/admin/AudienceRuleBuilder/DateTimeValueEditor'
import {
  formatDateTimeInput,
  parseDateTimeInput,
} from '@/components/admin/AudienceRuleBuilder/dateTimeInput'

vi.mock('@payloadcms/ui', () => ({
  ReactSelect: ({
    options,
    value,
    onChange,
  }: {
    options: Array<{ value: string; label: string }>
    value: { value: string }
    onChange: (option: { value: string }) => void
  }) => (
    <select
      aria-label="Display timezone"
      value={value.value}
      onChange={(event) => onChange({ value: event.target.value })}
    >
      {options.map((option) => (
        <option key={option.value} value={option.value}>
          {option.label}
        </option>
      ))}
    </select>
  ),
}))

afterEach(() => {
  cleanup()
  vi.restoreAllMocks()
})
const instant = 1788832800000
const onChange = vi.fn()
const Harness = ({ initialValue = instant }: { initialValue?: number | string }) => {
  const [value, setValue] = useState<number | string>(initialValue)
  return (
    <DateTimeValueEditor
      value={value}
      wrapperClass=""
      onChange={(next) => {
        onChange(next)
        setValue(next)
      }}
    />
  )
}
const input = () => screen.getByLabelText<HTMLInputElement>('Date and time')
const switchTimezone = (offset: string) =>
  fireEvent.change(screen.getByLabelText('Display timezone'), { target: { value: offset } })

describe('date/time editor', () => {
  it('opens locally and switches display offsets without emitting a save', () => {
    onChange.mockClear()
    render(<Harness initialValue={instant + 123} />)
    expect(input().step).toBe('1')
    expect(input().value).toBe(
      formatDateTimeInput(instant, -new Date(instant).getTimezoneOffset()).replace(/:00$/, ''),
    )
    switchTimezone('480')
    expect(input().value).toBe('2026-09-08T10:00')
    switchTimezone('0')
    expect(input().value).toBe('2026-09-08T02:00')
    expect(onChange).not.toHaveBeenCalled()
  })

  it.each([instant + 123, '2026-09-08T10:00:00.123+08:00'])(
    'loads %s and saves edited Beijing wall time as a numeric instant',
    (initialValue) => {
      const { unmount } = render(<Harness initialValue={initialValue} />)
      switchTimezone('480')
      fireEvent.change(input(), { target: { value: '2026-09-08T11:00' } })
      expect(onChange).toHaveBeenLastCalledWith(instant + 3_600_000)
      switchTimezone('0')
      expect(input().value).toBe('2026-09-08T03:00')
      unmount()
      render(<Harness initialValue={instant + 3_600_000} />)
      expect(screen.getByLabelText<HTMLSelectElement>('Display timezone').value).toBe(
        String(-new Date(instant + 3_600_000).getTimezoneOffset()),
      )
      expect(input().value).toBe(
        formatDateTimeInput(
          instant + 3_600_000,
          -new Date(instant + 3_600_000).getTimezoneOffset(),
        ).replace(/:00$/, ''),
      )
    },
  )

  it('accepts epoch zero and clears without saving zero', () => {
    const { rerender } = render(
      <DateTimeValueEditor value={instant} wrapperClass="" onChange={onChange} />,
    )
    switchTimezone('480')
    expect(input().value).toBe('2026-09-08T10:00')
    rerender(<DateTimeValueEditor value={0} wrapperClass="" onChange={onChange} />)
    switchTimezone('0')
    expect(input().value).toBe('1970-01-01T00:00')
    fireEvent.change(input(), { target: { value: '' } })
    expect(onChange).toHaveBeenLastCalledWith('')
  })

  it.each([480, 0, -240, 330, 345])(
    'formats offset %s through seconds and defaults edited milliseconds to zero',
    (offset) => {
      const timestamp = Date.parse('2026-09-07T23:45:01.123Z')
      expect(parseDateTimeInput(formatDateTimeInput(timestamp, offset), offset)).toBe(
        Date.parse('2026-09-07T23:45:01.000Z'),
      )
    },
  )

  it('converts fixed-offset clock times without applying the browser DST gap', () => {
    expect(parseDateTimeInput('2026-03-08T02:30:00', 480)).toBe(Date.parse('2026-03-07T18:30:00Z'))
    expect(formatDateTimeInput(Date.parse('2026-03-07T18:30:00Z'), 480)).toBe('2026-03-08T02:30:00')
  })

  it.each([600, 660, 345])(
    'automatically selects browser offset %s without a Browser option',
    (offset) => {
      vi.spyOn(Date.prototype, 'getTimezoneOffset').mockReturnValue(-offset)
      onChange.mockClear()
      render(<Harness />)
      expect(screen.getByLabelText<HTMLSelectElement>('Display timezone').value).toBe(
        String(offset),
      )
      expect(screen.queryByRole('option', { name: /Browser/ })).toBeNull()
      expect(input().value).toBe(formatDateTimeInput(instant, offset).replace(/:00$/, ''))
      expect(onChange).not.toHaveBeenCalled()
    },
  )
})
