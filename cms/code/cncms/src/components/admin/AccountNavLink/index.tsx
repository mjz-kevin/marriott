import Link from 'next/link'
import type { ServerProps } from 'payload'
import { resolveI18nLabel } from '@/utilities/resolveI18nLabel'

export default function AccountNavLink({ payload, i18n }: ServerProps) {
  const lang = i18n?.language ?? 'zh'
  return (
    <Link className="nav__link" href={`${payload.config.routes.admin}/account`}>
      <span className="nav__link-label">
        {resolveI18nLabel({ en: 'Account', zh: '个人中心' }, lang)}
      </span>
    </Link>
  )
}
