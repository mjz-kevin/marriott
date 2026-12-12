# Sidebar Nav Links

This project adds custom Payload admin sidebar links through `admin.components` in [`src/payload.config.ts`](../src/payload.config.ts).

This information is not included from auto generated Payload CMS doc, so we created this doc for future reference.

## Where To Mount Links

- Use `beforeNavLinks` for top-level links that should appear above the default collection/global nav.
- Use `afterNavLinks` for links or grouped tools that should appear below the default nav.

Current example:

```ts
components: {
  beforeNavLinks: ['@/components/admin/DashboardNavLink'],
  afterNavLinks: ['@/components/admin/CustomNavGroup'],
}
```

## Component Rules

- Prefer server components for sidebar links.
- If the component needs `payload.config.routes.admin`, accept `ServerProps` and read `payload.config` there.
- Do not mark these components with `'use client'` unless they only use client-safe props or hooks like `useConfig()`.

Example top-level link:

```tsx
import Link from 'next/link'
import type { ServerProps } from 'payload'

const DashboardNavLink = ({ payload }: ServerProps) => (
  <Link className="nav__link" href={payload.config.routes.admin}>
    <span className="nav__link-label">Dashboard</span>
  </Link>
)
```

Example grouped link:

```tsx
import Link from 'next/link'
import { NavGroup } from '@payloadcms/ui'
import type { ServerProps } from 'payload'

const CustomNavGroup = ({ payload }: ServerProps) => (
  <NavGroup label="Tools">
    <Link className="nav__link" href={`${payload.config.routes.admin}/custom-page`}>
      <span className="nav__link-label">Custom Page</span>
    </Link>
  </NavGroup>
)
```

## Required Follow-Up

After adding or changing admin components:

1. Run `pnpm run generate:payload-importmap`
2. Run `pnpm lint` and `pnpm lint:tsc`
