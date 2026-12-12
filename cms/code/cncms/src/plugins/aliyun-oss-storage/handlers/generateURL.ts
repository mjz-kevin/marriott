import type { GenerateURL } from '@payloadcms/plugin-cloud-storage/types'
import path from 'node:path'

type Args = {
  bucket: string
  endpoint?: string
  publicEndpoint?: string
  region?: string
  secure?: boolean
}

function encodeKey(prefix: string, filename: string): string {
  return path.posix
    .join(prefix, filename)
    .split('/')
    .map((segment) => encodeURIComponent(segment))
    .join('/')
}

function stripTrailingSlash(value: string): string {
  return value.replace(/\/$/, '')
}

export const getGenerateURL = ({
  bucket,
  endpoint,
  publicEndpoint,
  region,
  secure = true,
}: Args): GenerateURL => {
  return ({ filename, prefix = '' }) => {
    const key = encodeKey(prefix, filename)

    if (publicEndpoint) {
      return `${stripTrailingSlash(publicEndpoint)}/${key}`
    }

    const protocol = secure ? 'https' : 'http'
    if (endpoint) {
      const cleanEndpoint = endpoint.replace(/^https?:\/\//, '')
      return `${protocol}://${bucket}.${stripTrailingSlash(cleanEndpoint)}/${key}`
    }

    if (region) {
      return `${protocol}://${bucket}.${region}.aliyuncs.com/${key}`
    }

    return `/${bucket}/${key}`
  }
}
