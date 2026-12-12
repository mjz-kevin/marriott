package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import org.junit.Before
import org.junit.Test

class SharedMobileKeysMenuViewModelTest : MarriottBaseViewModelTest<SharedMobileKeysMenuState, SharedMobileKeysMenuEvents, SharedMobileKeysMenuViewModel>() {
    override fun viewModelProvider(): SharedMobileKeysMenuViewModel = SharedMobileKeysMenuViewModel()

    @Before
    fun initTests() {
        setupViewModel()
    }

    @Test
    fun `initial state check - verify default values for initial state`() {
        // Verify
        viewModel.buildInitialState() isInstanceOf SharedMobileKeysMenuState::class.java
        viewModel.buildInitialState().mobileKeySharedKeysMenuItemList.size isEqualTo 0
    }

    @Test
    fun `given onMenuItemClicked is called, then a NavigateBack event is sent`() {
        // Actions
        viewModel.onMenuItemClicked(0)

        // Verify
        verifyEvent(SharedMobileKeysMenuEvents.NavigateBack(selectedTitleRes = 0))
    }

    @Test
    fun `given setSharedMobileKeyMenuItems is called with an Invited Shared Key Status, then the state is updated correctly`() {
        // Setup
        val sharedKeyStatus = SharedKeyStatus.INVITED

        // Actions
        viewModel.setSharedMobileKeyMenuItems(sharedKeyStatus)

        //Verify
        with(currentState.mobileKeySharedKeysMenuItemList) {
            size isEqualTo 2
            this[0].titleRes isEqualTo R.string.MOBILE_KEY_SHARING_RESEND_INVITATION
            this[1].titleRes isEqualTo R.string.MOBILE_KEY_SHARING_DELETE_INVITATION
        }
    }

    @Test
    fun `given setSharedMobileKeyMenuItems is called with an Accepted Shared Key Status, then the state is updated correctly`() {
        // Setup
        val sharedKeyStatus = SharedKeyStatus.ACCEPTED

        // Actions
        viewModel.setSharedMobileKeyMenuItems(sharedKeyStatus)

        //Verify
        with(currentState.mobileKeySharedKeysMenuItemList) {
            size isEqualTo 2
            this[0].titleRes isEqualTo R.string.MOBILE_KEY_SHARING_REVIEW_REQUEST_STATUS
            this[1].titleRes isEqualTo R.string.MOBILE_KEY_SHARING_DELETE_INVITATION
        }
    }

    @Test
    fun `given setSharedMobileKeyMenuItems is NOT called with an Invited or Accepted Shared Key Status, then the state is updated correctly`() {
        // Setup
        viewModel.setSharedMobileKeyMenuItems(SharedKeyStatus.APPROVED)
        currentState.mobileKeySharedKeysMenuItemList.size isEqualTo 0

        viewModel.setSharedMobileKeyMenuItems(SharedKeyStatus.REMOVED)
        currentState.mobileKeySharedKeysMenuItemList.size isEqualTo 0

        viewModel.setSharedMobileKeyMenuItems(SharedKeyStatus.DENIED)
        currentState.mobileKeySharedKeysMenuItemList.size isEqualTo 0

        viewModel.setSharedMobileKeyMenuItems(SharedKeyStatus.PENDING_REMOVE)
        currentState.mobileKeySharedKeysMenuItemList.size isEqualTo 0

        viewModel.setSharedMobileKeyMenuItems(SharedKeyStatus.EXPIRED)
        currentState.mobileKeySharedKeysMenuItemList.size isEqualTo 0
    }
}
