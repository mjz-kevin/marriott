import type { Block } from 'payload'

import { blockDbName } from '@/utilities/dbName'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const PromoHeader: Block = {
  slug: 'promo-header',
  dbName: blockDbName('prm_hdr'),
  labels: {
    singular: { en: 'Promo Header', zh: '促销页头' },
    plural: { en: 'Promo Headers', zh: '促销页头列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/promo-header.jpeg'),
    },
  },
  fields: [
    {
      name: 'backgroundImage',
      type: 'upload',
      relationTo: 'media',
      label: { en: 'Background Image', zh: '背景图片' },
      admin: {
        description: {
          en: 'Optional background image behind the promo header.',
          zh: '促销头部区域的可选背景图',
        },
      },
    },
    {
      name: 'titleBlocks',
      type: 'blocks',
      label: { en: 'Title Blocks', zh: '标题区块' },
      labels: {
        singular: { en: 'Title Block', zh: '标题区块' },
        plural: { en: 'Title Blocks', zh: '标题区块列表' },
      },
      admin: {
        description: {
          en: 'Re-orderable title and subtitle sections for the promo header.',
          zh: '可调整顺序的标题与副标题配置区域',
        },
      },
      blocks: [
        {
          slug: 'prm-hdr-ttl',
          labels: { singular: 'Title', plural: 'Titles' },
          fields: [
            {
              name: 'titleGroup',
              type: 'group',
              label: { en: 'Title Group', zh: '标题组' },
              fields: [
                {
                  name: 'icon',
                  type: 'upload',
                  relationTo: 'media',
                  label: { en: 'Icon', zh: '图标' },
                  admin: {
                    description: {
                      en: 'Optional icon shown beside the title.',
                      zh: '标题旁显示的可选图标',
                    },
                  },
                },
                {
                  name: 'title',
                  type: 'text',
                  label: { en: 'Title', zh: '标题' },
                  admin: {
                    description: {
                      en: 'Primary headline for the promo header.',
                      zh: '活动头部的核心标题文本',
                    },
                  },
                },
              ],
            },
          ],
        },
        {
          slug: 'prm-hdr-sub',
          labels: { singular: 'Subtitle', plural: 'Subtitles' },
          fields: [
            {
              name: 'subtitleGroup',
              type: 'group',
              label: { en: 'Subtitle Group', zh: '副标题组' },
              fields: [
                {
                  name: 'icon',
                  type: 'upload',
                  relationTo: 'media',
                  label: { en: 'Icon', zh: '图标' },
                  admin: {
                    description: {
                      en: 'Optional icon shown beside the subtitle.',
                      zh: '副标题旁显示的可选图标',
                    },
                  },
                },
                {
                  name: 'subtitle',
                  type: 'text',
                  label: { en: 'Subtitle', zh: '副标题' },
                  admin: {
                    description: {
                      en: 'Supporting line below the main title.',
                      zh: '主标题下方的补充说明文本',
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
}
