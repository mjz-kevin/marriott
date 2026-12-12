/**
 * Usage:
 *
 * ```ts
 * import canUseDOM from '@/utilities/canUseDOM'
 *
 * if (canUseDOM) {
 *   // Safe to use DOM APIs
 *   document.getElementById('my-element')
 * } else {
 *  // DOM APIs are not available
 * }
 * ```
 */
export default !!(typeof window !== 'undefined' && window.document && window.document.createElement)
