package com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HotelDetailsScreen.TRANSACTION_LOADING
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.EmbraceActions
import com.marriott.mrt.v10.core.util.EmbraceUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationBaseTargetResponse
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationService
import com.marriott.mrt.v10.features.discovery.inspiration.PosterTodayCheckStatusRepository
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.PosterTargetResponse
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class PosterViewModel @Inject constructor(
        private val inspirationService: InspirationService,
        private val contentResolver: MRTContentResolver,
        private val brandInfo: BrandInfo,
        private val featureFlagRepository: FeatureFlagRepository,
        private val authManager: AuthManager,
        private val wishlistRepository: WishlistRepository,
        private val userRepository: UserRepository,
        private val posterCheckStatusRepository: PosterTodayCheckStatusRepository,
        private val analytics: PosterAnalytics
) : MarriottBaseViewModel<PosterUiState, PosterEvent>(analytics),
    EmbraceActions by EmbraceUtils(),
    WishListInfoActions by WishListInfoActionImpl(
            wishlistRepository,
            userRepository,
            contentResolver,
            featureFlagRepository
    ) {
    private val _posterState: MutableStateFlow<PosterUiState> = MutableStateFlow(buildInitialState())
    val posterState: StateFlow<PosterUiState> = _posterState
    private var propertyCode: String? = null
    private var favoriteJob: Job? = null

    init {
        viewModelScope.launch {
            val loadingState =
                    inspirationService.inspirationResponsesStateFlow.filter { it is LoadingState.Success }.first()
            loadingState.value()?.let {
                val uiState = buildPosterSuccessState(it)
                analytics.trackDEMTileImpression(TargetMbox.Discover.INSPIRATION_DAILY_POSTER.mbox, uiState.tracking)
                _posterState.update { uiState }
                propertyCode?.let {
                    collectHeartStatus(it)
                }
            }
        }
    }

    private fun buildPosterSuccessState(
            inspirationTargetResponseList: List<InspirationBaseTargetResponse>
    ): PosterUiState.Success {
        val posterResponse =
                inspirationTargetResponseList.firstOrNull() { response -> response is PosterTargetResponse }
        val posterItemToday = (posterResponse as? PosterTargetResponse)?.getPosterOfToday()

        val posterState = posterItemToday?.toPosterUiState(brandInfo, contentResolver) ?: PosterUiState.Success()

        propertyCode = posterItemToday?.mashaCode?.orNull()

        return posterState
    }

    private fun buildPosterErrorState(errorMessage: String): PosterUiState =
            PosterUiState.Error(errorMessage = errorMessage)

    override fun buildInitialState(): PosterUiState = PosterUiState.Loading

    fun setPosterCheckedStatusForToday() = posterCheckStatusRepository.setPosterCheckedForToday()

    fun onBackClick() {
        sendEvent(PosterEvent.NavigateBackEvent)
    }

    fun onCtaClick(state: PosterUiState.Success) {
        analytics.trackDEMTileClick(
                TargetMbox.Discover.INSPIRATION_DAILY_POSTER.mbox,
                state.tracking,
        )
        sendNavigatingToWebEvent(url = state.ctaDestination, title = state.hotelName)
    }

    fun sendErrorEvent(errorMessage: String){
        sendEvent(PosterEvent.DisplayErrorMessage(errorMessage))
    }

    /**
     * if user is not sign-in detected, display prompt dialog
     * Clicking on the Heart icon, createWishlist should be displayed.
     */
    fun onFavoriteClick() = viewModelScope.launch {
        propertyCode?.let { id ->
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)) {

                logBreadcrumb(this::class.java, "onFavoriteClicked", "WishList Clicked")
                if (authManager.customerIdFlow.first().isEmpty()) {
                    sendEvent(PosterEvent.NavigateToWishListPrompt)
                } else {
                    addPropertyToWishlist(id).let {
                        when (it) {
                            is WishListActionResult.LaunchBottomSheet -> sendEvent(
                                    PosterEvent.NavigateToCreateWishList(id, it.viewMode)
                            )

                            is WishListActionResult.Complete -> sendEvent(
                                    PosterEvent.DisplayConfirmationMessage(
                                            it.message,
                                            id,
                                    )
                            )
                        }
                    }
                }
                return@launch
            }
        }
    }

    private fun collectHeartStatus(propertyCode: String) {
        if (favoriteJob?.isActive == true) {
            return
        }

        favoriteJob = viewModelScope.launch {
            authManager.customerIdFlow.collect { customerId ->
                if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)) {
                    if (customerId.isEmpty()) {
                        updateHeartIcon(false)
                    }
                    viewModelScope.collectWishListStatus(propertyCode) {
                        updateHeartIcon(it)
                    }
                } else {
                    val favStatus = getFavoriteImageStatus(customerId)
                    updateHeartIcon(favStatus)
                }
            }
        }
    }

    /**
     * We have to show animation for heart icon only when
     * user has changes the sate not for initial set up.
     */
    private suspend fun updateHeartIcon(isAdding: Boolean?) = withContext(Dispatchers.Main) {
        val isWishlistFeatureFlagOn = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_WISHLIST_FEATURE
        )
        logBreadcrumb(this::class.java, "updateHeartIcon", "FavButton status $isAdding")
        _posterState.update {
            if(it is PosterUiState.Success){
                it.copy(
                    isFavorite = if (isWishlistFeatureFlagOn.not()) null else isAdding
                )
            }else{
                it
            }
        }
    }

    private suspend fun getFavoriteImageStatus(customerId: String?): Boolean? =
            if (!customerId.isNullOrEmpty()) {
                val userInfo = userRepository.userInfo.observeUser()
                        .addTransactionTimerProperty(TRANSACTION_LOADING, PROPERTY_TIMER_USER_INFO)
                        .filterTerminalValues().first().value()
                userInfo?.savedPropertyIds?.contains(propertyCode)
            } else {
                null
            }

    private fun sendNavigatingToWebEvent(url: String, title: String = "") {
        url.nullIfEmpty()?.let {
            val decodedUrl = DeepLinkUtils.decodeUrl(it).trim()
            sendEvent(
                    PosterEvent.NavigateToWeb(
                            url = decodedUrl,
                            title = title
                    )
            )
        }
    }
}
