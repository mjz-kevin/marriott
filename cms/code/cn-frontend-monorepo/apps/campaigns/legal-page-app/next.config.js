const { composePlugins, withNx } = require('@nx/next');
const path = require('path');

const NEXT_PUBLIC_SERVER_URL = process.env.NEXT_PUBLIC_SERVER_URL;
const NEXT_PUBLIC_ASSET_PREFIX = process.env.NEXT_PUBLIC_ASSET_PREFIX;
const LEGAL_PAGE_PUBLIC_BASE_PATH = process.env.LEGAL_PAGE_PUBLIC_BASE_PATH;
const CMS_SERVER_URL = process.env.NEXT_PUBLIC_CMS_SERVER_URL;
const MEDIA_ASSETS_BASE_URL = process.env.MEDIA_ASSETS_BASE_URL;
const isDev = process.env.NODE_ENV === 'development';

const normalizeAssetPrefix = (assetPrefix) =>
  assetPrefix?.trim().replace(/\/$/, '') || undefined;

const normalizePublicBasePath = (basePath) => {
  const trimmedPath = basePath?.trim();

  if (
    !trimmedPath ||
    trimmedPath === '.' ||
    /^https?:\/\//i.test(trimmedPath)
  ) {
    return undefined;
  }

  const pathPrefix = trimmedPath.replace(/^\/+|\/+$/g, '');

  return pathPrefix ? `/${pathPrefix}` : undefined;
};

const legalPagePublicBasePath =
  normalizePublicBasePath(LEGAL_PAGE_PUBLIC_BASE_PATH) ||
  normalizePublicBasePath(NEXT_PUBLIC_ASSET_PREFIX);

const PUBLIC_PAGE_CACHE_CONTROL = 's-maxage=0, must-revalidate';

const buildPublicPageCacheHeaders = () => {
  const cacheHeader = {
    key: 'Cache-Control',
    value: PUBLIC_PAGE_CACHE_CONTROL,
  };

  const headers = [
    {
      source: '/',
      headers: [cacheHeader],
    },
    {
      source: '/:slug((?!api|_next|preview|favicon\\.ico)[^/]+)',
      headers: [cacheHeader],
    },
  ];

  if (legalPagePublicBasePath) {
    headers.push({
      source: `${legalPagePublicBasePath}/:slug((?!api|_next|preview|favicon\\.ico)[^/]+)`,
      headers: [cacheHeader],
    });
  }

  return headers;
};

const buildPublicBasePathRewrites = () => {
  if (!legalPagePublicBasePath) {
    return [];
  }

  return [
    {
      source: `${legalPagePublicBasePath}/_next/:path*`,
      destination: '/_next/:path*',
    },
    {
      source: `${legalPagePublicBasePath}/api/:path*`,
      destination: '/api/:path*',
    },
    {
      source: `${legalPagePublicBasePath}/preview/:slug`,
      destination: '/preview/:slug',
    },
    {
      source: `${legalPagePublicBasePath}/:slug`,
      destination: '/:slug',
    },
  ];
};

const toRemotePattern = (item) => {
  if (!item) {
    return undefined;
  }

  try {
    const url = new URL(item);
    return {
      protocol: url.protocol.replace(':', ''),
      hostname: url.hostname,
    };
  } catch {
    return undefined;
  }
};

/**
 * @type {import('@nx/next/plugins/with-nx').WithNxOptions}
 **/
const nextConfig = {
  nx: {},
  assetPrefix: normalizeAssetPrefix(NEXT_PUBLIC_ASSET_PREFIX),
  turbopack: {
    root: path.join(__dirname, '../../..'),
  },
  trailingSlash: false,
  skipTrailingSlashRedirect: true,
  images: {
    unoptimized: isDev,
    qualities: [50, 75, 85, 100],
    remotePatterns: [
      NEXT_PUBLIC_ASSET_PREFIX,
      NEXT_PUBLIC_SERVER_URL,
      CMS_SERVER_URL,
      MEDIA_ASSETS_BASE_URL,
    ]
      .map(toRemotePattern)
      .filter((item) => Boolean(item)),
  },
  output: 'standalone',
  async headers() {
    return buildPublicPageCacheHeaders();
  },
  async rewrites() {
    return [
      ...buildPublicBasePathRewrites(),
      {
        source: '/:slug/_next/:path*',
        destination: '/_next/:path*',
      },
      {
        source: '/preview/:slug/_next/:path*',
        destination: '/_next/:path*',
      },
    ];
  },
};

const plugins = [withNx];

module.exports = composePlugins(...plugins)(nextConfig);
