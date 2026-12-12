package com.marriott.mrt.network.monitoring.internal.support

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.marriott.mrt.network.monitoring.internal.data.model.DialogData

internal fun Context.showDialog(
        dialogData: DialogData,
        onPositiveClick: (() -> Unit)?,
        onNegativeClick: (() -> Unit)?,
) {
    MaterialAlertDialogBuilder(this)
        .setTitle(dialogData.title)
        .setMessage(dialogData.message)
        .setPositiveButton(dialogData.positiveButtonText) { _, _ ->
            onPositiveClick?.invoke()
        }
        .setNegativeButton(dialogData.negativeButtonText) { _, _ ->
            onNegativeClick?.invoke()
        }
        .show()
}
