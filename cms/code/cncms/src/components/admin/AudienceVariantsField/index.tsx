'use client'

import React from 'react'
import type { ArrayFieldClientProps } from 'payload'
import { ArrayField, Drawer, DrawerToggler, useDrawerSlug, useField, useForm } from '@payloadcms/ui'

import { useI18nLabel } from '../hooks/useI18nLabel'

import './index.scss'

const baseClass = 'audience-variants-field'

const i18n = {
  addOverride: { en: '+ Add audience override', zh: '+ 新增人群包配置' },
  overrideCountSingular: { en: '1 audience override', zh: '1 个人群包配置' },
  overrideCountPlural: { en: '{count} audience overrides', zh: '{count} 个人群包配置' },
  drawerTitleFallback: { en: 'Audience overrides', zh: '人群包配置' },
}

/**
 * Compact replacement for the default array-field UI used by
 * `audienceVariantsField`. Renders a single pill-sized toggler inline with
 * the surrounding form so the "audience overrides" affordance never steals
 * vertical space from the base field. Clicking opens a drawer containing
 * Payload's real ArrayField UI — add/remove/reorder, row labels, validation
 * and form-state wiring all behave identically to a normal array.
 *
 * Mount via `admin.components.Field` on a `<name>AudVar` array.
 */
export const AudienceVariantsField: React.FC<ArrayFieldClientProps> = (props) => {
  const { field, path, readOnly: readOnlyFromProps } = props
  const { rows = [] } = useField<number>({
    hasRows: true,
    potentiallyStalePath: path,
  })
  const { disabled: formDisabled } = useForm()
  const isReadOnly = Boolean(readOnlyFromProps) || formDisabled

  const drawerSlug = useDrawerSlug('audience-variants')
  const count = rows.length

  const t_addOverride = useI18nLabel(i18n.addOverride)
  const t_singular = useI18nLabel(i18n.overrideCountSingular)
  const t_plural = useI18nLabel(i18n.overrideCountPlural)
  const t_drawerFallback = useI18nLabel(i18n.drawerTitleFallback)

  const baseName = (field.name ?? '').replace(/AudVar$/, '')
  const drawerTitle = baseName
    ? baseName.charAt(0).toUpperCase() + baseName.slice(1)
    : t_drawerFallback

  const togglerText =
    count === 0
      ? t_addOverride
      : count === 1
        ? t_singular
        : t_plural.replace('{count}', String(count))

  const innerField = { ...field, label: false } as unknown as typeof field

  return (
    <div className={baseClass}>
      <DrawerToggler
        slug={drawerSlug}
        className={`${baseClass}__toggler btn btn--style-pill btn--size-small btn--no-margin btn--withoutPopup`}
      >
        {togglerText}
      </DrawerToggler>
      <Drawer slug={drawerSlug} title={drawerTitle}>
        <ArrayField {...props} field={innerField} readOnly={isReadOnly} />
      </Drawer>
    </div>
  )
}

export default AudienceVariantsField
