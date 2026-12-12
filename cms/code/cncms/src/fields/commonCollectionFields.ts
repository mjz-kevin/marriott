import type { Field } from 'payload'

interface CommonCollectionFieldsOptions {
  titleDescription?: {
    en: string
    zh: string
  }
}

const DEFAULT_TITLE_DESCRIPTION = {
  en: 'Internal title used to identify this entry in the admin panel.',
  zh: '用于在CMS后台管理面板中识别该条目的内部标题',
}

/**
 * Common fields shared across Loyalty, Campaign, and Marketing collections.
 * Returns an array of fields for the "Settings" tab.
 */
export const commonCollectionFields = (options?: CommonCollectionFieldsOptions): Field[] => [
  {
    name: 'title',
    type: 'text',
    label: { en: 'Title', zh: '标题' },
    required: true,
    localized: true,
    admin: {
      description: options?.titleDescription ?? DEFAULT_TITLE_DESCRIPTION,
    },
  },
  {
    name: 'description',
    type: 'textarea',
    label: { en: 'Description', zh: '描述' },
    localized: true,
    admin: {
      description: {
        en: "Brief summary of this entry's content or purpose.",
        zh: '该条目的内容或用途的简要概述',
      },
    },
  },
]
