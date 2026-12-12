package com.marriott.mrt.v10.features.web

const val PROGRESS_START = 5
const val PROGRESS_PAR_COMPLETE = 20
const val PROGRESS_TOKEN_AUTH_COMPLETE = 40
const val PROGRESS_COMPLETE = 100

fun Int.toWebLoadingProgress() =
    (PROGRESS_TOKEN_AUTH_COMPLETE + (this.toFloat() * (PROGRESS_COMPLETE - PROGRESS_TOKEN_AUTH_COMPLETE) / PROGRESS_COMPLETE)).toInt()
