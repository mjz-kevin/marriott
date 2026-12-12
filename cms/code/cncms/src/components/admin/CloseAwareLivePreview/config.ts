import type { CollectionConfig } from 'payload'

export const closeAwareLivePreviewComponents = {
  views: {
    edit: {
      livePreview: {
        Component: '@/components/admin/CloseAwareLivePreview#CloseAwareLivePreview',
      },
    },
  },
} satisfies NonNullable<NonNullable<CollectionConfig['admin']>['components']>
