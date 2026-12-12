package com.marriott.mrt.v10.features.trips.common.actiondialog.view_model

sealed class ActionDialogEvents {
    data class NavigateBack(val positiveButtonPressed: Boolean? = null) : ActionDialogEvents()
}
