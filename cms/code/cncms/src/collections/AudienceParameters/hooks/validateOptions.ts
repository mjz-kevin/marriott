import type { CollectionBeforeChangeHook } from 'payload'
import { ValidationError } from 'payload'

type OptionRow = {
  value?: string | null
  label?: string | null
}

type FieldError = { label?: string; message: string; path: string }

/**
 * Enforces:
 * 1. `key` is lowerCamelCase (rule-builder + AudienceContext rely on this).
 * 2. `enum` parameters declare at least one option.
 * 3. Option `value`s are unique within the parameter.
 *
 * Errors are thrown as `ValidationError` with a field `path` so the admin UI
 * attaches each message to the offending field, instead of surfacing the
 * generic "Something went wrong" toast a bare Error produces (MLC-154).
 */
export const validateOptions: CollectionBeforeChangeHook = async ({ data, req }) => {
  const errors: FieldError[] = []

  const key = typeof data?.key === 'string' ? data.key.trim() : ''
  if (!key) {
    errors.push({ label: 'Key', message: 'Key is required.', path: 'key' })
  } else if (!/^[a-z][a-zA-Z0-9]*$/.test(key)) {
    errors.push({
      label: 'Key',
      message: `Key must be lowerCamelCase (got "${key}"). Example: memberLevel.`,
      path: 'key',
    })
  }

  if (data?.type === 'enum') {
    const options = Array.isArray(data?.options) ? (data.options as OptionRow[]) : []
    if (options.length === 0) {
      errors.push({
        label: 'Options',
        message: 'Options parameters require at least one option.',
        path: 'options',
      })
    }
    const seen = new Set<string>()
    for (const [index, row] of options.entries()) {
      const value = typeof row?.value === 'string' ? row.value.trim() : ''
      if (!value) {
        errors.push({ message: 'Value is required.', path: `options.${index}.value` })
        continue
      }
      if (seen.has(value)) {
        errors.push({ message: `Duplicate value "${value}".`, path: `options.${index}.value` })
        continue
      }
      seen.add(value)
    }
  }

  if (data?.source === 'server' && !data?.serverProvider) {
    errors.push({
      label: 'Server Provider',
      message: 'Server-sourced parameters require a server provider.',
      path: 'serverProvider',
    })
  }
  if (data?.source !== 'server' && data?.serverProvider) {
    errors.push({
      label: 'Server Provider',
      message: 'Server provider is only valid when source is "Server".',
      path: 'serverProvider',
    })
  }

  if (errors.length > 0) {
    throw new ValidationError({ collection: 'audience-parameters', errors }, req?.t)
  }
}
