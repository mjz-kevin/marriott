import type { Field, GlobalConfig, StaticDescription, StaticLabel } from 'payload'
import { lexicalEditor } from '@payloadcms/richtext-lexical'

const isAdminUser = (user: unknown): boolean =>
  Boolean(user && typeof user === 'object' && (user as { isAdmin?: boolean }).isAdmin)

const adminAnnouncementImageFields = (): Field[] => [
  {
    name: 'image',
    type: 'upload',
    relationTo: 'media',
    label: { en: 'Light mode image', zh: '浅色模式图片' },
    filterOptions: {
      mimeType: {
        contains: 'image',
      },
    },
  },
  {
    name: 'imageDark',
    type: 'upload',
    relationTo: 'media',
    label: { en: 'Dark mode image', zh: '深色模式图片' },
    filterOptions: {
      mimeType: {
        contains: 'image',
      },
    },
  },
]

const adminAnnouncementImageGroup = (
  name: 'header' | 'footer',
  label: StaticLabel,
  description: StaticDescription,
): Field => {
  return {
    name,
    type: 'group',
    label,
    fields: adminAnnouncementImageFields(),
    admin: {
      description,
    },
  }
}

export const AdminAnnouncement: GlobalConfig = {
  slug: 'admin-announcement',
  label: {
    en: 'Admin Announcement',
    zh: '首页公告管理',
  },
  admin: {
    group: {
      zh: '系统管理',
      en: 'System Management',
    },
    hidden: ({ user }) => !isAdminUser(user),
  },
  access: {
    read: ({ req }) => Boolean(req.user),
    update: ({ req }) => isAdminUser(req.user),
  },
  fields: [
    {
      name: 'enabled',
      type: 'checkbox',
      label: {
        en: 'Active',
        zh: '启用',
      },
      defaultValue: false,
    },
    adminAnnouncementImageGroup(
      'header',
      {
        en: 'Header',
        zh: '页眉',
      },
      {
        en: 'Optional header images shown above the announcement content. Upload light and dark variants for theme switching.',
        zh: '显示在公告内容上方的可选页眉图片。请分别上传浅色与深色模式图片以适配主题切换。',
      },
    ),
    {
      name: 'content',
      type: 'richText',
      label: {
        en: 'Content',
        zh: '公告内容',
      },
      editor: lexicalEditor(),
    },
    adminAnnouncementImageGroup(
      'footer',
      {
        en: 'Footer',
        zh: '页脚',
      },
      {
        en: 'Optional footer images shown below the announcement content. Upload light and dark variants for theme switching.',
        zh: '显示在公告内容下方的可选页脚图片。请分别上传浅色与深色模式图片以适配主题切换。',
      },
    ),
  ],
}
