package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model

import android.graphics.Bitmap

sealed class CelebrationActionableSharingEvents {
    object NavigateCloseEvent : CelebrationActionableSharingEvents()
    data class ShareEvent(val pageName: String, val description: String, val bitmap: Bitmap) : CelebrationActionableSharingEvents()
}
