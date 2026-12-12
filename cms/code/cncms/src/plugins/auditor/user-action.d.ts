/**
 * Augments Payload's RequestContext with workflow-specific properties.
 *
 * `userAction` is set by workflow endpoints/hooks to identify the semantic
 * user action that triggered a collection operation. The audit logger reads
 * this value to populate the `userAction` field on audit-log entries.
 */
declare module 'payload' {
  export interface RequestContext {
    /** Semantic user action for audit logging (e.g. 'publish', 'submitForReview'). */
    userAction?: UserAction | null
  }
}

export type UserAction =
  | 'approve'
  | 'autosave'
  | 'create'
  | 'delete'
  | 'login'
  | 'logout'
  | 'publish'
  | 'recall'
  | 'requestChanges'
  | 'saveDraft'
  | 'startReview'
  | 'submitForReview'
  | 'takeOverReview'
  | 'unpublish'
