'use client'
import { createClientUploadHandler } from '@payloadcms/plugin-cloud-storage/client'
import { formatAdminURL } from 'payload/shared'

export const AliyunOssClientUploadHandler = createClientUploadHandler({
  handler: async ({
    apiRoute,
    collectionSlug,
    file,
    prefix,
    serverHandlerPath,
    serverURL,
    updateFilename,
  }) => {
    const endpointRoute = formatAdminURL({ apiRoute, path: serverHandlerPath, serverURL })

    const response = await fetch(endpointRoute, {
      body: JSON.stringify({
        collectionSlug,
        filename: file.name,
        filesize: file.size,
        mimeType: file.type,
      }),
      credentials: 'include',
      method: 'POST',
    })

    if (!response.ok) {
      const { errors } = (await response.json()) as { errors: { message: string }[] }
      throw new Error(errors.reduce((acc, err) => `${acc ? `${acc}, ` : ''}${err.message}`, ''))
    }

    const { filename, url, headers } = (await response.json()) as {
      filename: string
      url: string
      headers?: Record<string, string>
    }

    // Adopt the server's finalized URL-safe name so the created doc records the same
    // key the file is PUT to. Skipping this leaves the doc pointing at a phantom key.
    updateFilename(filename)

    const putHeaders: Record<string, string> = {
      'Content-Length': file.size.toString(),
      'Content-Type': file.type,
      ...(headers ?? {}),
    }

    const putRes = await fetch(url, { body: file, headers: putHeaders, method: 'PUT' })
    if (!putRes.ok) {
      throw new Error(`Upload to storage failed (${putRes.status})`)
    }

    return { prefix }
  },
})
