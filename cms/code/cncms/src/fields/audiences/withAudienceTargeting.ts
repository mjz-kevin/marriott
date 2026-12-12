import type { Block, Field } from 'payload'

/**
 * Reserved field name used by the audience-targeting mechanism. Blocks
 * carrying this field are filtered out of their containing array at request
 * time when the viewer does not match any of the referenced audiences.
 *
 * Hidden from the public subgraph SDL by the generator's HIDDEN_FIELD_NAMES
 * allowlist.
 */
export const AUDIENCE_TARGETING_FIELD_NAME = 'audienceTargeting'

const audienceTargetingField: Field = {
  name: AUDIENCE_TARGETING_FIELD_NAME,
  label: { en: 'Only Show To Audiences', zh: '仅展示给指定人群' },
  type: 'relationship',
  relationTo: 'audiences',
  hasMany: true,
  filterOptions: () => ({ activeInd: { equals: true } }),
  admin: {
    description: {
      en: 'Leave empty to show to everyone.',
      zh: '留空则对所有用户展示，多个人群包采用“或”逻辑匹配。',
    },
    sortOptions: '-updatedAt',
  },
}

/**
 * Wraps a Block with an optional `audienceTargeting` relationship field. At
 * request time, `resolveDocAudiences` drops targeted blocks whose audiences
 * do not match the viewer.
 *
 * Unlike `audienceVariantsField` (overlay: same intent, swap content per
 * audience), targeting is a visibility switch: one authored block, shown or
 * hidden. Use targeting for whole-section show/hide, use audience overlays
 * for per-field swaps.
 */
export const withAudienceTargeting = (block: Block): Block => ({
  ...block,
  fields: [...block.fields, audienceTargetingField],
})
