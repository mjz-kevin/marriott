package com.marriott.mrt.v10.features.discovery.loyalty.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.util.ServerTimeManager
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.networking.CmsConfigResolver
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedPointsDisplay
import com.marriott.mrt.v10.core.persistence.models.search.CategoryModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.persistence.models.user.getMemberLevelDescription
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.MbopUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.discovery.loyalty.DiscoverLoyaltyRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.Audience
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.Calendar
import java.util.GregorianCalendar

@HiltViewModel
class DiscoverLoyaltyViewModel @Inject constructor(
    private val authManager: AuthManager,
    private val userRepository: UserRepository,
    private val analytics: DiscoverLoyaltyAnalytics,
    private val bookingRepository: BookingRepository,
    private val mbopUtils: MbopUtils,
    private val featureFlagRepository: FeatureFlagRepository,
    private val propertyRepository: PropertyRepository,
    private val discoverLoyaltyRepository: DiscoverLoyaltyRepository,
    private val larRepository: LARRepository,
    private val contentResolver: MRTContentResolver,
    private val dateResolver: MRTDateResolver,
    private val cmsConfigResolver: CmsConfigResolver,
) : MarriottBaseComposeViewModel<DiscoverLoyaltyState, DiscoverLoyaltyEvent, DiscoverLoyaltyIntent>(analytics) {

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    init {
        viewModelScope.launch {
            authManager.signInStatusFlow.filter { it is AuthStatus.UserSignedIn || it == AuthStatus.UserNotSignedIn }
                .collect {
                    when (it) {
                        AuthStatus.UserSignedIn -> loadUserInfo()
                        AuthStatus.UserNotSignedIn -> loadContentInfo()
                        else -> Unit
                    }
                }
        }
    }

    override fun buildInitialState() = DiscoverLoyaltyState()

    override fun processIntent(intent: DiscoverLoyaltyIntent) {
        when (intent) {
            is DiscoverLoyaltyIntent.NavigateToWeb -> {
                sendEvent(DiscoverLoyaltyEvent.NavigateToWeb(intent.url, intent.title))
            }

            is DiscoverLoyaltyIntent.OnMerchandisingClick -> {
                analytics.trackMerchandiseClick(
                    tracking = intent.tracking,
                    subTabPageName = intent.subTabPageName,
                    position = intent.position + 1,
                )
                viewModelScope.launch {
                    if (intent.url.isNotEmpty()) {
                        if (mbopUtils.isMBOPOffer(intent.url)) {
                            bookingRepository.clearBooking()
                            bookingRepository.updateArea {
                                copy(category = CategoryModel(categoryText = intent.title))
                            }
                            mbopUtils.handleMBOPOffer(
                                url = intent.url,
                                displayFullProgressLoaderEvent = ::sendDisplayFullProgressLoaderEvent,
                                navigateToOfferDetailsEvent = ::sendNavigateToOfferDetailsEvent
                            ) ?: run {
                                sendEvent(DiscoverLoyaltyEvent.NavigateToWeb(intent.url, intent.title))
                            }
                        } else {
                            sendEvent(DiscoverLoyaltyEvent.NavigateToWeb(intent.url, intent.title))
                        }
                    }
                }
            }

            is DiscoverLoyaltyIntent.OnMerchandisingImpression -> {
                analytics.trackMerchandiseImpression(
                    tracking = intent.tracking,
                    subTabPageName = intent.subTabPageName,
                    position = intent.position + 1,
                )
            }

            is DiscoverLoyaltyIntent.OnPageView -> analytics.trackPageView(intent.tracking)
            is DiscoverLoyaltyIntent.LoadProperty -> loadProperties(intent.subSectionId, intent.propertyCodes)
            is DiscoverLoyaltyIntent.ScrollMoved -> sendEvent(DiscoverLoyaltyEvent.ScrollMoved(intent.scrollMoved))
            is DiscoverLoyaltyIntent.OnJsBridgeHandlerCreated -> sendEvent(
                DiscoverLoyaltyEvent.OnJsBridgeHandlerCreated(intent.jsBridgeHandler)
            )
        }
    }

    private fun sendDisplayFullProgressLoaderEvent(isVisible: Boolean) {
        sendEvent(DiscoverLoyaltyEvent.DisplayFullScreenProgressLoader(isVisible))
    }

    /**
     * Function to navigate to the offer details screen.
     * If the url is a deep link, navigate via web controller.
     * If the url is a web url with params, convert it to a deep link and navigate via web controller.
     * Otherwise, navigate to the offer details screen with the offer id.
     */
    private fun sendNavigateToOfferDetailsEvent(url: String, offerId: String) {
        viewModelScope.launch {
            val isMbopLocationFlagEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MBOP_LOCATION_DEEPLINK_FEATURE
            )
            when {
                isMbopLocationFlagEnabled && DeepLinkUtils.isDeepLink(url) -> {
                    sendEvent(DiscoverLoyaltyEvent.NavigateToWeb(url))
                }

                isMbopLocationFlagEnabled && DeepLinkUtils.hasParams(url) -> {
                    sendEvent(DiscoverLoyaltyEvent.NavigateToWeb(mbopUtils.convertWebUrlToDeepLink(url)))
                }

                else -> sendEvent(DiscoverLoyaltyEvent.NavigateToOfferDetails(offerId, analytics.pageName()))
            }
        }
    }

    private suspend fun loadUserInfo() {
        val userInfo = userRepository.userInfo.observeUser().filterTerminalValues().first().successValue()
        val rewards = userRepository.rewards.observeUser().filterTerminalValues().first().successValue()

        updateState {
            copy(
                levelType = rewards?.currentLevelType,
                points = rewards?.availablePoints.getOrDefault(),
            )
        }
        loadContentInfo(
            Audience(
                memberDaysSinceJoining = rewards?.daysSinceJoining(dateResolver).getOrDefault(),
                memberLevel = rewards?.getMemberLevelDescription()?.uppercase(),
                memberNightsNextLevel = rewards?.nightsForNextLevel,
                memberPointsBalance = rewards?.availablePoints,
                profileCountry = userInfo?.addresses?.firstOrNull()?.countryCode,
            )
        )
    }

    private fun loadContentInfo(audience: Audience? = null) = viewModelScope.launch {
        val contentData = discoverLoyaltyRepository.loadContent(
            slug = cmsConfigResolver.slug(),
            audience = audience,
            previewSecret = BuildConfig.LOCALCMS_PREVIEWSECRET,
        )
        ServerTimeManager.syncUpServerTime(contentData?.serverTime)
        updateState {
            copy(
                isLoading = false,
                discoverLoyaltyData = contentData,
            )
        }
    }

    private fun loadProperties(subSectionId: String, propertyCodes: List<String>) {
        viewModelScope.launch(Dispatchers.IO) {
            propertyRepository
                .getPropertyInformation(propertyCodes)
                .observeProperties(propertyCodes.size)
                .filterTerminalValues().first().successValue()?.let { properties ->
                    updateState {
                        copy(
                            propertySubSectionMap = viewState.value.propertySubSectionMap
                                + (subSectionId to buildPropertyInfoMap(properties))
                        )
                    }

                    getLarPointsForNextMonday(subSectionId, propertyCodes)
                } ?: run {
                updateState {
                    copy(
                        hiddenPropertySubSectionIds = viewState.value.hiddenPropertySubSectionIds + subSectionId
                    )
                }
            }
        }
    }

    private fun buildPropertyInfoMap(properties: List<PropertyInfoModel>): Map<String, PropertyInfo> {
        return properties.map { property ->
            val deepLinkUri = DeepLinkUtils.createDeepLinkUri(
                mapOf(
                    DeepLinkConstants.Param.FUNCTION_ID to DeepLinkConstants.Screen.HOTEL_INFO,
                    DeepLinkConstants.Param.MARSHA_CODE to property.propertyCode.uppercase(),
                    DeepLinkConstants.Param.SPECIAL_RATE to RateTypeCode.CODE_POINTS,
                )
            )

            PropertyInfo(
                code = property.propertyCode.uppercase(),
                title = property.propertyName,
                subTitle = "",
                image = property.getPrimaryImage()?.imageUrl,
                destination = deepLinkUri.toString(),
            )
        }.associateBy { it.code.orEmpty() }
    }

    fun getLarPointsForNextMonday(subSectionId: String, propertyCodes: List<String>) =
        viewModelScope.launch {
            val search = bookingRepository.getFreshBooking().search
            val newRateNameCodes = search.rateNameCodes + ("" to RateTypeCode.CODE_POINTS)

            val searchModel = search.copy(
                rateNameCodes = newRateNameCodes
            )
            larRepository.findLowestRateForPropertyId(
                searchModel = searchModel,
                dateRange = getNextMondayAndNextDay(),
                propertyIds = propertyCodes,
                isDTTEnabled = true,
            ).value()?.let { larItems ->
                val newPropertySubSectionMap = viewState.value.propertySubSectionMap.toMutableMap()
                val propertyInfoMap = newPropertySubSectionMap[subSectionId]?.toMutableMap()
                larItems.forEach { item ->
                    val pointsDescription = item.points?.getFormattedPointsDisplay(
                        pointsFormatter = decimalFormatterBigNumber,
                        suffix = contentResolver.getString(R.string.LOYALTY_HOTEL_POINTS_DESCRIPTION)
                    )
                    val pi = propertyInfoMap?.get(item.propertyCode.uppercase())
                        ?.copy(subTitle = pointsDescription)
                    if (pi != null) {
                        propertyInfoMap[item.propertyCode.uppercase()] = pi
                    }
                }
                newPropertySubSectionMap[subSectionId] = propertyInfoMap.orEmpty()
                updateState { copy(propertySubSectionMap = newPropertySubSectionMap) }
            }
        }

    private fun getNextMondayAndNextDay(): Pair<Calendar, Calendar> {
        val today = LocalDate.now()
        val nextMondayDate = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
        val nextTuesdayDate = nextMondayDate.plusDays(1)

        fun LocalDate.toCalendar(): Calendar {
            return GregorianCalendar.from(this.atStartOfDay(ZoneId.systemDefault()))
        }

        val nextMondayCalendar: Calendar = nextMondayDate.toCalendar()
        val nextTuesdayCalendar: Calendar = nextTuesdayDate.toCalendar()

        return nextMondayCalendar to nextTuesdayCalendar
    }
}
