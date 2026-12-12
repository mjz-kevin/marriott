import type { Block } from 'payload'
import { CtaGroup } from '../CtaGroup/config'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const Footer: Block = {
  slug: 'footer',
  labels: {
    singular: { en: 'Footer', zh: '页脚' },
    plural: { en: 'Footers', zh: '页脚列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/footer.jpeg'),
    },
  },
  fields: [
    {
      name: 'footerSections',
      type: 'blocks',
      label: { en: 'Footer Sections', zh: '页脚区块' },
      labels: {
        singular: { en: 'Footer Section', zh: '页脚区块' },
        plural: { en: 'Footer Sections', zh: '页脚区块列表' },
      },
      blocks: [
        {
          slug: 'footer-background-image',
          labels: {
            singular: { en: 'Background Image', zh: '背景图片' },
            plural: { en: 'Background Images', zh: '背景图片列表' },
          },
          fields: [
            {
              name: 'backgroundImage',
              type: 'upload',
              label: { en: 'Background Image', zh: '背景图片' },
              relationTo: 'media',
            },
          ],
        },
        {
          slug: 'footer-image',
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
        {
          slug: 'footer-disclaimer-text',
          labels: {
            singular: { en: 'Disclaimer Text', zh: '免责声明文本' },
            plural: { en: 'Disclaimer Texts', zh: '免责声明文本列表' },
          },
          fields: [
            {
              name: 'disclaimerText',
              type: 'richText',
              label: { en: 'Disclaimer Text', zh: '免责声明文本' },
            },
          ],
        },
        CtaGroup,
      ],
    },
  ],
}
