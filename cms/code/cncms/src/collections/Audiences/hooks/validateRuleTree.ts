import type { CollectionBeforeChangeHook } from 'payload'
import { ValidationError } from 'payload'

import { toEpochMilliseconds } from '@/federation/audiences/dateTime'
import { collectParameterIds } from '@/federation/audiences/evaluator'
import { isRuleTree, validateTree } from '@/federation/audiences/validateTree'
import type { AudienceParameter, RuleGroup } from '@/federation/audiences/types'

/**
 * Validates the `rules` JSON before write:
 * - shape matches the RuleTree discriminated union
 * - every `parameterId` points to an existing active audience-parameter
 * - every `operator` is in the catalog for that parameter's `type`
 * - every `value` matches the operator's expected shape (and enum values
 *   intersect the parameter's options when applicable)
 *
 * Validation is in-process: it reads `audience-parameters` via the Local API
 * with `overrideAccess: true` because this is an internal admin hook, not a
 * public mutation path.
 */
const throwRulesValidationError = (
  req: Parameters<CollectionBeforeChangeHook>[0]['req'],
  message: string,
): never => {
  throw new ValidationError(
    {
      collection: 'audiences',
      errors: [{ label: 'Audience Rules', message, path: 'rules' }],
    },
    req?.t,
  )
}

export const validateRuleTree: CollectionBeforeChangeHook = async ({ data, req }) => {
  const tree = data?.rules
  if (!isRuleTree(tree)) {
    throwRulesValidationError(
      req,
      'Audience rules must be a valid rule tree (group with combinator + children).',
    )
  }

  // Load only the parameters this rule tree references — not the whole
  // collection. A `limit: 1000` scan silently drops parameters past the cap
  // (the project runs thousands), which would falsely reject a rule that
  // points at one of them.
  const referencedIds = [...collectParameterIds(tree)]
  const items =
    referencedIds.length > 0
      ? await req.payload.find({
          collection: 'audience-parameters',
          where: { id: { in: referencedIds } },
          pagination: false,
          limit: referencedIds.length,
          depth: 0,
          overrideAccess: true,
          req,
        })
      : { docs: [] }

  const params = new Map<number, AudienceParameter>()
  for (const doc of items.docs as unknown as Array<Record<string, unknown>>) {
    const id = doc.id
    if (typeof id !== 'number') continue
    const key = typeof doc.key === 'string' ? doc.key : ''
    const label = typeof doc.label === 'string' ? doc.label : key
    const type = doc.type as AudienceParameter['type']
    const activeInd = doc.activeInd !== false
    const options = Array.isArray(doc.options)
      ? (doc.options as Array<{ value?: unknown; label?: unknown }>)
          .map((row) => ({
            value: typeof row?.value === 'string' ? row.value : '',
            label: typeof row?.label === 'string' ? row.label : '',
          }))
          .filter((row) => row.value.length > 0)
      : []
    const source = (doc.source === 'server' ? 'server' : 'wire') as AudienceParameter['source']
    const serverProvider =
      source === 'server' && typeof doc.serverProvider === 'string'
        ? (doc.serverProvider as AudienceParameter['serverProvider'])
        : undefined
    params.set(id, { id, key, label, type, activeInd, options, source, serverProvider })
  }

  try {
    validateTree(tree, params)
  } catch (err) {
    const message = err instanceof Error ? err.message : String(err)
    throwRulesValidationError(req, message)
  }

  // Normalize on every save, including API writes and unchanged legacy editor values.
  const normalizeDates = (group: RuleGroup): void => {
    for (const child of group.children) {
      if ('children' in child) normalizeDates(child)
      else if (params.get(child.parameterId)?.type === 'dateTime') {
        child.value = toEpochMilliseconds(child.value)
      }
    }
  }
  normalizeDates(tree)
}
