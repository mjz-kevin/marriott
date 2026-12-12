package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.trips.sub_features.check_in.analytics.CheckInAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.adapter.MobileKeyTutorialExpandableItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MobileKeyTutorialViewModel @Inject constructor(
        private val featureFlagRepo: FeatureFlagRepository,
        checkInAnalytics: CheckInAnalytics,
) : MarriottBaseViewModel<MobileKeyTutorialState, MobileKeyTutorialEvent>(checkInAnalytics) {

    override fun buildInitialState(): MobileKeyTutorialState {
        return MobileKeyTutorialState()
    }

    init {
        // APP-19244: This init block can be removed once we move to Build.VERSION_CODES.S and above.
        // This should be combined with a clean up for this string.
        if (!DeviceUtils.Versions.isSOrAbove()) {
            updateState {
                copy(
                        isLocationAndNearbyDevicesText = R.string.MOBILE_KEY_HELP_QUICK_GUIDE_BLUETOOTH_SUBTITLE
                )
            }
        }

        viewModelScope.launch {
            val expandableList: List<MobileKeyTutorialExpandableItem> =
                    listOf(
                            MobileKeyTutorialExpandableItem(
                                    R.string.MOBILE_KEY_HELP_FAQ_OPT_IN_TITLE,
                                    R.string.MOBILE_KEY_HELP_FAQ_OPT_IN_BODY
                            ),
                            MobileKeyTutorialExpandableItem(
                                    R.string.MOBILE_KEY_HELP_FAQ_WHEN_TITLE,
                                    R.string.MOBILE_KEY_HELP_WHEN_WILL_I_GET_LONG_DESCRIPTION
                            ),
                            MobileKeyTutorialExpandableItem(
                                    R.string.MOBILE_KEY_HELP_HOW_DO_I_USE_IT,
                                    R.string.MOBILE_KEY_HELP_HOW_DO_I_USE_IT_LONG_DESCRIPTION
                            ),
                            MobileKeyTutorialExpandableItem(
                                    R.string.MOBILE_KEY_HELP_FAQ_SECURE_TITLE,
                                    R.string.MOBILE_KEY_FAQ_SECURE_TEXT
                            ),
                            MobileKeyTutorialExpandableItem(
                                    R.string.MOBILE_KEY_HELP_FAQ_ONE_DEVICE_TITLE,
                                    when {
                                        checkFeatureFlag() -> {
                                            R.string.MOBILE_KEY_HELP_FAQ_ONE_DEVICE_BODY_SMK
                                        }

                                        else -> {
                                            R.string.MOBILE_KEY_HELP_FAQ_ONE_DEVICE_BODY
                                        }
                                    }
                            ),
                            MobileKeyTutorialExpandableItem(
                                    R.string.MOBILE_KEY_HELP_FAQ_BACKUP_KEY_TITLE,
                                    R.string.MOBILE_KEY_HELP_FAQ_BACKUP_KEY_BODY
                            )
                    )
            updateState {
                copy(
                        mobileKeyTutorialList = expandableList
                )
            }
        }
        checkInAnalytics.trackStateWhatIsMobileKeyPage()
    }

    private suspend fun checkFeatureFlag(): Boolean {
        return featureFlagRepo.isFlagEnabled(FeatureFlagEntry.MOBILE_KEY_SHARE_SENDER_FLOW)
    }

    fun onDismissDialog() {
        sendEvent(MobileKeyTutorialEvent.NavigateBack)
    }
}
