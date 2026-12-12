import type { CollectionConfig } from 'payload'

import { mediaAccess } from '@/access/rbac/collection-access'

import { renameUploadFile } from './hooks/renameUploadFile'

const isLocalFileDriverActive = !process.env.OSS_BUCKET

export const Media: CollectionConfig = {
  slug: 'media',
  graphQL: { singularName: 'Media' },
  custom: {
    subgraph: { exposed: true, hiddenFields: ['sizes'] },
    cache: {
      cacheInvalidation: {
        fields: ['id'],
      },
    },
  },
  admin: {
    group: {
      zh: '媒体库管理',
      en: 'Media Management',
    },
  },
  labels: {
    singular: { en: 'Media', zh: '媒体' },
    plural: { en: 'Medias', zh: '媒体列表' },
  },
  access: {
    ...mediaAccess,
    read: isLocalFileDriverActive ? () => true : mediaAccess.read,
  },
  hooks: {
    beforeOperation: [renameUploadFile],
  },
  fields: [
    {
      name: 'alt',
      type: 'text',
      label: { en: 'Alt', zh: 'Alt 别名' },
      localized: true,
      required: false,
      defaultValue: 'File',
    },
  ],
  upload: {
    pasteURL: {
      allowList: [
        { hostname: 'dxp-assets-dev.marriott.com.cn', protocol: 'https' },
        { hostname: 'dxp-assets-test.marriott.com.cn', protocol: 'https' },
        { hostname: 'dxp-assets-stg.marriott.com.cn', protocol: 'https' },
        { hostname: 'dxp-assets-perf.marriott.com.cn', protocol: 'https' },
        { hostname: 'dxp-assets.marriott.com.cn', protocol: 'https' },
      ],
    },
    crop: true,
    focalPoint: true,
    adminThumbnail: 'thumbnail',
    imageSizes: [
      {
        name: 'thumbnail',
        width: 300,
      },
      {
        name: 'Wide Horizontal',
        width: 4000,
        height: 2250,
      },
      {
        name: 'Wide Vertical',
        width: 2250,
        height: 4000,
      },
      {
        name: 'Classic Horizontal',
        width: 4000,
        height: 2667,
      },
      {
        name: 'Classic Vertical',
        width: 2667,
        height: 4000,
      },
      {
        name: 'Square',
        width: 4000,
        height: 4000,
      },
    ],
    hideRemoveFile: true,
  },
  disableBulkEdit: true,
}
