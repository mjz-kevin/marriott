package com.marriott.mrt.core.extensions

val Throwable.causeMessage: String
    get() = rootCause?.message ?: "Unknown cause"

val Throwable.rootCause: Throwable?
    get() {
        var e: Throwable? = this
        while (e?.cause != null) {
            e = e.cause
        }
        return e
    }