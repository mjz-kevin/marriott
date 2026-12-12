import type { ClientUploadsAccess } from '@payloadcms/plugin-cloud-storage/types'
import type { PayloadHandler, UploadCollectionSlug } from 'payload'
import { APIError, Forbidden } from 'payload'
import path from 'node:path'

import { buildUrlSafeFilename } from '@/utilities/urlSafeFilename'

import type { OssClientFactory } from '../credentials'
import type { AliyunOssACL, AliyunOssStorageOptions } from '../types'

const bytesToMB = (bytes: number): number => bytes / 1024 / 1024

const defaultAccess: ClientUploadsAccess = ({ req }) => Boolean(req.user)

type Args = {
  access?: ClientUploadsAccess
  acl?: AliyunOssACL
  collections: AliyunOssStorageOptions['collections']
  getOssClient: OssClientFactory
  uploadHeaders?: Record<string, string>
}

export const getGenerateSignedURLHandler = ({
  access = defaultAccess,
  acl,
  collections,
  getOssClient,
  uploadHeaders,
}: Args): PayloadHandler => {
  return async (req) => {
    if (!req.json) {
      throw new APIError('Content-Type expected to be application/json', 400)
    }

    let filesizeLimit = req.payload.config.upload?.limits?.fileSize
    if (filesizeLimit === Infinity) {
      filesizeLimit = undefined
    }

    const { collectionSlug, filename, filesize, mimeType } = (await req.json()) as {
      collectionSlug: UploadCollectionSlug
      filename: string
      filesize: number
      mimeType: string
    }

    const collectionConfig = collections[collectionSlug]
    if (!collectionConfig) {
      throw new APIError(`Collection ${collectionSlug} was not found in OSS storage options`, 400)
    }

    const prefix = typeof collectionConfig === 'object' ? collectionConfig.prefix || '' : ''

    if (!(await access({ collectionSlug, req }))) {
      throw new Forbidden()
    }

    if (filesizeLimit && filesize > filesizeLimit) {
      throw new APIError(
        `Exceeded file size limit. Limit: ${bytesToMB(filesizeLimit).toFixed(2)}MB, got: ${bytesToMB(filesize).toFixed(2)}MB`,
        400,
      )
    }

    // Finalize the URL-safe name here, on the server, so it is the single source of
    // truth: it becomes both the OSS object key and (via updateFilename in the client
    // handler) the stored doc filename. Without this, the client PUT key and the doc
    // filename diverge and the served URL points at a key that was never written.
    const finalName = buildUrlSafeFilename(filename)
    const key = path.posix.join(prefix, finalName)
    const client = await getOssClient()

    // user headers first; plugin-managed Content-Type and ACL override.
    const requestHeaders: Record<string, string> = {
      ...(uploadHeaders ?? {}),
      'Content-Type': mimeType,
    }
    const additionalHeaders = new Set(Object.keys(uploadHeaders ?? {}).map((h) => h.toLowerCase()))
    additionalHeaders.add('content-type')
    if (acl) {
      requestHeaders['x-oss-object-acl'] = acl
      additionalHeaders.add('x-oss-object-acl')
    }

    const url = await client.signatureUrlV4(
      'PUT',
      600,
      { headers: requestHeaders },
      key,
      Array.from(additionalHeaders),
    )

    return Response.json({ filename: finalName, url, headers: requestHeaders })
  }
}
