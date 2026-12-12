package com.marriott.mrt.v10.features.booking.sub_features.dining_details.view

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.ViewTreeObserver
import androidx.core.os.bundleOf
import androidx.core.view.doOnLayout
import androidx.fragment.app.viewModels
import androidx.lifecycle.distinctUntilChanged
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.map
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.PagerSnapHelper
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.marriott.components.view_extensions.setVisibility
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentDiningDetails10Binding
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.util.DeviceUtils.dp
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.booking.common.CarouselIndicatorHelper
import com.marriott.mrt.v10.features.booking.sub_features.dining_details.view_model.DiningDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.dining_details.view_model.DiningDetailsViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.base.view.BaseWebViewFragment
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DiningDetailsFragment :
        MarriottBaseViewDataBindingFragment<FragmentDiningDetails10Binding, DiningDetailsViewModel>() {

    override val viewModel: DiningDetailsViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    private val TAG: String by lazy { DiningDetailsFragment::class.simpleName ?: "DiningDetailsFragment" }

    companion object {
        private const val BOTTOM_SHEET_RESTING_RATIO = 0.68f
        private const val BOTTOM_SHEET_INVERTED_RATIO = 1 - BOTTOM_SHEET_RESTING_RATIO
        private const val HALF_SCREEN_RATIO = 0.5f
        private const val TOOL_BAR_OFFSET = 45
        private const val ROUNDED_EDGE_OFFSET = 55
    }

    private val args: DiningDetailsFragmentArgs by navArgs()
    private var shouldCalculateRvContent = true
    private var shouldSkipCollapse = false
    private var rvGlobalLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null
    private var restingHeight: Float? = null

    override fun bindingInflater(): Inflater<FragmentDiningDetails10Binding> {
        return FragmentDiningDetails10Binding::inflate
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initializeDiningDetails(args.originPageName)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupGalleryRecyclerView()

        viewModel.viewState
                .map { it.showOnPropertyRestaurantShare }
                .distinctUntilChanged().observe(viewLifecycleOwner) { isVisible ->
                    binding.diningDetailsToolbar.menu.findItem(R.id.action_share).isVisible = isVisible
                }

        viewModel.getPropertyAmenityInformation(
                propertyId = args.propertyCode,
                diningId = args.diningId
        )
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                DiningDetailsEvents.NavigateBack -> navigateBack()
                DiningDetailsEvents.DisplayErrorMessage -> displayErrorMessage {
                    viewModel.getPropertyAmenityInformation(
                            args.propertyCode,
                            args.diningId
                    )
                }

                is DiningDetailsEvents.NavigateToDialer -> safeNavigateToDialer(event.phoneNumber)
                is DiningDetailsEvents.NavigateToWebView -> startWebView(event.url)
                is DiningDetailsEvents.ShareDiningDetails -> requireContext().startShareIntent(
                        subject = event.title,
                        text = event.content,
                        pageName = event.pageName,
                        location = LONG_PRESS_MENU,
                        broadcastReceiver = ActionableShareReceiver()
                )
            }
        }

        setupBottomSheet()
        setupToolbar()
    }

    override fun onStop() {
        binding.diningDetailsContentRv.viewTreeObserver.removeOnGlobalLayoutListener(rvGlobalLayoutListener)
        rvGlobalLayoutListener = null
        super.onStop()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupBottomSheet() {
        val bottomBehavior = BottomSheetBehavior.from(binding.diningDetailsBottomSheetLayout)
        var peekHeight: Int? = null

        // if the bottom sheet is collapsed when the user lets go, skip the collapse and set the bottom sheet back to half expanded
        binding.diningDetailsContentRv.setOnTouchListener { v, event ->
            v?.performClick()
            if (event.action == MotionEvent.ACTION_UP && bottomBehavior.state == BottomSheetBehavior.STATE_COLLAPSED) {
                shouldSkipCollapse = true
                bottomBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
                true
            } else {
                false
            }
        }

        rvGlobalLayoutListener = ViewTreeObserver.OnGlobalLayoutListener {
            if (viewModel.viewState.value?.detailTiles?.isNotEmpty() == true && shouldCalculateRvContent && peekHeight != null) {
                bottomBehavior.isFitToContents = false
                bottomBehavior.halfExpandedRatio = BOTTOM_SHEET_RESTING_RATIO
            }
        }

        bottomBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
        binding.diningDetailsCoordinatorLayout.doOnLayout {
            // resting height is where the bottom sheet should always snap back to, peek height is lowest it can be dragged down
            restingHeight = binding.diningDetailsCoordinatorLayout.height * BOTTOM_SHEET_INVERTED_RATIO
            peekHeight = (binding.diningDetailsCoordinatorLayout.height * HALF_SCREEN_RATIO).toInt()
            bottomBehavior.setPeekHeight(peekHeight.getOrDefault(), false)

            val galleryLayoutParams = binding.diningDetailsPhotoGalleryLayout.layoutParams
            galleryLayoutParams.height = (
                binding.diningDetailsCoordinatorLayout.height * BOTTOM_SHEET_INVERTED_RATIO
                + ROUNDED_EDGE_OFFSET
            ).toInt()
            binding.diningDetailsPhotoGalleryLayout.layoutParams = galleryLayoutParams
        }
        bottomBehavior.expandedOffset = TOOL_BAR_OFFSET.dp()
        bottomBehavior.skipCollapsed = true

        bottomBehavior.addBottomSheetCallback(bottomSheetCallback())

        binding.diningDetailsContentRv.viewTreeObserver.addOnGlobalLayoutListener(rvGlobalLayoutListener)
    }

    private fun bottomSheetCallback() = object : BottomSheetBehavior.BottomSheetCallback() {
        // set the height of the image gallery to adjust based on the y position of the bottom sheet
        override fun onSlide(bottomSheet: View, slideOffset: Float) {
            val bottomBehavior = BottomSheetBehavior.from(binding.diningDetailsBottomSheetLayout)
            val galleryLP = binding.diningDetailsPhotoGalleryLayout.layoutParams
            galleryLP.height = if (bottomBehavior.state == BottomSheetBehavior.STATE_COLLAPSED) {
                (binding.diningDetailsCoordinatorLayout.height * HALF_SCREEN_RATIO).toInt()
            } else {
                bottomSheet.y.toInt() + ROUNDED_EDGE_OFFSET
            }
            binding.diningDetailsPhotoGalleryLayout.layoutParams = galleryLP
        }

        override fun onStateChanged(bottomSheet: View, newState: Int) {
            val bottomBehavior = BottomSheetBehavior.from(binding.diningDetailsBottomSheetLayout)
            binding.diningDetailsToolbar.setVisibility(newState == BottomSheetBehavior.STATE_EXPANDED)
            if (shouldCalculateRvContent) {
                try {
                    binding.diningDetailsContentRv.viewTreeObserver.removeOnGlobalLayoutListener(
                            rvGlobalLayoutListener
                    )
                } catch (e: Exception) {
                    TLogger.e(TAG, e.message)
                }
                shouldCalculateRvContent = false
            }
            // each time the state changes to settling (+ sheet is below its resting height) or
            // collapsed (when skip collapse is true), set the bottom sheet back to its resting position at half expanded
            if (newState == BottomSheetBehavior.STATE_SETTLING && (bottomSheet.y > restingHeight.getOrDefault())) {
                bottomBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
            } else if (newState == BottomSheetBehavior.STATE_COLLAPSED && shouldSkipCollapse) {
                bottomBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
                shouldSkipCollapse = false
            }
        }
    }

    private fun setupToolbar() {
        binding.diningDetailsToolbar.navigationContentDescription = getString(R.string.BACK_ADA)
        binding.diningDetailsToolbar.setNavigationOnClickListener {
            navigateBack()
        }

        binding.diningDetailsToolbar.menu.findItem(R.id.action_share).setOnMenuItemClickListener {
            viewModel.onShareClicked()
            true
        }
    }

    private fun setupGalleryRecyclerView() {
        binding.diningDetailsGalleryRecyclerView.onFlingListener = null
        PagerSnapHelper().attachToRecyclerView(binding.diningDetailsGalleryRecyclerView)

        val carouselIndicatorHelper = CarouselIndicatorHelper(
                indicatorLayout = binding.carouselIndicator,
                recyclerView = binding.diningDetailsGalleryRecyclerView,
                carouselCount = viewModel.viewState.value?.galleryTiles?.size.getOrDefault(
                        CarouselIndicatorHelper.DEFAULT_INDICATOR_COUNT
                )
        ) { indicatorHelper ->
            viewModel.viewState.value?.galleryTiles?.let {
                indicatorHelper.updateIndicatorCount(it.size)
            }
        }

        viewModel.viewState.distinctUntilChanged().observe(viewLifecycleOwner) {
            carouselIndicatorHelper.updateIndicatorCount(it.galleryTiles.size)
        }

        binding.diningDetailsGalleryRecyclerView.addOnScrollListener(carouselIndicatorHelper)
    }

    private fun startWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    R.id.webViewFragment,
                    bundleOf(BaseWebViewFragment.KEY_ARG_WEBVIEW_URL to it)
            )
            true
        }
    }
}
