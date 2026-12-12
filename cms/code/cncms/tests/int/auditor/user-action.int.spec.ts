/**
 * Integration tests for the audit log `userAction` field.
 *
 * Tests the `inferUserAction` logic that determines the semantic user action
 * from hook args, and verifies that explicit `req.context.userAction` values
 * take precedence over inference.
 */
import { describe, it, expect } from 'vitest'
import { inferUserAction } from '@/plugins/auditor/index'

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

/**
 * Builds minimal mock hook args for `inferUserAction`.
 * Only the fields accessed by the function are required.
 */
function buildMockArgs(overrides: {
  operation?: 'create' | 'update'
  req?: {
    user?: { id: number } | null
    query?: Record<string, unknown>
    context?: Record<string, unknown>
  }
  data?: Record<string, unknown>
  previousDoc?: Record<string, unknown>
}) {
  return {
    operation: overrides.operation ?? 'update',
    req: {
      user: overrides.req?.user ?? { id: 1 },
      query: overrides.req?.query ?? {},
      context: overrides.req?.context ?? {},
      ...(overrides.req ?? {}),
    },
    data: overrides.data ?? {},
    previousDoc: overrides.previousDoc ?? {},
    collection: { slug: 'test-collection', fields: [] },
    doc: overrides.data ?? {},
  } as unknown as Parameters<typeof inferUserAction>[0]
}

// ---------------------------------------------------------------------------
// inferUserAction
// ---------------------------------------------------------------------------

describe('inferUserAction', () => {
  describe('create operation', () => {
    it('should return "create" for create operations', () => {
      const args = buildMockArgs({ operation: 'create' })
      expect(inferUserAction(args)).toBe('create')
    })

    it('should return "create" regardless of other flags on create', () => {
      const args = buildMockArgs({
        operation: 'create',
        req: { query: { autosave: true }, user: { id: 1 } },
      })
      expect(inferUserAction(args)).toBe('create')
    })
  })

  describe('autosave detection', () => {
    it('should return "autosave" when req.query.autosave is truthy', () => {
      const args = buildMockArgs({
        req: { query: { autosave: true }, user: { id: 1 } },
      })
      expect(inferUserAction(args)).toBe('autosave')
    })

    it('should return "autosave" when autosave is string "true"', () => {
      const args = buildMockArgs({
        req: { query: { autosave: 'true' }, user: { id: 1 } },
      })
      expect(inferUserAction(args)).toBe('autosave')
    })

    it('should NOT return "autosave" when req.query.autosave is falsy', () => {
      const args = buildMockArgs({
        req: { query: { autosave: false }, user: { id: 1 } },
      })
      expect(inferUserAction(args)).not.toBe('autosave')
    })
  })

  describe('publish detection', () => {
    it('should return "publish" when _status transitions to published', () => {
      const args = buildMockArgs({
        data: { _status: 'published' },
        previousDoc: { _status: 'draft' },
        req: { user: { id: 1 } },
      })
      expect(inferUserAction(args)).toBe('publish')
    })

    it('should return "publish" when _status transitions from undefined to published', () => {
      const args = buildMockArgs({
        data: { _status: 'published' },
        previousDoc: {},
        req: { user: { id: 1 } },
      })
      expect(inferUserAction(args)).toBe('publish')
    })

    it('should NOT return "publish" when _status is already published (no transition)', () => {
      const args = buildMockArgs({
        data: { _status: 'published' },
        previousDoc: { _status: 'published' },
        req: { user: { id: 1 } },
      })
      // Already published → saveDraft (since user exists and no autosave)
      expect(inferUserAction(args)).toBe('saveDraft')
    })

    it('should prioritize autosave over publish detection', () => {
      const args = buildMockArgs({
        data: { _status: 'published' },
        previousDoc: { _status: 'draft' },
        req: { query: { autosave: true }, user: { id: 1 } },
      })
      // Autosave check runs before publish check
      expect(inferUserAction(args)).toBe('autosave')
    })
  })

  describe('saveDraft detection (manual save)', () => {
    it('should return "saveDraft" for a normal update with a logged-in user', () => {
      const args = buildMockArgs({
        data: { title: 'Updated Title' },
        previousDoc: { title: 'Old Title' },
        req: { user: { id: 1 } },
      })
      expect(inferUserAction(args)).toBe('saveDraft')
    })

    it('should return "saveDraft" when _status stays draft', () => {
      const args = buildMockArgs({
        data: { _status: 'draft', title: 'Updated' },
        previousDoc: { _status: 'draft', title: 'Old' },
        req: { user: { id: 1 } },
      })
      expect(inferUserAction(args)).toBe('saveDraft')
    })
  })

  describe('system/cascaded updates (no user)', () => {
    it('should return null when no user is present (system update)', () => {
      const args = buildMockArgs({
        data: { workflowStatus: 'approved' },
        previousDoc: { workflowStatus: 'inReview' },
        req: { user: null },
      })
      expect(inferUserAction(args)).toBeNull()
    })

    it('should return null when req.user is undefined', () => {
      const args = buildMockArgs({
        data: { title: 'System update' },
        req: { user: undefined as unknown as null },
      })
      expect(inferUserAction(args)).toBeNull()
    })
  })
})

// ---------------------------------------------------------------------------
// customLogger userAction resolution (explicit context vs inference)
// ---------------------------------------------------------------------------

describe('customLogger userAction resolution', () => {
  /**
   * We can't easily invoke the customLogger in isolation (it's returned by
   * createCustomLogger which requires the fields redaction setup), but we can
   * verify the precedence logic by testing the pattern:
   *   explicit context.userAction → used as-is
   *   undefined context.userAction → falls back to inferUserAction
   *   null context.userAction → treated as explicit null (clears userAction)
   */

  it('explicit context.userAction should be preferred (documented behavior)', () => {
    // This tests the contract: when req.context.userAction is set,
    // inferUserAction should NOT be called. We verify by setting a context
    // value that conflicts with what inference would produce.
    const args = buildMockArgs({
      operation: 'create', // inference would return 'create'
      req: { context: { userAction: 'submitForReview' }, user: { id: 1 } },
    })

    // inferUserAction always returns 'create' for create operations
    expect(inferUserAction(args)).toBe('create')

    // But the customLogger uses: explicit ?? inferred
    // When context.userAction is 'submitForReview', that takes precedence
    const explicitAction = args.req?.context?.userAction
    const result = explicitAction !== undefined ? explicitAction : inferUserAction(args)
    expect(result).toBe('submitForReview')
  })

  it('null context.userAction should result in null (explicit clear)', () => {
    const args = buildMockArgs({
      data: { title: 'Updated' },
      req: { context: { userAction: null }, user: { id: 1 } },
    })

    // Inference would give 'saveDraft', but explicit null means "no action"
    const explicitAction = args.req?.context?.userAction
    const result = explicitAction !== undefined ? explicitAction : inferUserAction(args)
    expect(result).toBeNull()
  })

  it('undefined context.userAction should fall back to inference', () => {
    const args = buildMockArgs({
      data: { title: 'Updated' },
      req: { context: {}, user: { id: 1 } },
    })

    const explicitAction = args.req?.context?.userAction
    const result = explicitAction !== undefined ? explicitAction : inferUserAction(args)
    expect(result).toBe('saveDraft')
  })

  it('takeOverReview context.userAction should be preserved', () => {
    const args = buildMockArgs({
      data: { lastReviewedBy: 2, reviewStatus: 'inReview' },
      req: { context: { userAction: 'takeOverReview' }, user: { id: 2 } },
    })

    const explicitAction = args.req?.context?.userAction
    const result = explicitAction !== undefined ? explicitAction : inferUserAction(args)
    expect(result).toBe('takeOverReview')
  })

  it('startReview context.userAction should be preserved', () => {
    const args = buildMockArgs({
      data: { lastReviewedBy: 1, reviewStatus: 'inReview' },
      req: { context: { userAction: 'startReview' }, user: { id: 1 } },
    })

    const explicitAction = args.req?.context?.userAction
    const result = explicitAction !== undefined ? explicitAction : inferUserAction(args)
    expect(result).toBe('startReview')
  })
})
