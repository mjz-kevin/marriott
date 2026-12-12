import type { CheckboxField, TextField } from 'payload'

import { formatSlugHook } from './formatSlug'

type Overrides = {
  slugOverrides?: Partial<TextField>
  checkboxOverrides?: Partial<CheckboxField>
  /** Defaults to 'sidebar'. 'main' maps to undefined (renders inline). */
  position?: 'sidebar' | 'main'
}

type Slug = (fieldToUse?: string, overrides?: Overrides) => [TextField, CheckboxField]

export const slugField: Slug = (fieldToUse = 'title', overrides = {}) => {
  const { slugOverrides, checkboxOverrides, position = 'sidebar' } = overrides
  const adminPosition = position === 'sidebar' ? ('sidebar' as const) : undefined

  const checkBoxField: CheckboxField = {
    name: 'slugLockInd',
    type: 'checkbox',
    label: { en: 'Slug Lock Ind', zh: 'Slug 锁定标识' },
    defaultValue: true,
    admin: {
      hidden: true,
      position: adminPosition,
    },
    ...checkboxOverrides,
  }

  // @ts-expect-error - ts mismatch Partial<TextField> with TextField
  const slugField: TextField = {
    name: 'slug',
    type: 'text',
    unique: true,
    required: true,
    label: 'Slug',
    ...(slugOverrides || {}),
    hooks: {
      // Kept this in for hook or API based updates
      beforeValidate: [formatSlugHook(fieldToUse)],
      beforeDuplicate: [() => ''],
    },
    admin: {
      position: adminPosition,
      ...(slugOverrides?.admin || {}),
      components: {
        Field: {
          path: '@/fields/slug/SlugComponent#SlugComponent',
          clientProps: {
            fieldToUse,
            checkboxFieldPath: checkBoxField.name,
          },
        },
      },
    },
  }

  return [slugField, checkBoxField]
}
