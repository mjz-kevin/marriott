package com.marriott.mrt.v10.features.trips.common.actiondialog

import android.os.Parcelable
import androidx.annotation.StringRes
import kotlinx.parcelize.Parcelize

@Parcelize
data class ActionDialogResult(
        @StringRes val titleRes: Int,
        val positivePressed: Boolean?,
        val dialogId: String?
) : Parcelable
