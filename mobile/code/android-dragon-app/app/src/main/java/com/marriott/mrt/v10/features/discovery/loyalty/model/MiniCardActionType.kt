package com.marriott.mrt.v10.features.discovery.loyalty.model

import androidx.annotation.StringDef

const val ACTION_TYPE_OPEN_BOTTOM_SHEET = "openBottomSheet"
const val ACTION_TYPE_OPEN_DEEPLINK = "openDeeplink"

@StringDef(
    ACTION_TYPE_OPEN_BOTTOM_SHEET,
    ACTION_TYPE_OPEN_DEEPLINK
)
@Retention(AnnotationRetention.SOURCE)
annotation class MiniCardActionType
