import type { CollectionBeforeOperationHook } from 'payload'

import { buildUrlSafeFilename } from '@/utilities/urlSafeFilename'

/** Renames uploaded files to URL-safe names before Payload stores them. */
export const renameUploadFile: CollectionBeforeOperationHook = ({ operation, req }) => {
  if ((operation === 'create' || operation === 'update') && req.file) {
    // Client direct uploads already PUT the bytes to OSS under a name finalized by the
    // signed-URL handler; re-naming here would mint a new id that diverges from the
    // stored object key. The client relays that final name via updateFilename.
    if (req.file.clientUploadContext) return
    req.file.name = buildUrlSafeFilename(req.file.name)
  }
}
