package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentRegisteredNotInProgressPromotion10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredNotInProgressPromotionEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredNotInProgressPromotionViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RegisteredNotInProgressPromotionFragment : MarriottBaseViewDataBindingFragment<LoyaltyFragmentRegisteredNotInProgressPromotion10Binding, RegisteredNotInProgressPromotionViewModel>() {

    override val viewModel: RegisteredNotInProgressPromotionViewModel by viewModels()

    private val args: RegisteredNotInProgressPromotionFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.getPromotions(args.promotionId)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                RegisteredNotInProgressPromotionEvents.OnBackClicked -> navigateBack()
                is RegisteredNotInProgressPromotionEvents.OnSharePromotions -> openPromotionsSharingActions(
                        it.promotionTitle,
                        it.promotionId,
                        it.promotionImageUrl,
                        it.isBypassInterruptEnabled,
                        it.analyticsPageName
                )
            }
        }

        /**
         * Checking whether Registered Not In Progress Promotion Details screen redirection calling coming Deeplink or not
         * based on
         * @isComingFromDeeplink value toast message will show
         */
        if (args.isComingFromDeeplink) {
            showRegisteredPromotionMessage()
        }

    }

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    override fun bindingInflater(): Inflater<LoyaltyFragmentRegisteredNotInProgressPromotion10Binding> = LoyaltyFragmentRegisteredNotInProgressPromotion10Binding::inflate

    /**
     * This function will show the toast message if Registered Not In Progress Promotion Details redirection
     * happen from Deeplink
     */
    private fun showRegisteredPromotionMessage() {
        MRTSnackbar.makeMessageWithUserDismiss(binding.root, R.string.PROMOTIONS_ALREADY_REGISTERED).show()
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
                binding.root.context,
                promotionTitle,
                promotionId,
                promotionImageUrl,
                isBypassInterruptEnabled,
                analyticsPageName = analyticsPageName
        )
    }

}
