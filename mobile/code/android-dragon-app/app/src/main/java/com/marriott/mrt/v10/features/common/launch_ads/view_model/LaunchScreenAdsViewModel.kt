package com.marriott.mrt.v10.features.common.launch_ads.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.DimenBucket
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.search.CategoryModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.launch_ads.LaunchAdsRepository
import com.marriott.mrt.v10.core.repositories.launch_ads.LaunchAdsResponse
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.MbopUtils
import com.marriott.mrt.v10.features.common.launch_ads.view_model.LaunchScreenAdsViewState.*
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnCountdownUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * [LaunchScreenAdsViewModel] ViewModel for the launch screen ads
 */

@HiltViewModel
class LaunchScreenAdsViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val mbopUtils: MbopUtils,
        private val featureFlagRepository: FeatureFlagRepository,
        private val bookingRepository: BookingRepository,
        private val launchScreenAdsAnalytics: LaunchScreenAdsAnalytics,
        private val launchAdsRepository: LaunchAdsRepository
) : MarriottBaseViewModel<LaunchScreenAdsViewState, LaunchScreenAdsViewEvent>(launchScreenAdsAnalytics) {

    companion object {
        private const val INITIAL_PERIOD_TIME = 3
        private const val LAUNCH_ADS_DELAY_TIME = 1500L
    }

    private val cnCountdownUtil by lazy { CnCountdownUtil() }
    private var adsContent: LaunchAdsResponse? = null

    override fun buildInitialState(): LaunchScreenAdsViewState = LaunchScreenAdsViewState(
            countDownText = contentResolver.getString(
                    R.string.LAUNCH_ADS_COUNT_DOWN_TEXT,
                    INITIAL_PERIOD_TIME
            )
    )

    init {
        viewModelScope.launch {
            loadAdContent()
            prepareShowAdsContent()
        }
    }

    private fun prepareShowAdsContent() {
        val content = adsContent?.adsContent
        if (content == null) {
            onSkipClicked()
            return
        }

        val displaySize = DeviceUtils.getRealDisplaySizeInPixel()
        val dimenBucket = DimenBucket(
                width = displaySize.width,
                height = displaySize.height,
                thumbnailBucket = null
        )
        val url = dimenBucket.toAkamaiUrl(content.image.orEmpty())
        updateState {
            copy(
                    layoutHint = LayoutTemplate.from(content.layoutHint),
                    imageUrl = url,
                    ctaText = content.callToAction?.copy.orEmpty(),
                    destinationUrl = content.callToAction?.destination.orEmpty(),
                    showAdsLabel = content.thirdPartyAds,
                    headlineText = content.headline.orEmpty(),
                    bodyText = content.body.orEmpty(),
                    bonvoyLogo = content.bonvoyLogoEnabled(),
                    logoUrl = content.logo.nullIfEmpty(),
                    darkModeLogoUrl = content.darkModeLogo.nullIfEmpty()
            )
        }

        startCountDown()
        launchScreenAdsAnalytics.trackAnalyticsState(
                baseAdobeTargetKey = adsContent?.adobeTargetKey.orEmpty(),
                category = content.tracking?.analyticsCategory.orEmpty(),
                analyticsName = content.tracking?.analyticsName.orEmpty(),
                metaTags = content.tracking?.metaTags.orEmpty(),
                itemIndex = 1,
        )
    }

    /**
     * onClick method for Navigate to web page
     */
    fun onNavigateToWebClicked() {
        stopCountDown()
        adsContent?.adsContent?.let {
            launchScreenAdsAnalytics.trackLaunchAdsCTAClick(
                    baseAdobeTargetKey = adsContent?.adobeTargetKey.orEmpty(),
                    category = it.tracking?.analyticsCategory.orEmpty(),
                    analyticsName = it.tracking?.analyticsName.orEmpty(),
                    metaTags = it.tracking?.metaTags.orEmpty(),
                    itemIndex = 1,
            )
        }
        handleClick()
    }

    /**
     * onClick method for Skip count down
     */
    fun onSkipClicked() {
        stopCountDown()
        launchScreenAdsAnalytics.trackLaunchAdsSkipClick()
        sendEvent(LaunchScreenAdsViewEvent.NavigateBackToApp)
    }

    private fun handleClick() {
        viewModelScope.launch {
            val destinationUrl = currentState.destinationUrl
            bookingRepository.clearBooking()
            bookingRepository.updateArea {
                copy(category = CategoryModel(categoryText = currentState.ctaText))
            }
            mbopUtils.handleMBOPOffer(
                    url = destinationUrl,
                    displayFullProgressLoaderEvent = {},
                    navigateToOfferDetailsEvent = ::sendNavigateToOfferDetailsEvent
            ) ?: run {
                processUrl(destinationUrl)
            }
        }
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
                    sendEvent(LaunchScreenAdsViewEvent.NavigateToWeb(url))
                }

                isMbopLocationFlagEnabled && DeepLinkUtils.hasParams(url) -> {
                    sendEvent(
                            LaunchScreenAdsViewEvent.NavigateToWeb(
                                    mbopUtils.convertWebUrlToDeepLink(url)
                            )
                    )
                }

                else -> sendEvent(LaunchScreenAdsViewEvent.NavigateToOfferDetails(offerId, ""))
            }
        }
    }

    /**
     * This method checks if the URL needs browser authentication or not and sends corresponding event
     */
    private fun processUrl(url: String) {
        if (url.isNotEmpty()) {
            sendEvent(LaunchScreenAdsViewEvent.NavigateToWeb(url))
        }
    }

    private suspend fun loadAdContent() {
        val demParameter = DEMParameter.Builder()
                .setMbox(TargetMbox.LaunchAds.TARGET_KEY_LAUNCH_ADS)
                .build()

        val adsResponse = launchAdsRepository.getValidLaunchAdsResponse(demParameter)
        adsContent = if (adsResponse?.adsContent != null) adsResponse else null
    }

    private fun startCountDown() {
        viewModelScope.launch {
            //waiting to finish the logo reveal animation
            delay(LAUNCH_ADS_DELAY_TIME)
            cnCountdownUtil.start(INITIAL_PERIOD_TIME) { periodTime ->
                if (periodTime == 0) {
                    onSkipClicked()
                    return@start
                }
                updateState {
                    copy(
                            countDownText = contentResolver.getString(
                                    R.string.LAUNCH_ADS_COUNT_DOWN_TEXT,
                                    0.coerceAtLeast(periodTime)
                            )
                    )
                }
            }
        }
    }

    private fun stopCountDown() {
        cnCountdownUtil.stop()
    }

}
