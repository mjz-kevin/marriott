package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInDialogMessage
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInErrorSnackBar
import java.util.Calendar
import java.util.TimeZone

/**
 * Check In - Events
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
sealed class CheckInEvents {
    data object ResetMotionLayoutToExpanded : CheckInEvents()
    data object NavigateBack : CheckInEvents()
    data object NavigateToMobileKeyTutorial : CheckInEvents()
    data object NavigateToMFAOptIn : CheckInEvents()
    data object ClearStaySelections : CheckInEvents()
    data class DisplayDialogMessage(val dialogMessage: CheckInDialogMessage) : CheckInEvents()
    data class DisplayErrorSnackBar(val snackBarError: CheckInErrorSnackBar) : CheckInEvents()
    data class NavigateToMap(
            val lat: Double,
            val long: Double,
            val name: String,
            val address: String,
            val countryCode: String
    ) : CheckInEvents()

    data class NavigateToPhoneCall(val phoneNumber: String) : CheckInEvents()
    data class ScrollToItemPosition(val itemPosition: Int) : CheckInEvents()
    data class NavigateToGuestExperience(val tripId: String) : CheckInEvents()
    data class DisplayErrorMessage(val errorMessage: String) : CheckInEvents()
    data class NavigateToArrivalTimeDialog(
            val startDate: Calendar,
            val minTime: Calendar,
            val maxTime: Calendar,
            val default: Calendar,
            val timeZone: TimeZone
    ) : CheckInEvents()

    data class ShowActionDialog(
            @DrawableRes val icon: Int,
            @StringRes val title: Int,
            @StringRes val subtitle: Int,
            @StringRes val positiveButton: Int,
            @StringRes val negativeButton: Int? = null,
            val brandCode: String
    ) : CheckInEvents()

    data class ShowMobileKeyAccessPrompts(
            val brandCode: String? = null,
            val analyticsPageName: String
    ) : CheckInEvents()

    data class NavigateToCoBrandWebView(val url: String) : CheckInEvents()
}
