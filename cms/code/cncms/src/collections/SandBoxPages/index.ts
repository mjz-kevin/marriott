import type { CollectionConfig } from 'payload'

import { blockCategories } from '@/blocks'
import { slugField } from '@/fields/slug'
import { closeAwareLivePreviewComponents } from '@/components/admin/CloseAwareLivePreview/config'
import { generatePreviewPath } from '@/utilities/generatePreviewPath'
import { sandboxPageAccess } from '@/access/rbac/collection-access'
import { createdByField, setCreatedBy } from '@/fields/createdBy'
import { AUTOSAVE_INTERVAL_MS } from '@/utilities/autosaveConfig'

/** Flatten all blocks from every category into a single array. */
const allBlocks = blockCategories.flatMap((cat) => cat.blocks)

const DEFAULT_TTL_MS = 24 * 60 * 60 * 1000 // 24 hours
const SANDBOX_PAGE_TTL_MS = Number(process.env.SANDBOX_PAGES_TTL_MS) || DEFAULT_TTL_MS

export const SandBoxPages: CollectionConfig = {
  slug: 'sandbox-pages',
  graphQL: { singularName: 'SandboxPage' },
  labels: {
    singular: { en: 'Sandbox Page', zh: '试用组件页' },
    plural: { en: 'Sandbox Pages', zh: '试用组件列表' },
  },
  admin: {
    useAsTitle: 'title',
    // Suppress auto-generated nav entry — rendered manually inside
    // ComponentCatalogNavLink's NavGroup so both links share one group.
    group: false,
    defaultColumns: ['title', 'createdBy', 'expiresAt', 'updatedAt'],
    components: closeAwareLivePreviewComponents,
    livePreview: {
      url: ({ data, req }) =>
        generatePreviewPath({
          collection: 'sandbox-pages',
          slug: data?.slug as string,
          collectionPath: '/sandbox-pages',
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
  access: sandboxPageAccess,
  fields: [
    {
      name: 'title',
      type: 'text',
      label: { en: 'Title', zh: '页面标题' },
      required: true,
      defaultValue: () =>
        `Sandbox Page – ${new Date().toISOString().slice(0, 16).replace('T', ' ')}`,
    },
    {
      name: 'blocks',
      type: 'blocks',
      label: { en: 'Blocks', zh: '区块' },
      labels: {
        singular: { en: 'Block', zh: '区块' },
        plural: { en: 'Blocks', zh: '区块列表' },
      },
      blocks: allBlocks,
      admin: { initCollapsed: true },
    },
    createdByField,
    {
      name: 'expiresAt',
      type: 'date',
      label: { en: 'Expires At', zh: '过期时间' },
      admin: {
        readOnly: true,
        position: 'sidebar',
        description: {
          en: 'This Sandbox Page will be automatically deleted after this time.',
          zh: '试用组件页面将在此时间后自动删除',
        },
      },
    },
    ...slugField(),
  ],
  hooks: {
    beforeChange: [setCreatedBy],
    beforeValidate: [
      ({ data, operation }) => {
        if (operation === 'create') {
          return {
            ...data,
            expiresAt: new Date(Date.now() + SANDBOX_PAGE_TTL_MS).toISOString(),
          }
        }
        return data
      },
    ],
  },
  versions: {
    drafts: {
      autosave: {
        interval: AUTOSAVE_INTERVAL_MS,
        showSaveDraftButton: true,
      },
    },
    maxPerDoc: 5,
  },
  disableBulkEdit: true,
}
