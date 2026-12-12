import { getPayload } from 'payload'
import config from '@payload-config'

/**
 * Centralized function to get the Payload instance
 *
 * Use it inside async functions, in the beginning.
 *
 * We can add more logic here in the future, in case we need to customize.
 */
export default async function getCMS() {
  const cms = await getPayload({ config })
  return cms
}
