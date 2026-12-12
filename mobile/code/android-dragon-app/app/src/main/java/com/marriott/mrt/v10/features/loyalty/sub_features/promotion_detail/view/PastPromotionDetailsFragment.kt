package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentPromotionDetailPast10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.PastPromotionDetailEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.PastPromotionDetailViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment which contains the UI for Past Promotion screen
 */
@AndroidEntryPoint
class PastPromotionDetailsFragment :
        MarriottBaseViewDataBindingFragment<LoyaltyFragmentPromotionDetailPast10Binding, PastPromotionDetailViewModel>() {

    override val viewModel: PastPromotionDetailViewModel by viewModels()

    private val args: PastPromotionDetailsFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.getPromotions(args.promotionId)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is PastPromotionDetailEvents.OnBackClicked -> navigateBack()
                is PastPromotionDetailEvents.OnSharePromotions -> openPromotionsSharingActions(
                        it.promotionTitle,
                        it.promotionId,
                        it.promotionImageUrl,
                        it.isBypassInterruptEnabled,
                        it.analyticsPageName
                )
            }
        }
    }

    override fun bindingInflater(): Inflater<LoyaltyFragmentPromotionDetailPast10Binding> =
            LoyaltyFragmentPromotionDetailPast10Binding::inflate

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
                binding.root.context,
                promotionTitle,
                promotionId,
                promotionImageUrl,
                isBypassInterruptEnabled,
                analyticsPageName = analyticsPageName
        )
    }
}
