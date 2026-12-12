package com.marriott.mrt.v10.core.util

import kotlinx.coroutines.CancellableContinuation

/**
 * When using suspendCoroutine/suspendCancellableCoroutine, resume will crash with
 * "java.lang.IllegalStateException: Already resumed" if it was called previously.
 * Extends CancellableContinuation so resume is only called if the continuation is still active.
 * This is useful when interacting with third party SDK callbacks where it can not be guaranteed
 * that resume will be called only once.
 */
fun <T> CancellableContinuation<T>.resumeSafe(value: T) {
    if (isActive) {
        resume(value, null)
    }
}
