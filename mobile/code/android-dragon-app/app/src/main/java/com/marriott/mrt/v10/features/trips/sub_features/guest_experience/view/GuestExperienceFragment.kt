package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view

import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.core.app.ActivityCompat
import androidx.core.os.bundleOf
import androidx.core.view.doOnLayout
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.distinctUntilChanged
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.map
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.badge.BadgeDrawable
import com.google.android.material.badge.BadgeUtils
import com.google.android.material.badge.ExperimentalBadgeUtils
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.snackbar.Snackbar
import com.marriott.components.generic_adapter.GenericSectionDecorator
import com.marriott.components.view_extensions.setInvisible
import com.marriott.components.view_extensions.setVisibility
import com.marriott.components.view_extensions.setVisible
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.addCalendarEvent
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.openApplicationSettings
import com.marriott.mrt.core.extensions.openSecuritySettings
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentGuestExperience10Binding
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.repositories.booking.BookingDeepLinkBuilder
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.HapticType
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.booking.sub_features.dining_details.view.DiningDetailsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view.HotelAttractionsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view.HotelDiningFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view.HotelFitnessFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view.HotelSpaFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view.HotelTransitFragment
import com.marriott.mrt.v10.features.trips.common.CoachMessage
import com.marriott.mrt.v10.features.trips.common.FadeItemAnimator
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.request_mobile_key.view.RequestMobileKeyDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceEvents
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceEvents.GuestExperienceNavEvents
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceViewModel
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view.MobileKeyBottomSheetFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view.MobileKeyBottomSheetFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.permissions.MobileKeyPermissionsEvent
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.permissions.MobileKeyPermissionsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.nua.view.NUARequestFlowFragment
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragment
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragmentArgs
import com.marriott.mrt.v10.ui.common.coach.coachMark
import com.marriott.mrt.v10.ui.common.coach.coachMarkChain
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.max

@AndroidEntryPoint
class GuestExperienceFragment :
    MarriottBaseViewDataBindingFragment<TripsFragmentGuestExperience10Binding, GuestExperienceViewModel>() {

    companion object {
        val TAG: String by lazy {
            GuestExperienceFragment::class.simpleName ?: "GuestExperienceFragment"
        }
        private const val PEEK_HEIGHT_PERCENT = 0.7
        private const val MID_OFFSET = .5F
        private const val SEVENTY_OFFSET = .7F
        private const val DECORATOR_DELAY = 500L
    }

    override val viewModel: GuestExperienceViewModel by viewModels()

    //Toggled on to prevent jank with Grid RV when returning to this page.
    override val preventUIDestroy = true

    @Inject
    lateinit var webController: WebController

    private val mkPermissionsViewModel: MobileKeyPermissionsViewModel by viewModels()
    private val args: GuestExperienceFragmentArgs by navArgs()
    private var currentBottomSheetState = BottomSheetBehavior.STATE_HALF_EXPANDED
    private var badgeDrawable: BadgeDrawable? = null
    private var isUIRetained = false
    private var expandedContentMargin = 0

    private val permissions =
            registerForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
            ) { permissionMap ->
                val permissions = permissionMap.mapValues { permission ->
                    val previouslyAttempted = !ActivityCompat.shouldShowRequestPermissionRationale(
                            requireActivity(),
                            permission.key
                    )
                    Pair(permission.value, previouslyAttempted)
                }
                mkPermissionsViewModel.permissionsReceived(permissions) {
                    viewModel.onMobileKeyPermissionsGranted()
                }
            }

    private val bottomSheetCallback = object : BottomSheetBehavior.BottomSheetCallback() {
        override fun onSlide(bottomSheet: View, slideOffset: Float) {
            animateSlide(slideOffset)
        }

        override fun onStateChanged(bottomSheet: View, newState: Int) {
            updateBottomSheetState(newState)
        }
    }

    private val scrollListener = object : RecyclerView.OnScrollListener() {
        override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
            super.onScrollStateChanged(recyclerView, newState)
            updatePushDownRefreshState()
            if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                getVisiblePositions(recyclerView)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initTrip(args.tripId, args.navActionId, args.surveyId)
    }

    override fun bindingInflater(): Inflater<TripsFragmentGuestExperience10Binding> =
            TripsFragmentGuestExperience10Binding::inflate

    override fun getSignInDestinationId() = R.id.tripsSignedOutFragment

    @ExperimentalBadgeUtils
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!isUIRetained) {
            setupHero()
            setupRecyclerView()
            setupBottomSheet()
            setupToolbar()
            isUIRetained = preventUIDestroy
        }
        observeViewModelEvents()
        observeActionDialogResult()
        observeWishListSelectedEvent()
        observeMobileKeyPermissionsViewModelResults()
        observeTripUpdateState()
        observeSheetScrollState()
    }

    override fun onDestroyView() {
        BottomSheetBehavior.from(binding.guestExperienceBottomSheetLayout)
                .removeBottomSheetCallback(bottomSheetCallback)
        binding.guestExperienceRecyclerview.removeOnScrollListener(scrollListener)
        super.onDestroyView()
    }

    override fun onDestroy() {
        findNavController().removeNavigationResult<WishListUtils.SelectedWishListData>(
                CreateWishListFragment.KEY_WISHLIST_SELECTED
        )
        super.onDestroy()
    }

    private fun observeWishListSelectedEvent() {
        findNavController().getNavigationResult<WishListUtils.SelectedWishListData>(
                CreateWishListFragment.KEY_WISHLIST_SELECTED
        )?.observe(viewLifecycleOwner) { selectedWishList ->
            if (selectedWishList.title.isNotEmpty() && selectedWishList.propertyId.isNotEmpty()) {
                displayWishListConfirmationMessage(
                        selectedWishList.title,
                        selectedWishList.propertyId
                )
            }
        }
    }

    private fun observeViewModelEvents() = viewModel.observeEvents(
            viewLifecycleOwner.lifecycle
    ) { event ->
        when (event) {
            is GuestExperienceNavEvents -> handleNavigationEvents(event)
            is GuestExperienceEvents.OnUpdate -> handleOnUpdate()
            is GuestExperienceEvents.LoadUpgradeOptionsWithViewScope -> loadUpgradeOptionsWithViewScope()
            is GuestExperienceEvents.AddToCalendar -> addToCalendar(event)
            is GuestExperienceEvents.DisplayToast -> displayToast(event.message, event.isError)
            is GuestExperienceEvents.DisplayCoachMarks -> displayCoachMarks(event.coachMessages)
            is GuestExperienceEvents.DisplayModifyBookingConfirmationDialog ->
                showModifyBookingConfirmationDialog(event.message)
            is GuestExperienceEvents.DisplayFullScreenProgressLoader ->
                toggleFullScreenLoaderVisibility(event.isVisible)
            is GuestExperienceEvents.DisplayMobileKeyDownloadError ->
                displayMobileKeyDownloadError(event.phoneNumber)

            is GuestExperienceEvents.DisplayWishlistConfirmationMessage ->
                displayWishListConfirmationMessage(event.defaultWishList, event.propertyId)

            is GuestExperienceEvents.ShowMobileKeyAccessPrompts -> mkPermissionsViewModel.initiateMobileKeyAccessPrompts(
                    brandCode = event.brandCode.orEmpty(),
                    pageName = event.analyticsPageName
            )

            is GuestExperienceEvents.ShowInStaySurvey -> Unit

            is GuestExperienceEvents.ShowRideShareBottomSheet -> showRideShareBottomSheet(
                    latitude = event.latitude,
                    longitude = event.longitude,
                    address = event.address
            )

            is GuestExperienceEvents.ShowActionDialog -> navigateToActionDialog(
                    icon = event.icon,
                    image = event.image,
                    title = event.title,
                    subtitle = event.subtitle,
                    button = event.button,
                    brandCode = event.brandCode,
                    titleStyle = event.titleStyle
            )
        }
    }

    /**
     * When the view is created, register the listeners to the
     * bottom sheet state and RV's scroll.
     */
    private fun observeSheetScrollState() {
        BottomSheetBehavior.from(binding.guestExperienceBottomSheetLayout)
                .addBottomSheetCallback(bottomSheetCallback)
        binding.guestExperienceRecyclerview.addOnScrollListener(scrollListener)
    }

    private fun observeTripUpdateState() {
        viewModel.viewState.map { it.hasTripUpdate }
                .distinctUntilChanged().observe(viewLifecycleOwner) { hasTripUpdate ->
                    updateToolbarAlert(hasTripUpdate)
                }
    }

    private fun displayCoachMarks(messages: List<CoachMessage>) = coachMarkChain {
        messages.forEach { aMessage ->
            addToChain(aMessage.toCoachMark())
        }
        chainDismissListener {}
    }.showChain()

    /**
     * Handles Navigation events - GuestExperienceFragment to other fragments
     * @param event the GuestExperience Navigation event
     */
    private fun handleNavigationEvents(event: GuestExperienceNavEvents) {
        when (event) {
            GuestExperienceNavEvents.NavigateBack -> navigateBack()
            is GuestExperienceNavEvents.NavigateToTransit -> navigateToTransit(event.tripId)
            is GuestExperienceNavEvents.NavigateToWeb -> navigateToWeb(event.url, event.title)
            is GuestExperienceNavEvents.NavigateToTripUpdates -> navigateToTripUpdates(
                    event.tripId
            )

            is GuestExperienceNavEvents.NavigateToCheckOut -> navigateToCheckOutFragment(
                    event.tripId
            )

            is GuestExperienceNavEvents.NavigateToCreateWishlist -> navigateToCreateWishList(
                    event.propertyCode
            )

            is GuestExperienceNavEvents.NavigateToMobileDining -> navigateToMobileDining(
                    event.url,
                    event.token
            )

            is GuestExperienceNavEvents.NavigateToShuttleTracker -> navigateToShuttleTracker(
                    event.url
            )

            is GuestExperienceNavEvents.NavigateToDialer -> safeNavigateToDialer(event.phoneNumber)

            is GuestExperienceNavEvents.NavigateToChatMessage -> navigateToChatMessage(
                    event.tripId
            )

            is GuestExperienceNavEvents.NavigateToMap -> startMapIntent(event)
            is GuestExperienceNavEvents.NavigateToRequestServices -> navigateToRequestServices(
                    event.tripId
            )

            is GuestExperienceNavEvents.NavigateToShare -> startShareIntent(event)
            is GuestExperienceNavEvents.NavigateToMobileKeyTermsAndConditions -> navigateToMobileKeyTermsAndConditionsDialog()
            is GuestExperienceNavEvents.NavigateToDiningDetails -> navigateToDiningDetails(event)
            is GuestExperienceNavEvents.NavigateToCoBrandWebView -> navigateToCoBrandWebView(
                    event.url
            )

            is GuestExperienceNavEvents.NavigateToReservationDetails -> navigateToReservationDetails(
                    event.tripId
            )

            is GuestExperienceNavEvents.NavigateToLegacyReservationDetails -> navigateToLegacyReservationDetails(
                    event.tripId
            )

            is GuestExperienceNavEvents.NavigateToHotelDining -> navigateToHotelDining(
                    event.propertyCode,
                    event.originPageName
            )

            is GuestExperienceNavEvents.NavigateToFitness -> navigateToFitness(event.tripId)

            is GuestExperienceNavEvents.NavigateToSpa -> navigateToSpa(event.tripId)
            is GuestExperienceNavEvents.NavigateToHotelDetails -> navigateToHotelDetails(
                    event.propertyCode
            )

            is GuestExperienceNavEvents.NavigateToAttractions -> navigateToAttractions(event.tripId)

            is GuestExperienceNavEvents.NavigateToSharePromotion -> navigateToSharePromotion(event)

            is GuestExperienceNavEvents.NavigateToModifyBooking -> navigateToModifyBooking(
                    event.tripId
            )

            is GuestExperienceNavEvents.NavigateToNUARequest -> navigateToNUA(event.tripId)
            is GuestExperienceNavEvents.NavigateToCheckIn -> navigateToCheckIn(
                    event.tripId,
                    event.pageName,
                    event.isRedesignEnabled,
            )

            is GuestExperienceNavEvents.NavigateToRoomUpgrade -> navigateToRoomUpgrade(
                    tripId = event.tripId,
                    propertyCode = event.propertyCode
            )

            is GuestExperienceNavEvents.NavigateToCustomizeYourStay -> navigateToCustomizeYourStay(
                    tripId = event.tripId,
                    propertyCode = event.propertyCode,
                    brandCode = event.brandCode
            )

            is GuestExperienceNavEvents.NavigateToMobileKey -> navigateToMobileKey(
                    confirmationNumber = event.tripId,
                    shouldTriggerUnlock = event.shouldTriggerUnlock
            )

            is GuestExperienceNavEvents.NavigateToSonderPreArrivalBottomSheet -> navigateToSonderPreArrivalBottomSheet(
                    confirmationNumber = event.confirmationNumber
            )
        }
    }

    private fun navigateToSharePromotion(event: GuestExperienceNavEvents.NavigateToSharePromotion) {
        requireContext().startShareIntent(
                text = event.text,
                pageName = event.pageName,
                location = MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU,
                broadcastReceiver = ActionableShareReceiver()
        )
    }

    private fun loadUpgradeOptionsWithViewScope() = viewLifecycleOwner.lifecycleScope.launch {
        viewModel.loadRoomUpgradeOptions()
    }

    private fun handleOnUpdate() = binding.guestExperienceSwipeRefreshLayout.apply {
        isRefreshing = false
        updatePushDownRefreshState()
    }

    /**
     * Displays a toast message with an action button to dismiss.
     *
     * @param message the message.
     * @param isError if this is a error message
     */
    private fun displayToast(message: String, isError: Boolean = false) {
        if (isError) {
            displayErrorMessage(message)
        } else {
            MRTSnackbar.makeMessageWithUserDismiss(requireView(), message).show()
        }
    }

    private fun setupHero() {
        val pixelHeight = DeviceUtils.pxHeightForDevice(
                binding.guestExperienceHero.heroConstraintLayout.context,
                R.dimen.hero_height_thirty_five_percent
        )
        binding.guestExperienceHero.heroConstraintLayout.updateLayoutParams {
            height = pixelHeight
        }
    }

    private fun setupRecyclerView() = with(binding.guestExperienceRecyclerview) {
        itemAnimator = if (args.enableFadeItems) {
            FadeItemAnimator()
        } else {
            null
        }
        lifecycleScope.launch {
            //Delay the addition of the item decoration so the decorator doesn't jump around during initial load
            delay(DECORATOR_DELAY)
            addItemDecoration(GenericSectionDecorator(false))
        }
    }

    private fun setupBottomSheet() {
        val bottomBehavior = BottomSheetBehavior.from(binding.guestExperienceBottomSheetLayout)

        if (currentBottomSheetState != BottomSheetBehavior.STATE_DRAGGING &&
            currentBottomSheetState != BottomSheetBehavior.STATE_SETTLING
        ) {
            bottomBehavior.state = currentBottomSheetState
        } else {
            /**
             * Fix a potential crash which may not occur anymore since we're not running this again
             * if UI is retained. Adding error log here to see if this check is necessary.
             */
            CrashReporter.logWarning(
                    title = "GE Bottom Sheet",
                    message = "Attempted to set bottom sheet state to invalid state"
            )
        }

        binding.guestExperienceCoordinatorLayout.doOnLayout {
            bottomBehavior.setPeekHeight(
                    (binding.guestExperienceCoordinatorLayout.height * PEEK_HEIGHT_PERCENT).toInt(),
                    false
            )
        }

        updateBottomSheetState(bottomBehavior.state)
    }

    private fun getVisiblePositions(recyclerView: RecyclerView) {
        (recyclerView.layoutManager as? LinearLayoutManager)?.let { linearLayoutManager ->
            val firstVisibleItemPosition =
                    linearLayoutManager.findFirstCompletelyVisibleItemPosition()
            val lastVisibleItemPosition =
                    linearLayoutManager.findLastCompletelyVisibleItemPosition()
            if (firstVisibleItemPosition != RecyclerView.NO_POSITION &&
                lastVisibleItemPosition != RecyclerView.NO_POSITION
            ) {
                viewModel.itemsVisible(firstVisibleItemPosition, lastVisibleItemPosition)
            }
        }
    }

    private fun updateBottomSheetState(newState: Int) {
        if (currentBottomSheetState == BottomSheetBehavior.STATE_EXPANDED &&
            newState == BottomSheetBehavior.STATE_DRAGGING
        ) {
            viewModel.setToolbarVisibility(false)
        }
        currentBottomSheetState = newState
        when (newState) {
            BottomSheetBehavior.STATE_EXPANDED -> {
                viewModel.setToolbarVisibility(true)
                animateSlide(1F)
                if (!binding.guestExperienceSwipeRefreshLayout.isRefreshing) {
                    binding.guestExperienceSwipeRefreshLayout.isEnabled = false
                }
            }

            BottomSheetBehavior.STATE_HALF_EXPANDED,
            BottomSheetBehavior.STATE_COLLAPSED -> {
                animateSlide(0F)
                binding.guestExperienceSwipeRefreshLayout.isEnabled = true
            }
        }
    }

    private fun animateSlide(offset: Float) {
        val delayedGuidelineMargin = calculateDelayedMargin(offset)
        val delayedToolbarAlpha = calculateDelayedAlpha(offset)
        val isToolbarVisible = delayedToolbarAlpha > 0
        val guidelineValue = (expandedContentMargin * delayedGuidelineMargin).toInt()
        with(binding) {
            guestExperienceTopGuideline.setGuidelineBegin(guidelineValue)
            guestExperienceToolbarContainer.apply {
                if (isToolbarVisible) {
                    setVisible()
                } else {
                    setInvisible()
                }
                alpha = delayedToolbarAlpha
            }
            guestExperienceToolbarDivider.apply {
                setVisibility(isToolbarVisible)
                alpha = delayedToolbarAlpha
            }
        }
    }

    private fun calculateDelayedMargin(offset: Float): Float = max(
            (offset - MID_OFFSET) / MID_OFFSET,
            0f
    )

    private fun calculateDelayedAlpha(offset: Float): Float = max(
            (offset - SEVENTY_OFFSET) / (1 - SEVENTY_OFFSET),
            0f
    )

    private fun navigateToTripUpdates(tripId: String) = findNavController()
            .navigateSafe(
                    GuestExperienceFragmentDirections
                            .actionGuestExperienceFragmentToTripUpdatesFragment(
                                    tripId = tripId
                            )
            )

    private fun navigateToCheckOutFragment(tripId: String) = findNavController()
            .navigateSafe(
                    GuestExperienceFragmentDirections
                            .actionGuestExperienceFragmentToCheckOutFragment(
                                    tripId = tripId
                            )
            )

    private fun navigateToReservationDetails(tripId: String) = findNavController()
            .navigateSafe(
                    GuestExperienceFragmentDirections
                            .actionGuestExperienceFragmentToReservationDetailsFragment(
                                    tripId = tripId
                            )
            )

    @Deprecated("Cleanup when MRTNewReservationDetailsFeature is removed.")
    private fun navigateToLegacyReservationDetails(tripId: String) = findNavController()
            .navigateSafe(
                    GuestExperienceFragmentDirections
                            .actionGuestExperienceFragmentToLegacyReservationDetailsFragment(
                                    tripId = tripId
                            )
            )

    private fun navigateToWeb(webUrl: String, title: String? = null) = webController
        .openWeb(urlStr = webUrl, fragment = this, title = title.orEmpty())

    @ExperimentalBadgeUtils
    private fun setupToolbar() {
        setupToolbarClickListeners()
        setupToolbarBadging()
        with(binding.guestExperienceToolbarContainer) {
            post {
                expandedContentMargin = (height + y).toInt()
            }
        }
    }

    private fun setupToolbarClickListeners() {
        binding.guestExperienceToolbar.navigationContentDescription = getString(R.string.BACK_ADA)
        binding.guestExperienceToolbar.setNavigationOnClickListener {
            viewModel.onBackPressed()
        }
        binding.guestExperienceToolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.guest_experience_trip_updates_menu_item -> viewModel.onClickTripUpdates()
            }
            true
        }
    }

    @ExperimentalBadgeUtils
    private fun setupToolbarBadging() = with(binding) {
        if (badgeDrawable != null) return@with

        val badge = BadgeDrawable.create(guestExperienceToolbar.context)
                .apply { setVisible(false) }
        guestExperienceToolbar.doOnLayout {
            BadgeUtils.attachBadgeDrawable(
                    badge,
                    guestExperienceToolbar,
                    R.id.guest_experience_trip_updates_menu_item
            )
        }
        badgeDrawable = badge
    }

    private fun updateToolbarAlert(shouldShow: Boolean) {
        badgeDrawable?.setVisible(shouldShow)
    }

    private fun updatePushDownRefreshState() {
        if ((
                    currentBottomSheetState == BottomSheetBehavior.STATE_COLLAPSED ||
                            currentBottomSheetState == BottomSheetBehavior.STATE_HALF_EXPANDED
                    ) &&
            !binding.guestExperienceRecyclerview.canScrollVertically(-1)
        ) {
            binding.guestExperienceSwipeRefreshLayout.isEnabled = true
        } else if (!binding.guestExperienceSwipeRefreshLayout.isRefreshing) {
            binding.guestExperienceSwipeRefreshLayout.isEnabled = false
        }
    }

    private fun navigateToCreateWishList(propertyId: String, isChangeClicked: Boolean = false) =
            findNavController().navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_wishlist_10,
                    resId = R.id.createNewWishListFragment,
                    args = CreateWishListFragmentArgs(
                            propertyId = propertyId,
                            isChangeClicked = isChangeClicked
                    ).toBundle()
            )

    private fun displayWishListConfirmationMessage(wishlistName: String, propertyId: String) {
        MRTSnackbar.makeMessageWithUserDismiss(
                binding.root,
                getString(R.string.SAVED_TO_WISHLIST_CONFIRMATION, wishlistName),
                duration = Snackbar.LENGTH_LONG
        ).setIcon(R.drawable.ic_heart_filled_10)
                .addAction(R.string.WISHLIST_CHANGE, HapticType.HAPTIC_TYPE_ACTION) {
                    navigateToCreateWishList(propertyId = propertyId, isChangeClicked = true)
                }.showHaptic()
    }

    private fun navigateToMobileDining(
            url: String,
            token: String
    ) = findNavController().navigateSafe(
            GuestExperienceFragmentDirections.actionGuestExperienceFragmentToHotelDiningWebFragment(
                    url,
                    token
            )
    )

    private fun navigateToShuttleTracker(webUrl: String) = webController
            .openWeb(webUrl, activity) { url ->
                findNavController().navigateSafe(
                        GuestExperienceFragmentDirections.actionGuestExperienceFragmentToShuttleTrackerWebFragment(
                                url
                        )
                )
            }

    /**
     * Launches an intent to add the trip to the user's calendar.
     */
    private fun addToCalendar(event: GuestExperienceEvents.AddToCalendar) {
        with(event) {
            requireContext().addCalendarEvent(title, description, location, startMillis, endMillis)
        }
    }

    /**
     * Opens the map with property lat, long passed
     * @param event the GuestExperienceNavEvent
     */
    private fun startMapIntent(event: GuestExperienceNavEvents.NavigateToMap) {
        with(event) {
            DeviceUtils.Intents.openMaps(
                    lat = lat,
                    long = long,
                    name = name,
                    address = address,
                    countryCode = countryCode
            )?.let {
                startActivity(it)
            }
        }
    }

    private fun navigateToHotelDining(
            propertyCode: String,
            originPageName: String?
    ) = findNavController().navigateSafeNestedGraph(
            args = HotelDiningFragmentArgs(
                    propertyCode = propertyCode,
                    originPageName = originPageName
            ).toBundle(),
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.hotelDiningFragment
    )

    private fun navigateToDiningDetails(event: GuestExperienceNavEvents.NavigateToDiningDetails) {
        with(event) {
            findNavController().navigateSafeNestedGraph(
                    args = DiningDetailsFragmentArgs(
                            diningId = diningId,
                            propertyCode = propertyCode,
                            originPageName = originPageName
                    ).toBundle(),
                    nestedGraphId = R.id.shared_booking_10,
                    resId = R.id.diningDetailsFragment
            )
        }
    }

    /**
     * Check if url is a deeplink if not navigate to the CoBrandWebFragment
     */
    private fun navigateToCoBrandWebView(url: String) {
        webController.openWeb(urlStr = url, activity = activity, useChromeTab = false) {
            findNavController().navigateSafe(
                    GuestExperienceFragmentDirections.actionGuestExperienceFragmentToCoBrandWebFragment(
                            webUrl = url
                    )
            )
        }
    }

    private fun navigateToTransit(tripId: String) = startActivity(
            MRTNavigationBuilder(R.navigation.home_10, R.id.hotelTransitFragment)
                    .addExtras(
                            bundleOf(HotelTransitFragment.HOTEL_TRANSIT_TRIP_ID to tripId)
                    )
                    .buildIntent(context)
    )

    private fun navigateToChatMessage(confirmationNumber: String) = findNavController()
            .navigateSafe(
                    GuestExperienceFragmentDirections.actionGuestExperienceFragmentToChatMessage(
                            confirmationNumber
                    )
            )

    private fun navigateToRequestServices(tripId: String) = findNavController()
            .navigateSafe(
                    GuestExperienceFragmentDirections.actionGuestExperienceFragmentToServiceRequestsFragment(
                            tripId
                    )
            )

    private fun navigateToCheckIn(id: String, pageName: String, isRedesignEnabled: Boolean) {
        if (isRedesignEnabled) {
            findNavController().navigateSafe(
                    GuestExperienceFragmentDirections.actionGuestExperienceFragmentToCheckInFragment(
                            confirmationNumber = id,
                            originPageName = pageName
                    )
            )
        } else {
            findNavController().navigateSafe(
                    GuestExperienceFragmentDirections.actionGuestExperienceFragmentToLegacyCheckInFragment(
                            tripId = id,
                            originPageName = pageName
                    )
            )
        }
    }

    private fun navigateToSpa(
            tripId: String
    ) = findNavController().navigateSafeNestedGraph(
            args = HotelSpaFragmentArgs(
                    tripId = tripId
            ).toBundle(),
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.hotelSpaFragment
    )

    private fun navigateToFitness(
            tripId: String
    ) = findNavController().navigateSafeNestedGraph(
            args = HotelFitnessFragmentArgs(
                    tripId = tripId
            ).toBundle(),
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.hotelFitnessFragment
    )

    private fun navigateToAttractions(
            tripId: String
    ) = findNavController().navigateSafeNestedGraph(
            args = HotelAttractionsFragmentArgs(
                    tripId = tripId
            ).toBundle(),
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.hotelAttractionsFragment
    )

    private fun navigateToHotelDetails(propertyCode: String) =
            startActivity(
                    MRTNavigationBuilder(
                            R.navigation.home_10,
                            R.id.hotelDetailsFragment
                    ).addExtras(
                            bundleOf(
                                    HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyCode,
                                    HotelDetailsFragment.HOTEL_DETAILS_BOOK_ENABLED to false,
                                    HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to TAG
                            )
                    ).buildIntent(context)
            )

    /**
     * Choose to share the reservation details (message, email, etc. apps)
     * @param event the GuestExperienceNavEvent
     */
    private fun startShareIntent(event: GuestExperienceNavEvents.NavigateToShare) {
        requireContext().startShareIntent(
                text = event.shareReservationData,
                pageName = event.pageName,
                subject = event.emailSubject,
                location = MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU,
                broadcastReceiver = ActionableShareReceiver()
        )
    }

    /**
     * Navigates to the terms and conditions dialog that a user must accept to use MK
     * Attempts to mobile key registration here assuming they accepted the terms and conditions
     */
    private fun navigateToMobileKeyTermsAndConditionsDialog() {
        val navBackStackEntry = findNavController().getBackStackEntry(R.id.guestExperienceFragment)

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val hasAcceptedTermsAndConditions =
                        navBackStackEntry.savedStateHandle.remove<Boolean>(
                                RequestMobileKeyDialogFragment.REQUEST_MOBILE_KEY_STATE
                        )
                if (hasAcceptedTermsAndConditions.getOrDefault(false)) {
                    viewModel.attemptMobileKeyRegistration()
                }
            }
        }

        navBackStackEntry.lifecycle.addObserver(observer)

        val action =
                GuestExperienceFragmentDirections.actionGuestExperienceFragmentToStayDetailsRequestMobileKeyViewModelFragment(
                        args.tripId
                )
        findNavController().navigateSafe(action)
    }

    /**
     * Opens an ActionDialogFragment based off of the given parameters
     */
    private fun navigateToActionDialog(
            @DrawableRes icon: Int? = null,
            @DrawableRes image: Int? = null,
            @StringRes title: Int,
            @StringRes subtitle: Int,
            @StringRes button: Int,
            @StyleRes titleStyle: Int? = null,
            brandCode: String
    ) = ActionDialogFragmentArgs(
            brandCode = brandCode,
            iconRes = icon.getOrDefault(),
            imageRes = image.getOrDefault(),
            titleStyle = titleStyle.getOrDefault(),
            titleRes = title,
            subtitleRes = subtitle,
            buttonRes = button
    ).let {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_components_10,
                resId = R.id.actionDialogFragment,
                args = it.toBundle(),
        )
    }

    private fun navigateToSonderPreArrivalBottomSheet(confirmationNumber: String) =
            findNavController().navigateSafe(
                    GuestExperienceFragmentDirections.actionGuestExperienceFragmentToTripsSonderPreArrivalBottomSheetFragment(
                            confirmationNumber = confirmationNumber
                    )
            )

    /**
     * Shows the ride share bottom sheet UI
     */
    private fun showRideShareBottomSheet(
            latitude: String,
            longitude: String,
            address: String
    ) {
        findNavController().navigateSafe(
                GuestExperienceFragmentDirections.actionGuestExperienceFragmentToReserveRideBottomSheetFragment(
                        latitude = latitude,
                        longitude = longitude,
                        address = address
                )
        )
    }

    /**
     *  Contains logic to handle the action dialog's result for the various required mobile key permission and settings
     */
    private fun observeActionDialogResult() =
            findNavController().getNavigationResult<ActionDialogResult?>(
                    ActionDialogFragment.ACTION_DIALOG_RESULT
            )
                    ?.observe(viewLifecycleOwner) { dialogResult ->
                        dialogResult?.let { result ->
                            // Send dialog results to VM
                            viewModel.handleDialogResultAction(actionDialogResult = result)

                            // Send Mobile key permissions dialog result to vm
                            mkPermissionsViewModel.handleDialogResultAction(
                                    actionDialogResult = result,
                                    analyticsPageName = viewModel.analyticsPageName
                            )

                            findNavController().setNavigationResult(
                                    ActionDialogFragment.ACTION_DIALOG_RESULT,
                                    null
                            )
                        }
                    }

    /**
     *  Contains logic to observe events related to mobile key permissions and settings
     */
    private fun observeMobileKeyPermissionsViewModelResults() =
            // Observe events coming from the mobile key permissions view model
            mkPermissionsViewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
                when (event) {
                    is MobileKeyPermissionsEvent.PermissionError -> displayPermissionError(
                            event.title,
                            event.message,
                            event.positiveText
                    )

                    is MobileKeyPermissionsEvent.ShowActionDialog -> navigateToActionDialog(
                            icon = event.icon,
                            title = event.title,
                            subtitle = event.subtitle,
                            button = event.positiveButton,
                            brandCode = event.brandCode
                    )

                    is MobileKeyPermissionsEvent.RequestMobileKeyPermissions -> permissions.launch(
                            DeviceUtils.mobileKeyPermissions
                    )

                    is MobileKeyPermissionsEvent.NavigateToSecuritySettings -> requireContext().openSecuritySettings()
                }
            }

    /**
     * Displays an error if the user doesn't allow the required MK Permissions
     * and gives them the option to try to allow them again
     */
    private fun displayPermissionError(
            @StringRes title: Int,
            @StringRes message: Int,
            @StringRes positiveText: Int
    ) =
            requireContext().simpleDialog(
                    title = title,
                    body = message,
                    positive = positiveText,
                    negative = R.string.GENERAL_DISMISS_BUTTON
            ) { selection ->
                if (selection == DialogSelection.Positive) {
                    when (positiveText) {
                        R.string.LABEL_ALLOW_OPT_IN -> {
                            permissions.launch(DeviceUtils.mobileKeyPermissions)
                        }

                        else -> {
                            // navigate the user to their app settings to grant permission there.
                            requireContext().openApplicationSettings()
                        }
                    }
                }
            }

    /**
     * Displays Error dialog when mobile key request fails on stay Details page
     * User is provided option to call hotel.
     */
    private fun displayMobileKeyDownloadError(hotelPhone: String) {
        MRTSnackbar.makeAlertWithUserDismiss(
                binding.root,
                R.string.MOBILE_KEY_STAY_DOWNLOAD_ERROR_MOBILE_CI_BODY
        )
                .addAction(R.string.PAST_TRIPS_CALL_HOTEL) {
                    safeNavigateToDialer(phoneNumber = hotelPhone)
                }.show()
    }

    /**
     * Shows confirmation dialog before initiating modify reservation.
     */
    private fun showModifyBookingConfirmationDialog(message: String) = context?.simpleDialog(
            title = getString(R.string.MODIFY_RESERVATION_ALERT_TITLE),
            body = message,
            positive = getString(R.string.RESERVATION_REVIEW_ALERT_CHANGE_ROOM_BUTTON_TITLE),
            negative = getString(R.string.GENERAL_DISMISS_BUTTON)
    ) { dialogSelection ->
        if (DialogSelection.Positive == dialogSelection) {
            viewModel.onConfirmModifyTrip()
        }
    }

    /**
     * Navigates to the booking to modify reservation.
     */
    private fun navigateToModifyBooking(tripId: String) {
        val bundle = bundleOf(BookingDeepLinkBuilder.BOOKING_DEEP_LINK_TRIP_ID to tripId)
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.roomListFragment
                ).addExtras(bundle).buildIntent(context)
        )
    }

    /**
     * Navigates to the mobile key screen
     *
     * @param confirmationNumber: confirmation number on the reservation
     * @param shouldTriggerUnlock: true if we should trigger automatic unlock when we get to the mobile key screen
     */
    private fun navigateToMobileKey(confirmationNumber: String, shouldTriggerUnlock: Boolean) {
        setMobileKeyBottomSheetFragmentListener()
        val args = MobileKeyBottomSheetFragmentArgs(
                tripId = confirmationNumber,
                shouldTriggerUnlock = shouldTriggerUnlock
        ).toBundle()

        findNavController().navigateSafeNestedGraph(
                args = args,
                nestedGraphId = R.id.mobile_key,
                resId = R.id.mobileKeyBottomSheetFragment
        )
    }

    /**
     * This function listens for SharedMobileKeyResult to see if we should reDisplay the MBKeyBottomSheet
     * shouldTriggerUnlock is false here - no requirements to unlock on redisplay of MBkeyBottomSheet.
     */
    private fun setMobileKeyBottomSheetFragmentListener() {
        setFragmentResultListener(
                MobileKeyBottomSheetFragment.MOBILE_KEY_DIALOG_REQUEST
        ) { _, bundle ->
            val tripId = bundle.getString(
                    MobileKeyBottomSheetFragment.MOBILE_KEY_CONFIRMATION_NUMBER
            )
            if (tripId != null) {
                navigateToMobileKey(
                        confirmationNumber = tripId,
                        shouldTriggerUnlock = false
                )
            }
        }
    }

    private fun navigateToNUA(confirmationNumber: String) {
        val bundle = bundleOf(
                NUARequestFlowFragment.NUA_REQUEST_TRIP_ID to confirmationNumber,
                NUARequestFlowFragment.NUA_REQUEST_IS_EDIT to false,
                NUARequestFlowFragment.NUA_REQUEST_TO_TRIP_UPDATE_ON_SUCCESS to true
        )
        findNavController().navigateSafeNestedGraph(
                args = bundle,
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.nuaRequestFlowFragment
        )
    }

    private fun navigateToRoomUpgrade(tripId: String, propertyCode: String) {
        val action =
                GuestExperienceFragmentDirections.actionGuestExperienceFragmentToRoomUpgradeFragment(
                        tripId = tripId,
                        propertyCode = propertyCode
                )
        findNavController().navigateSafe(action)
    }

    private fun navigateToCustomizeYourStay(
            tripId: String,
            propertyCode: String,
            brandCode: String
    ) {
        val action =
                GuestExperienceFragmentDirections.actionGuestExperienceFragmentToCustomizeYourStayFragment(
                        tripId = tripId,
                        propertyCode = propertyCode,
                        brandCode = brandCode
                )
        findNavController().navigateSafe(action)
    }

    private fun CoachMessage.toCoachMark() = coachMark {
        anchorView(anchorId)
        activity(activity)
        title(title)
        body(body)
        actionButton(button)
        includeOverlay(false)
        actionListener { true }
        dismissListener {}
    }

}
