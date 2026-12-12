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
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.NewPromotionDetailEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.NewPromotionDetailViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment which contains the UI for New Promotion screen
 */
@AndroidEntryPoint
class NewPromotionDetailsFragment :
        MarriottBaseComposeFragment<NewPromotionDetailViewModel>() {

    override val viewModel: NewPromotionDetailViewModel by viewModels()

    private val args: NewPromotionDetailsFragmentArgs by navArgs()

    companion object {
        const val NEW_PROMOTION_DETAILS_PROMOTION_ID = "promotionId"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.getPromotions(args.promotionId, args.registerNewPromotion)
    }

    @Composable
    override fun Content() {
        NewPromotionDetailsView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                NewPromotionDetailEvents.OnBackClicked -> navigateBack()
                NewPromotionDetailEvents.OnRegisterSuccess -> showSuccessMessage()
                is NewPromotionDetailEvents.OnRegisterFailed -> showFailureMessage(it.message)
                is NewPromotionDetailEvents.OnSharePromotions -> openPromotionsSharingActions(
                        it.promotionTitle,
                        it.promotionId,
                        it.promotionImageUrl,
                        it.isBypassInterruptEnabled,
                        it.analyticsPageName
                )
            }
        }
    }

    private fun showSuccessMessage() {
        showMessageSnackbarWithUserDismiss(getString(R.string.PROMOTIONS_REGISTRATION_SUCCESSFUL))
    }

    private fun showFailureMessage(errorMessage: String?) {
        errorMessage?.let { showAlertSnackbarWithUserDismiss(it) }
    }

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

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
                analyticsPageName = analyticsPageName
        )
    }
}
