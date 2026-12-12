package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter.SharedMobileKeyMenuItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter.SharedMobileKeyMenuItemAction
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SharedMobileKeysMenuViewModel @Inject constructor() :
        MarriottBaseViewModel<SharedMobileKeysMenuState, SharedMobileKeysMenuEvents>(),
        SharedMobileKeyMenuItemAction {

    private val reviewRequestItem by lazy {
        SharedMobileKeyMenuItem(
                titleRes = R.string.MOBILE_KEY_SHARING_REVIEW_REQUEST_STATUS,
                imageRes = R.drawable.ic_visibility_on_10,
                actions = this@SharedMobileKeysMenuViewModel
        )
    }

    private val deleteMenuItem by lazy {
        SharedMobileKeyMenuItem(
                titleRes = R.string.MOBILE_KEY_SHARING_DELETE_INVITATION,
                imageRes = R.drawable.ic_delete_10,
                actions = this@SharedMobileKeysMenuViewModel
        )
    }

    private val resendMenuItem by lazy {
        SharedMobileKeyMenuItem(
                titleRes = R.string.MOBILE_KEY_SHARING_RESEND_INVITATION,
                imageRes = R.drawable.ic_share_10,
                actions = this@SharedMobileKeysMenuViewModel
        )
    }

    override fun buildInitialState() = SharedMobileKeysMenuState()

    override fun onMenuItemClicked(@StringRes titleRes: Int) {
        sendEvent(SharedMobileKeysMenuEvents.NavigateBack(selectedTitleRes = titleRes))
    }

    /**
     * Set shared mobile key menu items.
     */
    fun setSharedMobileKeyMenuItems(sharedKeyStatus: SharedKeyStatus) {
        val items = when (sharedKeyStatus) {
            SharedKeyStatus.INVITED -> {
                listOf(resendMenuItem, deleteMenuItem)
            }

            SharedKeyStatus.ACCEPTED -> {
                listOf(reviewRequestItem, deleteMenuItem)
            }

            else -> emptyList()
        }
        updateState(
                currentState.copy(
                        mobileKeySharedKeysMenuItemList = items
                )
        )
    }
}
