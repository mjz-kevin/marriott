import { withPayload } from '@payloadcms/next/withPayload'

import redirects from './redirects.js'

// Hosts allowed to issue Next.js Server Actions to this app, derived from
// CORS_ALLOWED_HOSTS (full URLs) by stripping the scheme. Supports wildcards
// like `*.marriott.com.cn` if present in CORS_ALLOWED_HOSTS, per
// https://nextjs.org/docs/app/api-reference/config/next-config-js/serverActions#allowedorigins
// The default same-origin check (Origin === X-Forwarded-Host) always runs;
// this list is the fallback when the CDN/ingress normalizes X-Forwarded-Host
// away from a legitimate non-canonical host (e.g. backup domains).
const serverActionsExtraOrigins = (process.env.CORS_ALLOWED_HOSTS ?? '')
  .split(',')
  .map((entry) =>
    entry
      .trim()
      .replace(/^https?:\/\//, '')
      .replace(/\/$/, ''),
  )
  .filter(Boolean)

/** @type {import('next').NextConfig} */
const nextConfig = {
  // Pin the workspace root to this file's directory so Turbopack stops walking
  // up to find a lockfile. Git worktrees nest under the repo root, so the
  // outer lockfile would otherwise win and compile the main checkout's source.
  turbopack: { root: import.meta.dirname },
  webpack: (webpackConfig) => {
    webpackConfig.resolve.extensionAlias = {
      '.cjs': ['.cts', '.cjs'],
      '.js': ['.ts', '.tsx', '.js', '.jsx'],
      '.mjs': ['.mts', '.mjs'],
    }

    return webpackConfig
  },
  // ali-oss + @alicloud/credentials use dynamic requires (urllib/proxy-agent,
  // node:fs, etc.) that Next.js cannot statically bundle. Keep them external
  // so they're resolved at runtime from node_modules instead of going through
  // the bundler. Server-only deps; never reach the browser.
  serverExternalPackages: ['ali-oss', '@alicloud/credentials', 'urllib'],
  // NOTE: Dockerfile will enable standalone build mode
  reactStrictMode: true,
  redirects,
  ...(serverActionsExtraOrigins.length > 0 && {
    experimental: {
      serverActions: {
        allowedOrigins: serverActionsExtraOrigins,
      },
    },
  }),
}

export default withPayload(nextConfig, { devBundleServerPackages: false })
