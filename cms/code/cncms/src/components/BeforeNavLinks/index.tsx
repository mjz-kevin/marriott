import Link from 'next/link'
import type { ServerProps } from 'payload'
import { resolveI18nLabel } from '@/utilities/resolveI18nLabel'

export default function BeforeNavLinks({ payload, i18n }: ServerProps) {
  const lang = i18n?.language ?? 'zh'
  return (
    <Link className="nav__link" href={payload.config.routes.admin}>
      <span className="nav__link-label">{resolveI18nLabel({ en: 'Home', zh: '首页' }, lang)}</span>
    </Link>
  )
}
