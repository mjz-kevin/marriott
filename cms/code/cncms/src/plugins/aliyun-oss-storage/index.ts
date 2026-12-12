import type { Adapter, GeneratedAdapter } from '@payloadcms/plugin-cloud-storage/types'
import { cloudStoragePlugin } from '@payloadcms/plugin-cloud-storage'
import { initClientUploads } from '@payloadcms/plugin-cloud-storage/utilities'
import type { Plugin } from 'payload'

import { createOssClientFactory, type OssClientFactory } from './credentials'
import { getGenerateSignedURLHandler } from './handlers/generateSignedURL'
import { getGenerateURL } from './handlers/generateURL'
import { getHandleDelete } from './handlers/handleDelete'
import { getHandleUpload } from './handlers/handleUpload'
import { getStaticHandler } from './handlers/staticHandler'
import type { AliyunOssStorageOptions } from './types'

export type { AliyunOssStorageOptions, AliyunOssACL } from './types'

const ossClients = new Map<string, OssClientFactory>()

export const aliyunOssStorage =
  (storageOptions: AliyunOssStorageOptions): Plugin =>
  (incomingConfig) => {
    const cacheKey = storageOptions.clientCacheKey || `oss:${storageOptions.bucket}`

    const getOssClient: OssClientFactory = (() => {
      const cached = ossClients.get(cacheKey)
      if (cached) return cached
      const factory = createOssClientFactory(storageOptions)
      ossClients.set(cacheKey, factory)
      return factory
    })()

    const isPluginDisabled = storageOptions.enabled === false

    initClientUploads({
      clientHandler:
        '@/plugins/aliyun-oss-storage/client/AliyunOssClientUploadHandler#AliyunOssClientUploadHandler',
      collections: storageOptions.collections,
      config: incomingConfig,
      enabled: !isPluginDisabled && Boolean(storageOptions.clientUploads),
      serverHandler: getGenerateSignedURLHandler({
        access:
          typeof storageOptions.clientUploads === 'object'
            ? storageOptions.clientUploads.access
            : undefined,
        acl: storageOptions.acl,
        collections: storageOptions.collections,
        getOssClient,
        uploadHeaders: storageOptions.uploadHeaders,
      }),
      serverHandlerPath: '/aliyun-oss-generate-signed-url',
    })

    if (isPluginDisabled) {
      if (storageOptions.alwaysInsertFields) {
        const collectionsWithoutAdapter = Object.entries(storageOptions.collections).reduce<
          Record<string, { adapter: null }>
        >(
          (acc, [slug, collOptions]) => ({
            ...acc,
            [slug]: { ...(collOptions === true ? {} : collOptions), adapter: null },
          }),
          {},
        )
        return cloudStoragePlugin({
          alwaysInsertFields: true,
          collections: collectionsWithoutAdapter,
          enabled: false,
        })(incomingConfig)
      }
      return incomingConfig
    }

    const adapter = aliyunOssAdapter(getOssClient, storageOptions)

    const collectionsWithAdapter = Object.entries(storageOptions.collections).reduce<
      Record<string, Record<string, unknown> & { adapter: Adapter }>
    >(
      (acc, [slug, collOptions]) => ({
        ...acc,
        [slug]: { ...(collOptions === true ? {} : collOptions), adapter },
      }),
      {},
    )

    const config = {
      ...incomingConfig,
      collections: (incomingConfig.collections || []).map((collection) => {
        if (!collectionsWithAdapter[collection.slug]) return collection
        return {
          ...collection,
          upload: {
            ...(typeof collection.upload === 'object' ? collection.upload : {}),
            disableLocalStorage: true,
          },
        }
      }),
    }

    return cloudStoragePlugin({
      alwaysInsertFields: storageOptions.alwaysInsertFields,
      collections: collectionsWithAdapter,
    })(config)
  }

function aliyunOssAdapter(
  getOssClient: OssClientFactory,
  options: AliyunOssStorageOptions,
): Adapter {
  return ({ collection, prefix }): GeneratedAdapter => ({
    name: 'aliyun-oss',
    clientUploads: options.clientUploads,
    generateURL: getGenerateURL({
      bucket: options.bucket,
      endpoint: options.endpoint,
      publicEndpoint: options.publicEndpoint,
      region: options.region,
      secure: options.secure,
    }),
    handleDelete: getHandleDelete({ getOssClient }),
    handleUpload: getHandleUpload({
      acl: options.acl,
      bucket: options.bucket,
      getOssClient,
      prefix,
      uploadHeaders: options.uploadHeaders,
    }),
    staticHandler: getStaticHandler({ collection, getOssClient }),
  })
}
