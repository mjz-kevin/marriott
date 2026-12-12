package com.marriott.mrt.v10.features.common.message_dialog

import android.os.Parcelable
import androidx.annotation.StringRes
import kotlinx.parcelize.Parcelize

@Parcelize
data class MessageDialogResult(
        @StringRes val buttonRes: Int,
        val buttonPressed: Boolean?
) : Parcelable
