package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.trips.sub_features.check_in.analytics.CheckInAnalytics
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import org.junit.Test

class MobileKeyTutorialViewModelTest : MarriottBaseViewModelTest<MobileKeyTutorialState, MobileKeyTutorialEvent, MobileKeyTutorialViewModel>() {

    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val checkInAnalytics: CheckInAnalytics = mockk(relaxed = true)
    override fun viewModelProvider() = MobileKeyTutorialViewModel(
            featureFlagRepo = featureFlagRepository,
            checkInAnalytics = checkInAnalytics
    )

    @Test
    fun `initial state check - verify default values for initial state`() {
        setupViewModel()
        // Action
        val initialState = viewModel.buildInitialState()

        // Verify
        initialState isEqualTo MobileKeyTutorialState()
        initialState.mobileKeyTutorialList.size isEqualTo 0
        initialState.isLocationAndNearbyDevicesText isEqualTo R.string.MOBILE_KEY_HELP_QUICK_GUIDE_NEARBY_DEVICES_SUBTITLE
    }

    @Test
    fun `given onDismissDialog is called, then a NavigateBack event is sent`() {
        // Setup
        setupViewModel()

        // Actions
        viewModel.onDismissDialog()

        // Verify
        verifyEvent(e = MobileKeyTutorialEvent.NavigateBack, exactly = 1)
    }

    @Test
    fun `given that the user is using a device with Android S or above, then the correct bluetooth text is set on the state`() {
        // Setup
        mockkObject(DeviceUtils.Versions)

        every {
            DeviceUtils.Versions.isSOrAbove()
        } returns true
        setupViewModel()

        // Verify
        currentState.isLocationAndNearbyDevicesText isEqualTo R.string.MOBILE_KEY_HELP_QUICK_GUIDE_NEARBY_DEVICES_SUBTITLE

        unmockkObject(DeviceUtils.Versions)
    }

    @Test
    fun `given that the user is using a device with an OS below Android S, then the correct bluetooth text is set on the state`() {
        // Setup
        mockkObject(DeviceUtils.Versions)

        every {
            DeviceUtils.Versions.isSOrAbove()
        } returns false
        setupViewModel()

        // Verify
        currentState.isLocationAndNearbyDevicesText isEqualTo R.string.MOBILE_KEY_HELP_QUICK_GUIDE_BLUETOOTH_SUBTITLE

        unmockkObject(DeviceUtils.Versions)
    }

    @Test
    fun `given that the MOBILE_KEY_SHARE_SENDER_FLOW flag is true, then the mobileKeyTutorialList is updated with the correct items`() {
        // Setup
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MOBILE_KEY_SHARE_SENDER_FLOW)
        } returns true
        setupViewModel()

        // Verify
        with(currentState.mobileKeyTutorialList) {
            size isEqualTo 6
            this[4].messageBody isEqualTo R.string.MOBILE_KEY_HELP_FAQ_ONE_DEVICE_BODY_SMK
        }

        verify(exactly = 1) { checkInAnalytics.trackStateWhatIsMobileKeyPage() }

    }

    @Test
    fun `given that the MOBILE_KEY_SHARE_SENDER_FLOW flag is false, then the mobileKeyTutorialList is updated with the correct items`() {
        // Setup
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MOBILE_KEY_SHARE_SENDER_FLOW)
        } returns false
        setupViewModel()

        // Verify
        with(currentState.mobileKeyTutorialList) {
            size isEqualTo 6
            this[4].messageBody isEqualTo R.string.MOBILE_KEY_HELP_FAQ_ONE_DEVICE_BODY
        }
        verify(exactly = 1) { checkInAnalytics.trackStateWhatIsMobileKeyPage() }
    }
}
