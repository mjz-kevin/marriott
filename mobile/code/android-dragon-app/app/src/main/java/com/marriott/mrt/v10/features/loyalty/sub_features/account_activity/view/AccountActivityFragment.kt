package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model.AccountActivityViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model.AccountActivityViewModelEvent
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AccountActivityFragment :
        MarriottBaseComposeFragment<AccountActivityViewModel>() {
    @Composable
    override fun Content() {
        AccountActivityView(viewModel)
    }

    override val viewModel: AccountActivityViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is AccountActivityViewModelEvent.OnNavigateBack -> navigateBack()
                is AccountActivityViewModelEvent.OnShowDetailsClicked -> navigateToAccountDetails(it.item)
                is AccountActivityViewModelEvent.OnStayAgainClicked -> navigateToHotelDetail(it.propertyId)
                is AccountActivityViewModelEvent.OnMissingStayRequestClicked -> openDestinationUrlInWebView(it.url)
                is AccountActivityViewModelEvent.OnShowCancelledStayDetailsClicked -> navigateToCancelledStayDetails(
                        it.item
                )

                is AccountActivityViewModelEvent.ChangeStatusBarIconColors -> {
                    if (isDarkModeEnabled()) {
                        setStatusBarIconColor(StatusIconColors.LIGHT)
                    } else {
                        setStatusBarIconColor(StatusIconColors.DARK)
                    }
                }

                is AccountActivityViewModelEvent.OnShareClicked -> navigateToShareFragment()
                AccountActivityViewModelEvent.NavigateToMissingStayOrBillFragment -> {
                    navigateToMissingStayOrBillFragment()
                }
            }
        }
    }

    private fun navigateToShareFragment() {
        findNavController().navigateSafe(
                AccountActivityFragmentDirections.actionAccountActivityFragmentToActionableSharingFragment()
        )

    }

    private fun navigateToMissingStayOrBillFragment() {
        findNavController().navigateSafe(
                AccountActivityFragmentDirections.actionAccountActivityFragmentToAccountActivityMissingStayBillFragment()
        )
    }

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    private fun navigateToHotelDetail(propertyId: String) {
        val bundle = bundleOf(HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyId)
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.hotelDetailsFragment
                ).addExtras(bundle).buildIntent(context)
        )
    }

    private fun navigateToAccountDetails(item: AccountActivityItem) {
        findNavController().navigateSafe(
                AccountActivityFragmentDirections.actionAccountActivityFragmentToAccountDetailsFragment(
                    accountActivityItem = item
                )
        )
    }

    private fun openDestinationUrlInWebView(destinationUrl: String) {
        webController.openWeb(destinationUrl, activity) { url ->
            val action = AccountActivityFragmentDirections.actionAccountActivityFragmentToWebViewFragment(
                url
            )
            findNavController().navigateSafe(directions = action)
        }
    }

    private fun navigateToCancelledStayDetails(item: AccountActivityItem) {
        findNavController().navigateSafe(
                AccountActivityFragmentDirections.actionAccountActivityDetailsFragmentToAccountActivityCancelledRewardsFragment(
                        accountActivityItem = item
                )
        )
    }

}
