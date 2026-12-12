package com.marriott.mrt.v10.core.deep_links

import android.net.Uri
import android.os.Bundle
import androidx.core.os.bundleOf
import com.marriott.mrt.R
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.getQueryParameterIgnoreCase
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resolves native-screen deep links to [AppRoute.NativeDestination].
 *
 * Migration note — when moving a fid off navigation-graph `<deepLink>` entries to this handler:
 * 1. Add the fid to `NEW_DEEP_LINK_FLOW_FIDS` in [DeepLinkConstants.Screen].
 * 2. Remove the corresponding fid from XML navigation `<deepLink>` definitions.
 * 3. Add a branch in [resolve] plus helpers that build [AppRoute.NativeDestination] and its args [Bundle].
 * 4. You may need to remove the launchSingleTop check in `buildDefaultNavOptions` that throws when the
 *    destination is already on top.
 */
@Singleton
class NativeDeepLinkHandler @Inject constructor() : DeepLinkHandler {

    override fun resolve(uri: Uri, fid: String): AppRoute =
        when (fid.lowercase()) {
            Screen.HOME_PAGE,
            Screen.SEARCH_OPTIONS,
            NotificationTypes.DeeplinkNotification.type.lowercase(),
            -> homeNativeDestination(uri)

            Screen.PROMOTIONS,
            Screen.PROMOTION_DETAILS,
            Screen.PROMOTION_REGISTER,
            -> promotionLandingNativeDestination(uri)

            Screen.MBOP_OFFER -> offerDetailsNativeDestination(uri)

            else -> AppRoute.Unhandled
        }

    private fun homeNativeDestination(uri: Uri): AppRoute.NativeDestination =
        AppRoute.NativeDestination(
            graphId = R.navigation.home_10,
            destinationId = R.id.homeFragment,
            args = homeFragmentArgs(uri),
        )

    private fun homeFragmentArgs(uri: Uri): Bundle = bundleOf(
        Param.URL to uri.getQueryParameterIgnoreCase(Param.URL).orEmpty(),
        Param.TITLE to uri.getQueryParameterIgnoreCase(Param.TITLE).orEmpty(),
    )

    private fun promotionLandingNativeDestination(uri: Uri): AppRoute.NativeDestination =
        AppRoute.NativeDestination(
            graphId = R.navigation.loyalty_account_hub_10,
            destinationId = R.id.promotionLandingFragment,
            args = promotionLandingFragmentArgs(uri),
        )

    private fun promotionLandingFragmentArgs(uri: Uri): Bundle = bundleOf(
        PROMOTION_LANDING_ID_ARG to uri.getQueryParameterIgnoreCase(Param.PROMOTION_ID).orEmpty(),
    )

    private fun offerDetailsNativeDestination(uri: Uri): AppRoute.NativeDestination =
        AppRoute.NativeDestination(
            graphId = R.navigation.home_10,
            destinationId = R.id.offerDetailsFragment,
            args = offerDetailsFragmentArgs(uri),
        )

    private fun offerDetailsFragmentArgs(uri: Uri): Bundle = bundleOf(
        OFFER_DETAILS_ID_ARG to uri.getQueryParameterIgnoreCase(Param.MBOP_OFFER_ID),
    )

    private companion object {
        const val PROMOTION_LANDING_ID_ARG = "promotionId"
        const val OFFER_DETAILS_ID_ARG = "offerId"
    }
}
