import type { Field, FieldHook } from 'payload'
import { customAlphabet } from 'nanoid'

const trackingIdNanoid = customAlphabet('0123456789abcdefghijklmnopqrstuvwxyz', 8)

export type TrackingOptions = {
  /** Scope of the tracking, e.g. `page`, `block`, `cta`, etc. */
  scope: string
  /** Stable slug used in generated IDs, e.g. `promo-banner`. */
  idPrefix: string
  /** Optional sibling fields to include in the ID, tried in order (e.g. slug, then title). */
  idContextFields?: string[]
  defaultEventName: string
  allowCustomEventName?: boolean
  includeImpression?: boolean
  includeClick?: boolean
}

export const normalizeTrackingIdPart = (value: string): string =>
  value
    .trim()
    .toLowerCase()
    .replace(/\s+/g, '-')
    .replace(/[^a-z0-9-]+/g, '')
    .replace(/-{2,}/g, '-')
    .replace(/^-|-$/g, '')

const resolveTrackingContext = (
  data: Record<string, unknown> | undefined,
  contextFields?: string[],
): string | undefined => {
  if (!data || !contextFields?.length) {
    return undefined
  }

  for (const field of contextFields) {
    const value = data[field]
    if (typeof value === 'string' && value.trim()) {
      const normalized = normalizeTrackingIdPart(value)
      if (normalized) {
        return normalized
      }
    }
  }

  return undefined
}

/** Builds `{scope}-{prefix}[-{context}]-{suffix}`. */
export const generateTrackingId = (scope: string, idPrefix: string, context?: string): string => {
  const parts = [scope, normalizeTrackingIdPart(idPrefix)]

  if (context) {
    parts.push(normalizeTrackingIdPart(context))
  }

  parts.push(trackingIdNanoid())

  return parts.join('-')
}

const createTrackingIdHook =
  ({
    scope,
    idPrefix,
    idContextFields,
  }: Pick<TrackingOptions, 'scope' | 'idPrefix' | 'idContextFields'>): FieldHook =>
  ({ data, value }) => {
    if (typeof value === 'string' && value.trim()) {
      return value.trim()
    }

    const context = resolveTrackingContext(
      data as Record<string, unknown> | undefined,
      idContextFields,
    )

    return generateTrackingId(scope, idPrefix, context)
  }

export const trackingFields = ({
  scope,
  idPrefix,
  idContextFields,
  defaultEventName,
  allowCustomEventName = true,
  includeImpression = false,
  includeClick = false,
}: TrackingOptions): Field => {
  const trackingIdHook = createTrackingIdHook({ scope, idPrefix, idContextFields })

  return {
    name: 'tracking',
    type: 'group',
    label: { en: 'Analytics Tracking', zh: '埋点配置' },
    admin: {
      description: {
        en: 'Configure tracking rules for this content.',
        zh: '配置当前内容的埋点规则。',
      },
    },
    fields: [
      {
        name: 'enabled',
        label: { en: 'Enabled', zh: '启用' },
        type: 'checkbox',
        defaultValue: true,
        admin: {
          description: {
            en: 'When enabled, tracking data for this module will be reported; when disabled, all related data reporting stops.',
            zh: '开启后将上报此模块的埋点数据；关闭则停止所有相关数据的上报。',
          },
        },
      },
      {
        name: 'scope',
        label: { en: 'Scope', zh: '范围' },
        type: 'text',
        defaultValue: scope,
        admin: {
          readOnly: true,
          description: {
            en: 'Module name to distinguish data sources (e.g. `page`, `block`, `cta`). Use English values.',
            zh: '业务模块名称，用于区分数据来源（如`page`、`block`、`cta`），建议填写英文。',
          },
        },
      },
      {
        name: 'eventName',
        label: { en: 'Event Name', zh: '事件名称' },
        type: 'text',
        defaultValue: defaultEventName,
        admin: {
          condition: () => !!allowCustomEventName,
          description: {
            en: 'Unique event identifier. Use a meaningful English phrase for easy recognition and analysis (e.g. member_day_click).',
            zh: '事件的唯一标识，请使用有意义的英文词组，便于识别与数据分析（如 member_day_click）。',
          },
        },
      },
      {
        name: 'trackImpression',
        label: { en: 'Track Impression', zh: '追踪曝光' },
        type: 'checkbox',
        defaultValue: !!includeImpression,
      },
      {
        name: 'trackClick',
        label: { en: 'Track Click', zh: '追踪点击' },
        type: 'checkbox',
        defaultValue: !!includeClick,
      },
      {
        name: 'trackingId',
        label: { en: 'Tracking ID', zh: '追踪 ID' },
        type: 'text',
        admin: {
          description: {
            en: 'Auto-generated as {scope}-{prefix}[-{context}]-{suffix}. Leave blank to regenerate; enter a value to override. Can be used for campaign names, channel identifiers, or to associate with specific promotions.',
            zh: '自动生成格式为 {scope}-{prefix}[-{context}]-{suffix}，留空则重新生成，输入值则覆盖。可输入营销活动，渠道标识，或用于关联特定推广活动。',
          },
        },
        hooks: {
          beforeValidate: [trackingIdHook],
          beforeDuplicate: [() => ''],
        },
      },
      {
        name: 'additionalMetadata',
        label: { en: 'Additional Metadata', zh: '额外元数据' },
        type: 'json',
        admin: {
          description: {
            en: 'JSON format only. Used to pass additional tracking configuration for richer analytics dimensions. Leave empty if not needed.',
            zh: '仅支持Json格式输入，用于透传额外的埋点配置以丰富分析维度，如无可留空。',
          },
        },
      },
    ],
  }
}
