import { describe, expect, it } from 'vitest'
import type { GlobalConfig } from 'payload'

import configPromise from '@/payload.config'

const config = await configPromise

const ADMIN_ANNOUNCEMENT_SLUG = 'admin-announcement'
const ADMIN_ANNOUNCEMENT_COMPONENT =
  '@/components/admin/AdminAnnouncementBanner/AdminAnnouncementBanner#AdminAnnouncementBanner'

function getAdminAnnouncementGlobal(): GlobalConfig | undefined {
  return config.globals?.find((global) => global.slug === ADMIN_ANNOUNCEMENT_SLUG)
}

function isHiddenField(field: unknown): boolean {
  return Boolean(field && typeof field === 'object' && 'hidden' in field && field.hidden === true)
}

function getVisibleFieldNames(global: GlobalConfig | undefined): string[] {
  const nonEditorFieldNames = new Set(['createdAt', 'updatedAt'])

  return (
    global?.fields
      ?.filter((field) => 'name' in field && !isHiddenField(field))
      .map((field) => ('name' in field ? field.name : null))
      .filter(
        (name): name is string => typeof name === 'string' && !nonEditorFieldNames.has(name),
      ) ?? []
  )
}

async function resolveAccess(result: unknown): Promise<unknown> {
  return result
}

function expectImageGroup(field: unknown, label: { en: string; zh: string }): void {
  expect(field).toMatchObject({
    label,
    type: 'group',
  })
  if (!field || typeof field !== 'object' || !('fields' in field) || !Array.isArray(field.fields)) {
    throw new Error('Expected image field group')
  }

  expect(field.fields[0]).toMatchObject({
    name: 'image',
    type: 'upload',
    relationTo: 'media',
    label: {
      en: 'Light mode image',
      zh: '浅色模式图片',
    },
    filterOptions: {
      mimeType: {
        contains: 'image',
      },
    },
  })
  expect(field.fields[1]).toMatchObject({
    name: 'imageDark',
    type: 'upload',
    relationTo: 'media',
    label: {
      en: 'Dark mode image',
      zh: '深色模式图片',
    },
    filterOptions: {
      mimeType: {
        contains: 'image',
      },
    },
  })
}

describe('admin announcement global', () => {
  it('is registered as an admin-only editable global', async () => {
    const global = getAdminAnnouncementGlobal()

    expect(global).toBeDefined()
    expect(global?.slug).toBe(ADMIN_ANNOUNCEMENT_SLUG)
    expect(global?.label).toEqual({
      en: 'Admin Announcement',
      zh: '首页公告管理',
    })

    const hidden = global?.admin?.hidden
    expect(typeof hidden).toBe('function')
    if (typeof hidden !== 'function') throw new Error('Expected admin.hidden to be a function')
    expect(hidden({ user: { id: 1, isAdmin: false } } as never)).toBe(true)
    expect(hidden({ user: { id: 1, isAdmin: true } } as never)).toBe(false)

    await expect(
      resolveAccess(global?.access?.read?.({ req: { user: { id: 1, isAdmin: false } } } as never)),
    ).resolves.toBe(true)
    await expect(
      resolveAccess(global?.access?.read?.({ req: { user: null } } as never)),
    ).resolves.toBe(false)
    await expect(
      resolveAccess(
        global?.access?.update?.({
          data: {},
          req: { user: { id: 1, isAdmin: false } },
        } as never),
      ),
    ).resolves.toBe(false)
    await expect(
      resolveAccess(
        global?.access?.update?.({
          data: {},
          req: { user: { id: 1, isAdmin: true } },
        } as never),
      ),
    ).resolves.toBe(true)
  })

  it('keeps the editor surface to an active checkbox, rich text, and header/footer image fields', () => {
    const global = getAdminAnnouncementGlobal()

    expect(getVisibleFieldNames(global)).toEqual(['enabled', 'header', 'content', 'footer'])

    const fields = global?.fields ?? []
    const enabledField = fields.find((field) => 'name' in field && field.name === 'enabled')
    const contentField = fields.find((field) => 'name' in field && field.name === 'content')
    const headerField = fields.find((field) => 'name' in field && field.name === 'header')
    const footerField = fields.find((field) => 'name' in field && field.name === 'footer')

    expect(enabledField).toMatchObject({
      label: {
        en: 'Active',
        zh: '启用',
      },
      type: 'checkbox',
    })
    expect(contentField).toMatchObject({
      label: {
        en: 'Content',
        zh: '公告内容',
      },
      type: 'richText',
    })
    expectImageGroup(headerField, {
      en: 'Header',
      zh: '页眉',
    })
    expectImageGroup(footerField, {
      en: 'Footer',
      zh: '页脚',
    })
  })

  it('renders from the dashboard only', () => {
    const beforeDashboard = config.admin?.components?.beforeDashboard ?? []

    expect(beforeDashboard).toContain(ADMIN_ANNOUNCEMENT_COMPONENT)
    expect(config.admin?.components?.header ?? []).not.toContain(ADMIN_ANNOUNCEMENT_COMPONENT)
  })
})
