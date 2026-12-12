import type { Field } from 'payload'

import { type I18nLabel, resolveI18nLabel } from '@/utilities/resolveI18nLabel'
import { trackingFields, type TrackingOptions } from './TrackingFields'

export type BlockTab = {
  label: I18nLabel
  fields: Field[]
}

export type BlockTabsFieldOptions = {
  /** Block slug used as the tracking ID prefix. */
  idPrefix: string
  /** Fields shown on the Content tab. */
  contentFields: Field[]
  /** Extra fields on the Metadata tab, before analytics tracking. */
  metadataFields?: Field[]
  /** Analytics tracking config; pass `false` to omit. */
  tracking?: Partial<Omit<TrackingOptions, 'scope' | 'idPrefix'>> | false
  /** Extra tabs inserted after Content (e.g. Media, Layout). */
  additionalTabs?: BlockTab[]
  contentTabLabel?: I18nLabel
  metadataTabLabel?: I18nLabel
}

/**
 * Standard block admin tabs: Metadata (operational fields + analytics) and Content.
 */
export const BlockTabsField = ({
  idPrefix,
  contentFields,
  metadataFields = [],
  tracking = {},
  additionalTabs = [],
  contentTabLabel = { en: 'Content', zh: '内容' },
  metadataTabLabel = { en: 'Metadata', zh: '元数据' },
}: BlockTabsFieldOptions): Field => ({
  type: 'tabs',
  tabs: [
    {
      label: resolveI18nLabel(contentTabLabel),
      fields: contentFields,
    },
    {
      label: resolveI18nLabel(metadataTabLabel),
      fields: [
        ...metadataFields,
        ...(tracking !== false
          ? [
              trackingFields({
                scope: 'block',
                idPrefix,
                defaultEventName: '',
                ...tracking,
              }),
            ]
          : []),
      ],
    },
    ...additionalTabs.map((tab) => ({
      label: resolveI18nLabel(tab.label),
      fields: tab.fields,
    })),
  ],
})
