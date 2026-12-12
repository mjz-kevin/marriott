/**
 * Request-scoped logging context propagated via AsyncLocalStorage so every log
 * line emitted during a request automatically carries its correlation ids
 * (see the logger mixin in ./logger). Node.js runtime only (proxy + route
 * handlers), not the Edge runtime.
 */
import { AsyncLocalStorage } from 'async_hooks'
import type { RequestIdentity } from './headers'

export interface RequestLogContext extends RequestIdentity {
  /** GraphQL operation name, populated once the subgraph parses the request. */
  operation?: string
  /** GraphQL operation type: query | mutation | subscription. */
  operationType?: string
}

// Pin the store on globalThis: Payload's logger (config module graph) and the
// route handlers (route module graph) load this module separately under
// Next.js, so a plain module-level instance would give the logger mixin a
// different AsyncLocalStorage than the one the route writes to. A single
// global instance keeps them in sync.
const STORAGE_KEY = Symbol.for('cncms.observability.requestContext')
const globalScope = globalThis as typeof globalThis & {
  [STORAGE_KEY]?: AsyncLocalStorage<RequestLogContext>
}
const storage = (globalScope[STORAGE_KEY] ??= new AsyncLocalStorage<RequestLogContext>())

export const runWithRequestContext = <T>(context: RequestLogContext, fn: () => T): T =>
  storage.run(context, fn)

export const getRequestContext = (): RequestLogContext | undefined => storage.getStore()
