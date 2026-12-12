package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.Common.UIMode
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.branch.BranchDeepLinkData
import com.marriott.mrt.v10.core.branch.BranchSDKManager
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DiskCacheUtils
import com.marriott.mrt.v10.core.util.DiskCacheUtils.Companion.ACTIONABLE_SHARING_DIRECTORY
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelColorByCode
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.common.main.MainViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CelebrationActionableSharingViewModel @Inject constructor(
        userRepository: UserRepository,
        private val mrtContentResolver: MRTContentResolver,
        private val diskCacheUtils: DiskCacheUtils,
        private val actionableShareAnalytics: ActionableShareAnalytics,
) : MarriottBaseViewModel<CelebrationActionableSharingState, CelebrationActionableSharingEvents>() {

    companion object {
        private val TAG = CelebrationActionableSharingViewModel::class.java.simpleName

        private const val INTENT_TYPE_IMAGE_PLUS_TEXT = "image/*"
        private const val LINK_PROPERTIES_FEATURE_SHARING = "sharing"
        private const val PAGE_NAME = "Account|Share Achievements"
        private const val SHARE_WELCOME = "welcome"
        private const val SHARE_NEXT_LEVEL = "next level"
        private const val SHARE_LIFETIME = "lifetime"
        private const val SHARE_BIRTHDAY = "birthday"
    }

    private val rewards = userRepository.rewards.observeUser().filterTerminalValues()
    private val userInfo = userRepository.userInfo.observeUser().filterTerminalValues()
    private var celebrationType: String = ""
    private var description: String = ""

    override fun buildInitialState(): CelebrationActionableSharingState =
            CelebrationActionableSharingState(
                    cardBackground = R.drawable.ic_card_basic_celebration_10,
                    imageBackground = R.drawable.ic_ico_elitestatus_10,
                    imageBackgroundColor = R.color.base_20
            )

    override fun onCleared() {
        super.onCleared()
        // Delete all the cache Actionable Sharing Directory where image was temp stored.
        diskCacheUtils.deleteCacheDir(ACTIONABLE_SHARING_DIRECTORY)
    }

    /**
     * Update UI based on celebration type
     */
    fun setCelebrationTypeAndUpdateUI(celebrationsType: String) {
        celebrationType = celebrationsType
        viewModelScope.launch {
            rewards.first().value()?.let { rewardsModel ->
                val levelTypeCode = rewardsModel.currentLevelType
                val cardBackground = RewardLevelTypes.getCelebratoryShareCardDrawable(
                        RewardLevelTypes.getRewardsLevel(
                                levelTypeCode.getOrDefault()
                        )
                )

                val rewardsLevelName = rewardsModel.currentLevelTypeDescription
                when (celebrationType) {
                    MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION.name -> {
                        description = SHARE_BIRTHDAY
                        userInfo.first().value()?.let { userInfoModel ->
                            updateState {
                                copy(
                                        subHeader = mrtContentResolver.getString(
                                                R.string.SHARE_ACHIEVEMENTS_BIRTHDAY_SUBHEADER,
                                                userInfoModel.givenName
                                        ),
                                        imageBackground = RewardLevelTypes.getBirthdayDrawable(
                                                levelTypeCode
                                        ),
                                        type = CelebrationType.BIRTHDAY
                                )
                            }
                        }
                    }

                    MainViewModel.CelebrationTypes.WELCOME_JOIN.name -> {
                        description = SHARE_WELCOME
                        updateState {
                            copy(
                                    bodyTitle = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_WELCOME_BODY_TITLE
                                    ),
                                    subHeader = mrtContentResolver.getString(
                                            R.string.CELEBRATORY_MOMENT_JOINED_SUBHEADER
                                    ),
                                    subTitle = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_WELCOME_SUBTITLE
                                    ),
                                    imageBackground = R.drawable.ic_ico_elitestatus_10,
                                    imageBackgroundColor = R.color.icon_default_dark,
                                    cardBackground = cardBackground
                            )
                        }
                    }

                    MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name -> {
                        description = SHARE_NEXT_LEVEL
                        updateState {
                            copy(
                                    bodyTitle = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_BODY_TITLE,
                                            rewardsLevelName
                                    ),
                                    subHeader = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_NEXT_LEVEL_CARD_TITLE,
                                            rewardsLevelName
                                    ),
                                    subTitle = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_ACHIEVED_SUBTITLE,
                                            rewardsLevelName
                                    ),
                                    imageBackground = R.drawable.ic_ico_elitestatus_10,
                                    imageBackgroundColor = levelTypeCode.findRewardLevelColorByCode(
                                            UIMode.LIGHT
                                    ),
                                    cardBackground = cardBackground
                            )
                        }
                    }

                    MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name -> {
                        updateState {
                            copy(
                                    bodyTitle = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_RENEWAL_BODY_TITLE,
                                            rewardsLevelName
                                    ),
                                    subHeader = mrtContentResolver.getString(
                                            R.string.CELEBRATORY_MOMENT_STATUS_RENEWED_SUBHEADER,
                                            rewardsLevelName
                                    ),
                                    subTitle = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_RENEWED_SUBTITLE,
                                            rewardsLevelName
                                    ),
                                    imageBackground = R.drawable.ic_suite_night_awards_10,
                                    imageBackgroundColor = levelTypeCode.findRewardLevelColorByCode(
                                            UIMode.LIGHT
                                    ),
                                    cardBackground = cardBackground
                            )
                        }
                    }

                    MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name -> {
                        description = SHARE_LIFETIME
                        updateState {
                            copy(
                                    bodyTitle = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_BODY_TITLE,
                                            rewardsLevelName
                                    ),
                                    subHeader = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_NEXT_LEVEL_CARD_TITLE,
                                            rewardsLevelName
                                    ),
                                    subTitle = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_ACHIEVED_SUBTITLE,
                                            rewardsLevelName
                                    ),
                                    imageBackground = R.drawable.ic_lifetime_10,
                                    imageBackgroundColor = levelTypeCode.findRewardLevelColorByCode(
                                            UIMode.LIGHT
                                    ),
                                    cardBackground = cardBackground
                            )
                        }
                    }

                    else -> null
                }

            }
        }
    }

    // Navigate to previous screen
    fun onCloseClicked() = sendEvent(CelebrationActionableSharingEvents.NavigateCloseEvent)

    /**
     * OnClick method for Share Button
     */
    fun onShareClicked(bitmap: Bitmap) {
        val deepLinkData = BranchDeepLinkData(
                linkPropertyFeature = LINK_PROPERTIES_FEATURE_SHARING,
                linkPropertyParams = buildMap {
                    put(DeepLinkConstants.Param.FUNCTION_ID, DeepLinkConstants.Screen.MY_ACCOUNT)
                    put(DeepLinkConstants.Param.BYPASS_INTERRUPTS, "Y")
                }
        )
        BranchSDKManager.generateBranchDeepLink(deepLinkData) { url, error ->
            if (error == null) {
                TLogger.d(TAG, "ActionableSharingURL: $url")
            }
            if (url?.isNotEmpty() == true) {
                when (celebrationType) {
                    MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION.name -> {
                        updateState {
                            copy(
                                    chooserTitle = mrtContentResolver.getString(
                                            R.string.SHARE_EXCITEMENT_TITLE
                                    ),
                                    intentType = INTENT_TYPE_IMAGE_PLUS_TEXT,
                                    subject = "",
                                    text = currentState.subHeader?.replace("\n", " ")
                            )
                        }
                    }

                    else -> {
                        updateState {
                            copy(
                                    chooserTitle = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_TITLE
                                    ),
                                    intentType = INTENT_TYPE_IMAGE_PLUS_TEXT,
                                    subject = mrtContentResolver.getString(
                                            R.string.SHARE_ACHIEVEMENTS_SHARECARD_TEXT
                                    ),
                                    text = "\n" + url
                            )
                        }
                    }
                }
                actionableShareAnalytics.trackActionOpenShare(pageName = PAGE_NAME)
                sendEvent(
                        CelebrationActionableSharingEvents.ShareEvent(
                                PAGE_NAME, description, bitmap
                        )
                )
            }
        }
    }

    fun getBitmapUri(bitmap: Bitmap): Uri =
            diskCacheUtils.getUriAfterSave(bitmap, ACTIONABLE_SHARING_DIRECTORY)
}
