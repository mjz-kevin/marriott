package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredPromotionDetailEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredPromotionDetailViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment which contains the UI for Registered Promotion screen
 */
@AndroidEntryPoint
class RegisteredPromotionDetailsFragment :
    MarriottBaseComposeFragment<RegisteredPromotionDetailViewModel>() {

    override val viewModel: RegisteredPromotionDetailViewModel by viewModels()

    private val args: RegisteredPromotionDetailsFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        RegisteredPromotionDetailsView(viewModel = viewModel)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.getPromotions(args.promotionId, args.isRegisteredButtonClicked)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                RegisteredPromotionDetailEvents.OnBackClicked -> navigateBack()
                RegisteredPromotionDetailEvents.OnRegisterSuccess -> showSuccessMessage()
                is RegisteredPromotionDetailEvents.OnRegisterFailed -> showFailureMessage(it.message)
                is RegisteredPromotionDetailEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        it.isVisible
                )

                is RegisteredPromotionDetailEvents.OnSharePromotions -> openPromotionsSharingActions(
                        it.promotionTitle,
                        it.promotionId,
                        it.promotionImageUrl,
                        it.isBypassInterruptEnabled,
                        it.analyticsPageName
                )
            }
        }

        /**
         * Checking whether Registered Promotion Details screen redirection calling coming Deeplink or not
         * based on
         * @isComingFromDeeplink value toast message will show
         */
        if (args.isComingFromDeeplink) {
            showRegisteredPromotionMessage()
        }
    }

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    private fun showSuccessMessage() {
        showMessageSnackbarWithUserDismiss(getString(R.string.PROMOTIONS_REGISTRATION_SUCCESSFUL))
    }

    /**
     * This function will show the toast message if Registered Promotion Details redirection
     * happen from Deeplink
     */
    private fun showRegisteredPromotionMessage() {
        showMessageSnackbarWithUserDismiss(getString(R.string.PROMOTIONS_ALREADY_REGISTERED))
    }

    private fun showFailureMessage(errorMessage: String?) {
        errorMessage?.let {
            showAlertSnackbarWithUserDismiss(it)
        }
    }

    /**
     * Open PromotionsSharing Actions
     * @param promotionTitle
     * @param promotionId
     */
    private fun openPromotionsSharingActions(
            promotionTitle: String,
            promotionId: String,
            promotionImageUrl: String?,
            isBypassInterruptEnabled: Boolean,
            analyticsPageName: String
    ) {
        ActionableSharingUtils.onSharePromotions(
                requireContext(),
                promotionTitle,
                promotionId,
                promotionImageUrl,
                isBypassInterruptEnabled,
                analyticsPageName
        )
    }
}
