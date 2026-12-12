import type { Block, Field } from 'payload'

/**
 * Recursively generates sample default values for a block's fields.
 * Used by the Sandbox Page "Try it" flow to pre-populate a block with
 * representative data so editors can immediately see a live preview.
 *
 * Skips fields that need external data (upload, relationship, richText).
 */
export function generateBlockDefaults(block: Block): Record<string, unknown> {
  return generateFieldDefaults(block.fields)
}

/** Fields auto-injected by Payload that should not get sample values. */
const SKIP_FIELD_NAMES = new Set(['id', 'blockName', 'blockType'])

function generateFieldDefaults(fields: Field[]): Record<string, unknown> {
  const data: Record<string, unknown> = {}

  for (const field of fields) {
    // Skip Payload-injected fields
    if ('name' in field && field.name && SKIP_FIELD_NAMES.has(field.name)) continue

    switch (field.type) {
      // --- Scalar fields ---
      case 'text':
        if (field.name) data[field.name] = field.defaultValue ?? textDefault(field.name)
        break

      case 'textarea':
        if (field.name) data[field.name] = field.defaultValue ?? 'Sample text content.'
        break

      case 'number':
        if (field.name) data[field.name] = field.defaultValue ?? 0
        break

      case 'email':
        if (field.name) data[field.name] = field.defaultValue ?? 'sample@example.com'
        break

      case 'checkbox':
        if (field.name) data[field.name] = field.defaultValue ?? false
        break

      case 'date':
        if (field.name) data[field.name] = field.defaultValue ?? new Date().toISOString()
        break

      case 'select':
      case 'radio': {
        if (!field.name) break
        if (field.defaultValue != null) {
          data[field.name] = field.defaultValue
        } else if (field.options?.length) {
          const first = field.options[0]
          data[field.name] = typeof first === 'string' ? first : first.value
        }
        break
      }

      case 'code':
      case 'json':
        if (field.name) data[field.name] = field.defaultValue ?? null
        break

      // --- Composite fields ---
      case 'group':
        if ('name' in field && field.name) {
          data[field.name] = generateFieldDefaults(field.fields)
        } else {
          // Unnamed group — merge fields into parent
          Object.assign(data, generateFieldDefaults(field.fields))
        }
        break

      case 'array':
        if (field.name) data[field.name] = [generateFieldDefaults(field.fields)]
        break

      case 'blocks':
        if (field.name && field.blocks?.length) {
          const firstBlock = field.blocks[0]
          if (typeof firstBlock !== 'string') {
            data[field.name] = [
              {
                blockType: firstBlock.slug,
                ...generateFieldDefaults(firstBlock.fields),
              },
            ]
          }
        }
        break

      // --- Layout fields (no data, but contain sub-fields) ---
      case 'tabs':
        for (const tab of field.tabs) {
          Object.assign(data, generateFieldDefaults(tab.fields))
        }
        break

      case 'row':
      case 'collapsible':
        Object.assign(data, generateFieldDefaults(field.fields))
        break

      // --- Skip fields that need external resources ---
      // upload, relationship, richText, point, ui
      default:
        break
    }
  }

  return data
}

/** Derive a sensible placeholder from the field name. */
function textDefault(name: string): string {
  const lower = name.toLowerCase()
  if (lower === 'title' || lower === 'headline') return 'Sample Title'
  if (lower === 'body' || lower === 'description') return 'This is sample body text for preview.'
  if (lower === 'label' || lower === 'text' || lower === 'name') return 'Sample Text'
  if (lower.includes('url') || lower === 'target' || lower === 'destination')
    return 'https://example.com'
  if (lower === 'slug') return '' // slug auto-generates from title

  // Convert camelCase to readable: "subHeadline" → "Sample Sub Headline"
  const readable = name.replace(/([A-Z])/g, ' $1').trim()
  return `Sample ${readable.charAt(0).toUpperCase() + readable.slice(1)}`
}
