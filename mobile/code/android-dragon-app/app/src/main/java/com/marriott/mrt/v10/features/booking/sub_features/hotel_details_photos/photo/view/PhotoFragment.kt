package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model.PhotoInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model.PhotoViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PhotoFragment : MarriottBaseViewModelComposableFragmentV2<PhotoViewModel>() {

    override val viewModel: PhotoViewModel by viewModels()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun statusBarIconDisplayColor() = StatusIconColors.LIGHT

    private val args: PhotoFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.showImages(
            mediaType = args.mediaType,
            roomType = args.roomType,
            image = args.image,
            propertyCode = args.propertyCode,
            propertyName = args.propertyName,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(viewLifecycleOwner) { event ->
            when (event) {
                PhotoInfoEvents.NavigateBackEvent -> navigateBack()
                PhotoInfoEvents.DisplayErrorMessage -> displayErrorMessage {
                    viewModel.showImages(
                        mediaType = args.mediaType,
                        roomType = args.roomType,
                        image = args.image,
                        propertyCode = args.propertyCode,
                        propertyName = args.propertyName,
                    )
                }
            }
        }
    }

    @Composable
    override fun Content() {
        BuildUiPhotoScreen(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }
}
