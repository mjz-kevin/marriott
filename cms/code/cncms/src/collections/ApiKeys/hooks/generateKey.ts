import crypto from 'crypto'
import type { CollectionBeforeValidateHook } from 'payload'

const KEY_PREFIX = 'cncms_pk_'
const KEY_BYTES = 32

/**
 * Generates a crypto-random API key on document creation.
 * Runs before validation so the key exists before any required/unique checks.
 * The key is immutable after creation — subsequent updates do not overwrite it.
 */
export const generateKey: CollectionBeforeValidateHook = ({ data, operation }) => {
  if (operation === 'create' && !data?.key) {
    return { ...data, key: KEY_PREFIX + crypto.randomBytes(KEY_BYTES).toString('hex') }
  }
  return data
}
