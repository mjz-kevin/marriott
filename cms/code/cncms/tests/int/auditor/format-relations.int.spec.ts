/**
 * Integration tests for audit log relation formatting.
 *
 * Tests that `formatRelations` and `buildRelationFieldConfigs` correctly
 * summarize populated relationship fields in audit log beforeDoc/afterDoc.
 */
import { describe, it, expect } from 'vitest'
import {
  formatRelations,
  buildRelationFieldConfigs,
  type RelationFieldConfig,
} from '@/plugins/auditor/utils'

// ---------------------------------------------------------------------------
// formatRelations
// ---------------------------------------------------------------------------

describe('formatRelations', () => {
  const fieldConfigs: RelationFieldConfig[] = [
    {
      name: 'submittedBy',
      configs: [{ collection: 'users', useAsTitleField: 'email' }],
    },
    {
      name: 'relatedDoc',
      configs: [
        { collection: 'page-layouts', useAsTitleField: 'title' },
        { collection: 'loyalty-pages', useAsTitleField: 'title' },
      ],
    },
    {
      name: 'roles',
      configs: [{ collection: 'rbac-roles', useAsTitleField: 'name' }],
    },
  ]

  it('returns null/undefined unchanged', () => {
    expect(formatRelations(null, fieldConfigs)).toBeNull()
    expect(formatRelations(undefined, fieldConfigs)).toBeUndefined()
  })

  it('passes through raw IDs (unpopulated) without modification', () => {
    const doc = { id: 1, submittedBy: 5, title: 'Hello' }
    const result = formatRelations(doc, fieldConfigs)
    expect(result).toEqual({ id: 1, submittedBy: 5, title: 'Hello' })
  })

  it('summarizes a populated single relationship (users → email as label)', () => {
    const doc = {
      id: 1,
      submittedBy: {
        id: 5,
        email: 'editor@marriott.com',
        firstName: 'John',
        lastName: 'Doe',
        roles: [1, 2],
        eid: 'E001',
      },
      title: 'My Page',
    }
    const result = formatRelations(doc, fieldConfigs)!
    expect(result.submittedBy).toEqual({ id: 5, label: 'editor@marriott.com' })
    expect(result.title).toBe('My Page')
  })

  it('summarizes a polymorphic relationship (relatedDoc)', () => {
    const doc = {
      id: 10,
      relatedDoc: {
        relationTo: 'page-layouts',
        value: {
          id: 42,
          title: 'China Homepage',
          slug: 'china-homepage',
          blocks: [{ blockType: 'hero' }],
        },
      },
    }
    const result = formatRelations(doc, fieldConfigs)!
    expect(result.relatedDoc).toEqual({
      relationTo: 'page-layouts',
      value: { id: 42, label: 'China Homepage', slug: 'china-homepage' },
    })
  })

  it('leaves polymorphic relationship as-is when value is a raw ID', () => {
    const doc = {
      id: 10,
      relatedDoc: { relationTo: 'page-layouts', value: 42 },
    }
    const result = formatRelations(doc, fieldConfigs)!
    expect(result.relatedDoc).toEqual({ relationTo: 'page-layouts', value: 42 })
  })

  it('summarizes hasMany relationship array (populated objects)', () => {
    const doc = {
      id: 1,
      roles: [
        { id: 1, name: 'Editor', slug: 'editor', permissions: [] },
        { id: 2, name: 'Reviewer', slug: 'reviewer', permissions: [] },
      ],
    }
    const result = formatRelations(doc, fieldConfigs)!
    expect(result.roles).toEqual([
      { id: 1, label: 'Editor', slug: 'editor' },
      { id: 2, label: 'Reviewer', slug: 'reviewer' },
    ])
  })

  it('leaves hasMany array of raw IDs unchanged', () => {
    const doc = { id: 1, roles: [1, 2, 3] }
    const result = formatRelations(doc, fieldConfigs)!
    expect(result.roles).toEqual([1, 2, 3])
  })

  it('handles mixed array (some populated, some raw IDs)', () => {
    const doc = {
      id: 1,
      roles: [
        { id: 1, name: 'Editor', slug: 'editor' },
        5, // raw ID
      ],
    }
    const result = formatRelations(doc, fieldConfigs)!
    expect(result.roles).toEqual([{ id: 1, label: 'Editor', slug: 'editor' }, 5])
  })

  it('includes slug when useAsTitle is not slug', () => {
    const doc = {
      id: 10,
      relatedDoc: {
        relationTo: 'loyalty-pages',
        value: { id: 7, title: 'Gold Benefits', slug: 'gold-benefits', blocks: [] },
      },
    }
    const result = formatRelations(doc, fieldConfigs)!
    expect((result.relatedDoc as { value: Record<string, unknown> }).value).toHaveProperty(
      'slug',
      'gold-benefits',
    )
  })

  it('does not include slug when useAsTitle IS slug', () => {
    const slugConfigs: RelationFieldConfig[] = [
      { name: 'ref', configs: [{ collection: 'some-col', useAsTitleField: 'slug' }] },
    ]
    const doc = { id: 1, ref: { id: 5, slug: 'my-slug', title: 'My Title' } }
    const result = formatRelations(doc, slugConfigs)!
    // label should be the slug value, but no separate 'slug' key
    expect(result.ref).toEqual({ id: 5, label: 'my-slug' })
  })

  it('does not touch fields not in fieldConfigs', () => {
    const doc = { id: 1, someOtherField: { id: 99, nested: true }, title: 'Keep' }
    const result = formatRelations(doc, fieldConfigs)!
    expect(result.someOtherField).toEqual({ id: 99, nested: true })
  })

  it('handles null relationship field values gracefully', () => {
    const doc = { id: 1, submittedBy: null, title: 'Draft' }
    const result = formatRelations(doc, fieldConfigs)!
    expect(result.submittedBy).toBeNull()
  })
})

// ---------------------------------------------------------------------------
// buildRelationFieldConfigs
// ---------------------------------------------------------------------------

describe('buildRelationFieldConfigs', () => {
  const allCollections = [
    { slug: 'users', admin: { useAsTitle: 'email' } },
    { slug: 'page-layouts', admin: { useAsTitle: 'title' } },
    { slug: 'loyalty-pages', admin: { useAsTitle: 'title' } },
    { slug: 'rbac-roles', admin: { useAsTitle: 'name' } },
    { slug: 'media', admin: {} },
  ]

  it('extracts single relationship fields', () => {
    const fields = [
      { name: 'submittedBy', type: 'relationship', relationTo: 'users' },
      { name: 'title', type: 'text' },
    ]
    const configs = buildRelationFieldConfigs(fields, allCollections)
    expect(configs).toHaveLength(1)
    expect(configs[0].name).toBe('submittedBy')
    expect(configs[0].configs).toEqual([{ collection: 'users', useAsTitleField: 'email' }])
  })

  it('extracts polymorphic relationship fields', () => {
    const fields = [
      {
        name: 'relatedDoc',
        type: 'relationship',
        relationTo: ['page-layouts', 'loyalty-pages'],
      },
    ]
    const configs = buildRelationFieldConfigs(fields, allCollections)
    expect(configs).toHaveLength(1)
    expect(configs[0].configs).toEqual([
      { collection: 'page-layouts', useAsTitleField: 'title' },
      { collection: 'loyalty-pages', useAsTitleField: 'title' },
    ])
  })

  it('extracts upload fields (same as relationship)', () => {
    const fields = [{ name: 'image', type: 'upload', relationTo: 'media' }]
    const configs = buildRelationFieldConfigs(fields, allCollections)
    expect(configs).toHaveLength(1)
    expect(configs[0].name).toBe('image')
    expect(configs[0].configs[0].useAsTitleField).toBe('id') // media has no useAsTitle
  })

  it('unwraps fields inside tabs', () => {
    const fields = [
      {
        type: 'tabs',
        tabs: [
          {
            label: 'Content',
            fields: [
              { name: 'author', type: 'relationship', relationTo: 'users' },
              { name: 'body', type: 'richText' },
            ],
          },
        ],
      },
    ]
    const configs = buildRelationFieldConfigs(fields, allCollections)
    expect(configs).toHaveLength(1)
    expect(configs[0].name).toBe('author')
  })

  it('unwraps fields inside rows', () => {
    const fields = [
      {
        type: 'row',
        fields: [
          { name: 'reviewer', type: 'relationship', relationTo: 'users' },
          { name: 'date', type: 'date' },
        ],
      },
    ]
    const configs = buildRelationFieldConfigs(fields, allCollections)
    expect(configs).toHaveLength(1)
    expect(configs[0].name).toBe('reviewer')
  })

  it('unwraps fields inside collapses', () => {
    const fields = [
      {
        type: 'collapsible',
        label: 'Meta',
        fields: [{ name: 'category', type: 'relationship', relationTo: 'rbac-roles' }],
      },
    ]
    const configs = buildRelationFieldConfigs(fields, allCollections)
    expect(configs).toHaveLength(1)
    expect(configs[0].name).toBe('category')
    expect(configs[0].configs[0].useAsTitleField).toBe('name')
  })

  it('ignores non-relationship fields', () => {
    const fields = [
      { name: 'title', type: 'text' },
      { name: 'count', type: 'number' },
      { name: 'blocks', type: 'blocks' },
    ]
    const configs = buildRelationFieldConfigs(fields, allCollections)
    expect(configs).toHaveLength(0)
  })

  it('defaults useAsTitleField to "id" when collection has no useAsTitle', () => {
    const fields = [{ name: 'file', type: 'upload', relationTo: 'media' }]
    const configs = buildRelationFieldConfigs(fields, allCollections)
    expect(configs[0].configs[0].useAsTitleField).toBe('id')
  })

  it('skips targets for unknown collections', () => {
    const fields = [{ name: 'ref', type: 'relationship', relationTo: 'nonexistent' }]
    const configs = buildRelationFieldConfigs(fields, allCollections)
    expect(configs).toHaveLength(0) // No valid targets → no config
  })
})
