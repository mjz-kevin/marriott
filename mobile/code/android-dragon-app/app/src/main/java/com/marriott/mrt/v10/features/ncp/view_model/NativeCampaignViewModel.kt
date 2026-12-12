package com.marriott.mrt.v10.features.ncp.view_model

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.networking.dem.response.CallToAction
import com.marriott.mrt.v10.core.networking.dem.response.TermsAndConditions
import com.marriott.mrt.v10.features.ncp.CardTile
import com.marriott.mrt.v10.features.ncp.NativeCampaignAnalytics
import com.marriott.mrt.v10.features.ncp.NativeCampaignService
import com.marriott.mrt.v10.features.ncp.view.NativeCampaignFragmentArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class NativeCampaignViewModel @Inject constructor(
        private val nativeCampaignService: NativeCampaignService,
        private val contentResolver: MRTContentResolver,
        private val analytics: NativeCampaignAnalytics,
        savedStateHandle: SavedStateHandle,
) : MarriottBaseViewModel<NativeCampaignState, NativeCampaignEvent>(analytics) {

    private val mbox = NativeCampaignFragmentArgs.fromSavedStateHandle(savedStateHandle).mbox
    private val ncpId = NativeCampaignFragmentArgs.fromSavedStateHandle(savedStateHandle).ncpid

    init {
        viewModelScope.launch {
            val targetResponse = nativeCampaignService.fetchCampaignContent(mbox).first()
            when (targetResponse) {
                is LoadingState.Success -> {
                    val campaignContent =
                            targetResponse.value.firstOrNull()?.contentList?.firstOrNull { it.ncpId == ncpId }
                    if (campaignContent == null) {
                        sendEvent(
                                NativeCampaignEvent.DisplayErrorMessage(
                                        contentResolver.getString(R.string.NETWORK_LOAD_FAILED)
                                )
                        )
                    } else {
                        analytics.trackDEMTileImpression(mbox,campaignContent.tracking )
                        updateState {
                            copy(campaignContent = campaignContent, isLoading = false)
                        }
                    }
                }

                is LoadingState.Error -> {
                    sendEvent(
                            NativeCampaignEvent.DisplayErrorMessage(
                                    contentResolver.getString(R.string.NETWORK_LOAD_FAILED)
                            )
                    )
                }

                is LoadingState.Loading -> Unit
            }
        }
    }

    override fun buildInitialState(): NativeCampaignState {
        return NativeCampaignState()
    }

    fun onCardClick(data: CardTile) {
        val cardContent = viewState.value?.campaignContent?.content?.firstOrNull { it.cards.contains(data) }
        val index = cardContent?.cards?.indexOf(data) ?: 0
        analytics.trackDEMTileClick(mbox, data.tracking, index + 1)

        sendNavigatingToWebEvent(data.destination.orEmpty(), data.headline.orEmpty())
    }

    fun onCardImpression(data: CardTile) {
        val cardContent = viewState.value?.campaignContent?.content?.firstOrNull { it.cards.contains(data) }
        val index = cardContent?.cards?.indexOf(data) ?: 0
        analytics.trackDEMTileImpression(mbox, data.tracking, index + 1)
    }

    fun onTermsAndConditionClick(termsAndCondition: TermsAndConditions) {
        sendNavigatingToWebEvent(termsAndCondition.destination.orEmpty(), termsAndCondition.headline.orEmpty())
    }

    fun onCallToActionClick(callToAction: CallToAction) {
        analytics.trackDEMTileClick(mbox, callToAction.tracking)
        sendNavigatingToWebEvent(callToAction.destination.orEmpty())
    }

    private fun sendNavigatingToWebEvent(url: String, title: String = "") {
        url.nullIfEmpty()?.let {
            val decodedUrl = DeepLinkUtils.decodeUrl(it).trim()
            sendEvent(
                    NativeCampaignEvent.NavigateToWeb(
                            url = decodedUrl,
                            title = title
                    )
            )
        }
    }

    fun onCloseClick() {
        sendEvent(NativeCampaignEvent.NavigateBackEvent)
    }

}

