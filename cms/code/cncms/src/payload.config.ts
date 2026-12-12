import { postgresAdapter } from '@payloadcms/db-postgres'
import { lexicalEditor } from '@payloadcms/richtext-lexical'
import { oAuth2Plugin } from '@payloadcms/plugin-oauth2'
import { publicationWorkflowsPlugin } from '@payloadcms/plugin-publication-workflows'
import { en } from '@payloadcms/translations/languages/en'
import { zh } from '@payloadcms/translations/languages/zh'
import { zhTw } from '@payloadcms/translations/languages/zhTw'

import path from 'path'
import { buildConfig, defaultLoggerOptions } from 'payload'
import { fileURLToPath } from 'url'
import sharp from 'sharp'

// Sharp memory tuning — complements jemalloc (LD_PRELOAD in Dockerfile).
// See https://sharp.pixelplumbing.com/api-utility/ and
// https://www.context.dev/blog/preventing-memory-issues-in-node-js-sharp-a-journey

// Disable libvips operation cache: CMS uploads are unique images, so the default 50MB/100-item
// cache only wastes memory without providing hit-rate benefits.
sharp.cache(false)

import { Users } from './collections/Users'
import { Media } from './collections/Media'
import { PageLayouts } from './collections/PageLayouts'
import { CampaignTemplates } from './collections/Campaigns/CampaignTemplates'
import { JsonPages } from './collections/JsonPages'
import { LegalPages } from './collections/LegalPages'
import { LoyaltyPages } from './collections/LoyaltyPages'
import { MarketingPages } from './collections/MarketingPages'
import { MoreChoicesPages } from './collections/MoreChoicesPages'
import { SandBoxPages } from './collections/SandBoxPages'
import { Audiences } from './collections/Audiences'
import { AudienceParameters } from './collections/AudienceParameters'
import { RbacPermissions } from './collections/RbacPermissions'
import { RbacRoles } from './collections/RbacRoles'
import { AdminAnnouncement } from './globals/AdminAnnouncement'
import { aliyunOssStorage, type AliyunOssACL } from './plugins/aliyun-oss-storage'
import { ApiKeys } from './collections/ApiKeys'
import { auditor } from './plugins/auditor'
import { cacheManagerPlugin } from './plugins/cache-manager'
import { listFilterAllowlistPlugin } from './plugins/list-filter-allowlist'
import { MARRIOTT_SSO_STRATEGY_NAME } from './plugins/sso/constants'
import { verifyMarriottSSO } from './plugins/sso/marriottSSO'
import { isDevelopment, isProduction } from './utilities/nodeEnv'
import { customQueries, customMutations } from './queries'
import { getAllowedCorsOrigins, payloadCorsHeaders } from './utilities/cors'
import { cleanupExpiredSandboxPages } from './jobs/cleanupExpiredSandboxPages'
import { reviewWorkflow } from './workflows/review-workflow'
import { rbacPublishButtonPlugin } from './plugins/rbac-publish-button'
import { getServerSideURL } from './utilities/getURL'
import { baseLoggerOptions, grailJsonLoggerOptions } from './utilities/observability/logger'

const filename = fileURLToPath(import.meta.url)
const dirname = path.dirname(filename)
const loggerLevel = process.env.LOG_LEVEL || 'info'
const loggerFormat = process.env.LOG_FORMAT || 'pretty'

/**
 * Main Payload CMS configuration
 */
export default buildConfig({
  serverURL: getServerSideURL(),
  i18n: {
    supportedLanguages: { zh, en, 'zh-TW': zhTw },
    fallbackLanguage: 'zh',
  },
  localization: {
    locales: [{ label: '中文', code: 'zh' }],
    defaultLocale: 'zh',
    fallback: false,
  },
  admin: {
    // Use local SVG icon instead of Gravatar to avoid external network dependency
    avatar: 'default',
    user: Users.slug,
    importMap: { baseDir: path.resolve(dirname) },
    components: {
      actions: ['@/components/admin/RoleSwitcher/RoleSwitcher#RoleSwitcher'],
      beforeDashboard: [
        '@/components/admin/AdminAnnouncementBanner/AdminAnnouncementBanner#AdminAnnouncementBanner',
        '@/components/admin/PendingRoleBanner/PendingRoleBanner#PendingRoleBanner',
      ],
      beforeNavLinks: [
        '@/components/admin/SidebarLogo',
        '@/components/BeforeNavLinks',
        '@/components/admin/ComponentCatalog/ComponentCatalogNavLink',
      ],
      afterNavLinks: ['@/components/admin/AccountNavLink'],
      graphics: {
        Logo: '@/components/admin/Logo',
      },
      views: {
        componentCatalog: {
          Component:
            '@/components/admin/ComponentCatalog/ComponentCatalogView#ComponentCatalogView',
          path: '/component-catalog',
          exact: true,
          meta: {
            title: 'Component Catalog',
          },
        },
      },
    },
  },
  collections: [
    // The order of the following list determines how the left navigation bar is rendered
    // 组件管理
    SandBoxPages,

    // 页面内容管理
    LoyaltyPages,
    MarketingPages,
    CampaignTemplates,
    MoreChoicesPages,
    LegalPages,
    JsonPages,

    // 细分人群管理
    Audiences,
    AudienceParameters,

    // 媒体库管理
    Media,

    // 系统管理
    Users,
    RbacRoles,
    RbacPermissions,
    ApiKeys,

    // 被隐藏的集合
    PageLayouts,
  ],
  globals: [AdminAnnouncement],
  editor: lexicalEditor(),
  logger:
    loggerFormat === 'json'
      ? { options: { ...grailJsonLoggerOptions, level: loggerLevel } }
      : {
          destination: defaultLoggerOptions,
          options: { ...baseLoggerOptions, level: loggerLevel },
        },
  secret: process.env.PAYLOAD_SECRET || '', // TODO: extract to a function to make this required and throw if missing
  typescript: {
    outputFile: path.resolve(dirname, 'generated', 'payload-types.ts'),
  },
  db: postgresAdapter({
    generateSchemaOutputFile: path.resolve(dirname, 'generated', 'payload-generated-schema.ts'),
    push: isDevelopment() && !isProduction(),
    pool: {
      connectionString: process.env.DATABASE_URL,
    },
  }),
  sharp,
  cors: { origins: getAllowedCorsOrigins(), headers: payloadCorsHeaders },
  // Origins allowed to use Payload auth cookies. Without this, Payload only
  // trusts `serverURL`, so a logged-in user hitting the app from any other
  // valid host (e.g. backup domain) appears anonymous and gets 403s.
  // See docs/payload_src/packages/payload/src/auth/extractJWT.ts.
  csrf: (() => {
    const corsOrigins = getAllowedCorsOrigins()
    return corsOrigins === '*' ? [] : corsOrigins
  })(),
  jobs: {
    tasks: [
      {
        slug: 'cleanupExpiredSandboxPages',
        handler: cleanupExpiredSandboxPages,
        retries: 0,
        schedule: [
          {
            cron: '0 * * * *', // every hour
            queue: 'maintenance',
          },
        ],
      },
    ],
    autoRun: [
      {
        cron: '* * * * *', // every minute — needed for timely scheduled publish
        queue: 'default',
      },
      {
        cron: '0 * * * *', // every hour
        queue: 'maintenance',
      },
    ],
  },
  graphQL: {
    schemaOutputFile: path.resolve(dirname, 'generated', 'payload-generated-schema.graphql'),
    queries: customQueries,
    mutations: customMutations,
  },
  plugins: [
    publicationWorkflowsPlugin({
      collections: {
        'page-layouts': reviewWorkflow,
        'marketing-pages': reviewWorkflow,
        'loyalty-pages': reviewWorkflow,
        'more-choices-pages': reviewWorkflow,
        'camp-templates': reviewWorkflow,
        'legal-pages': reviewWorkflow,
      },
    }),
    rbacPublishButtonPlugin,
    cacheManagerPlugin({
      cache: {
        enabled: process.env.CACHE_ENABLED !== 'false',
        redisUrl: process.env.REDIS_URL,
        namespace: process.env.REDIS_DB_NAMESPACE,
        keyPrefix: process.env.REDIS_KEY_PREFIX,
        ttlSeconds: Number(process.env.CACHE_TTL_SECONDS),
        negativeTtlSeconds: Number(process.env.CACHE_NEGATIVE_TTL_SECONDS),
        readTimeoutMs: Number(process.env.CACHE_READ_TIMEOUT_MS),
        writeTimeoutMs: Number(process.env.CACHE_WRITE_TIMEOUT_MS),
      },
      // Disable automatic cache invalidation for these collections that will never be used in subgraph.
      collections: {
        'audit-logs': { cacheInvalidation: { enabled: false } },
        'payload-jobs': { cacheInvalidation: { enabled: false } },
        'payload-kv': { cacheInvalidation: { enabled: false } },
        'payload-locked-documents': { cacheInvalidation: { enabled: false } },
        'payload-migrations': { cacheInvalidation: { enabled: false } },
        'payload-preferences': { cacheInvalidation: { enabled: false } },
        'sandbox-pages': { cacheInvalidation: { enabled: false } },
        'rbac-permissions': { cacheInvalidation: { enabled: false } },
        'rbac-roles': { cacheInvalidation: { enabled: false } },
        'api-keys': { cacheInvalidation: { enabled: false } },
        // Plugin-created collections (not in generated types until next `generate:all`)
        ...({ workflows: { cacheInvalidation: { enabled: false } } } as Record<
          string,
          { cacheInvalidation: { enabled: false } }
        >),
        ...({ reviews: { cacheInvalidation: { enabled: false } } } as Record<
          string,
          { cacheInvalidation: { enabled: false } }
        >),
      },
    }),
    oAuth2Plugin({
      // Add https://host/api/users/marriott-sso/login to your OAuth 2.0 app login callback URL
      // Add https://host/api/users/marriott-sso/logout to your OAuth 2.0 app logout callback URL
      disabled: process.env.SSO_ENABLED !== 'true',
      // debug: true,
      strategyName: MARRIOTT_SSO_STRATEGY_NAME,
      collections: [
        {
          slug: 'users',
          identityMetadata: `${process.env.SSO_ISSUER}/.well-known/openid-configuration`,
          clientID: process.env.SSO_CLIENT_ID || '',
          clientSecret: process.env.SSO_CLIENT_SECRET || '',
          scope: (process.env.SSO_SCOPES || 'openid profile email').split(' '),
          // Disable local email/password login when DISABLE_LOCAL_AUTH=true (prod only).
          // The plugin always overrides the collection-level config, so this is the
          // effective setting. { enableFields: true } keeps DB columns (hash, salt, etc.)
          // consistent across environments so local login can be re-enabled without a migration.
          disableLocalStrategy:
            process.env.DISABLE_LOCAL_AUTH === 'true' ? { enableFields: true } : false,
          // Auth0 access_tokens lack `kid` in JWT header; id_token has proper JWKS support
          token: 'id_token',
          // Re-sign the id_token with payload.secret on login so the cookie
          // lifetime is governed by Users.auth.tokenExpiration and Payload's
          // /api/users/refresh-token can extend it. Without this, the cookie
          // would expire when the IdP id_token does (~15min) with no refresh.
          usePayloadJWT: true,
          authorizationURLParams: {
            response_type: 'code',
          },
          // Marriott id_token uses `eid` as the user identifier (no `email` claim).
          usernameField: 'eid',
          verify: verifyMarriottSSO,
          LoginButton: {
            path: '@/components/admin/SSOLoginButton#SSOLoginButton',
          },
        },
      ],
    }),
    // TODO: migrate to @payloadcms/plugin-audit-log (Payload enterprise plugin)
    auditor({
      fieldsToRedact: ['password', 'confirm-password'],
      logResourceCollections: [
        { slug: 'page-layouts', label: 'Page Layouts' },
        { slug: 'loyalty-pages', label: 'Loyalty Pages' },
        { slug: 'camp-templates', label: 'Campaign Templates' },
        { slug: 'marketing-pages', label: 'Marketing Pages' },
        { slug: 'more-choices-pages', label: 'More Choices Pages' },
        { slug: 'legal-pages', label: 'Legal Pages' },
        { slug: 'json-pages', label: 'JSON Pages' },
        { slug: 'audiences', label: 'Audiences' },
        { slug: 'audience-parameters', label: 'Audience Parameters' },
        { slug: 'rbac-permissions', label: 'Permissions' },
        { slug: 'rbac-roles', label: 'Roles' },
        { slug: 'api-keys', label: 'API Keys' },
        { slug: 'reviews', label: 'Reviews' },
        { slug: 'workflows', label: 'Workflows' },
      ],
    }),
    aliyunOssStorage({
      enabled: !!process.env.OSS_BUCKET,
      alwaysInsertFields: true,
      acl: (process.env.OSS_ACL as AliyunOssACL) || 'public-read',
      bucket: process.env.OSS_BUCKET || '',
      region: process.env.OSS_REGION,
      endpoint: process.env.OSS_ENDPOINT || undefined,
      publicEndpoint: process.env.OSS_PUBLIC_ENDPOINT?.trim() || undefined,
      collections: {
        media: {
          prefix: process.env.OSS_PREFIX || 'media',
          // Routes file bytes directly from OSS; admin RBAC via Media.access.* is unaffected.
          disablePayloadAccessControl: true,
        },
      },
      clientUploads: process.env.OSS_CLIENT_UPLOADS === 'true',
    }),
    // Must be last — runs after all other plugins have added their fields
    listFilterAllowlistPlugin,
  ],
})
