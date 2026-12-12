import Link from 'next/link'
import type { ServerProps } from 'payload'

import { MarriottBonvoyLogo } from '@/components/MarriottBonvoyLogo'

export default function SidebarLogo({ payload }: ServerProps) {
  return (
    <Link
      aria-label="Marriott Bonvoy dashboard"
      className="nav__top-logo"
      href={payload.config.routes.admin}
    >
      <MarriottBonvoyLogo className="nav__top-logo-mark" />
    </Link>
  )
}
