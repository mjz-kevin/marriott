package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model

import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.branch.BranchDeepLinkData
import com.marriott.mrt.v10.core.branch.BranchSDKManager
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.MY_ACCOUNT
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DiskCacheUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getAccountShareCardDrawable
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ActionableSharingViewModel @Inject constructor(
        userRepository: UserRepository,
        private val mrtContentResolver: MRTContentResolver,
        authManager: AuthManager,
        private val diskCacheUtils: DiskCacheUtils,
        private val actionableShareAnalytics: ActionableShareAnalytics
) : MarriottBaseViewModel<ActionableSharingState, ActionableSharingEvents>() {

    companion object {
        private const val INTENT_TYPE_IMAGE_PLUS_TEXT = "image/*"
        private const val ACTIONABLE_SHARING_DIRECTORY = "actionable_sharing"
        private const val LINK_PROPERTIES_FEATURE_SHARING = "sharing"
        const val PAGE_NAME = "Account|Share Achievements"
        const val DESCRIPTION = "account achievements"
        private val TAG = ActionableSharingViewModel::class.java.simpleName
    }

    // formatter for numbers
    private val pointFormatter = NumberFormat.getInstance(Locale.getDefault())

    private val rewardsFlow =
            userRepository.rewards.observeUser().filterTerminalValues().filterSignedIn(authManager)

    override fun buildInitialState() = ActionableSharingState()

    override fun onCleared() {
        super.onCleared()
        // Delete all the cache Actionable Sharing Directory where image was temp stored.
        diskCacheUtils.deleteCacheDir(ACTIONABLE_SHARING_DIRECTORY)
    }

    init {

        viewModelScope.launch {

            rewardsFlow.first().let {
                if (it.isSuccess) {
                    it.value()?.let { rewardsModel ->

                        val totalRewardsPoints = pointFormatter.format(rewardsModel.availablePoints)

                        val totalNights = rewardsModel.totalLifeTimeNights?.let {
                            rewardsModel.totalLifeTimeNights.toString()
                        } ?: "-"

                        val rewardsLevelName =
                                if (RewardLevelTypes.isLifetime(rewardsModel.currentLevelType)) {
                                    RewardLevelTypes.getNameForCurrentRewardsLevel(
                                            mrtContentResolver,
                                            rewardsModel.currentLevelType
                                    )
                                } else {
                                    rewardsModel.currentLevelTypeDescription
                                }

                        val memberCardDrawable =
                                rewardsModel.currentLevelType.getAccountShareCardDrawable()

                        val nightsThisYear =
                                rewardsModel.totalNightsThisYear.toString().getOrDefault("-")

                        val totalYears = rewardsModel.enrollmentDate?.let { enrollmentDate ->
                            DateUtils.getYMDBetweenDates(enrollmentDate)?.years.toString()
                        } ?: "-"

                        updateState {
                            copy(
                                    rewardsLevelName = rewardsLevelName,
                                    totalPoints = totalRewardsPoints,
                                    lifetimeNights = totalNights,
                                    totalYears = totalYears,
                                    nightsThisYear = nightsThisYear,
                                    rewardLevelCard = memberCardDrawable
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Onclick method for Close Button
     */
    fun onCloseClicked() = sendEvent(ActionableSharingEvents.NavigateCloseEvent)

    /**
     * OnClick method for Share Button
     */
    fun onShareClicked(bitmap: Bitmap) {
        val branchDeepLinkData = BranchDeepLinkData(
                linkPropertyFeature = LINK_PROPERTIES_FEATURE_SHARING,
                linkPropertyParams = buildMap {
                    put(DeepLinkConstants.Param.FUNCTION_ID, MY_ACCOUNT)
                    put(DeepLinkConstants.Param.BYPASS_INTERRUPTS, "Y")
                }
        )
        BranchSDKManager.generateBranchDeepLink(branchDeepLinkData) { url, error ->
            if (error == null) {
                TLogger.d(TAG, "ActionableSharingURL: $url")
            }
            val uri = diskCacheUtils.getUriAfterSave(bitmap, ACTIONABLE_SHARING_DIRECTORY)
            updateState {
                copy(
                        chooserTitle = mrtContentResolver.getString(
                                R.string.SHARE_ACHIEVEMENTS_TITLE
                        ),
                        intentType = INTENT_TYPE_IMAGE_PLUS_TEXT,
                        subject = mrtContentResolver.getString(
                                R.string.SHARE_ACHIEVEMENTS_SHARECARD_TEXT
                        ),
                        text = "\n" + url.orEmpty(),
                        imageFileUri = uri
                )
            }
            actionableShareAnalytics.trackActionOpenShare(pageName = PAGE_NAME)
        }
    }

    fun clearImageFileUri() {
        updateState { copy(imageFileUri = null) }
    }
}
