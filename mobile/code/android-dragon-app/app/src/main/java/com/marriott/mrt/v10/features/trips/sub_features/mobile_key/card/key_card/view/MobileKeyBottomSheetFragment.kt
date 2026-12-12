package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view

import android.nfc.NfcAdapter
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.BindingAdapter
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.marriott.components.generic_adapter.GenericSectionDecorator
import com.marriott.components.view_extensions.setGone
import com.marriott.components.view_extensions.setInvisible
import com.marriott.components.view_extensions.setMarginTop
import com.marriott.components.view_extensions.setVisible
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.openApplicationSettings
import com.marriott.mrt.core.extensions.openBluetoothSettings
import com.marriott.mrt.core.extensions.openSecuritySettings
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentMobileKey10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter.MobileKeyCardItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.blur
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.createAnimation
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.fadeInView
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.fadeInViews
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.fadeOutView
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.setViewVisible
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.setViewsInvisible
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.unblur
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view_model.MobileKeyBottomSheetViewModel
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view_model.MobileKeyEvents
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.permissions.MobileKeyPermissionsEvent
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.permissions.MobileKeyPermissionsViewModel
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import com.marriott.mrt.v10.ui.common.views.MListToggleView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MobileKeyBottomSheetFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<NomadFragmentMobileKey10Binding, MobileKeyBottomSheetViewModel>() {

    companion object {
        const val MOBILE_KEY_DIALOG_REQUEST = "mobileKeyRequest"
        const val MOBILE_KEY_CONFIRMATION_NUMBER = "tripId"
        private const val CONTENT_BLUR_AMOUNT = 50f // 6dp? - possibly with the overlay included
        private const val UNLOCKING_ANIMATION_DURATION: Long = 500
        private const val CONTENT_OVERLAY_BG_ALPHA = 0.9f
        private const val DELAY_250L = 250L
        private const val SHOW_UNLOCKED_SUCCESS_STATE_DELAY = 1500L
        private const val MOBILE_KEY_ROOM_NUMBER_ITEM_POSITION = 0
        private const val MOBILE_KEY_CARD_ITEM_POSITION = 1
    }

    override val viewModel: MobileKeyBottomSheetViewModel by viewModels()

    private val mkPermissionsViewModel: MobileKeyPermissionsViewModel by viewModels()

    private val args: MobileKeyBottomSheetFragmentArgs by navArgs()
    private var accessibilityMainView: View? = null
    private var accessibilityOverlayView: View? = null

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
                mkPermissionsViewModel.permissionsReceived(
                        permissions
                ) { viewModel.onMobileKeyPermissionsGranted() }
            }

    override fun bindingInflater(): Inflater<NomadFragmentMobileKey10Binding> =
            NomadFragmentMobileKey10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initMobileKey(
                confirmationNumber = args.tripId,
                sharedKeyToken = args.sharedKeyToken,
                shouldTriggerUnlock = args.shouldTriggerUnlock,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        postponeEnterTransition()
        observeActionDialogResult()
        observeMKPermissionsEvents()
        observeViewModelEvents()
        binding.anchorView.addItemDecoration(GenericSectionDecorator(false))
        binding.anchorView.post {
            startPostponedEnterTransition()
        }
        handleMainContentOnClickWithOverlay()
        accessibilityOverlayView = binding.unlockingOverlay.overlayWrapper
        accessibilityMainView = binding.mobileKeyFragmentMainContent
    }

    /**
     * Blocks the user from interacting with the main mobile key content on the bottom sheet
     * when the unlock overlay is visible
     */
    private fun handleMainContentOnClickWithOverlay() {
        binding.anchorView.addOnItemTouchListener(object : RecyclerView.OnItemTouchListener {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                return viewModel.viewState.value?.isUnlockOverlayVisible == true
            }

            override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {
                // unused
            }

            override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
                // unused
            }
        })
    }

    private fun observeViewModelEvents() {
        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                is MobileKeyEvents.NavigateToRoomDirections -> navigateToRoomDirections(
                        event.confirmationNumber
                )

                is MobileKeyEvents.NavigateToSharedMobileKeys -> navigateToSharedKeysFragment(
                        event.confirmationNumber
                )

                is MobileKeyEvents.DisplayErrorMessage -> MRTSnackbar.makeAlertWithUserDismiss(
                        requireView(),
                        event.error
                ).show()

                is MobileKeyEvents.PermissionError -> displayPermissionError(
                        event.title,
                        event.message,
                        event.positiveText
                )

                is MobileKeyEvents.ShowActionDialog -> navigateToActionDialog(
                        event.icon,
                        event.title,
                        event.subtitle,
                        event.button,
                        event.brandCode
                )

                is MobileKeyEvents.ShowMobileKeyAccessPrompts -> mkPermissionsViewModel.initiateMobileKeyAccessPrompts(
                        event.brandCode.getOrDefault(),
                        event.analyticsPageName,
                        false
                )

                is MobileKeyEvents.NavigateToPhoneCall -> startPhoneCallIntent(
                        phoneNumber = event.phoneNumber
                )

                is MobileKeyEvents.StartTryAgainAnimation -> displayTryAgainScenario(
                        event.shouldCallFrontDesk
                )

                is MobileKeyEvents.StartSuccessAnimation -> startUnlockDoorSuccessTransition(
                        event.shouldDismissBottomSheet
                )

                MobileKeyEvents.NavigateBack -> navigateUp()
                MobileKeyEvents.NavigateToMobileKeyTutorial -> navigateToMobileKeyTutorial()
                MobileKeyEvents.NavigateToWhereMobileKeyWorks -> navigateToWhereMobileKeyWorks()
                MobileKeyEvents.NavigateToBluetoothSettings -> context?.openBluetoothSettings()
                MobileKeyEvents.NavigateBackFromUnlockFlow -> navigateBackFromUnlockFlow()
                MobileKeyEvents.StartUnlockingAnimation -> startTapToUnlockTransition()
                MobileKeyEvents.RetryUnlockTransition -> retryUnlockDoorTransition()
                else -> {}
            }
        }
    }

    private fun observeMKPermissionsEvents() {
        mkPermissionsViewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                is MobileKeyPermissionsEvent.PermissionError -> displayPermissionError(
                        event.title,
                        event.message,
                        event.positiveText
                )

                is MobileKeyPermissionsEvent.ShowActionDialog -> navigateToActionDialog(
                        event.icon,
                        event.title,
                        event.subtitle,
                        event.positiveButton,
                        event.brandCode
                )

                is MobileKeyPermissionsEvent.RequestMobileKeyPermissions -> permissions.launch(
                        DeviceUtils.mobileKeyPermissions
                )

                is MobileKeyPermissionsEvent.NavigateToSecuritySettings -> context?.openSecuritySettings()
                else -> {}
            }
        }
    }

    private fun displayPermissionError(
            @StringRes title: Int,
            @StringRes message: Int,
            @StringRes positiveText: Int
    ) =
            context?.simpleDialog(
                    title = title,
                    body = message,
                    positive = positiveText,
                    negative = R.string.GENERAL_DISMISS_BUTTON
            ) { selection ->
                if (selection == DialogSelection.Positive) {
                    if (positiveText == R.string.LABEL_ALLOW_OPT_IN) {
                        permissions.launch(DeviceUtils.mobileKeyPermissions)
                    } else {
                        // navigate the user to their app settings to grant permission there.
                        context?.openApplicationSettings()
                    }
                }
            }

    private fun observeActionDialogResult() =
            findNavController().getNavigationResult<ActionDialogResult?>(
                    ActionDialogFragment.ACTION_DIALOG_RESULT
            )
                    ?.observe(viewLifecycleOwner) { dialogResult ->
                        dialogResult?.let { result ->
                            val handled = mkPermissionsViewModel.handleAction(
                                    titleRes = result.titleRes,
                                    isPositivePress = result.positivePressed,
                                    pageName = MobileKeyBottomSheetViewModel.CARD_VIEW_PAGE_NAME
                            )
                            if (!handled) {
                                viewModel.handleAction(
                                        titleRes = result.titleRes,
                                        isPositivePressed = result.positivePressed
                                )
                            }
                            findNavController().setNavigationResult(
                                    ActionDialogFragment.ACTION_DIALOG_RESULT,
                                null
                            )
                        }
                    }

    private fun navigateToWhereMobileKeyWorks() =
            findNavController().navigateSafe(
                    MobileKeyBottomSheetFragmentDirections.actionMobileKeyBottomSheetFragmentToWhereMobileKeyWorksDialogFragment(
                            tripId = args.tripId,
                            sharedKeyToken = args.sharedKeyToken
                    )
            )

    private fun navigateToRoomDirections(confirmationNumber: String) =
            findNavController().navigateSafe(
                    MobileKeyBottomSheetFragmentDirections.actionMobileKeyBottomSheetFragmentToRoomDirectionsFragment(
                            tripId = confirmationNumber,
                            sharedKeyToken = args.sharedKeyToken
                    )
            )

    /**
     * Navigates to Shared Mobile Keys page and makes sure we navigate back
     */
    private fun navigateToSharedKeysFragment(confirmationNumber: String) {
        findNavController().navigateSafe(
                MobileKeyBottomSheetFragmentDirections.actionMobileKeyBottomSheetFragmentToSharedMobileKeysFragment(
                        tripId = confirmationNumber,
                        isFromMKBottomSheet = true
                )
        )
    }

    private fun navigateToMobileKeyTutorial() =
            findNavController().navigateSafe(
                    MobileKeyBottomSheetFragmentDirections.actionMobileKeyBottomSheetFragmentToMobileKeyTutorialFragment()
            )

    private fun navigateToActionDialog(
            @DrawableRes icon: Int,
            @StringRes title: Int,
            @StringRes subtitle: Int,
            @StringRes button: Int,
            brandCode: String
    ) {
        ActionDialogFragmentArgs(
                brandCode = brandCode,
                iconRes = icon,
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
    }

    /**
     * This function will start a phone call activity to the number provided
     */
    private fun startPhoneCallIntent(phoneNumber: String) = safeNavigateToDialer(phoneNumber)

    /**
     * Begins the transition to the unlock door success UI.
     *
     * This is the starting point after guest taps to unlock their door.
     */
    private fun startTapToUnlockTransition() {
        // Configure NFC for unlock door
        setNFCtoReaderMode()

        viewLifecycleOwner.lifecycleScope.launch {
            // Prepare the UI before unlock door starts
            prepareLayoutForUnlockDoor()

            // Begin the transition to unlock door UI
            awaitAll(
                    async { beginBackgroundBlurEffect(shouldBlur = true) },
                    async { beginKeyCardScanning() },
                    async { hideShareMobileKeyButtons() }
            )
            // Animate radial waves while scanning for physical lock
            binding.unlockingOverlay.radialWaveLayout.start()
        }
        lifecycleScope.launch {
            accessibilityMainView?.importantForAccessibility =
                    View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            accessibilityOverlayView?.importantForAccessibility =
                    View.IMPORTANT_FOR_ACCESSIBILITY_YES
        }
    }

    /**
     * Begins the transition to the unlock door success UI.
     *
     * @param shouldDismissBottomSheet: true if we should dismiss the bottom sheet after an unlock
     */
    private fun startUnlockDoorSuccessTransition(shouldDismissBottomSheet: Boolean) {
        viewModel.setIsUnlocking(true)
        viewLifecycleOwner.lifecycleScope.launch {
            // Stop radial wave animation
            binding.unlockingOverlay.radialWaveLayout.stop()
            // When the door has been unlocked successfully, hide cancel button.
            binding.unlockingOverlay.overlayCancelButton.setGone()

            // Begin the transition to unlock door success UI
            binding.unlockingOverlay.overlayKeyCard.beginSuccessAnimationPartOne {
                // Callback when unlock success animation is complete
                lifecycleScope.launch {
                    // Automatically exit after a delay
                    delay(SHOW_UNLOCKED_SUCCESS_STATE_DELAY)
                    finishAfterUnlockDoorSuccess(
                            shouldDismissBottomSheet = shouldDismissBottomSheet
                    )
                }
            }
        }
    }

    //region Unlock Error Scenario
    /**
     * Begins the transition to the unlock door retry UI.
     */
    private fun displayTryAgainScenario(shouldCallFrontDesk: Boolean) {
        val overlayCard = binding.unlockingOverlay.overlayKeyCard
        if (overlayCard.isCardAnimationRunning().not()) {
            return
        }

        lifecycleScope.launch {
            binding.unlockingOverlay.radialWaveLayout.stop()
            overlayCard.stopAllAnimations()

            awaitAll(
                    async {
                        // Stop card animation and change to try again flow
                        overlayCard.doUnlockRetryAnimation(
                                UNLOCKING_ANIMATION_DURATION
                        )
                    },
                    async {
                        if (shouldCallFrontDesk) {
                            // Display Call front desk and tutorial buttons
                            showCallFrontDeskScenario()
                        }
                    },
                    async {
                        // Perform error animation Jiggle
                        overlayCard.unlockErrorJiggleAnimation()
                    }
            )
            // Make sure tryAgainListenerIsLive
            if (!overlayCard.hasOnClickListeners()) {
                overlayCard.setOnClickListener(
                        onClickTryAgain()
                )
            }
            binding.unlockingOverlay.overlayKeyCard.unlockErrorStopJiggleAnimation()
        }
    }

    /**
     * Click listener to trigger a retry unlockDoor
     */
    private fun onClickTryAgain() = View.OnClickListener {
        if (!binding.unlockingOverlay.overlayKeyCard.isCardAnimationRunning()) {
            viewModel.viewState.value?.mobileKeyUnlockNestedViewModel?.retryUnlockDoor()
        }
    }

    /**
     * Display call the front desk in retry views
     */
    private suspend fun showCallFrontDeskScenario() {
        listOf(
                binding.unlockingOverlay.overlayMobileKeyTutorialButton,
                binding.unlockingOverlay.overlayCallFrontDeskButton
        ).fadeInViews(duration = UNLOCKING_ANIMATION_DURATION)
    }

    /**
     * Remove call the front desk views
     */
    private fun hideCallFrontDeskScenario() {
        binding.unlockingOverlay.overlayMobileKeyTutorialButton.visibility = View.GONE
        binding.unlockingOverlay.overlayCallFrontDeskButton.visibility = View.GONE
    }

    /**
     * Retry to unlock door after intial failure.
     */
    private fun retryUnlockDoorTransition() {
        val retryAnimationDuration = 0L
        hideCallFrontDeskScenario()
        viewLifecycleOwner.lifecycleScope.launch {
            beginKeyCardScanning(retryAnimationDuration)
        }
        binding.unlockingOverlay.radialWaveLayout.start()
    }
    //endregion Unlock Error Scenario

    /**
     * Handles any animations or UI changes as we navigate back to the mobile key bottom sheet fragment
     * We dismiss the bottom sheet if we automatically unlocked the door successfully
     *
     * @param shouldDismissBottomSheet: true if we should dismiss the bottom sheet after navigating back from unlock flow
     */
    private fun navigateBackFromUnlockFlow(shouldDismissBottomSheet: Boolean = false) {
        if (shouldDismissBottomSheet) {
            navigateUp()
        } else {
            //ensure call front desk info is hidden.
            hideCallFrontDeskScenario()

            // Stop radial wave animation if running
            binding.unlockingOverlay.radialWaveLayout.stop()

            lifecycleScope.launch {
                // Stop any animations running inside key card
                binding.unlockingOverlay.overlayKeyCard.stopAllAnimations()
                // Begin the transition back to main mobile key RV layout
                awaitAll(
                        async {
                            beginBackgroundBlurEffect(shouldBlur = false)
                        },
                        async {
                            binding.unlockingOverlay.overlayKeyCard.fadeOutView(
                                    UNLOCKING_ANIMATION_DURATION
                            )
                        },
                        async {
                            showKeyCardView()
                        },
                        async {
                            fadeInRoomNumberToggle()
                        },
                        async {
                            if (!viewModel.viewState.value?.keyShareButtonText.isNullOrEmpty()) {
                                showShareMobileKeyButton()
                            }
                        }
                )
                accessibilityMainView?.importantForAccessibility =
                        View.IMPORTANT_FOR_ACCESSIBILITY_YES
                accessibilityOverlayView?.importantForAccessibility =
                        View.IMPORTANT_FOR_ACCESSIBILITY_NO
                // Finish by hiding unlock door layout
                hideUnlockOverlay()

            }

            viewModel.setIsUnlocking(false)
        }
    }

    /**
     * Prepares the fragment layout before starting unlock door transition.
     */
    private fun prepareLayoutForUnlockDoor() {
        showUnlockOverlay()
        hideKeyCardView()
        hideRoomNumberToggle()
        alignRoomNumberViewWithOverlay()
    }

    private fun alignRoomNumberViewWithOverlay() {
        val roomNumberContainerView = binding.anchorView.findViewHolderForAdapterPosition(
                MOBILE_KEY_ROOM_NUMBER_ITEM_POSITION
        )
                ?.itemView?.findViewById<ConstraintLayout>(R.id.room_number_constraint_layout)

        roomNumberContainerView?.let {
            // set unlocking overlay margin based on room number generic item position
            setUnlockingLayoutMargin(roomNumberContainerView)
        }
    }

    /**
     * Aligns the unlocking layout content to the MK fragment RV to support the unlocking animation.
     * This is needed so the unlocking layout is correctly aligned regardless of current scroll position.
     *
     * @param anchorView the view who's Y position should be used to set overlay top margin.
     */
    private fun setUnlockingLayoutMargin(anchorView: ConstraintLayout) {
        // Get the x, y coordinates of the anchor view
        val viewCoordinates = IntArray(2).also {
            anchorView.getLocationOnScreen(it)
        }
        // The view coordinates will include any window insets, such as, systems bars
        // so we need to subject the status bar height from the final margin we apply.
        val statusBarHeight = ViewCompat.getRootWindowInsets(binding.fragmentLayoutRoot)
                ?.getInsets(WindowInsetsCompat.Type.systemBars())?.top ?: 0
        val marginTop = viewCoordinates[1] - statusBarHeight
        // Apply top margin to unlocking overlay layout so it aligns with the room number
        // toggle and key card content displayed by the fragment's RV.
        binding.unlockingOverlay.roomNumberConstraintLayout.setMarginTop(marginTop)
    }

    /**
     * Reveals the unlocking overlay and makes it clickable
     */
    private fun showUnlockOverlay() {
        viewModel.setUnlockOverlayOnState(isUnlockOverlayVisible = true)
        binding.unlockingOverlay.overlayBg.isClickable = true
        binding.unlockingOverlay.overlayWrapper.setViewVisible()
    }

    /**
     * Hides the unlocking overlay and makes it unclickable
     */
    private fun hideUnlockOverlay() {
        viewModel.setUnlockOverlayOnState(isUnlockOverlayVisible = false)
        binding.unlockingOverlay.overlayBg.isClickable = false
        binding.unlockingOverlay.overlayWrapper.setInvisible()
        // Success flow hides OverlayCancel. Redisplay OverlayCancel when success complete.
        binding.unlockingOverlay.overlayCancelButton.setVisible()
    }

    /**
     * Hides our RecyclerView's Mobile Key Card UI by setting it to invisible
     * Necessary so the views under do not bleed through to the overlay UI
     */
    private fun hideKeyCardView() {
        val keyCardView =
                binding.anchorView.findViewHolderForAdapterPosition(MOBILE_KEY_CARD_ITEM_POSITION)
                        ?.itemView?.findViewById<MaterialCardView>(R.id.mobile_key_card)
        val keyCardBackground =
                binding.anchorView.findViewHolderForAdapterPosition(MOBILE_KEY_CARD_ITEM_POSITION)
                        ?.itemView?.findViewById<MaterialCardView>(
                                R.id.mobile_key_card_background_view
                        )
        listOfNotNull(
                keyCardView,
                keyCardBackground,
        ).setViewsInvisible()
        (
                viewModel.viewState.value?.mobileKeyItemList?.getOrNull(
                        MOBILE_KEY_CARD_ITEM_POSITION
                )
                        as? MobileKeyCardItem
                )?.setVisibility(false)
    }

    /**
     * Shows our RecyclerView's Mobile Key Card UI by fading it in
     */
    private suspend fun showKeyCardView() {
        val keyCardView =
                binding.anchorView.findViewHolderForAdapterPosition(MOBILE_KEY_CARD_ITEM_POSITION)
                        ?.itemView?.findViewById<MaterialCardView>(R.id.mobile_key_card)
        val keyCardBackground =
                binding.anchorView.findViewHolderForAdapterPosition(MOBILE_KEY_CARD_ITEM_POSITION)
                        ?.itemView?.findViewById<MaterialCardView>(
                                R.id.mobile_key_card_background_view
                        )
        listOfNotNull(
                keyCardView,
                keyCardBackground,
        ).fadeInViews(UNLOCKING_ANIMATION_DURATION)
        (
                viewModel.viewState.value?.mobileKeyItemList?.getOrNull(
                        MOBILE_KEY_CARD_ITEM_POSITION
                )
                        as? MobileKeyCardItem
                )?.setVisibility(true)
    }

    /**
     * Hides our RecyclerView's room number toggle UI by setting it invisible
     */
    private fun hideRoomNumberToggle() {
        val roomNumberContainerView = binding.anchorView.findViewHolderForAdapterPosition(
                MOBILE_KEY_ROOM_NUMBER_ITEM_POSITION
        )
                ?.itemView?.findViewById<ConstraintLayout>(R.id.room_number_constraint_layout)

        val roomNumberToggleView = roomNumberContainerView?.findViewById<MListToggleView>(
                R.id.room_number_toggle_view
        )
        roomNumberToggleView?.setInvisible()
    }

    /**
     * Fades in our RecyclerView's room number toggle UI with a delay
     */
    private suspend fun fadeInRoomNumberToggle() {
        val roomNumberContainerView = binding.anchorView.findViewHolderForAdapterPosition(
                MOBILE_KEY_ROOM_NUMBER_ITEM_POSITION
        )
                ?.itemView?.findViewById<ConstraintLayout>(R.id.room_number_constraint_layout)

        val roomNumberToggleView = roomNumberContainerView?.findViewById<MListToggleView>(
                R.id.room_number_toggle_view
        )
        delay(DELAY_250L)
        roomNumberToggleView?.fadeInView(DELAY_250L)
    }

    /**
     * Shows the share your key button by fading it in
     */
    private suspend fun showShareMobileKeyButton() {
        binding.sharedMobileKeyButton.fadeInView(UNLOCKING_ANIMATION_DURATION)
        binding.sharedMobileKeyButtonContainer.fadeInView(UNLOCKING_ANIMATION_DURATION)
    }

    /**
     * Hides the share your key button by fading it out
     */
    private suspend fun hideShareMobileKeyButtons() {
        binding.sharedMobileKeyButtonContainer.fadeOutView(UNLOCKING_ANIMATION_DURATION)
        binding.sharedMobileKeyButton.fadeOutView(UNLOCKING_ANIMATION_DURATION)
    }

    /**
     * Blur or un-blur the main mobile key recycler view layout over duration [UNLOCKING_ANIMATION_DURATION].
     *
     * @param shouldBlur true to blur, false to un-blur
     */
    private suspend fun beginBackgroundBlurEffect(shouldBlur: Boolean) {
        if (shouldBlur) {
            if (DeviceUtils.Versions.isSOrAbove()) {
                binding.mobileKeyFragmentMainContent.blur(
                        CONTENT_BLUR_AMOUNT,
                        UNLOCKING_ANIMATION_DURATION,
                )
            } else {
                binding.unlockingOverlay.overlayBg.makeViewNonTransparent(
                        duration = UNLOCKING_ANIMATION_DURATION,
                        finalAlpha = CONTENT_OVERLAY_BG_ALPHA,
                )
            }
        } else {
            if (DeviceUtils.Versions.isSOrAbove()) {
                binding.mobileKeyFragmentMainContent.unblur(
                        CONTENT_BLUR_AMOUNT,
                        UNLOCKING_ANIMATION_DURATION
                )
            } else {
                binding.unlockingOverlay.overlayBg.makeViewTransparent(
                        duration = UNLOCKING_ANIMATION_DURATION,
                        startingAlpha = CONTENT_OVERLAY_BG_ALPHA,
                )
            }
        }
    }

    /**
     * Starts animation that transitions the key card content into scanning UI state.
     *
     * @param duration: time it takes to animate unlock card into view
     */
    private suspend fun beginKeyCardScanning(duration: Long = UNLOCKING_ANIMATION_DURATION) {
        binding.unlockingOverlay.overlayKeyCard.doUnlockStartedAnimation(
                duration = duration
        )
    }

    private suspend fun View.makeViewNonTransparent(
            duration: Long,
            finalAlpha: Float,
    ) = createAnimation(
            duration = duration,
            onStart = {
                this.visibility = View.VISIBLE
                this.alpha = 0f
            }
    ) { progress ->
        this.alpha = progress * finalAlpha
    }

    private suspend fun View.makeViewTransparent(
            duration: Long,
            startingAlpha: Float,
    ) = createAnimation(
            duration = duration,
            onStart = {
                this.alpha = startingAlpha
            },
            onEnd = {
                this.alpha = 0f
                this.visibility = View.INVISIBLE
            }
    ) { progress ->
        this.alpha = (1f - progress) * startingAlpha
    }

    /**
     * Finishes the unlock door after a success by transitioning back to main mobile key UI.
     *
     * @param shouldDismissBottomSheet: true if we should dismiss the bottom sheet after transitioning back to main mobile key UI
     */
    private fun finishAfterUnlockDoorSuccess(shouldDismissBottomSheet: Boolean) {
        binding.unlockingOverlay.overlayKeyCard.resetSuccessAnimationView()
        navigateBackFromUnlockFlow(shouldDismissBottomSheet = shouldDismissBottomSheet)
    }

    /**
     * An Android device's NFC is On by default. The default mode interferes with the Bluetooth unlocking
     * process for Onity locks. While NFC cannot be disabled programmatically, the NFC Adapter is set to
     * a read mode that will not disrupt the Onity lock's bluetooth unlocking process.
     *
     * TODO: Consider moving to lock framework.
     */
    private fun setNFCtoReaderMode() = NfcAdapter.getDefaultAdapter(context)?.apply {
        enableReaderMode(
                activity,
                null,
                NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK,
                null
        )
    }
}

@BindingAdapter(value = ["textHidden", "roomNumber"])
fun MListToggleView.setBindToParent(
        isTextHidden: Boolean?,
        roomNumber: String?,
) {
    this.setHeaderTwoText(roomNumber)

    if (isTextHidden != null) {
        this.setIsTextHidden(isTextHidden)
    }
}
