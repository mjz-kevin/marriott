package com.marriott.mrt.v10.features.discovery.inspiration.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationAnalytics
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationBaseTargetResponse
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationService
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationUiState
import com.marriott.mrt.v10.features.discovery.inspiration.PosterTodayCheckStatusRepository
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.PosterTargetResponse
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page.PosterItem
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page.PosterUiState
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.DestinationCardState
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.DestinationCellState
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.DestinationTargetResponse
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingCardState
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingTargetResponse
import com.marriott.mrt.v10.features.web.WebController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZonedDateTime
import javax.inject.Inject

@HiltViewModel
class InspirationViewModel @Inject constructor(
        private val inspirationService: InspirationService,
        private val posterCheckStatusRepository: PosterTodayCheckStatusRepository,
        private val analytics: InspirationAnalytics
) : MarriottBaseViewModel<InspirationUiState, InspirationEvent>(analytics) {
    @Inject
    lateinit var webController: WebController
    private var postersOfMonth: List<PosterItem>? = null
    private val _inspirationState: MutableStateFlow<InspirationUiState> = MutableStateFlow(buildInitialState())
    val inspirationState: StateFlow<InspirationUiState> = _inspirationState

    init {
        viewModelScope.launch {
            inspirationService.inspirationResponsesStateFlow.collect { loadingState ->
                when (loadingState) {
                    is LoadingState.Success -> {
                        val uiState = buildInspirationSuccessState(loadingState.value)
                        _inspirationState.update { uiState }
                    }

                    is LoadingState.Loading -> {
                        _inspirationState.update { InspirationUiState.Loading }
                    }

                    is LoadingState.Error -> Unit
                }
            }
        }
    }

    private suspend fun buildInspirationSuccessState(
            inspirationTargetResponseList: List<InspirationBaseTargetResponse>
    ): InspirationUiState {
        var inspirationState = InspirationUiState.Success()
        inspirationTargetResponseList.forEach { baseResponse ->
            when (baseResponse) {
                is MerchandisingTargetResponse -> {
                    val unReadItems = inspirationService.unReadMerchItems(baseResponse.contentList?.first()?.content)
                    val convertedMerchandisingStateList =
                            baseResponse.contentList?.first()?.content?.mapIndexed { index, merchandisingCardItem ->
                                MerchandisingCardState.from(
                                        merchandisingCardItem, index, unReadItems.contains(merchandisingCardItem)
                                )
                            }
                    convertedMerchandisingStateList?.let {
                        inspirationState = inspirationState.copy(
                                merchandisingStateList = convertedMerchandisingStateList
                        )
                    }
                }

                is DestinationTargetResponse -> {
                    val convertedDestinationStateList =
                            baseResponse.contentList?.first()?.content?.map { destinationCardItem ->
                                destinationCardItem.toDestinationCardState()
                            }
                    convertedDestinationStateList?.let {
                        inspirationState = inspirationState.copy(
                                destinationCardStateList = convertedDestinationStateList
                        )
                    }
                }

                is PosterTargetResponse -> {
                    postersOfMonth = baseResponse.contentList
                    val posterItemToday = baseResponse.getPosterOfToday()
                    val posterState = posterItemToday?.toPosterSimpleUiState() ?: PosterUiState.Success()
                    inspirationState = inspirationState.copy(
                            posterStateToday = posterState
                    )

                }

                else -> {}
            }
        }
        inspirationState = inspirationState.copy(
                posterTodayChecked = posterCheckStatusRepository.isPosterTodayChecked()
        )
        return inspirationState
    }

    fun inspirationPageOnLeave() {
        removeInspirationNewLabel()
        inspirationService.tabSelected = false
    }

    private fun removeInspirationNewLabel() {
        val merchandisingStateList = (inspirationState.value as? InspirationUiState.Success)?.merchandisingStateList
        if (merchandisingStateList.isNullOrEmpty()) return

        _inspirationState.update { value ->
            if (value is InspirationUiState.Success) {
                value.copy(merchandisingStateList = merchandisingStateList.map {
                    it.copy(isNew = false)
                }.toList())
            } else {
                value
            }
        }
    }

    fun inspirationPageOnEnter() = viewModelScope.launch {
        val merchandisingStateList = (inspirationState.value as? InspirationUiState.Success)?.merchandisingStateList
        if (merchandisingStateList.isNullOrEmpty()) return@launch

        inspirationService.updateMerchNotification(false)
        inspirationService.tabSelected = true
        markMerchandisingItemsAsRead(merchandisingStateList)
        updatePosterDrawerIfNeeded()
    }

    private fun updatePosterDrawerIfNeeded() {
        val dayOfMonthNow = LocalDate.now().dayOfMonth
        val currentState = _inspirationState.value
        if (currentState is InspirationUiState.Success &&
            currentState.posterStateToday.dayOfMonth != dayOfMonthNow
        ) {
            val posterNow = postersOfMonth?.firstOrNull { it.dayOfMonth == dayOfMonthNow }
            posterNow?.let { poster ->
                _inspirationState.update {
                    currentState.copy(posterStateToday = poster.toPosterSimpleUiState())
                }
            }
        }
    }

    private suspend fun markMerchandisingItemsAsRead(merchandisingStateList: List<MerchandisingCardState>) {
        merchandisingStateList
                .sortedByDescending { it.postDate ?: 0 }
                .firstOrNull {
                    it.postDate?.let { millis ->
                        millis < ZonedDateTime.now().toInstant().toEpochMilli()
                    } ?: false
                }?.let {
                    inspirationService.markMerchPostDateAsRead(it.postDate)
                }
    }

    override fun buildInitialState(): InspirationUiState = InspirationUiState.Loading

    fun onMerchandisingCardClick(index: Int, merchandisingCardState: MerchandisingCardState) {
        analytics.trackDEMTileClick(
                TargetMbox.Discover.INSPIRATION_MERCHANDISING.mbox,
                merchandisingCardState.tracking,
                index + 1
        )
        sendNavigatingToWebEvent(merchandisingCardState.destination, merchandisingCardState.title)
    }

    fun onMerchandisingCardImpression(index: Int, merchandisingCardState: MerchandisingCardState) {
        analytics.trackDEMTileImpression(
                TargetMbox.Discover.INSPIRATION_MERCHANDISING.mbox,
                merchandisingCardState.tracking,
                index + 1
        )
    }

    fun onDestinationCellClick(index: Int, destinationCellState: DestinationCellState) {
        analytics.trackDEMTileClick(
                TargetMbox.Discover.INSPIRATION_DESTINATION.mbox,
                destinationCellState.tracking,
                index + 1
        )
        sendNavigatingToWebEvent(destinationCellState.destination.orEmpty(), destinationCellState.title.orEmpty())
    }

    fun onDestinationCellImpression(index: Int, destinationCellState: DestinationCellState) {
        analytics.trackDEMTileImpression(
                TargetMbox.Discover.INSPIRATION_DESTINATION.mbox,
                destinationCellState.tracking,
                index + 1
        )
    }

    fun onDestinationTagClick(destinationCardState: DestinationCardState) {
        analytics.trackDEMTileClick(
                TargetMbox.Discover.INSPIRATION_DESTINATION.mbox,
                destinationCardState.tracking,
        )
        sendNavigatingToWebEvent(destinationCardState.destination.orEmpty(), destinationCardState.title.orEmpty())
    }

    fun onDestinationImpression(destinationCardState: DestinationCardState) {
        analytics.trackDEMTileImpression(
                TargetMbox.Discover.INSPIRATION_DESTINATION.mbox,
                destinationCardState.tracking,
        )
    }

    fun sendErrorEvent(errorMessage: String) {
        sendEvent(InspirationEvent.DisplayErrorMessage(errorMessage))
    }

    fun onTriggerPoster() {
        sendEvent(InspirationEvent.NavigateToPoster)
        _inspirationState.update {
            if (it is InspirationUiState.Success) {
                it.copy(posterTodayChecked = true)
            } else {
                it
            }
        }
    }

    fun onScrollMoved(scrollMoved: Boolean) {
        sendEvent(InspirationEvent.ScrollMoved(scrollMoved))
    }

    private fun sendNavigatingToWebEvent(url: String, title: String = "") {
        url.nullIfEmpty()?.let {
            val decodedUrl = DeepLinkUtils.decodeUrl(it).trim()
            sendEvent(
                    InspirationEvent.NavigateToWeb(
                            url = decodedUrl,
                            title = title
                    )
            )
        }
    }
}

