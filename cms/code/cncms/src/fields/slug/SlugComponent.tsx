'use client'
import React, { useCallback, useEffect, useRef } from 'react'
import { TextFieldClientProps } from 'payload'

import { useField, Button, TextInput, FieldLabel, useFormFields, useForm } from '@payloadcms/ui'

import { useI18nLabel } from '@/components/admin/hooks/useI18nLabel'
import { formatSlug, generateSlugSuffix } from './formatSlug'
import './index.scss'

type SlugComponentProps = {
  fieldToUse: string
  checkboxFieldPath: string
} & TextFieldClientProps

export const SlugComponent: React.FC<SlugComponentProps> = ({
  field,
  fieldToUse,
  checkboxFieldPath: checkboxFieldPathFromProps,
  path,
  readOnly: readOnlyFromProps,
}) => {
  const { label } = field
  const t_unlock = useI18nLabel({ en: 'Unlock', zh: '解锁' })
  const t_lock = useI18nLabel({ en: 'Lock', zh: '锁定' })

  const checkboxFieldPath = path?.includes('.')
    ? `${path}.${checkboxFieldPathFromProps}`
    : checkboxFieldPathFromProps

  const { value, setValue } = useField<string>({ path: path || field.name })

  const { dispatchFields } = useForm()

  // If slug was empty on mount, this is a new document — allow syncing
  const isNewDocument = useRef(!value)

  // Track whether the user manually edited the slug while unlocked
  const wasManuallyEdited = useRef(false)

  // Stable suffix generated once per component mount
  const suffixRef = useRef(generateSlugSuffix())

  // The value of the checkbox
  // We're using separate useFormFields to minimize re-renders
  const checkboxValue = useFormFields(([fields]) => {
    return Boolean(fields[checkboxFieldPath]?.value)
  })

  // The value of the field we're listening to for the slug
  const targetFieldValue = useFormFields(([fields]) => {
    const val = fields[fieldToUse]?.value
    return typeof val === 'string' ? val : ''
  })

  useEffect(() => {
    // Only sync from title on new docs, when locked, and not manually edited
    if (isNewDocument.current && checkboxValue && !wasManuallyEdited.current) {
      if (targetFieldValue) {
        const formattedSlug = formatSlug(targetFieldValue)
        const slugWithSuffix = `${formattedSlug}-${suffixRef.current}`

        if (value !== slugWithSuffix) setValue(slugWithSuffix)
      } else {
        if (value !== '') setValue('')
      }
    }
    // TODO(react-hooks): missing deps 'value' and 'setValue' — confirm sync behavior before adding
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [targetFieldValue, checkboxValue])

  const handleLock = useCallback(
    (e: React.MouseEvent<Element>) => {
      e.preventDefault()

      dispatchFields({
        type: 'UPDATE',
        path: checkboxFieldPath,
        value: !checkboxValue,
      })
    },
    [checkboxValue, checkboxFieldPath, dispatchFields],
  )

  const handleChange = useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      // Mark as manually edited when user types while unlocked
      if (!checkboxValue) {
        wasManuallyEdited.current = true
      }
      setValue(e.target.value)
    },
    [checkboxValue, setValue],
  )

  const readOnly = readOnlyFromProps || checkboxValue

  return (
    <div className="field-type slug-field-component">
      <div className="label-wrapper">
        <FieldLabel htmlFor={`field-${path}`} label={label} />

        <Button className="lock-button" buttonStyle="none" onClick={handleLock}>
          {checkboxValue ? t_unlock : t_lock}
        </Button>
      </div>

      <TextInput
        value={value}
        onChange={handleChange}
        path={path || field.name}
        readOnly={Boolean(readOnly)}
      />
    </div>
  )
}
