import type { Block } from 'payload'

import { audienceVariantsField } from '@/fields/audiences/audienceVariantsField'
import { BlockTabsField } from '@/fields/BlockTabsField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const Hero: Block = {
  slug: 'hero',
  labels: {
    singular: { en: 'Hero', zh: '头图' },
    plural: { en: 'Heroes', zh: '头图列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/hero.jpeg'),
    },
  },
  fields: [
    BlockTabsField({
      idPrefix: 'hero',
      contentFields: [
        {
          name: 'variant',
          type: 'select',
          label: { en: 'Variant', zh: '布局变体' },
          options: [
            {
              label: { en: 'Default', zh: '默认' },
              value: 'default',
            },
            {
              label: { en: 'Centered', zh: '内容居中' },
              value: 'centered',
            },
            {
              label: { en: 'With Countdown', zh: '加上倒计时' },
              value: 'withCountdown',
            },
            // TODO add other variants
          ],
          required: true,
        },
        // Field-level audience overrides: the default headline renders for most
        // viewers; specific audiences can swap it out from the sibling overrides
        // drawer.
        ...audienceVariantsField({
          name: 'headline',
          baseField: { name: 'headline', type: 'text', label: { en: 'Headline', zh: '标题' } },
        }),
        { name: 'subHeadline', type: 'text', label: { en: 'Sub Headline', zh: '副标题' } },
        {
          name: 'images',
          type: 'array',
          label: { en: 'Images', zh: '图片集合' },
          labels: {
            singular: { en: 'Image', zh: '图片' },
            plural: { en: 'Images', zh: '图片列表' },
          },
          fields: [
            {
              name: 'image',
              type: 'upload',
              label: { en: 'Image', zh: '图片' },
              relationTo: 'media',
            },
          ],
        },
      ],
    }),
  ],
}
