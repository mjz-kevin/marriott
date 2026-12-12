import type { HandleDelete } from '@payloadcms/plugin-cloud-storage/types'
import path from 'node:path'

import type { OssClientFactory } from '../credentials'

export const getHandleDelete = ({
  getOssClient,
}: {
  getOssClient: OssClientFactory
}): HandleDelete => {
  return async ({ doc: { prefix = '' }, filename }) => {
    const client = await getOssClient()
    await client.delete(path.posix.join(prefix, filename))
  }
}
