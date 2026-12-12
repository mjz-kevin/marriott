import OSS from 'ali-oss'
import * as AliyunCredentials from '@alicloud/credentials'

import type { AliyunOssStorageOptions } from './types'

const DEFAULT_RRSA_TOKEN_FILE = '/var/run/secrets/ack.alibabacloud.com/rrsa-tokens/token'

let envFallbacksApplied = false

/**
 * Bridge legacy project env vars into the names `@alicloud/credentials` reads.
 * Idempotent: safe to call repeatedly. Existing `ALIBABA_CLOUD_*` values always win.
 *
 * Why: we adopted `OSS_ACCESS_KEY` / `OSS_ACCESS_SECRET` before introducing the
 * official Aliyun credential chain. Mapping here keeps existing `.env` files
 * working without forcing a rename in every developer's local setup.
 */
function applyEnvFallbacks(): void {
  if (envFallbacksApplied) return
  envFallbacksApplied = true

  if (process.env.OSS_ACCESS_KEY && !process.env.ALIBABA_CLOUD_ACCESS_KEY_ID) {
    process.env.ALIBABA_CLOUD_ACCESS_KEY_ID = process.env.OSS_ACCESS_KEY
  }
  if (process.env.OSS_ACCESS_SECRET && !process.env.ALIBABA_CLOUD_ACCESS_KEY_SECRET) {
    process.env.ALIBABA_CLOUD_ACCESS_KEY_SECRET = process.env.OSS_ACCESS_SECRET
  }
  if (process.env.ALIBABA_CLOUD_ROLE_ARN && !process.env.ALIBABA_CLOUD_OIDC_TOKEN_FILE) {
    process.env.ALIBABA_CLOUD_OIDC_TOKEN_FILE = DEFAULT_RRSA_TOKEN_FILE
  }
}

type OssCredential = { accessKeyId: string; accessKeySecret: string; stsToken?: string }
type CredentialClient = {
  getCredential: () => Promise<{
    accessKeyId?: string
    accessKeySecret?: string
    securityToken?: string
  }>
}

type CredentialConstructor = new (
  config: null,
  provider: InstanceType<typeof AliyunCredentials.DefaultCredentialsProvider>,
) => CredentialClient

const CredentialModule = AliyunCredentials.default as
  | CredentialConstructor
  | { default: CredentialConstructor }

const ResolvedCredentialConstructor =
  typeof CredentialModule === 'function' ? CredentialModule : CredentialModule.default

function createCredentialClient(): CredentialClient {
  applyEnvFallbacks()
  return new ResolvedCredentialConstructor(
    null,
    AliyunCredentials.DefaultCredentialsProvider.builder().build(),
  )
}

/**
 * Resolve a single set of credentials via `@alicloud/credentials`'s default
 * provider chain (env vars → OIDC/RRSA → CLI profile → instance metadata → URI).
 * Returns `null` when the provider chain has no usable credentials — caller
 * may opt to disable storage in that case.
 */
async function fetchCredentials(
  client: CredentialClient = createCredentialClient(),
): Promise<OssCredential | null> {
  try {
    const cred = await client.getCredential()
    const accessKeyId = cred.accessKeyId
    const accessKeySecret = cred.accessKeySecret
    if (!accessKeyId || !accessKeySecret) return null
    return {
      accessKeyId,
      accessKeySecret,
      stsToken: cred.securityToken || undefined,
    }
  } catch {
    return null
  }
}

export type OssClientFactory = () => Promise<OSS>

/**
 * Build a lazy `ali-oss` client factory. Each call snapshots the current
 * credential set into a fresh client so V4 presigned URLs are signed with one
 * immutable STS session; `ali-oss` can otherwise mix old/new STS material when
 * `refreshSTSToken` runs during `signatureUrlV4`. The underlying credential
 * provider is still reused so RRSA/OIDC session caching remains effective.
 */
export function createOssClientFactory(options: AliyunOssStorageOptions): OssClientFactory {
  const credentialClient = createCredentialClient()

  return async () => {
    const credentials = await fetchCredentials(credentialClient)
    if (!credentials) {
      throw new Error(
        '[aliyun-oss-storage] No Aliyun credentials available. Set ALIBABA_CLOUD_ACCESS_KEY_ID/SECRET, ALIBABA_CLOUD_ROLE_ARN (RRSA), or another supported source.',
      )
    }

    return new OSS({
      accessKeyId: credentials.accessKeyId,
      accessKeySecret: credentials.accessKeySecret,
      stsToken: credentials.stsToken,
      bucket: options.bucket,
      region: options.region,
      endpoint: options.endpoint,
      internal: options.internal,
      secure: options.secure ?? true,
    })
  }
}
