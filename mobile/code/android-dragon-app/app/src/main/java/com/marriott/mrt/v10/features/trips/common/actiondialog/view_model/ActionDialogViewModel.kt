package com.marriott.mrt.v10.features.trips.common.actiondialog.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ActionDialogViewModel @Inject constructor() : MarriottBaseViewModel<ActionDialogState, ActionDialogEvents>() {

    override fun buildInitialState(): ActionDialogState = ActionDialogState()

    fun initDialog(
            @DrawableRes iconRes: Int?,
            @DrawableRes imageRes: Int?,
            @StringRes titleRes: Int,
            titleString: String? = null,
            @StyleRes titleStyle: Int,
            @StringRes subtitleRes: Int,
            @StringRes buttonRes: Int,
            @StringRes negativeButtonRes: Int,
            brandCode: String
    ) =
            updateState {
                @StyleRes
                val titleStyleRes = if (titleStyle != 0) {
                    titleStyle
                } else {
                    R.style.Text_Title_Small
                }
                copy(
                        iconRes = iconRes,
                        imageRes = imageRes,
                        titleRes = titleRes,
                        titleString = titleString,
                        titleStyleRes = titleStyleRes,
                        subtitleRes = subtitleRes,
                        buttonRes = buttonRes,
                        negativeButtonRes = negativeButtonRes,
                        brandCode = brandCode
                )
            }

    fun onButtonPressed(positive: Boolean) = sendEvent(ActionDialogEvents.NavigateBack(positive))

    fun onBackPressed() = sendEvent(ActionDialogEvents.NavigateBack())
}
