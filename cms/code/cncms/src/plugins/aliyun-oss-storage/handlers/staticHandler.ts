import type { StaticHandler } from '@payloadcms/plugin-cloud-storage/types'
import { getFilePrefix } from '@payloadcms/plugin-cloud-storage/utilities'
import type { CollectionConfig } from 'payload'
import { getRangeRequestInfo } from 'payload/internal'
import { sanitizeFilename } from 'payload/shared'
import path from 'node:path'

import type { OssClientFactory } from '../credentials'

type Args = {
  collection: CollectionConfig
  getOssClient: OssClientFactory
}

function readHeader(headers: object, name: string): string | undefined {
  const record = headers as Record<string, string | string[] | undefined>
  const value = record[name] ?? record[name.toLowerCase()]
  if (Array.isArray(value)) return value[0]
  return value
}

function isNodeReadableStream(value: unknown): value is NodeJS.ReadableStream {
  return (
    typeof value === 'object' &&
    value !== null &&
    'pipe' in value &&
    typeof (value as { pipe: unknown }).pipe === 'function'
  )
}

/**
 * Build the file-serving handler invoked by Payload at `/api/{collection}/file/{filename}`
 * when `disablePayloadAccessControl` is false. HEADs the object first to populate
 * Content-Type / ETag / Content-Length, honours HTTP Range requests for partial
 * streaming, short-circuits to 304 on ETag match, and adds a strict CSP for SVGs.
 * Returns 404 on `NoSuchKey`/`NotFound` from OSS.
 */
export const getStaticHandler = ({ collection, getOssClient }: Args): StaticHandler => {
  return async (
    req,
    {
      headers: incomingHeaders,
      params: { clientUploadContext, filename, prefix: prefixQueryParam },
    },
  ) => {
    try {
      const prefix = await getFilePrefix({
        clientUploadContext,
        collection,
        filename,
        prefixQueryParam,
        req,
      })
      const key = path.posix.join(prefix, sanitizeFilename(filename))
      const client = await getOssClient()

      const headResult = await client.head(key)
      const headHeaders = headResult.res.headers as object
      const contentType = readHeader(headHeaders, 'content-type')
      const etag = readHeader(headHeaders, 'etag')
      const contentLengthStr = readHeader(headHeaders, 'content-length')
      const fileSize = contentLengthStr ? Number.parseInt(contentLengthStr, 10) : undefined

      if (!fileSize || Number.isNaN(fileSize)) {
        return new Response('Internal Server Error', { status: 500 })
      }

      const rangeHeader = req.headers.get('range')
      const rangeResult = getRangeRequestInfo({ fileSize, rangeHeader })
      if (rangeResult.type === 'invalid') {
        return new Response(null, {
          headers: new Headers(rangeResult.headers),
          status: rangeResult.status,
        })
      }

      const rangeForOss =
        rangeResult.type === 'partial'
          ? `bytes=${rangeResult.rangeStart}-${rangeResult.rangeEnd}`
          : undefined

      let headers = new Headers(incomingHeaders)
      for (const [k, v] of Object.entries(rangeResult.headers)) {
        headers.append(k, v)
      }
      if (contentType) headers.append('Content-Type', contentType)
      if (etag) headers.append('ETag', etag)
      if (contentType === 'image/svg+xml') {
        headers.append('Content-Security-Policy', "script-src 'none'")
      }

      if (
        collection.upload &&
        typeof collection.upload === 'object' &&
        typeof collection.upload.modifyResponseHeaders === 'function'
      ) {
        headers = collection.upload.modifyResponseHeaders({ headers }) || headers
      }

      const etagFromHeaders = req.headers.get('etag') || req.headers.get('if-none-match')
      if (etagFromHeaders && etag && etagFromHeaders === etag) {
        return new Response(null, { headers, status: 304 })
      }

      const streamResult = await client.getStream(key, {
        headers: rangeForOss ? { Range: rangeForOss } : undefined,
      })

      if (!streamResult.stream) {
        return new Response(null, { status: 404, statusText: 'Not Found' })
      }

      if (!isNodeReadableStream(streamResult.stream)) {
        req.payload.logger.error({ key, msg: 'OSS object body is not a readable stream' })
        return new Response('Internal Server Error', { status: 500 })
      }

      return new Response(streamResult.stream as unknown as ReadableStream, {
        headers,
        status: rangeResult.status,
      })
    } catch (err) {
      if (
        err &&
        typeof err === 'object' &&
        'status' in err &&
        (err as { status: number }).status === 404
      ) {
        return new Response(null, { status: 404, statusText: 'Not Found' })
      }
      if (
        err &&
        typeof err === 'object' &&
        'name' in err &&
        ((err as Error).name === 'NoSuchKeyError' || (err as Error).name === 'NotFoundError')
      ) {
        return new Response(null, { status: 404, statusText: 'Not Found' })
      }
      req.payload.logger.error(err)
      return new Response('Internal Server Error', { status: 500 })
    }
  }
}
