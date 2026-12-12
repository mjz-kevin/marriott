/**
 * Pino options shaping CMS logs for Dynatrace Grail ingestion and UXL field
 * parity. Two layers:
 *
 * - `baseLoggerOptions` — enrichment safe for any output mode (dev pretty +
 *   prod json): service identity, the request-scoped id mixin, and secret
 *   redaction. Applied to Payload's global logger in every mode.
 * - `grailJsonLoggerOptions` — adds Grail-specific key remapping (its
 *   recognized timestamp/loglevel/content keys) plus uppercase level strings,
 *   matching the UXL gateway. Applied only for json output, since pino-pretty
 *   expects the default `time`/`level`/`msg` keys in dev.
 */
import type { LoggerOptions } from 'pino'
import { getRequestContext } from './request-context'

const APP_NAME = process.env.APP_NAME || 'cncms'

/** Stamp the active request's correlation ids onto every log line. */
const requestContextMixin = (): Record<string, unknown> => {
  const ctx = getRequestContext()
  if (!ctx) return {}
  const fields: Record<string, unknown> = {
    requestId: ctx.requestId,
    correlationId: ctx.correlationId,
    sessionId: ctx.sessionId,
    clientId: ctx.clientId,
    clientVersion: ctx.clientVersion,
    operationSignature: ctx.operationSignature,
    rootOperation: ctx.rootOperation,
    // `trace_id`/`span_id` are the keys Dynatrace links logs to traces on.
    trace_id: ctx.traceId,
    span_id: ctx.spanId,
    operation: ctx.operation,
  }
  for (const key of Object.keys(fields)) {
    if (fields[key] === undefined) delete fields[key]
  }
  return fields
}

// Authorization/Cookie and common credential keys never reach the logs.
const REDACT_PATHS = [
  'authorization',
  'cookie',
  'password',
  'token',
  '*.authorization',
  '*.cookie',
  '*.password',
  '*.token',
  'headers.authorization',
  'headers.cookie',
]

export const baseLoggerOptions: LoggerOptions = {
  base: { service: APP_NAME, appName: APP_NAME },
  mixin: requestContextMixin,
  redact: { paths: REDACT_PATHS, censor: '[REDACTED]' },
}

export const grailJsonLoggerOptions: LoggerOptions = {
  ...baseLoggerOptions,
  // Grail-recognized content key (default pino key is `msg`).
  messageKey: 'message',
  // Grail-recognized timestamp key, ISO-8601 UTC, matching UXL's `timestamp`.
  timestamp: () => `,"timestamp":"${new Date().toISOString()}"`,
  // Emit an uppercase string level under a Grail-recognized loglevel key.
  formatters: { level: (label) => ({ logLevel: label.toUpperCase() }) },
}
