package com.marriott.mrt.v10.features.booking.sub_features.studio_res.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.booking.BookingSharedPrefsRepository
import com.marriott.mrt.v10.features.booking.adapter_model.BookingFeatureBulletTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * StudioRes ViewModel
 */
@HiltViewModel
class StudioResViewModel @Inject constructor(
        val contentResolver: MRTContentResolver,
        val sharedPref: BookingSharedPrefsRepository
) : MarriottBaseViewModel<StudioResState, StudioResEvents>() {

    override fun buildInitialState(): StudioResState = StudioResState(
            headerText = R.string.STUDIO_RES_HEADER,
            bulletItems = contentResolver.getStringArray(R.array.STUDIO_RES_ARRAY)
                    .map { BookingFeatureBulletTileItem(featureBulletDetailText = it) },
            isChecked = sharedPref.getStudioResShowDialogFlag()
    )

    /**
     * This function sets whether we should show the Studio Res dialog in the future
     *
     * If (isChecked) true, don't show dialog again.
     * If (isChecked) false, show dialog again
     * Save state each button click because user could dismiss with a dialog swipe down.
     */
    fun onClickDoNotShowAgainCheckBox() {
        val isChecked = !currentState.isChecked
        sharedPref.setStudioResShowDialogFlag(isChecked)
        updateState {
            copy(
                    isChecked = isChecked
            )
        }
    }

    /**
     * This function is used to dismiss the dialog
     */
    fun navigateUp() {
        sendEvent(StudioResEvents.NavigateUp)
    }
}
