package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.CollectionUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.adapter_model.EarnRedeemPartnerFooterTile
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.adapter_model.EarnRedeemPartnerFooterTileActions
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.adapter_model.EarnRedeemPartnerHeaderTile
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.adapter_model.EarnRedeemPartnerTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnPointsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPartnerModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPartnerTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPointsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.RedeemPointsModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EarnRedeemPartnerViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val configRepository: ConfigRepository,
        private val earnRedeemPartnerModel: EarnRedeemPartnerModel,
        private val userRepository: UserRepository,
        private val analytics: EarnRedeemPartnerAnalytics
) : MarriottBaseViewModel<EarnRedeemPartnerState, EarnRedeemPartnerEvents>(),
    EarnRedeemPartnerFooterTileActions {

    private var earnRedeemPointsModel: EarnRedeemPointsModel = EarnPointsModel

    override fun buildInitialState(): EarnRedeemPartnerState {
        return EarnRedeemPartnerState()
    }

    override fun onNavigateToWebClicked(
            url: String
    ) {
        analytics.trackPartnerCTA(isLinkAccount = currentState.isUserLinked)
        url.processUrl()
    }

    fun onBackClicked() {
        sendEvent(EarnRedeemPartnerEvents.NavigateBack)
    }

    fun showEarnRedeemPartnerData(partnerTypes: EarnRedeemPartnerTypes, pageType: EarnRedeemType) =
            viewModelScope.launch {
                earnRedeemPointsModel = if (pageType == EarnRedeemType.EARN_POINTS) {
                    EarnPointsModel
                } else {
                    RedeemPointsModel
                }
                getPartnerLinkingData(partnerTypes)

                when (partnerTypes) {
                    EarnRedeemPartnerTypes.STARBUCKS -> {
                        showStarbucksPartnerData()
                    }

                    EarnRedeemPartnerTypes.UBER -> {
                        showUberPartnerData()
                    }
                }
            analytics.setPartnerAndPageType(partnerTypes, pageType)
    }

    private suspend fun getPartnerLinkingData(partnerTypes: EarnRedeemPartnerTypes) {
        val programPartners = userRepository.programPartners.observeUser().first().value()

        val isLinked = when (partnerTypes) {
            EarnRedeemPartnerTypes.UBER -> {
                programPartners?.isUberLinked() ?: false
            }

            EarnRedeemPartnerTypes.STARBUCKS -> {
                programPartners?.isStarbucksLinked() ?: false
            }
        }

        updateState {
            EarnRedeemPartnerState(
                    isUserLinked = isLinked
            )
        }
    }

    private fun showStarbucksPartnerData() {
        val bodyTiles = earnRedeemPartnerModel.getStarbucksPartnerData().map {
            EarnRedeemPartnerTileItem(
                    it.icon,
                    contentResolver.getString(it.title.getOrDefault()),
                    contentResolver.getString(it.subtitle.getOrDefault())
            )
        }

        val isUserLinked = currentState.isUserLinked
        val openUrl: String
        val ctaTextResId: Int
        if (earnRedeemPointsModel == EarnPointsModel) {
            openUrl = ConfigModelKeys.KEY_STARBUCKS_EARN_OPEN_URL
            ctaTextResId = R.string.EARN_REDEEM_CTACOPY_OPEN_STARBUCKS
        } else {
            openUrl = ConfigModelKeys.KEY_STARBUCKS_REDEEM_OPEN_URL
            ctaTextResId = R.string.EARN_REDEEM_CTACOPY_TRANSFER
        }
        val footerTiles = if (isUserLinked) {
            listOf(
                    EarnRedeemPartnerFooterTile(
                            textRes = ctaTextResId,
                            isUserLinked = true,
                            linkAccountUrlKey = openUrl,
                            programPartner = EarnRedeemPartnerTypes.STARBUCKS,
                            learnMoreUrlKey = ConfigModelKeys.KEY_STARBUCKS_LEARN_MORE_URL,
                            termsAndConditionsUrlKey = ConfigModelKeys.KEY_STARBUCKS_TERMS_AND_CONDITIONS_URL,
                            action = this@EarnRedeemPartnerViewModel
                    )
            )
        } else {
            listOf(
                    EarnRedeemPartnerFooterTile(
                            textRes = R.string.BENEFITS_CTACOPY_LINK_ACCOUNT,
                            isUserLinked = false,
                            linkAccountUrlKey = ConfigModelKeys.KEY_STARBUCKS_LINK_ACCOUNT_URL,
                            programPartner = EarnRedeemPartnerTypes.STARBUCKS,
                            learnMoreUrlKey = ConfigModelKeys.KEY_STARBUCKS_LEARN_MORE_URL,
                            termsAndConditionsUrlKey = ConfigModelKeys.KEY_STARBUCKS_TERMS_AND_CONDITIONS_URL,
                            action = this@EarnRedeemPartnerViewModel
                    )
            )
        }

        val partnerItems: List<GenericItem> = CollectionUtils.concatenate(
                listOf(
                        EarnRedeemPartnerHeaderTile(
                                icon = R.drawable.ic_starbucks_10,
                                title = R.string.EARN_REDEEM_STARBUCKS_TITLE
                        )
                ),
                bodyTiles,
                footerTiles
        )

        updateState {
            copy(
                    partnerItems = partnerItems
            )
        }
    }

    private fun showUberPartnerData() {
        val bodyTiles = earnRedeemPartnerModel.getUberPartnerData().map {
            EarnRedeemPartnerTileItem(
                    it.icon,
                    contentResolver.getString(it.title.getOrDefault()),
                    contentResolver.getString(it.subtitle.getOrDefault())
            )
        }

        val isUserLinked = currentState.isUserLinked

        val footerTiles = if (isUserLinked) {
            listOf(
                    EarnRedeemPartnerFooterTile(
                            textRes = R.string.EARN_REDEEM_OPEN_UBER,
                            isUserLinked = true,
                            linkAccountUrlKey = ConfigModelKeys.KEY_UBER_OPEN_URL,
                            programPartner = EarnRedeemPartnerTypes.UBER,
                            action = this@EarnRedeemPartnerViewModel
                    )
            )
        } else {
            listOf(
                    EarnRedeemPartnerFooterTile(
                            textRes = R.string.BENEFITS_CTACOPY_LINK_ACCOUNT,
                            isUserLinked = false,
                            linkAccountUrlKey = ConfigModelKeys.KEY_UBER_LINK_ACCOUNT_URL,
                            programPartner = EarnRedeemPartnerTypes.UBER,
                            action = this@EarnRedeemPartnerViewModel
                    )
            )
        }

        val partnerItems: List<GenericItem> = CollectionUtils.concatenate(
                listOf(
                        EarnRedeemPartnerHeaderTile(
                                icon = R.drawable.ic_uber_logo_10,
                                title = R.string.EARN_REDEEM_UBER_TITLE
                        )
                ),
                bodyTiles,
                footerTiles
        )

        updateState {
            copy(
                    partnerItems = partnerItems
            )
        }
    }

    private fun String.processUrl() =
            viewModelScope.launch {
                val configModel = configRepository.config().first()
                val url = configModel.getGenericMobileNativeAppLink(
                        key = this@processUrl,
                        contentResolver = contentResolver
                )
                sendEvent(EarnRedeemPartnerEvents.NavigateToWeb(url))
            }
}
