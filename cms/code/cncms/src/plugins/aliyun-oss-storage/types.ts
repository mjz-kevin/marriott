import type { ClientUploadsConfig, CollectionOptions } from '@payloadcms/plugin-cloud-storage/types'
import type { UploadCollectionSlug } from 'payload'

export type AliyunOssACL = 'public-read' | 'public-read-write' | 'private'

export type AliyunOssStorageOptions = {
  /**
   * Object ACL applied to every uploaded file. Defaults to `public-read` so
   * media URLs are directly browseable without signed downloads.
   */
  acl?: AliyunOssACL

  /**
   * When enabled, the `prefix` collection field is always inserted into the
   * collection schema regardless of whether the plugin is enabled, keeping
   * the schema consistent across environments.
   */
  alwaysInsertFields?: boolean

  /**
   * Bucket name. Required when `enabled` is true.
   */
  bucket: string

  /**
   * Cache key used to memoize the underlying `ali-oss` client.
   * Defaults to `oss:${bucket}`.
   */
  clientCacheKey?: string

  /**
   * Enable direct browser uploads via signed PUT URLs.
   * When `true`, the browser PUTs the file straight to OSS and the server
   * only records the document afterwards.
   */
  clientUploads?: ClientUploadsConfig

  /**
   * Collections that should be backed by OSS storage.
   */
  collections: Partial<Record<UploadCollectionSlug, Omit<CollectionOptions, 'adapter'> | true>>

  /**
   * Optional explicit endpoint (e.g. `https://oss-cn-shanghai.aliyuncs.com`).
   * When omitted, `ali-oss` derives the endpoint from `region`.
   */
  endpoint?: string

  /**
   * Whether the plugin is enabled. Defaults to `true`.
   */
  enabled?: boolean

  /**
   * OSS region (e.g. `oss-cn-shanghai`). Required by `ali-oss` unless an
   * explicit `endpoint` is provided.
   */
  region?: string

  /**
   * Use Aliyun internal network for inter-VPC traffic. Save bandwidth costs
   * when the app runs inside the same region.
   */
  internal?: boolean

  /**
   * Override the public URL base used in stored document fields. When unset,
   * URLs are built from `endpoint`/`region` + `bucket` + key.
   */
  publicEndpoint?: string

  /**
   * Use HTTPS for OSS requests. Defaults to `true`.
   */
  secure?: boolean

  /**
   * Extra response headers stamped on every uploaded object (server + client uploads).
   * Useful for overriding bucket-level defaults like `x-oss-force-download` by setting
   * `Content-Disposition: inline`. `Content-Type` and `x-oss-object-acl` are managed
   * by the plugin and override anything passed here.
   */
  uploadHeaders?: Record<string, string>
}
