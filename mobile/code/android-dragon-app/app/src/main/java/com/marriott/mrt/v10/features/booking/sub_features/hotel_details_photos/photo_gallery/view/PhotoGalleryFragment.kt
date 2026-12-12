package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.PhotoFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model.PhotoGalleryInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model.PhotoGalleryViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PhotoGalleryFragment : MarriottBaseComposeFragment<PhotoGalleryViewModel>() {
    companion object {
        val TAG: String by lazy { PhotoGalleryFragment::class.java.simpleName }
        private const val DEEPLINK_TO_POSITION_COMPLETE = "DEEPLINK_TO_POSITION_COMPLETE"
    }

    override val viewModel: PhotoGalleryViewModel by viewModels()

    private val args: PhotoGalleryFragmentArgs by navArgs()
    private var deeplinkToPositionComplete: Boolean = false

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        PhotoGalleryView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        args.mediaType?.let {
            viewModel.selectCategory(it)
        }

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                PhotoGalleryInfoEvents.DisplayErrorMessage -> displayErrorMessage { viewModel.getPropertyPhotos() }
                is PhotoGalleryInfoEvents.NavigateBackEvent -> navigateBack()
                is PhotoGalleryInfoEvents.NavigateToPhotoFragment -> navigateToPhoto(it.mediaType, it.imageUrl)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(DEEPLINK_TO_POSITION_COMPLETE, deeplinkToPositionComplete)
    }

    // TODO add shared element transition if such ticket created
    private fun navigateToPhoto(mediaType: String, imageUrl: String) {
        val args = PhotoFragmentArgs(image = imageUrl, mediaType = mediaType)
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.photoFragment,
                args = args.toBundle()
        )
    }
}
