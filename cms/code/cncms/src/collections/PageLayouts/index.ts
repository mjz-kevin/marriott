import type { CollectionConfig, FieldHook } from 'payload'

import { DidiPerkCardBlock, DidiPerkCardListBlock } from './blocks/campaigns/DidiPerkCard'
import { RichTextBlock } from './blocks/common/RichText'
import { closeAwareLivePreviewComponents } from '@/components/admin/CloseAwareLivePreview/config'
import { generatePreviewPath } from '@/utilities/generatePreviewPath'
import { DidiCallToActionButtonBlock } from './blocks/campaigns/DidiCallToActionButton'
import { toKebabCase } from '@/utilities/toKebabCase'
import { contentPageAccess } from '@/access/rbac/collection-access'
import { createdByField, setCreatedBy } from '@/fields/createdBy'
import { submittedByField } from '@/fields/submittedBy'
import { workflowStatusField } from '@/fields/workflowStatus'
import { lastUpdatedByField } from '@/fields/lastUpdatedBy'
import { lastPublishedByField } from '@/fields/lastPublishedBy'
import { lastPublishedAtField } from '@/fields/lastPublishedAt'
import {
  publishWorkflowBeforeChange,
  publishWorkflowAfterChange,
} from '@/hooks/workflow/publish-workflow'
import { AUTOSAVE_INTERVAL_MS } from '@/utilities/autosaveConfig'

const generateSlug: FieldHook = ({ value, data }) => {
  if (typeof value === 'string' && value.length > 0) {
    return toKebabCase(value)
  }

  if (!value && data?.title) {
    return toKebabCase(String(data.title))
  }

  return value
}

export const PageLayouts: CollectionConfig = {
  slug: 'page-layouts',
  custom: {
    cache: {
      cacheInvalidation: {
        fields: ['id', 'slug'],
      },
    },
  },
  labels: {
    singular: 'Page Layout',
    plural: 'Page Layouts',
  },
  admin: {
    hidden: true,
    useAsTitle: 'title',
    defaultColumns: ['title', 'slug', 'workflowStatus', 'updatedAt'],
    group: 'Content',
    components: closeAwareLivePreviewComponents,
    livePreview: {
      url: ({ data, req }) =>
        generatePreviewPath({
          collection: 'page-layouts',
          slug: data?.slug as string,
          collectionPath: '/page-layouts',
          locale: req.i18n.language,
        }),
      breakpoints: [
        {
          label: 'Mobile',
          name: 'mobile',
          width: 402,
          height: 874,
        },
      ],
    },
  },
  // access: Payload default (authenticated users only).
  // Public read for subgraph/frontend is handled at the API layer, not here.
  access: contentPageAccess('page-layouts'),
  fields: [
    {
      name: 'title',
      type: 'text',
      required: true,
      label: 'Page Name',
    },
    {
      name: 'slug',
      type: 'text',
      required: true,
      unique: true,
      label: 'Slug',
      admin: {
        description: 'Used to identify the page layout content.',
      },
      hooks: { beforeValidate: [generateSlug] },
    },
    {
      name: 'sections',
      type: 'blocks',
      label: { en: 'Sections', zh: '内容区块' },
      labels: {
        singular: { en: 'Section', zh: '内容区块' },
        plural: { en: 'Sections', zh: '内容区块列表' },
      },
      blocks: [
        // Common blocks
        RichTextBlock,
        // Campaign blocks
        DidiPerkCardBlock,
        DidiPerkCardListBlock,
        DidiCallToActionButtonBlock,
      ],
      admin: { initCollapsed: true },
    },
    createdByField,
    submittedByField,
    workflowStatusField,
    lastUpdatedByField,
    lastPublishedByField,
    lastPublishedAtField,
  ],
  hooks: {
    afterChange: [publishWorkflowAfterChange],
    beforeChange: [setCreatedBy, publishWorkflowBeforeChange],
  },
  versions: {
    drafts: {
      autosave: {
        interval: AUTOSAVE_INTERVAL_MS,
        showSaveDraftButton: true,
      },
      schedulePublish: false,
    },
    maxPerDoc: 100,
  },
  disableBulkEdit: true,
}
