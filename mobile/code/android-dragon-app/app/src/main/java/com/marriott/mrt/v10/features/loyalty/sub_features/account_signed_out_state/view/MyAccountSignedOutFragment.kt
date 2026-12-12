package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.view.WindowCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.toLevelDescription
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view.AccountHubBenefitsFragmentArgs
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.QuickAccessItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MyAccountSignedOutFragment : MarriottBaseViewModelComposableFragmentV2<MyAccountSignedOutViewModel>() {

    override val viewModel: MyAccountSignedOutViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    private var doAfterSignedIn: (() -> Unit)? = null

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun bottomNavigationDisplayBehaviour() = BottomNavigationDisplayBehaviour.SHOW

    @Composable
    override fun Content() {
        MyAccountSignedOutUi.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner) { viewEvent ->
            when (viewEvent) {
                MyAccountSignedOutEvents.NavigateToSignIn -> navigateToSignIn()
                MyAccountSignedOutEvents.NavigateToCreateAccount -> navigateToCreateAccount()
                is MyAccountSignedOutEvents.NavigateToBenefitDetail -> navigateToBenefitDetail(viewEvent.levelType)
                is MyAccountSignedOutEvents.SwitchAppearanceLightStatusBars ->
                    changeAppearanceLightStatusBars(viewEvent.isAppearanceLightStatusBars)

                is MyAccountSignedOutEvents.OnQuickAccessItemClicked ->
                    onQuickAccessItemClicked(viewEvent.type)

                MyAccountSignedOutEvents.UserNotSignedIn -> doAfterSignedIn = null
                MyAccountSignedOutEvents.UserSignedIn -> {
                    doAfterSignedIn?.invoke() ?: navigateToAccountHubFragment()
                }

                is MyAccountSignedOutEvents.NavigateToWeb -> navigateToWeb(viewEvent.url, viewEvent.title)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        doAfterSignedIn = null
    }

    private fun navigateToSignIn(isDirectlyFromButton: Boolean = true) {
        if (isDirectlyFromButton) doAfterSignedIn = null

        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.sign_in,
            resId = R.id.signInDialogFragment,
        )
    }

    private fun navigateToCreateAccount() {
        doAfterSignedIn = null

        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.sign_in,
            resId = R.id.joinDialogFragment,
        )
    }

    private fun navigateToBenefitDetail(levelType: RewardLevelTypes.RewardsLevels) {
        findNavController().navigateSafe(
            resId = R.id.benefitsFragment,
            args = AccountHubBenefitsFragmentArgs(
                benefitsLevel = levelType.toLevelDescription,
            ).toBundle()
        )
    }

    private fun changeAppearanceLightStatusBars(appearanceLightStatusBars: Boolean) {
        activity?.window?.run {
            WindowCompat.getInsetsController(this, decorView).isAppearanceLightStatusBars = appearanceLightStatusBars
        }
    }

    private fun onQuickAccessItemClicked(type: QuickAccessItem.Type) {
        when (type) {
            QuickAccessItem.Type.ACCOUNT_ACTIVITY -> navigateToAccountActivityFragment()
            QuickAccessItem.Type.MY_REWARDS -> navigateToRewardsHubFragment()
            QuickAccessItem.Type.MY_TRIPS -> navigateToTripsFragment()
            QuickAccessItem.Type.WISHLIST -> navigateToWishListFragment()
            QuickAccessItem.Type.CUSTOMER_SUPPORT -> navigateToDialer()
        }
    }

    private fun doAfterSignedIn(doAfterSignedIn: () -> Unit) {
        this.doAfterSignedIn = doAfterSignedIn

        navigateToSignIn(isDirectlyFromButton = false)
    }

    fun navigateToAccountActivityFragment() {
        doAfterSignedIn {
            findNavController().navigateSafe(
                directions = MyAccountSignedOutFragmentDirections.actionMyAccountSignedOutFragmentToAccountActivityFragment(),
            )
        }
    }

    private fun navigateToRewardsHubFragment() {
        doAfterSignedIn {
            findNavController().navigateSafe(
                directions = MyAccountSignedOutFragmentDirections.actionMyAccountSignedOutFragmentToRewardsHubFragment(),
            )
        }
    }

    private fun navigateToTripsFragment() {
        startActivity(
            MRTNavigationBuilder(
                deepLinkGraphId = R.navigation.trips_10,
                deepLinkDestinationId = R.id.tripsFragment,
            ).buildIntent(requireContext())
        )
    }

    private fun navigateToWishListFragment() {
        doAfterSignedIn {
            findNavController().navigateSafe(
                directions = MyAccountSignedOutFragmentDirections.actionMyAccountSignedOutFragmentToWishlistFragment(),
            )
        }
    }

    private fun navigateToDialer() {
        viewModel.getSupportPhoneNumber {
            safeNavigateToDialer(phoneNumber = it)
        }
    }

    private fun navigateToAccountHubFragment() {
        findNavController().navigateSafe(
            directions = MyAccountSignedOutFragmentDirections.actionMyAccountSignedOutFragmentToAccountHubFragment(),
        )
    }

    private fun navigateToWeb(url: String, title: String? = null) {
        webController.openWeb(urlStr = url, fragment = this, title = title.orEmpty())
    }
}
