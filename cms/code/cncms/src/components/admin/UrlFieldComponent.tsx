'use client'
import React, { useCallback, useMemo } from 'react'
import type { TextFieldClientProps } from 'payload'
import { useField, useForm, TextInput, FieldLabel, FieldDescription } from '@payloadcms/ui'

/**
 * Custom URL field component that displays the decoded (human-readable) URL
 * in the admin panel while the stored value remains RFC 3986 encoded.
 */
export const UrlFieldComponent: React.FC<TextFieldClientProps> = ({
  field,
  path,
  readOnly: readOnlyFromProps,
  validate,
}) => {
  const { label, required, admin } = field
  const fieldPath = path || field.name
  const { disabled: formDisabled } = useForm()

  const wrappedValidate = useCallback(
    (value: string, options: unknown) => {
      if (typeof validate === 'function') {
        return validate(value, options as Parameters<typeof validate>[1])
      }
      return true
    },
    [validate],
  )

  const { value, setValue, showError } = useField<string>({
    path: fieldPath,
    validate: wrappedValidate,
  })

  const isReadOnly = Boolean(readOnlyFromProps) || formDisabled

  // Decode for display — fallback to raw value if decoding fails
  const displayValue = useMemo(() => {
    if (!value) return ''
    try {
      return decodeURI(value)
    } catch {
      return value
    }
  }, [value])

  const handleChange = useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      setValue(e.target.value)
    },
    [setValue],
  )

  return (
    <div className="field-type text">
      <FieldLabel htmlFor={`field-${fieldPath}`} label={label} required={required} />
      <TextInput
        value={displayValue}
        onChange={handleChange}
        path={fieldPath}
        readOnly={isReadOnly}
        showError={showError}
      />
      {admin?.description && <FieldDescription description={admin.description} path={fieldPath} />}
    </div>
  )
}
