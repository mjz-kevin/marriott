package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.point_expired_reminder.view_model

import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AccountScreen
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.PointsExpirationNotificationAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PointExpiredReminderDialogViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val authManager: AuthManager,
        private val contentResolver: MRTContentResolver,
        private val mrtDateResolver: MRTDateResolver,
        private val pointsExpirationNotificationAnalytics: PointsExpirationNotificationAnalytics,
        private val featureFlagRepository: FeatureFlagRepository
) :
        MarriottBaseViewModel<PointExpiredReminderDialogState, PointExpiredReminderDialogEvent>() {

    private var isMGPLocationSearchRedesignEnabled: Boolean = false

    private val userRewardsModelState by lazy {
        userRepository.rewards.observeUser()
                .addTransactionTimerProperty(
                        AccountScreen.TRANSACTION,
                        CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
                )
                .filterTerminalValues()
                .filterSignedIn(authManager)
    }

    override fun buildInitialState(): PointExpiredReminderDialogState = PointExpiredReminderDialogState()

    fun onButtonPressed() = sendEvent(PointExpiredReminderDialogEvent.DismissDialog)

    init {
        viewModelScope.launch {
            isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN)

            val rewardsModel = userRewardsModelState.first().value()
            rewardsModel?.let { model ->
                model.expiredDate?.let {
                    val reminderContent = formatDate(it, R.string.POINTS_EXPIRATION_REMINDER_CONTENT)
                    updateState {
                        copy(reminderContent = reminderContent)
                    }
                }
            }
        }
    }

    /**
     * show corresponding text according to textRes
     * @param date the date string
     * @param textRes Resource id to be replaced
     */
    private fun formatDate(date: String?, @StringRes textRes: Int): String {
        return date?.let {
            mrtDateResolver.genericDateParse(it)?.run {
                mrtDateResolver.dateToString(this, R.string.DATE_MONTH_DAY_YEAR_SHORT)
            }
        }?.let {
            contentResolver.getString(textRes, it)
        } ?: ""
    }

    /**
     * Observe the click event on the booking now button
     */
    fun onBookingNow() {
        pointsExpirationNotificationAnalytics.trackPointsExpirationNotificationAction()
        sendEvent(PointExpiredReminderDialogEvent.NavigatorToBookingPage(isMGPLocationSearchRedesignEnabled))
    }
}
