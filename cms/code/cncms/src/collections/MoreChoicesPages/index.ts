import type { CollectionConfig } from 'payload'
import { commonCollectionFields } from '@/fields/commonCollectionFields'
import { OptionCardBlock } from '@/blocks/common/cards/OptionCard'
import { slugField } from '@/fields/slug'
import { closeAwareLivePreviewComponents } from '@/components/admin/CloseAwareLivePreview/config'
import { generatePreviewPath } from '@/utilities/generatePreviewPath'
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

export const MoreChoicesPages: CollectionConfig = {
  slug: 'more-choices-pages',
  graphQL: { singularName: 'MoreChoicesPage' },
  custom: {
    subgraph: { exposed: true },
    cache: {
      cacheInvalidation: {
        fields: ['id', 'slug'],
      },
    },
    listFilterAllowlist: [
      // common fields
      'slug',
      'title',

      // workflow fields
      'submittedBy',
      'createdBy',
      'workflowStatus',
    ],
  },
  admin: {
    useAsTitle: 'title',
    defaultColumns: ['title', 'slug', 'workflowStatus', 'updatedAt'],
    group: {
      zh: '页面内容管理',
      en: 'Page Management',
    },
    components: closeAwareLivePreviewComponents,
    livePreview: {
      url: ({ data, req }) =>
        generatePreviewPath({
          collection: 'more-choices-pages',
          slug: data?.slug as string,
          collectionPath: '/preview/more-choices-pages',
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
  labels: {
    singular: { en: 'More Choices Page', zh: '更多选择' },
    plural: { en: 'More Choices Pages', zh: '更多选择列表' },
  },
  access: contentPageAccess('more-choices-pages'),
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: {
            zh: '元数据',
            en: 'Metadata',
          },
          fields: commonCollectionFields({
            titleDescription: {
              en: 'Internal title used to identify this entry in the admin panel. Attention: this title is used for frontend content display!',
              zh: '通常用于在CMS后台管理面板中识别该条目的内部标题，请注意：该字段内容会用于前端内容展示！',
            },
          }),
        },
        {
          label: { en: 'Experience', zh: '内容配置' },
          fields: [
            {
              name: 'backgroundImage',
              type: 'upload',
              label: { en: 'Background Image', zh: '背景图片' },
              relationTo: 'media',
              admin: {
                description: {
                  en: 'Background image displayed behind the page content.',
                  zh: '显示在页面内容后方的背景图',
                },
              },
            },
            {
              name: 'sections',
              type: 'blocks',
              label: { en: 'Sections', zh: '内容区块' },
              labels: {
                singular: { en: 'Section', zh: '内容区块' },
                plural: { en: 'Sections', zh: '内容区块列表' },
              },
              blocks: [OptionCardBlock],
              admin: {
                description: {
                  en: 'Option cards that make up the more choices page layout.',
                  zh: '更多选择内容区块列表',
                },
              },
            },
          ],
        },
      ],
    },
    ...slugField(),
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
