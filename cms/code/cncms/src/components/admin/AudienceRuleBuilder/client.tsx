'use client'

import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import {
  Button,
  CheckboxInput,
  FieldDescription,
  FieldError,
  FieldLabel,
  ReactSelect,
  type ReactSelectOption,
  useField,
  useForm,
  useLocale,
} from '@payloadcms/ui'
import type { JSONFieldClientProps } from 'payload'
import {
  QueryBuilder,
  RuleGroupBodyComponents,
  RuleGroupHeaderComponents,
  ValueEditor,
  defaultTranslations,
  useRuleGroup,
  type ActionProps,
  type CombinatorSelectorProps,
  type Field as QbField,
  type FieldSelectorProps,
  type NotToggleProps,
  type OperatorSelectorProps,
  type RuleGroupProps,
  type RuleGroupType,
  type ValueEditorProps,
} from 'react-querybuilder'

// SCSS @use'es react-querybuilder's SCSS source — gives compile-time access
// to its `$rqb-*` variables. No CSS import here.
import './index.scss'

import { DateTimeValueEditor } from './DateTimeValueEditor'
import { toEpochMilliseconds } from '@/federation/audiences/dateTime'

import { OPERATORS_BY_TYPE } from '@/federation/audiences/operators'
import type {
  AudienceParameter,
  AudienceParameterType,
  Operator,
  RuleGroup,
  RuleLeaf,
  RuleTree,
} from '@/federation/audiences/types'

/**
 * Adobe Target-style audience rule builder. Wraps react-querybuilder, fetches
 * the active `audience-parameters` once on mount, maps each parameter's type
 * to its operator catalog, and persists the tree as RuleTree JSON.
 */
type QbRule = {
  field: string
  operator: string
  value: unknown
}
type QbGroup = {
  combinator: 'and' | 'or'
  not?: boolean
  rules: Array<QbGroup | QbRule>
}

const EMPTY_GROUP: QbGroup = { combinator: 'and', rules: [] }

/**
 * Resolve a value that may come back from the REST API as either a plain string
 * or a locale-keyed object (`{ zh: '会员' }`). The `label` fields on
 * `audience-parameters` are `localized: true`, so when the request resolves to
 * the `all` locale (e.g. a stale admin locale preference) Payload returns the
 * locale map instead of a flat string. Prefer the active locale, then any
 * available value, so the rule-builder never renders blank option labels.
 */
const resolveLocalized = (value: unknown, localeCode: string | undefined): string => {
  if (typeof value === 'string') return value
  if (value && typeof value === 'object') {
    const map = value as Record<string, unknown>
    const picked = (localeCode ? map[localeCode] : undefined) ?? Object.values(map)[0]
    return typeof picked === 'string' ? picked : ''
  }
  return ''
}

/**
 * Value editor for `between` / `notBetween`: two number inputs that emit a
 * single comma-separated string (`"min,max"`) — the shape RQB carries
 * internally and that `qbRuleToLeaf` already parses back into the
 * `[min, max]` array we persist. Either side can be left blank while the
 * author is mid-edit; the server-side validator catches incomplete pairs.
 */
const RangeValueEditor: React.FC<{
  value: unknown
  onChange: (value: string) => void
  disabled?: boolean
  wrapperClass: string
  hasError: boolean
}> = ({ value, onChange, disabled, wrapperClass, hasError }) => {
  const parts =
    typeof value === 'string'
      ? value.split(',')
      : Array.isArray(value)
        ? (value as unknown[]).map((v) => (v == null ? '' : String(v)))
        : []
  const minStr = parts[0] ?? ''
  const maxStr = parts[1] ?? ''

  const emit = (nextMin: string, nextMax: string): void => {
    onChange(`${nextMin.trim()},${nextMax.trim()}`)
  }

  return (
    <div className={`${wrapperClass} audience-rule-value--range`}>
      <div className="field-type text">
        <input
          type="number"
          value={minStr}
          disabled={disabled}
          placeholder="min"
          aria-invalid={hasError || undefined}
          onChange={(e) => emit(e.target.value, maxStr)}
        />
      </div>
      <span className="audience-rule-value--range-sep">and</span>
      <div className="field-type text">
        <input
          type="number"
          value={maxStr}
          disabled={disabled}
          placeholder="max"
          aria-invalid={hasError || undefined}
          onChange={(e) => emit(minStr, e.target.value)}
        />
      </div>
    </div>
  )
}

/**
 * Context that carries the path of the offending rule (if any) from the
 * `AudienceRuleBuilder` shell down into the custom value editor, so the
 * leaf input can render with Payload's error-state styling.
 *
 * The path is the RQB-shaped index array — e.g. `[0]` for the first rule,
 * `[1, 2]` for the third rule inside the second nested group. `null` means
 * nothing is currently flagged.
 */
const InvalidLeafPathContext = createContext<number[] | null>(null)

/** Parse `rules.children[0].children[2]: …` → `[0, 2]`. */
const parseRulesErrorPath = (message: string | undefined | null): number[] | null => {
  if (!message || typeof message !== 'string') return null
  if (!message.startsWith('rules')) return null
  const indices = [...message.matchAll(/\.children\[(\d+)\]/g)].map((m) => Number(m[1]))
  return indices.length > 0 ? indices : null
}

const pathsEqual = (a: number[] | null, b: readonly number[] | null): boolean => {
  if (!a || !b) return false
  if (a.length !== b.length) return false
  for (let i = 0; i < a.length; i++) if (a[i] !== b[i]) return false
  return true
}

const OPERATOR_LABELS: Record<Operator, string> = {
  equals: 'equals',
  doesNotEqual: 'does not equal',
  equalsCaseSensitive: 'equals (case sensitive)',
  doesNotEqualCaseSensitive: 'does not equal (case sensitive)',
  contains: 'contains',
  doesNotContain: 'does not contain',
  containsCaseSensitive: 'contains (case sensitive)',
  doesNotContainCaseSensitive: 'does not contain (case sensitive)',
  startsWith: 'starts with',
  doesNotStartWith: 'does not start with',
  endsWith: 'ends with',
  doesNotEndWith: 'does not end with',
  matchesRegex: 'matches regex',
  greaterThan: 'is greater than',
  greaterThanOrEqual: 'is greater than or equal to',
  lessThan: 'is less than',
  lessThanOrEqual: 'is less than or equal to',
  between: 'is between',
  notBetween: 'is not between',
  isOneOf: 'is one of',
  isNotOneOf: 'is not one of',
  isTrue: 'is true',
  isFalse: 'is false',
  before: 'is before',
  after: 'is after',
}

const NULL_VALUE_OPERATORS = new Set<Operator>(['isTrue', 'isFalse'])
const RANGE_VALUE_OPERATORS = new Set<Operator>(['between', 'notBetween'])
const LIST_VALUE_OPERATORS = new Set<Operator>(['isOneOf', 'isNotOneOf'])

const inputTypeFor = (type: AudienceParameterType): string => {
  if (type === 'number') return 'number'
  return 'text'
}

const buildQbFields = (params: AudienceParameter[]): QbField[] =>
  params.map((p) => {
    const operators = OPERATORS_BY_TYPE[p.type].map((op) => ({
      name: op,
      label: OPERATOR_LABELS[op],
    }))
    // Stash our parameter type on the QB field config so the custom value
    // editor can pick the right input (date picker for dateTime, etc.). RQB
    // forwards everything on the field config to consumers via `fieldData`.
    const base: QbField & { dataType: AudienceParameterType } = {
      name: String(p.id),
      label: `${p.label} (${p.key})`,
      inputType: inputTypeFor(p.type),
      operators,
      dataType: p.type,
    }
    if (p.type === 'enum') {
      // Default to 'select' (single) — the per-render `getValueEditorType`
      // callback in <QueryBuilder> upgrades to 'multiselect' for list
      // operators like `isOneOf`/`isNotOneOf`.
      return {
        ...base,
        valueEditorType: 'select',
        values: p.options.map((opt) => ({ name: opt.value, label: opt.label })),
      }
    }
    if (p.type === 'boolean') {
      return {
        ...base,
        valueEditorType: 'checkbox',
        defaultValue: false,
      }
    }
    return base
  })

const ruleLeafToQb = (leaf: RuleLeaf): QbRule => {
  let value = leaf.value
  if (NULL_VALUE_OPERATORS.has(leaf.operator)) value = ''
  else if (RANGE_VALUE_OPERATORS.has(leaf.operator) && Array.isArray(value)) {
    value = value.join(',')
  } else if (LIST_VALUE_OPERATORS.has(leaf.operator) && Array.isArray(value)) {
    value = value.join(',')
  }
  return { field: String(leaf.parameterId), operator: leaf.operator, value }
}

const ruleGroupToQb = (group: RuleGroup): QbGroup => ({
  combinator: group.combinator,
  ...(group.not ? { not: true } : {}),
  rules: group.children.map((child) =>
    'children' in child ? ruleGroupToQb(child) : ruleLeafToQb(child),
  ),
})

const isQbGroup = (node: QbGroup | QbRule): node is QbGroup =>
  Array.isArray((node as QbGroup).rules)

const parseListValue = (raw: unknown): unknown[] => {
  if (Array.isArray(raw)) return raw
  if (typeof raw === 'string') {
    return raw
      .split(',')
      .map((s) => s.trim())
      .filter((s) => s.length > 0)
  }
  return []
}

const qbRuleToLeaf = (
  rule: QbRule,
  paramsById: Map<number, AudienceParameter>,
): RuleLeaf | null => {
  const id = Number(rule.field)
  if (!Number.isFinite(id)) return null
  const parameter = paramsById.get(id)
  if (!parameter) return null
  const operator = rule.operator as Operator
  if (!OPERATORS_BY_TYPE[parameter.type].includes(operator)) return null

  if (NULL_VALUE_OPERATORS.has(operator)) {
    return { parameterId: id, operator, value: null }
  }
  if (RANGE_VALUE_OPERATORS.has(operator)) {
    const parts = parseListValue(rule.value)
      .map((v) => Number(v))
      .filter((n) => Number.isFinite(n))
    if (parts.length !== 2) return { parameterId: id, operator, value: [0, 0] }
    return { parameterId: id, operator, value: [parts[0], parts[1]] }
  }
  if (LIST_VALUE_OPERATORS.has(operator)) {
    const items = parseListValue(rule.value)
    if (parameter.type === 'number') {
      const nums = items.map((v) => Number(v)).filter((n) => Number.isFinite(n))
      return { parameterId: id, operator, value: nums }
    }
    return { parameterId: id, operator, value: items.map(String) }
  }

  if (parameter.type === 'dateTime') {
    return { parameterId: id, operator, value: toEpochMilliseconds(rule.value) ?? '' }
  }
  if (parameter.type === 'number') {
    const n = Number(rule.value)
    return { parameterId: id, operator, value: Number.isFinite(n) ? n : 0 }
  }
  if (parameter.type === 'boolean') {
    return { parameterId: id, operator, value: rule.value === true || rule.value === 'true' }
  }
  return { parameterId: id, operator, value: String(rule.value ?? '') }
}

/**
 * Custom value editor — swaps RQB's native `<select>` / `<select multiple>` for
 * Payload's `ReactSelect` (which is searchable, tag-styled, and matches the
 * `WhereBuilder` chips in collection list views). All other editor types
 * (text input, number input, checkbox) fall through to the default.
 *
 * Defined at module scope per RQB's docs:
 * https://react-querybuilder.js.org/docs/tips/common-mistakes
 */
const PayloadValueEditor: React.FC<ValueEditorProps> = (props) => {
  const { type, operator, values, value, handleOnChange, disabled, path } = props

  // List operators always render as multi even if the field's declared
  // `valueEditorType` says otherwise — defensive against the `type` prop
  // being slow to update when the operator switches.
  const isListOperator = operator === 'isOneOf' || operator === 'isNotOneOf'
  const isRangeOperator = operator === 'between' || operator === 'notBetween'

  // Highlight this editor when the server-side validator flagged this exact
  // leaf path. Compares the RQB path (e.g. `[0]`, `[1, 2]`) against the path
  // parsed out of the `ValidationError` message.
  const invalidLeafPath = useContext(InvalidLeafPathContext)
  const hasError = pathsEqual(invalidLeafPath, path as readonly number[])
  const wrapperClass = `audience-rule-value${hasError ? ' audience-rule-value--error' : ''}`

  // The QB field config carries our parameter's data type via `dataType`
  // (set in `buildQbFields`). We use it to dispatch to Payload's native
  // date picker for `dateTime` parameters.
  const dataType = (props.fieldData as { dataType?: AudienceParameterType } | undefined)?.dataType

  if (dataType === 'dateTime' && !isListOperator) {
    return (
      <DateTimeValueEditor
        value={value}
        onChange={handleOnChange}
        disabled={disabled}
        wrapperClass={wrapperClass}
      />
    )
  }

  if (isRangeOperator) {
    return (
      <RangeValueEditor
        value={value}
        onChange={handleOnChange}
        disabled={disabled}
        wrapperClass={wrapperClass}
        hasError={hasError}
      />
    )
  }

  // Payload-styled text / number input — wrap in `.field-type.text` so it
  // inherits the global `.field-type.text:not(.has-many) input` rule.
  if (type === 'text' && !isListOperator) {
    return (
      <div className={`field-type text ${wrapperClass}`}>
        <input
          type={props.inputType === 'number' ? 'number' : 'text'}
          value={typeof value === 'string' || typeof value === 'number' ? String(value) : ''}
          disabled={disabled}
          onChange={(e) => handleOnChange(e.target.value)}
          aria-invalid={hasError || undefined}
        />
      </div>
    )
  }

  if ((type === 'select' || type === 'multiselect' || isListOperator) && Array.isArray(values)) {
    const isMulti = type === 'multiselect' || isListOperator
    const options: ReactSelectOption[] = (values as Array<{ name: string; label: string }>).map(
      (v) => ({ value: v.name, label: v.label }),
    )

    let current: ReactSelectOption | ReactSelectOption[] | undefined
    if (isMulti) {
      const items = Array.isArray(value)
        ? (value as string[])
        : typeof value === 'string'
          ? value
              .split(',')
              .map((s) => s.trim())
              .filter(Boolean)
          : []
      current = options.filter((opt) => items.includes(opt.value as string))
    } else {
      current = options.find((opt) => opt.value === value) ?? undefined
    }

    return (
      <div className={wrapperClass}>
        <ReactSelect
          options={options}
          value={current}
          isMulti={isMulti}
          isClearable={!isMulti}
          isSearchable
          disabled={disabled}
          onChange={(selected) => {
            if (isMulti) {
              const arr = (selected as ReactSelectOption[]) ?? []
              handleOnChange(arr.map((o) => o.value))
            } else {
              const opt = selected as ReactSelectOption | null
              handleOnChange(opt?.value ?? '')
            }
          }}
        />
      </div>
    )
  }

  return (
    <div className={wrapperClass}>
      <ValueEditor {...props} />
    </div>
  )
}

/**
 * Generic single-select selector wired to Payload's `ReactSelect`. Used for
 * RQB's combinator (AND/OR), field, and operator dropdowns — all share the
 * same `BaseSelectorProps` shape (`value`, `options`, `handleOnChange`).
 *
 * `options` can be a flat list (`Option[]`) or grouped (`OptionGroup[]`). We
 * normalize both into ReactSelect's group format so search and selection
 * work consistently.
 */
type RqbOptionList = ReadonlyArray<
  | { name: string; label: string }
  | { label: string; options: ReadonlyArray<{ name: string; label: string }> }
>

const isGroupedOptions = (
  opts: RqbOptionList,
): opts is ReadonlyArray<{
  label: string
  options: ReadonlyArray<{ name: string; label: string }>
}> => opts.length > 0 && Array.isArray((opts[0] as { options?: unknown }).options)

const PayloadValueSelector: React.FC<{
  value?: string
  options: RqbOptionList
  handleOnChange: (value: string) => void
  disabled?: boolean
  title?: string
  className?: string
}> = ({ value, options, handleOnChange, disabled, className }) => {
  if (isGroupedOptions(options)) {
    const groups = options.map((g) => ({
      label: g.label,
      options: g.options.map((o) => ({ value: o.name, label: o.label })),
    }))
    const allOptions = groups.flatMap((g) => g.options)
    const current = allOptions.find((o) => o.value === value) ?? undefined
    return (
      <ReactSelect
        options={groups}
        value={current}
        isSearchable
        isClearable={false}
        disabled={disabled}
        className={className}
        onChange={(selected) => {
          const opt = selected as ReactSelectOption | null
          if (opt) handleOnChange(opt.value as string)
        }}
      />
    )
  }
  const flatOptions = options as ReadonlyArray<{ name: string; label: string }>
  const flat = flatOptions.map((o) => ({ value: o.name, label: o.label }))
  const current = flat.find((o) => o.value === value) ?? undefined
  return (
    <ReactSelect
      options={flat}
      value={current}
      isSearchable
      isClearable={false}
      disabled={disabled}
      className={className}
      onChange={(selected) => {
        const opt = selected as ReactSelectOption | null
        if (opt) handleOnChange(opt.value as string)
      }}
    />
  )
}

const PayloadCombinatorSelector: React.FC<CombinatorSelectorProps> = ({
  value,
  options,
  handleOnChange,
  disabled,
  title,
  className,
}) => (
  <PayloadValueSelector
    value={value}
    options={options as unknown as RqbOptionList}
    handleOnChange={handleOnChange}
    disabled={disabled}
    title={title}
    className={className}
  />
)

const PayloadFieldSelector: React.FC<FieldSelectorProps> = ({
  value,
  options,
  handleOnChange,
  disabled,
  title,
  className,
}) => (
  <PayloadValueSelector
    value={value}
    options={options as unknown as RqbOptionList}
    handleOnChange={handleOnChange}
    disabled={disabled}
    title={title}
    className={className}
  />
)

const PayloadOperatorSelector: React.FC<OperatorSelectorProps> = ({
  value,
  options,
  handleOnChange,
  disabled,
  title,
  className,
}) => (
  <PayloadValueSelector
    value={value}
    options={options as unknown as RqbOptionList}
    handleOnChange={handleOnChange}
    disabled={disabled}
    title={title}
    className={className}
  />
)

/**
 * NOT toggle rendered with Payload's `CheckboxInput` so it matches every
 * other checkbox in the admin (same box size, focus ring, hover state).
 * The label sits to the right of the box via Payload's own markup.
 */
const PayloadNotToggle: React.FC<NotToggleProps> = ({
  checked,
  handleOnChange,
  label,
  title,
  disabled,
  path,
}) => {
  const id = `notToggle-${(path ?? []).join('-')}`
  return (
    <span title={title} style={{ display: 'inline-flex', alignItems: 'center' }}>
      <CheckboxInput
        id={id}
        name={id}
        checked={Boolean(checked)}
        onToggle={(e) => handleOnChange(e.target.checked)}
        label={typeof label === 'string' ? label : 'Exclude'}
        readOnly={disabled}
      />
    </span>
  )
}

/**
 * Custom `RuleGroup` — same DOM as RQB's default (header + body) plus a
 * footer row inside the body for `+ Rule` / `+ Group`. Putting the actions
 * at the bottom keeps the header focused on the combinator/Not/Remove,
 * matches Adobe Target's layout, and lets the branch line connect through
 * to the buttons (they live inside `.ruleGroup-body`, so the same branch
 * CSS that decorates `.rule::before` applies to `.ruleGroup-footer::before`
 * via the override in `index.scss`).
 *
 * Add actions are duplicated — the originals still render in the header
 * (so RQB's accessibility + hotkey wiring stays intact) and are visually
 * suppressed via CSS in the header position; the footer is the visible
 * authoring affordance.
 *
 * Defined at module scope per RQB's docs:
 * https://react-querybuilder.js.org/docs/tips/common-mistakes
 */
const PayloadRuleGroup: React.FC<RuleGroupProps> = (props) => {
  const rg = useRuleGroup(props)
  const level = (props.path?.length ?? 0) as number
  const isNested = level > 0
  return (
    <div className={rg.outerClassName}>
      <div className={rg.classNames.header}>
        <RuleGroupHeaderComponents {...rg} />
      </div>
      <div className={rg.classNames.body}>
        <RuleGroupBodyComponents {...rg} />
        <div className="ruleGroup-footer">
          <Button
            buttonStyle="pill"
            size="small"
            icon="plus"
            iconPosition="left"
            iconStyle="without-border"
            onClick={(e) => rg.addRule(e)}
          >
            Rule
          </Button>
          {!isNested ? (
            <Button
              buttonStyle="pill"
              size="small"
              icon="plus"
              iconPosition="left"
              iconStyle="without-border"
              onClick={(e) => rg.addGroup(e)}
            >
              Group
            </Button>
          ) : null}
        </div>
      </div>
    </div>
  )
}

/**
 * Remove-rule / remove-group action — Payload `<Button>` with the `x` icon.
 * Matches `+ Rule` / `+ Group` (pill style, text + icon) so all rule-row
 * action buttons share one visual idiom.
 */
const PayloadRemoveAction: React.FC<ActionProps> = ({ handleOnClick, label, disabled, title }) => (
  <Button
    buttonStyle="pill"
    size="small"
    icon="x"
    iconPosition="left"
    iconStyle="without-border"
    onClick={(e) => handleOnClick(e)}
    disabled={disabled}
    tooltip={title}
  >
    {label}
  </Button>
)

/**
 * Convert a react-querybuilder `QbGroup` (the shape RQB owns internally) into
 * our persisted `RuleTree` JSON. Walks the tree recursively, dispatching each
 * leaf through `qbRuleToLeaf` for parameter/operator validation + value
 * coercion. Unknown parameters or operators in a leaf produce `null`, which
 * is filtered out — the result is always a clean tree the federation
 * evaluator can consume.
 */
const qbToRuleTree = (group: QbGroup, paramsById: Map<number, AudienceParameter>): RuleTree => {
  const walk = (node: QbGroup): RuleGroup => ({
    combinator: node.combinator,
    ...(node.not ? { not: true } : {}),
    children: node.rules
      .map((child) => (isQbGroup(child) ? walk(child) : qbRuleToLeaf(child as QbRule, paramsById)))
      .filter((c): c is RuleGroup | RuleLeaf => c !== null),
  })
  return walk(group)
}

/**
 * Payload JSON field component that mounts the audience rule builder on
 * `audiences.rules`. Responsibilities:
 *
 * - Renders Payload's `FieldLabel` + `FieldDescription` so the field row
 *   matches the rest of the admin form (single-column layout, no sidebar).
 * - Lazily fetches the active `audience-parameters` set via the REST API and
 *   maps each parameter into a `react-querybuilder` field config (catalog
 *   of operators, value editor type, enum options, etc.).
 * - Wraps `<QueryBuilder>` in **uncontrolled mode** (`defaultQuery` +
 *   `onQueryChange`) per RQB's recommended pattern — RQB owns rule IDs and
 *   the input keeps focus across keystrokes; we project changes back into
 *   Payload's form state via `useField().setValue`.
 * - Swaps RQB's default selectors, value editor, and action buttons for
 *   Payload-styled equivalents (`PayloadValueSelector`, `PayloadValueEditor`,
 *   `PayloadRemoveAction`; add actions rendered directly inside the
 *   `PayloadRuleGroup` footer).
 * - Caps nesting at 2 levels (root + one nested group) by hiding `+ Group`
 *   inside any nested group.
 *
 * All inline props (`translations`, `controlClassnames`, `controlElements`,
 * `getValueEditorType`, `onQueryChange`) are memoized so RQB's per-prop
 * memoization holds across renders.
 *
 * @see https://react-querybuilder.js.org/docs/tips/maximizing-performance
 */
export const AudienceRuleBuilder: React.FC<JSONFieldClientProps> = ({
  field,
  path,
  readOnly: readOnlyFromProps,
}) => {
  const label =
    typeof field?.label === 'string' && field.label.length > 0 ? field.label : 'Audience Rules'
  const description =
    typeof field?.admin?.description === 'string' ? field.admin.description : undefined
  const required = field?.required ?? false
  const locale = useLocale()
  const localeCode = locale && typeof locale === 'object' ? locale.code : undefined
  const { disabled: formDisabled } = useForm()
  const isReadOnly = Boolean(readOnlyFromProps) || formDisabled
  const { value, setValue, errorMessage, showError } = useField<RuleTree | null>({ path })
  const [parameters, setParameters] = useState<AudienceParameter[]>([])
  const [error, setError] = useState<string | null>(null)
  const invalidLeafPath = useMemo(
    () => (showError ? parseRulesErrorPath(errorMessage) : null),
    [errorMessage, showError],
  )

  useEffect(() => {
    let cancelled = false
    const load = async (): Promise<void> => {
      try {
        // limit=0 returns all active parameters (no pagination) — the picker
        // must see every parameter to render existing rules, and the project
        // runs thousands. The field selector is a searchable ReactSelect, so a
        // large set stays usable via typeahead.
        const localeParam = localeCode ? `&locale=${encodeURIComponent(localeCode)}` : ''
        const res = await fetch(
          `/api/audience-parameters?where[activeInd][equals]=true&limit=0&depth=0${localeParam}`,
          { credentials: 'include' },
        )
        if (!res.ok) {
          setError(`Failed to load audience parameters (${res.status}).`)
          return
        }
        const data = (await res.json()) as { docs?: Array<Record<string, unknown>> }
        if (cancelled) return
        const items: AudienceParameter[] = []
        for (const doc of data.docs ?? []) {
          const id = doc.id
          if (typeof id !== 'number') continue
          const options = Array.isArray(doc.options)
            ? (doc.options as Array<{ value?: unknown; label?: unknown }>)
                .map((row) => ({
                  value: typeof row?.value === 'string' ? row.value : '',
                  label: resolveLocalized(row?.label, localeCode),
                }))
                .filter((row) => row.value.length > 0)
            : []
          const source = (doc.source === 'server' ? 'server' : 'wire') as 'wire' | 'server'
          items.push({
            id,
            key: typeof doc.key === 'string' ? doc.key : '',
            label: resolveLocalized(doc.label, localeCode),
            type: (doc.type ?? 'text') as AudienceParameterType,
            activeInd: doc.activeInd !== false,
            options,
            source,
            serverProvider:
              source === 'server' && typeof doc.serverProvider === 'string'
                ? (doc.serverProvider as 'currentDateTime')
                : undefined,
          })
        }
        setParameters(items)
      } catch (err) {
        if (!cancelled) setError(`Failed to load audience parameters: ${String(err)}`)
      }
    }
    void load()
    return () => {
      cancelled = true
    }
  }, [localeCode])

  const qbFields = useMemo(() => buildQbFields(parameters), [parameters])
  const paramsById = useMemo(() => {
    const map = new Map<number, AudienceParameter>()
    for (const p of parameters) map.set(p.id, p)
    return map
  }, [parameters])

  // Capture the initial query once for uncontrolled mode — RQB owns rule IDs
  // and internal state after mount, so controlled re-pushes don't remount
  // (and steal focus from) inputs. We still listen to changes via
  // onQueryChange and project them back into Payload's form state.
  const [initialQuery] = useState<QbGroup>(() =>
    value && typeof value === 'object' && 'combinator' in value
      ? ruleGroupToQb(value as RuleGroup)
      : EMPTY_GROUP,
  )

  // Memoize inline props so RQB doesn't see new references each render — per
  // the docs: "Each prop passed to QueryBuilder should have a stable reference
  // or be memoized." https://react-querybuilder.js.org/docs/tips/maximizing-performance
  const memoTranslations = useMemo(
    () => ({
      ...defaultTranslations,
      // Icons supply the visual symbol — labels are the words only.
      addRule: { label: 'Rule', title: 'Add rule' },
      addGroup: { label: 'Group', title: 'Add group' },
      removeRule: { label: 'Remove', title: 'Remove rule' },
      removeGroup: { label: 'Remove group', title: 'Remove group' },
      notToggle: {
        label: 'Exclude',
        title:
          'Exclude viewers who match this group. When checked, the audience matches viewers whose context does NOT satisfy the rules below. ' +
          'Example: Exclude (memberLevel equals Gold) matches everyone except Gold members.',
      },
    }),
    [],
  )
  const memoControlClassnames = useMemo(
    () => ({ queryBuilder: 'queryBuilder-justified queryBuilder-branches' }),
    [],
  )

  // Swap RQB's default value editor + action buttons for Payload-styled
  // equivalents. Same reference every render so RQB's memoization holds.
  const memoControlElements = useMemo(
    () => ({
      ruleGroup: PayloadRuleGroup,
      notToggle: PayloadNotToggle,
      valueEditor: PayloadValueEditor,
      combinatorSelector: PayloadCombinatorSelector,
      fieldSelector: PayloadFieldSelector,
      operatorSelector: PayloadOperatorSelector,
      // Add buttons live in `PayloadRuleGroup`'s footer instead of the
      // default header position — null out the header slots so RQB doesn't
      // render duplicates.
      addRuleAction: null,
      addGroupAction: null,
      removeRuleAction: PayloadRemoveAction,
      removeGroupAction: PayloadRemoveAction,
    }),
    [],
  )

  // List operators (`isOneOf` / `isNotOneOf`) always use multi-select; every
  // other operator falls through to the field's own `valueEditorType`. We
  // don't gate on parameter type here because list operators only ever
  // appear in catalogs that warrant multi-value input.
  const memoGetValueEditorType = useCallback(
    (_fieldName: string, operator: string) =>
      operator === 'isOneOf' || operator === 'isNotOneOf' ? 'multiselect' : null,
    [],
  )

  const handleQueryChange = useCallback(
    (next: RuleGroupType) => {
      const tree = qbToRuleTree(next as QbGroup, paramsById)
      setValue(tree)
    },
    [paramsById, setValue],
  )

  return (
    <div className="field-type audience-rule-builder-field">
      <FieldLabel label={label} required={required} path={path} />
      {error ? (
        <div className="audience-rule-builder audience-rule-builder--error">{error}</div>
      ) : parameters.length === 0 ? (
        <div className="audience-rule-builder audience-rule-builder--empty">
          No active audience parameters yet — create one before authoring rules.
        </div>
      ) : (
        <div className="audience-rule-builder">
          <InvalidLeafPathContext.Provider value={invalidLeafPath}>
            <QueryBuilder
              fields={qbFields}
              defaultQuery={initialQuery as RuleGroupType}
              onQueryChange={handleQueryChange}
              enableMountQueryChange={false}
              showNotToggle
              addRuleToNewGroups
              disabled={isReadOnly}
              controlClassnames={memoControlClassnames}
              controlElements={memoControlElements}
              getValueEditorType={memoGetValueEditorType}
              translations={memoTranslations}
            />
          </InvalidLeafPathContext.Provider>
        </div>
      )}
      {description ? <FieldDescription description={description} path={path} /> : null}
      <FieldError message={errorMessage} showError={showError} path={path} />
    </div>
  )
}
