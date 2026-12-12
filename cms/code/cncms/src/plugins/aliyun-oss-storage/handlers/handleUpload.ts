import type { HandleUpload } from '@payloadcms/plugin-cloud-storage/types'
import fs from 'node:fs'
import path from 'node:path'

import type { OssClientFactory } from '../credentials'
import type { AliyunOssACL } from '../types'

type Args = {
  acl?: AliyunOssACL
  bucket: string
  getOssClient: OssClientFactory
  prefix?: string
  uploadHeaders?: Record<string, string>
}

const MULTIPART_THRESHOLD = 1024 * 1024 * 50

/**
 * Server-side PUT path: writes file bytes to OSS with the configured ACL header,
 * switching to multipart upload above 50 MB. Returns `data` unchanged.
 *
 * Call chain (server upload):
 *   1. Browser/API POSTs to the upload collection (e.g. `/api/media`).
 *   2. Payload parses multipart, populates `req.file` and any sized variants.
 *   3. Collection `beforeOperation` hooks run — e.g. `renameUploadFile` rewrites `req.file.name`.
 *   4. Payload writes the doc.
 *   5. `cloudStoragePlugin`'s `afterChange` hook fires → calls `adapter.handleUpload`
 *      (this function) for every file in `getIncomingFiles(req)` whose
 *      `clientUploadContext` is undefined.
 *
 * Client uploads skip this entirely: the browser PUTs straight to OSS via the
 * signed URL from `generateSignedURL`, and `afterChange` filters those out by
 * `file.clientUploadContext`.
 */
export const getHandleUpload = ({
  acl,
  getOssClient,
  prefix = '',
  uploadHeaders,
}: Args): HandleUpload => {
  return async ({ data, file }) => {
    const key = path.posix.join((data.prefix as string | undefined) || prefix, file.filename)
    const body = file.tempFilePath ? fs.createReadStream(file.tempFilePath) : file.buffer

    // user headers first; plugin-managed Content-Type and ACL override.
    const headers: Record<string, string> = {
      ...(uploadHeaders ?? {}),
      'Content-Type': file.mimeType,
    }
    if (acl) {
      headers['x-oss-object-acl'] = acl
    }

    const client = await getOssClient()

    if (file.buffer.length > 0 && file.buffer.length < MULTIPART_THRESHOLD) {
      await client.put(key, body, { headers, mime: file.mimeType })
    } else {
      await client.multipartUpload(key, body, {
        headers,
        mime: file.mimeType,
        partSize: MULTIPART_THRESHOLD,
        parallel: 4,
      })
    }

    return data
  }
}
