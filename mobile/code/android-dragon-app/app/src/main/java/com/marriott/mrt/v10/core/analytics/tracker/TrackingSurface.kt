package com.marriott.mrt.v10.core.analytics.tracker

import androidx.annotation.IntDef

@IntDef(
    TrackingSurface.PAGE,
    TrackingSurface.DIALOG,
)
@Retention(AnnotationRetention.SOURCE)
annotation class TrackingSurface {
    companion object {
        const val PAGE = 0
        const val DIALOG = 1
    }
}
