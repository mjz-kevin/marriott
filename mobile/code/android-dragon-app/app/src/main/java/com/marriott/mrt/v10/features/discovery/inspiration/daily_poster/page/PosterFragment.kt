package com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page

import android.os.Bundle
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.bonvoy_components.utils.HapticType
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PosterFragment : MarriottBaseComposeFragment<PosterViewModel>() {

    override val viewModel: PosterViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        DailyPosterPage(Modifier.fillMaxSize())
    }

    override fun statusBarIconDisplayColor(): StatusIconColors {
        return StatusIconColors.LIGHT
    }

    override fun extendsIntoNavigationBarArea() = true

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                PosterEvent.NavigateBackEvent -> navigateBack()
                is PosterEvent.NavigateToWeb -> navigateToWeb(event.url, event.title)
                is PosterEvent.DisplayErrorMessage -> displayErrorMessage(
                        errorMessage = event.message,
                        dismissButtonTextResId = R.string.GENERAL_IGNORE_BUTTON
                )

                is PosterEvent.DisplayConfirmationMessage -> displaySaveConfirmationSnackBar( event.defaultWishList,
                                                                                              event.propertyId)
                is PosterEvent.NavigateToCreateWishList -> navigateToCreateWishList(
                        event.propertyId,
                        event.wishlistMode
                )
                PosterEvent.NavigateToWishListPrompt -> navigateToWishListPrompt()
            }
        }
        viewModel.setPosterCheckedStatusForToday()
    }

    private fun navigateToWeb(url: String, title: String? = null) {
        webController.openWeb(urlStr = url, fragment = this, title = title.orEmpty())
    }

    private fun displaySaveConfirmationSnackBar(
            wishlistName: String,
            propertyId: String
    ) {
        showMessageSnackbarWithUserDismiss(
                getString(R.string.SAVED_TO_WISHLIST_CONFIRMATION, wishlistName),
                icon = R.drawable.ic_heart_filled_wishlist_10,
                additionalAction = SnackbarAction(
                        getString(R.string.WISHLIST_CHANGE),
                        action = {
                            navigateToCreateWishList(
                                    propertyId = propertyId,
                                    wishListMode = WishListMode.VIEW,
                                    isChangeClicked = true
                            )
                        },
                        hapticType = HapticType.HAPTIC_TYPE_ACTION
                )
        )
    }

    private fun navigateToCreateWishList(
            propertyId: String,
            wishListMode: WishListMode,
            isChangeClicked: Boolean = false
    ) = findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_wishlist_10,
            resId = R.id.createNewWishListFragment,
            args = CreateWishListFragmentArgs(
                    propertyId = propertyId,
                    wishlistMode = wishListMode,
                    isChangeClicked = isChangeClicked
            ).toBundle()
    )

    private fun navigateToWishListPrompt() = findNavController()
            .navigateSafeNestedGraph(
                    nestedGraphId = R.id.sign_in,
                    resId = R.id.wishListPromptFragment,
            )

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED
}

