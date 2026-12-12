package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

/**
 * Holds data needed to build an dialog message.
 *
 * @property title the error title text.
 * @property body the error body text.
 * @property positiveButton the positive button label.
 * @property negativeButton the negative button label.
 * @property positiveButtonCallback a callback back when positive button is clicked.
 * @property negativeButtonCallback a callback back when negative button is clicked.
 * @property isCancelable whether this dialog is cancelable.
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
data class CheckInDialogMessage(
        val title: String,
        val body: String,
        val positiveButton: String,
        val negativeButton: String? = null,
        val positiveButtonCallback: (() -> Unit)? = null,
        val negativeButtonCallback: (() -> Unit)? = null,
        val isCancelable: Boolean = true
)
