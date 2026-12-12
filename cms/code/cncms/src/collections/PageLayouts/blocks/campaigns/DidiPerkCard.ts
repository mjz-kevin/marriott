import type { Block } from 'payload'

const memberLevelOptions = [
  { label: 'Member 会员', value: 'member' },
  { label: 'Silver Elite 银卡会员', value: 'silver' },
  { label: 'Gold Elite 金卡会员', value: 'gold' },
  { label: 'Platinum Elite 白金卡会员', value: 'platinum' },
  { label: 'Titanium Elite 钛金卡会员', value: 'titanium' },
  { label: 'Ambassador Elite 大使卡会员', value: 'ambassador' },
]

const colorOptions = [
  { label: 'Purple 紫色', value: 'purple' },
  { label: 'Gold 金色', value: 'gold' },
  { label: 'Dark 深色', value: 'dark' },
  { label: 'Blue 蓝色', value: 'blue' },
  { label: 'Teal 青色', value: 'teal' },
]

export const DidiPerkCardBlock: Block = {
  slug: 'didiPerkCard',
  interfaceName: 'DidiPerkCardBlock',
  imageURL: '/static/img/blocks/thumbnails/didi-perk-card.png',
  imageAltText: 'Didi Perk Card',
  labels: {
    singular: { en: 'Didi Perk Card', zh: '权益卡片' },
    plural: { en: 'Didi Perk Cards', zh: '权益卡片列表' },
  },
  admin: {
    group: 'Campaigns',
  },
  fields: [
    {
      name: 'cardName',
      type: 'text',
      required: true,
      label: { en: 'Card Name', zh: '权益卡片名称' },
      admin: {
        description: {
          en: 'e.g. "滴滴出行V7礼遇卡"',
          zh: '权益卡片的标题，例如："滴滴出行 V7 礼遇卡"',
        },
      },
    },
    {
      name: 'memberLevels',
      type: 'select',
      hasMany: true,
      required: true,
      label: { en: 'Applied to Member Levels', zh: '适用会员等级' },
      options: memberLevelOptions,
      admin: {
        description: {
          en: 'Marriott Bonvoy membership levels this card applies to.',
          zh: '该权益卡可享受的万豪旅享家会员等级',
        },
      },
    },
    {
      name: 'validDays',
      type: 'number',
      required: true,
      label: { en: 'Valid Days', zh: '有效天数' },
      admin: {
        description: {
          en: 'Number of days the perk card is valid after claiming.',
          zh: '领取权益后，卡片的有效天数',
        },
      },
    },
    {
      name: 'primaryColor',
      type: 'select',
      required: true,
      label: { en: 'Primary Color', zh: '主色调' },
      options: colorOptions,
      defaultValue: 'purple',
    },
  ],
}

export const DidiPerkCardListBlock: Block = {
  slug: 'didiPerkCardList',
  interfaceName: 'DidiPerkCardListBlock',
  imageURL: '/static/img/blocks/thumbnails/didi-perk-card.png',
  imageAltText: 'Didi Perk Card List',
  admin: {
    group: 'Campaigns',
  },
  fields: [
    {
      name: 'listType',
      type: 'select',
      required: true,
      label: { en: 'List Type', zh: '列表类型' },
      defaultValue: 'carousel',
      options: [
        { label: 'Carousel', value: 'carousel' },
        { label: 'List', value: 'list' },
      ],
    },
    {
      name: 'items',
      type: 'blocks',
      label: { en: 'Cards', zh: '权益卡列表' },
      labels: {
        singular: { en: 'Card', zh: '权益卡' },
        plural: { en: 'Cards', zh: '权益卡列表' },
      },
      blocks: [DidiPerkCardBlock],
      required: true,
    },
  ],
}
