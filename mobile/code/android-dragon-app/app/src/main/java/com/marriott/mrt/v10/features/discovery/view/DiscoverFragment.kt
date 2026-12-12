package com.marriott.mrt.v10.features.discovery.view

import android.Manifest
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.location.Location
import com.marriott.mrt.v10.core.location.LocationNoGPS
import com.marriott.mrt.v10.core.location.LocationNoPermissions
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view.OfferDetailsFragmentArgs
import com.marriott.mrt.v10.features.common.location.LocationService
import com.marriott.mrt.v10.features.common.location.displayLocationDisabledError
import com.marriott.mrt.v10.features.common.location.displayPermissionError
import com.marriott.mrt.v10.features.discovery.brand.view_model.DiscoverBrandEvent
import com.marriott.mrt.v10.features.discovery.inspiration.view_model.InspirationEvent
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyEvent
import com.marriott.mrt.v10.features.discovery.utils.DiscoverConstants
import com.marriott.mrt.v10.features.discovery.utils.DiscoverTab
import com.marriott.mrt.v10.features.discovery.view_model.DiscoverEvents
import com.marriott.mrt.v10.features.discovery.view_model.DiscoverViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeHandler
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.AATrackingPlugin
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.OpenDeeplinkPlugin
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.OpenWebPlugin
import com.marriott.mrt.v10.features.web.standard.view.StandardWebViewFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DiscoverFragment : MarriottBaseComposeFragment<DiscoverViewModel>() {

    val args: DiscoverFragmentArgs by navArgs()

    override val viewModel: DiscoverViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    @Inject
    lateinit var locationService: LocationService

    private var permissionResultTimestamp = 0L

    private var insScrollMoved: Boolean = false
    private var loyScrollMoved: Boolean = false
    private var brScrollMoved: Boolean = false

    private val locationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        // Use a timestamp to define whether this return is the user's click behavior or the system's return.
        val userReject = System.currentTimeMillis() - permissionResultTimestamp > 300L
        viewModel.checkPermission(it, userReject)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.updateTab(DiscoverTab.fromValue(args.tab))
        if (args.section.isNotEmpty()) {
            viewModel.updateSection(args.section)
        }
    }

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is DiscoverEvents.ShowLocationRationaleDialog -> locationService.showLocationRationaleDialog(
                    this, it.titleRes, it.contentRes, it.buttonRes
                )

                is DiscoverEvents.NavigateToSearchResults -> navigateToWeb(
                    "marriott://mobile?fid=SR&mb=${it.brands}"
                )

                is DiscoverEvents.LocationResult -> handleLocationResult(it.location)
                DiscoverEvents.NavigateToSignIn -> navigateToSignInScreen()
                DiscoverEvents.NavigateToJoinNow -> navigateToJoinNowScreen()
                is DiscoverEvents.TabSelected -> onTabSelected(it.tab)
            }
        }
        locationService.observeRationaleDialogResult(this) {
            toggleFullScreenLoaderVisibility(true)
            permissionResultTimestamp = System.currentTimeMillis()
            locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    @Composable
    override fun Content() {
        DiscoverView(
            viewModel = viewModel,
            onDiscoverInspirationEvent = { event ->
                when (event) {
                    is InspirationEvent.NavigateToWeb -> navigateToWeb(event.url, event.title, true)
                    is InspirationEvent.DisplayErrorMessage -> displayErrorMessage(
                        errorMessage = event.message,
                        dismissButtonTextResId = R.string.GENERAL_IGNORE_BUTTON
                    )

                    is InspirationEvent.NavigateToPoster -> navigateToPoster()
                    is InspirationEvent.ScrollMoved -> onScrollMoved(DiscoverTab.Inspiration, event.scrollMoved)
                }
            },
            onDiscoverLoyaltyEvent = { event ->
                when (event) {
                    is DiscoverLoyaltyEvent.NavigateToWeb -> navigateToWeb(event.url, event.title, true)
                    is DiscoverLoyaltyEvent.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        event.isVisible
                    )

                    is DiscoverLoyaltyEvent.NavigateToOfferDetails -> navigateToOfferDetails(
                        event.offerId,
                        event.pageName
                    )

                    is DiscoverLoyaltyEvent.ScrollMoved -> onScrollMoved(DiscoverTab.Loyalty, event.scrollMoved)
                    is DiscoverLoyaltyEvent.OnJsBridgeHandlerCreated -> onJsBridgeHandlerCreated(event.jsBridgeHandler)
                }
            },
            onDiscoverBrandEvent = { event ->
                when (event) {
                    is DiscoverBrandEvent.NavigateToWeb -> navigateToWeb(event.url, event.title, event.enableJsBridge)
                    is DiscoverBrandEvent.DisplayErrorMessage -> displayErrorMessage(
                        errorMessage = event.message,
                        dismissButtonTextResId = R.string.GENERAL_IGNORE_BUTTON
                    )

                    is DiscoverBrandEvent.NearbySearch -> viewModel.nearbySearch(event.brands)
                    is DiscoverBrandEvent.ScrollMoved -> onScrollMoved(DiscoverTab.Brand, event.scrollMoved)
                }
            },
        )
    }

    private fun onJsBridgeHandlerCreated(jsBridgeHandler: JsBridgeHandler) {
        jsBridgeHandler.registerPlugin(
            OpenDeeplinkPlugin(
                fragment = this,
                webController = webController,
                needPopBack = false,
            )
        )
        jsBridgeHandler.registerPlugin(
            OpenWebPlugin(
                fragment = this,
                webController = webController,
                needPopBack = false,
            )
        )
        jsBridgeHandler.registerPlugin(AATrackingPlugin(viewModel.baseAnalytics as? BaseAnalytics, webController))
    }

    private fun onScrollMoved(tab: DiscoverTab, scrollMoved: Boolean) {
        when (tab) {
            DiscoverTab.Inspiration -> insScrollMoved = scrollMoved
            DiscoverTab.Loyalty -> loyScrollMoved = scrollMoved
            DiscoverTab.Brand -> brScrollMoved = scrollMoved
        }
        if (tab == viewModel.viewState.value?.tab) {
            onTabSelected(tab)
        }
    }

    private fun onTabSelected(tab: DiscoverTab) {
        when (tab) {
            DiscoverTab.Inspiration -> insScrollMoved
            DiscoverTab.Loyalty -> loyScrollMoved
            DiscoverTab.Brand -> brScrollMoved
        }.let { scrollMoved ->
            showBottomNavUpIcon(R.id.discover, scrollMoved)
        }
    }

    override fun onTabReselected() {
        viewModel.updateSection(DiscoverConstants.SECTION_TOP)
    }

    private fun navigateToPoster() = findNavController()
        .navigateSafe(R.id.action_discoverFragment_to_posterFragment)

    override fun bottomNavigationDisplayBehaviour() = BottomNavigationDisplayBehaviour.SHOW

    private fun navigateToWeb(url: String, title: String? = null, enableJsBridge: Boolean = false) {
        if (enableJsBridge) {
            webController.openWeb(url, this, title)
        } else {
            webController.openWeb(url, this) {
                StandardWebViewFragmentArgs(
                    url = url,
                    title = title.orEmpty()
                ).let {
                    findNavController().navigateSafeNestedGraph(
                        nestedGraphId = R.id.shared_components_10,
                        resId = R.id.globalStandardWebViewFragment,
                        args = it.toBundle(),
                    )
                }
            }
        }
    }

    private fun navigateToOfferDetails(offerId: String, pageName: String) {
        startActivity(
            MRTNavigationBuilder(R.navigation.home_10, R.id.offerDetailsFragment)
                .addExtras(OfferDetailsFragmentArgs(offerId, pageName).toBundle())
                .buildIntent(context)
        )
    }

    private fun handleLocationResult(location: Location?) {
        toggleFullScreenLoaderVisibility(false)
        when (location) {
            is LocationNoGPS -> context?.displayLocationDisabledError()
            is LocationNoPermissions -> {
                context?.displayPermissionError()
            }

            else -> Unit
        }
    }

    override fun onAuthStateUpdated(isSignedIn: Boolean) {
        viewModel.updateAuthState(isSignedIn)
    }

    private fun navigateToSignInScreen() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.signInDialogFragment)
    }

    private fun navigateToJoinNowScreen() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.joinDialogFragment)
    }
}