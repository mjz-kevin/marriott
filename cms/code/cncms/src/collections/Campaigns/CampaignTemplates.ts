import { CollectionConfig } from 'payload'

import { CampaignInfoBar } from '@/blocks/campaign/CampaignInfoBar/config'
import { Hero } from '@/blocks/common/Hero/config'
import { PromoBanner } from '@/blocks/campaign/PromoBanner/config'
import { NavigationBanner } from '@/blocks/campaign/NavigationBanner/config'
import { slugField } from '@/fields/slug'
import { withAudienceTargeting } from '@/fields/audiences/withAudienceTargeting'
import { closeAwareLivePreviewComponents } from '@/components/admin/CloseAwareLivePreview/config'
import { generatePreviewPath } from '@/utilities/generatePreviewPath'
import { Footer } from '@/blocks/common/Footer/config'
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
import { trackingFields } from '@/fields/TrackingFields'

const HEX_COLOR_PATTERN = /^#([0-9A-Fa-f]{3}|[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$/

function validateHexColor(value: unknown): true | string {
  if (value == null || value === '') return true
  if (typeof value !== 'string') return 'Background color must be a string'
  const trimmed = value.trim()
  if (!HEX_COLOR_PATTERN.test(trimmed)) {
    return 'Enter a valid hex color (e.g. #FFFFFF, #FFF, or #FFFFFFFF).'
  }
  return true
}

/**
 * A campaign template is a reusable template for creating campaign pages.
 * It contains the basic structure and content for a campaign page,
 * but allows for customization and variation through the use of blocks.
 *
 * Campaign templates are used to create campaign pages for different campaigns,
 * but the same template can be used for multiple campaigns.
 */
export const CampaignTemplates: CollectionConfig = {
  slug: 'camp-templates', // Make sure that the `graphQL` node is present if the slug name is different from the Collection type name
  graphQL: {
    singularName: 'CampTemplate',
    pluralName: 'CampTemplates',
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
          collection: 'camp-templates',
          slug: data?.slug as string,
          collectionPath: '/preview/campaign-pages',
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
    singular: { en: 'Camp Template', zh: '活动内容' },
    plural: { en: 'Camp Templates', zh: '活动内容列表' },
  },
  custom: {
    frontendRevalidation: {
      requiresSlug: true,
      secretEnv: 'CAMPAIGN_PAGE_REVALIDATE_SECRET',
      urlEnv: 'CAMPAIGN_PAGE_REVALIDATE_URL',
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
      'startDate',
      'endDate',

      // workflow fields
      'submittedBy',
      'createdBy',
      'workflowStatus',
    ],
  },
  access: contentPageAccess('camp-templates'),
  fields: [
    {
      // This is a purely presentational field to group all the campaign template content fields together in the admin UI,
      // hence no name or value field is needed.
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Metadata', zh: '元数据' },
          fields: [
            {
              name: 'title',
              type: 'text',
              label: { en: 'Title', zh: '标题' },
              required: true,
              unique: true,
            },
            { name: 'description', type: 'text', label: { en: 'Description', zh: '描述' } },
            { name: 'startDate', type: 'date', label: { en: 'Start Date', zh: '生效时间' } },
            { name: 'endDate', type: 'date', label: { en: 'End Date', zh: '结束时间' } },
            trackingFields({
              scope: 'page',
              idPrefix: 'camp-template',
              idContextFields: ['slug', 'title'],
              defaultEventName: '',
            }),
          ],
        },
        {
          label: { en: 'Experience', zh: '内容配置' },
          fields: [
            {
              name: 'backgroundImage',
              type: 'upload',
              label: { en: 'Background Image', zh: '背景图片' },
              relationTo: 'media',
            },
            {
              name: 'backgroundColor',
              type: 'text',
              label: { en: 'Background Color', zh: '背景颜色' },
              admin: {
                description: {
                  en: 'Optional page background color as a hex value (e.g. #FFFFFF).',
                  zh: '页面可选背景色，需使用十六进制值（如 #FFFFFF）',
                },
                placeholder: '#FFFFFF',
              },
              validate: validateHexColor,
            },
            // Basically, a generic campaign page layout contains some combination of the following blocks,
            // but we want to allow content creators the flexibility to choose which ones to use and in what order,
            // so we can just have a flexible "layout" field that allows any combination of these blocks.
            //
            // And a campaign page usually consists of the following sections/blocks and roughly in that order:
            // - Hero section (with headline, subheadline, and background image)
            // - Campaign info bar (with key campaign details like dates, locations, etc.)
            // - Navigation banner (with links to different sections of the campaign page)
            // - Consecutive promo banners (with promotional messaging and a call to action)
            // - Optional page footer with legal disclaimers and other info
            // Of course we can have variations of this layout, e.g. a campaign page that doesn't have a hero section or
            // a campaign page that has multiple banners of any kind, etc., but the above is a common structure for many campaign pages.
            //
            // If such generic layout doesn't satisfy the requirements, that would justify creating a new collection
            // with a more specific schema and layout, e.g. "Hotel Promotion Pages" collection with a fixed layout of
            // blocks that are relevant for hotel promotions.
            {
              name: 'pageSections',
              type: 'blocks',
              label: { en: 'Page Sections', zh: '页面区块' },
              labels: {
                singular: { en: 'Page Section', zh: '页面区块' },
                plural: { en: 'Page Sections', zh: '页面区块列表' },
              },
              blocks: [
                withAudienceTargeting(Hero),
                withAudienceTargeting(CampaignInfoBar),
                withAudienceTargeting(NavigationBanner),
                withAudienceTargeting(PromoBanner),
                withAudienceTargeting(Footer),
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
