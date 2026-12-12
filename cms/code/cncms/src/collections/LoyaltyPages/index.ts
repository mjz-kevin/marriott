import type { CollectionConfig } from 'payload'
import { commonCollectionFields } from '@/fields/commonCollectionFields'
import { CarouselField } from '@/fields/CarouselField'
import { PageNavigationBarBlock } from '@/blocks/common/containers/PageNavigationBar'
import { slugField } from '@/fields/slug'
import { audienceVariantBlocksField } from '@/fields/audiences/audienceVariantsField'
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

export const LoyaltyPages: CollectionConfig = {
  slug: 'loyalty-pages',
  graphQL: { singularName: 'LoyaltyPage' },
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
          collection: 'loyalty-pages',
          slug: data?.slug as string,
          collectionPath: '/preview/loyalty-pages',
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
    singular: { en: 'Loyalty Page', zh: '会员内容主页' },
    plural: { en: 'Loyalty Pages', zh: '会员内容主页列表' },
  },
  access: contentPageAccess('loyalty-pages'),
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: {
            zh: '元数据',
            en: 'Metadata',
          },
          fields: commonCollectionFields(),
        },
        {
          label: { en: 'Experience', zh: '内容配置' },
          fields: [
            {
              type: 'tabs',
              tabs: [
                {
                  label: { en: 'Carousel', zh: '轮播区块' },
                  fields: [CarouselField()],
                },
                {
                  label: { en: 'Sections', zh: '内容区块' },
                  fields: [
                    ...audienceVariantBlocksField({
                      name: 'sections',
                      label: { en: 'Sections', zh: '内容区块' },
                      labels: {
                        singular: { en: 'Section', zh: '内容区块' },
                        plural: { en: 'Sections', zh: '内容区块' },
                      },
                      blocks: [PageNavigationBarBlock],
                      description: {
                        en: 'Content blocks that make up the loyalty page layout.',
                        zh: '会员内容主页区块列表',
                      },
                    }),
                  ],
                },
                {
                  label: { en: 'Extra', zh: '扩展配置' },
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
                  ],
                },
              ],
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
