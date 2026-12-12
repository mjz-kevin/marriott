import type { CollectionConfig } from 'payload'
import { lexicalEditor, EXPERIMENTAL_TableFeature } from '@payloadcms/richtext-lexical'
import { commonCollectionFields } from '@/fields/commonCollectionFields'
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

export const LegalPages: CollectionConfig = {
  slug: 'legal-pages',
  graphQL: { singularName: 'LegalPage' },
  custom: {
    frontendRevalidation: {
      requiresSlug: true,
      secretEnv: 'LEGAL_PAGE_REVALIDATE_SECRET',
      urlEnv: 'LEGAL_PAGE_REVALIDATE_URL',
    },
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
          collection: 'legal-pages',
          slug: data?.slug as string,
          collectionPath: '/preview/legal-pages',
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
    singular: { en: 'Legal Page', zh: '法律条款内容' },
    plural: { en: 'Legal Pages', zh: '法律条款内容列表' },
  },
  access: contentPageAccess('legal-pages'),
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
                  label: { en: 'Contents', zh: '内容主体' },
                  fields: [
                    {
                      name: 'content',
                      type: 'richText',
                      label: { en: 'Content', zh: '正文内容' },
                      localized: true,
                      editor: lexicalEditor({
                        features: ({ defaultFeatures }) => [
                          ...defaultFeatures,
                          EXPERIMENTAL_TableFeature(),
                        ],
                      }),
                      admin: {
                        description: {
                          en: 'Rich text content for the legal page (e.g., terms, privacy policy).',
                          zh: '法律条款页面的富文本内容（例如：用户协议、隐私政策）',
                        },
                      },
                    },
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
