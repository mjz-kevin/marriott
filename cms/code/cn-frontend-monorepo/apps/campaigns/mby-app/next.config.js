// eslint-disable-next-line @typescript-eslint/no-var-requires
const { composePlugins, withNx } = require('@nx/next');
// eslint-disable-next-line @typescript-eslint/no-var-requires
const path = require('path');
const NEXT_PUBLIC_SERVER_URL =
  process.env.NEXT_PUBLIC_SERVER_URL || 'http://localhost:3000';
const CMS_SERVER_URL =
  process.env.NEXT_PUBLIC_CMS_SERVER_URL || 'https://dxp-dev.marriott.com.cn';
const MEDIA_ASSETS_BASE_URL =
  process.env.MEDIA_ASSETS_BASE_URL || 'https://dxp-assets-stg.marriott.com.cn';
const isDev = process.env.NODE_ENV === 'development';

/**
 * @type {import('@nx/next/plugins/with-nx').WithNxOptions}
 **/
const nextConfig = {
  nx: {},
  turbopack: {
    root: path.join(__dirname, '../../..'),
  },
  basePath: '/mby',
  images: {
    unoptimized: isDev,
    qualities: [50, 75, 85, 100],
    remotePatterns: [
      NEXT_PUBLIC_SERVER_URL,
      CMS_SERVER_URL,
      MEDIA_ASSETS_BASE_URL,
    ]
      .filter((item) => Boolean(item))
      .map((item) => {
        const url = new URL(item);
        return {
          protocol: url.protocol.replace(':', ''),
          hostname: url.hostname,
        };
      }),
  },
  output: 'standalone',
};

const plugins = [withNx];

module.exports = composePlugins(...plugins)(nextConfig);
