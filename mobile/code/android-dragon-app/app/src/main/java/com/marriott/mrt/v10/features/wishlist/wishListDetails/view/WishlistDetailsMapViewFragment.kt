package com.marriott.mrt.v10.features.wishlist.wishListDetails.view

import android.content.Context
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.drawable.toBitmap
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.components.view_extensions.setVisible
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentWishlistDetailsMapView10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListDetailsItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListDetailsEvent
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListDetailsEvent.NavigateBack
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListDetailsViewModel
import com.marriott.mrt.v10.ui.common.map_view.MapMarker
import com.marriott.mrt.v10.ui.common.map_view.MapMarkerBitmapGenerator
import com.marriott.mrt.v10.ui.common.map_view.MapView
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class WishlistDetailsMapViewFragment : MarriottBaseViewDataBindingFragment<LoyaltyFragmentWishlistDetailsMapView10Binding, WishListDetailsViewModel>() {

    companion object {
        private const val SCREEN_TRANSITION_DURATION = 500L
        private val TAG: String by lazy {
            WishListDetailsFragment::class.simpleName ?: "WishListDetailsFragment"
        }
    }

    private val args: WishlistDetailsMapViewFragmentArgs by navArgs()
    private var isMapReady: Boolean = false
    private var shouldSetSelectedIconAgain = true
    private var mapView: MapView? = null
    override fun bindingInflater(): Inflater<LoyaltyFragmentWishlistDetailsMapView10Binding> = LoyaltyFragmentWishlistDetailsMapView10Binding::inflate

    override val viewModel: WishListDetailsViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.wishlistSignedOutFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setData(args.wishListId)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        findNavController().getNavigationResult<Pair<List<String>, String>>(
                WishListResultFiltersFragment.WISHLIST_FILTER_RESULT
        )?.observe(this.viewLifecycleOwner) {
            binding.wishlistDetailsMapContainer.resetSelectedMarker()
            viewModel.resetMapView(it.first, it.second)
        }
        binding.wishlistDetailsMapViewToolbar.setNavigationOnClickListener {
            navigateBack()
        }
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                NavigateBack -> navigateBack()
                WishListDetailsEvent.UndoSelectedMarker -> resetMapMarker()
                WishListDetailsEvent.NavigateToFilterFragment -> navigateToFilterScreen()
                is WishListDetailsEvent.NavigateToHotelDetail -> navigateToHotelDetail(it.propertyCode)
                else -> {
                }
            }
        }
        lifecycleScope.launch {
            delay(SCREEN_TRANSITION_DURATION)
            buildMap()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.cleanUpWork()
    }

    private fun navigateToHotelDetail(propertyCode: String) {
        shouldSetSelectedIconAgain = true
        val bundle = bundleOf(
                HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyCode,
                HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to TAG
        )
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.hotelDetailsFragment
                ).addExtras(bundle).buildIntent(context)
        )
    }

    private fun resetMapMarker() {
        if (isMapReady) binding.wishlistDetailsMapContainer.resetSelectedMarker()
    }

    private fun buildMap() {
        mapView = binding.wishlistDetailsMapContainer
        mapView?.let { mapView ->
        mapView.setVisible()

        mapView.mapReadyCallback {
            var isCameraCentered = false
            isMapReady = true

            viewModel.viewState.observe(viewLifecycleOwner) {
                if (isCameraCentered.not()) {
                    isCameraCentered = true
                    //Move camera to first coordinates and zoom and animate camera
                    mapView.moveCameraCenter(
                            lat = it.firstLat,
                            long = it.firstLong,
                            zoom = mapView.defaultZoomLevel(),
                            animate = true
                    )
                }
                val currentList = it.wishListDetailsItems.filterIsInstance<WishListDetailsItem>()

                //When current list is empty or null just return and also clear the map
                if (currentList.isEmpty()) {
                    mapView.resetSelectedMarker()
                    mapView.clearMap()
                    return@observe
                }
                val markers = currentList.getMarkers()
                val displayedMarkers = mapView.getDisplayedMarkerItems()
                val displayedMarkerIds = displayedMarkers.map { marker -> marker.id }
                val toBeDisplayMarkerIds = markers.map { marker -> marker.id }

                if (displayedMarkerIds.firstOrNull() != toBeDisplayMarkerIds.firstOrNull() ||
                        markers.isNotEmpty() && displayedMarkerIds.size != toBeDisplayMarkerIds.size
                ) {
                    lifecycleScope.launch {
                        delay(SCREEN_TRANSITION_DURATION) //This delay required for screen transition
                        mapView.addMarkers(markers = markers.toTypedArray(), clearPreviousMarkers = false)
                    }
                }
                // Because of reload of mapview when we navigate between Map and Hotel Detail Pin's drawing again this
                // causes previously selected icon lost, to over come this below if written.
                if (viewModel.previouslySelectedMarkerId != null && shouldSetSelectedIconAgain) {
                    shouldSetSelectedIconAgain = false
                    mapView.selectMarker(
                            markers = markers.toTypedArray(),
                            markerId = viewModel.previouslySelectedMarkerId!!
                    )
                }

                cameraMoveCallback(mapView, markers)

                mapView.markerClickCallback { selectedMarkerId ->
                    viewModel.displayMarkerTile(selectedMarkerId)
                }

                mapView.mapClickCallback { _, _ ->
                    resetMapMarker()
                    viewModel.hideMarkerTile()
                }

                focusAllMarkers(markers)
            }
        }
    }
    }

    private fun cameraMoveCallback(mapView: MapView, markers: List<MapMarker>) {
        mapView.mapCameraMoveCallback { moveReason ->
            if (moveReason == 1) {
                // Check the current state of UI if wishListDetailsItems is empty consider
                // that Map View don't have Pin we can ignore camera move callback
                if (viewModel.viewState.value?.wishListDetailsItems?.isEmpty() == true) {
                    return@mapCameraMoveCallback
                }

                mapView.resetSelectedMarker()
                viewModel.hideMarkerTile()
                if (markers.isNotEmpty()) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        delay(
                                SCREEN_TRANSITION_DURATION
                        ) // in an effort to prevent some potential UI junk give the scroll animation some time before adding the pins
                        mapView.addMarkers(markers = markers.toTypedArray(), clearPreviousMarkers = false)
                    }
                }
            }
        }
    }

    private fun List<WishListDetailsItem>.getMarkers(): List<MapMarker> {
        val defaultMarker = AppCompatResources.getDrawable(
                requireContext(),
                R.drawable.ic_map_marker_default_10
        )?.toBitmap()
        val selectorMarker = AppCompatResources.getDrawable(
                requireContext(),
                R.drawable.ic_map_marker_selected_10
        )?.toBitmap()

        return mapNotNull { item ->
            item.markerInfo?.let { markerInfo ->
                val latlng = MapView.getMaskedCoordinates(markerInfo.latitude, markerInfo.longitude, markerInfo.country)
                MapMarker(
                        id = markerInfo.id,
                        title = null,
                        latitude = latlng.latitude,
                        longitude = latlng.longitude,
                        contentDescription = null,
                        countryCode = markerInfo.country,
                        bitmapGenerator = object : MapMarkerBitmapGenerator {
                            override fun generate(context: Context, markerItem: MapMarker, zoom: Float): Bitmap? {
                                return if (markerItem.isSelected) {
                                    selectorMarker
                                } else {
                                    defaultMarker
                                }
                            }
                        }
                )
            }
        }
    }

    private fun navigateToFilterScreen() {
        shouldSetSelectedIconAgain = false
        findNavController().navigateSafe(
                WishlistDetailsMapViewFragmentDirections.actionWishlistDetailsMapViewFragmentToWishlistResultsFiltersFragment(
                        wishListId = args.wishListId
                )
        )
        //Dismiss Property info tile and unselect Pin
        viewModel.hideMarkerTile()
        mapView?.resetSelectedMarker()
    }

    // Focus all the markers within the view
    private fun focusAllMarkers(markers: List<MapMarker>) {
        binding.wishlistDetailsMapContainer.focusAllMarkers(
                markers = markers.toTypedArray()
        )
    }
}
