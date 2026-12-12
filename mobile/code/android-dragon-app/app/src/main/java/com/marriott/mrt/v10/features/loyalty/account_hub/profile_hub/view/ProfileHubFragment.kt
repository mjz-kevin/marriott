package com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.common.debug.DebugActivity
import com.marriott.mrt.v10.features.common.message_dialog.MessageDialogResult
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericMessageDialogFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.common.AccountHubUtils.copyToClipboard
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.ProfileHubEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.ProfileHubViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMenu
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view.JoinVerifyCodeDialogFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view.EditPersonalInformationFragment
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ProfileHubFragment :
    MarriottBaseComposeFragment<ProfileHubViewModel>() {

    companion object {
        private const val ANIMATION_STATE_HOLDER_KEY = "animationStateHolderKey"
        const val PROFILE_ANIMATION_KEY = "profileAnimationKey"
    }

    private var isAnimationCompleted = false

    override val viewModel: ProfileHubViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        ProfileHubView(viewModel = viewModel)
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    override fun bottomNavigationDisplayBehaviour() = BottomNavigationDisplayBehaviour.SHOW

    override fun statusBarIconDisplayColor(): StatusIconColors {
        return StatusIconColors.LIGHT
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeMessageDialogResult()

        viewModel.observeMFAEvent()
        isAnimationCompleted =
                savedInstanceState?.getBoolean(ANIMATION_STATE_HOLDER_KEY, isAnimationCompleted)
                        ?: isAnimationCompleted
        viewModel.viewState.value?.shouldAnimate = isAnimationCompleted.not()

        setNavigationResultListener()
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is ProfileHubEvent.ProfileMenuNavigation -> handleProfileMenuNavigation(
                        it.profileHubMenu
                )

                is ProfileHubEvent.EnterAnimationCompleted -> {
                    isAnimationCompleted = true
                    viewModel.viewState.value?.shouldAnimate = isAnimationCompleted.not()
                }
                is ProfileHubEvent.NavigateToWalletScreen -> navigateToWalletScreen()
                is ProfileHubEvent.NavigateToLifetimeStatusScreen -> navigateToLifetimeStatusScreen()
                is ProfileHubEvent.NavigateToAddPaymentCardScreen -> navigateToEditPaymentInfoScreen()
                is ProfileHubEvent.NavigateToPersonalInformation -> navigateToPersonalInfoScreen()
                is ProfileHubEvent.NavigateToMemberSupport -> navigateToMemberSupport()
                is ProfileHubEvent.NavigateToDebugMenu -> startActivity(
                        Intent(context, DebugActivity::class.java)
                )

                is ProfileHubEvent.NavigateBack -> {
                    findNavController().setNavigationResult(PROFILE_ANIMATION_KEY, true)
                    navigateBack()
                }

                is ProfileHubEvent.ShowSuccessEvent -> it.successMessage?.let { _ ->
                    showMessageSnackbarWithUserDismiss(it.successMessage, SnackbarDuration.Short)
                }

                is ProfileHubEvent.NavigateToVerifyPhonePage -> showPhoneVerifyDialog(
                        it.phone, it.message
                )

                is ProfileHubEvent.NavigateToWebPage -> openLinkInWebView(it.url)
                is ProfileHubEvent.CopyMemberNumberToClipboard -> copyMemberNumberToClipboard(it.text)
                is ProfileHubEvent.NavigateToMessageDialogFragment -> navigateToMessageDialogFragment(it)
            }
        }
        viewModel.viewState.value?.isDarkMode = isDarkModeEnabled()
    }

    private fun copyMemberNumberToClipboard(text: String) {
        copyToClipboard(activity, text)
        showMessageSnackbarWithUserDismiss(
                getString(R.string.PROFILE_HUB_COPY_SUCCESSFULLY_MESSAGE_TEXT)
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(ANIMATION_STATE_HOLDER_KEY, isAnimationCompleted)
    }

    /***
     * show phone verify dialog
     */
    private fun showPhoneVerifyDialog(phone: String, message: String) {
        showMessageSnackbarWithUserDismiss(
                message,
                additionalAction = SnackbarAction(
                    text = getString(R.string.SETTINGS_VERIFY_MOBILE_PHONE),
                    action = { navigateToVerifyPhonePage(phone) })
        )
    }

    /**
     *  navigate to verify phone number page
     */
    private fun navigateToVerifyPhonePage(
            phone: String
    ) {
        findNavController().navigateSafeNestedGraph(
                R.id.sign_in,
                R.id.joinVerifyCodeDialogFragment,
                args = JoinVerifyCodeDialogFragmentArgs(
                        phone = phone,
                        transactionId = "",
                        registerMobilePhone = true
                ).toBundle()
        )
    }

    private fun setNavigationResultListener() {
        findNavController().getNavigationResult<Boolean>(
                EditPersonalInformationFragment.SET_RESULT_PROFILE_SAVED
        )?.observe(viewLifecycleOwner) { isProfileSaved ->
            if (isProfileSaved) {
                viewModel.onProfileSavedSuccess()
            }
            findNavController().removeNavigationResult<Boolean>(
                    EditPersonalInformationFragment.SET_RESULT_PROFILE_SAVED
            )
        }
    }

    private fun handleProfileMenuNavigation(profileHubMenu: ProfileHubMenu) {
        when (profileHubMenu) {
            ProfileHubMenu.PERSONAL_INFO -> displayElevatedTokenDialog()
            ProfileHubMenu.WALLET -> navigateToWalletScreen()

            ProfileHubMenu.PREFERENCES -> navigateToPreferencesScreen()

            ProfileHubMenu.VERIFIED_SPECIAL_RATES -> navigateToVerifiedSpecialRateScreen()

            ProfileHubMenu.SECURITY -> navigateToSecurityScreen()

            ProfileHubMenu.PRIVACY_AND_ACCOUNT_MANAGEMENT -> navigateToPrivacyAndAccountManagementScreen()

            ProfileHubMenu.SIGN_OUT -> signOut()

            else -> {}
        }
    }

    private fun navigateToWalletScreen() {
        findNavController().navigateSafe(
                R.id.action_profileHubFragment_to_walletDetailFragment
        )
    }

    private fun navigateToEditPaymentInfoScreen() {
        findNavController().navigateSafe(
                R.id.action_profileHubFragment_to_loyaltyAddEditPaymentInfoFragment
        )
    }

    private fun navigateToPersonalInfoScreen() {
        findNavController().navigateSafe(
                R.id.action_profileHubFragment_to_editPersonalInformationFragment
        )
    }

    private fun navigateToLifetimeStatusScreen() {
        findNavController().navigateSafe(
                R.id.action_profileHubFragment_to_LifetimeStatusFragment
        )
    }

    private fun navigateToPreferencesScreen() {
        findNavController().navigateSafe(
                R.id.action_profileHubFragment_to_accountHubPreferencesFragment
        )
    }

    private fun navigateToVerifiedSpecialRateScreen() {
        findNavController().navigateSafe(
            R.id.action_profileHubFragment_to_qualifiedRatesFragment
        )
    }

    private fun navigateToSecurityScreen() {
        viewModel.cancelMFAEventObserver()
        findNavController().navigateSafe(
                R.id.action_profileHubFragment_to_securityHubFragment
        )
    }

    private fun navigateToPrivacyAndAccountManagementScreen() {
        findNavController().navigateSafe(
                R.id.action_profileHubFragment_to_privacyAccountMgmtFragment
        )
    }

    private fun navigateToMemberSupport() {
        findNavController().navigateSafe(
                R.id.action_profileHubFragment_to_supportFragment
        )
    }

    /**
     *  Open message dialog to display the special Disclaimer
     */
    private fun navigateToMessageDialogFragment(
            event: ProfileHubEvent.NavigateToMessageDialogFragment
    ) {
        findNavController().navigateSafe(
                ProfileHubFragmentDirections.actionProfileHubFragmentToMessageDialogFragment(
                        titleRes = event.titleRes,
                        bodyRes = event.bodyRes,
                        buttonRes = event.buttonRes,
                        button2Res = event.button2Res,
                        isTitleCenterAligned = event.isTitleCenterAligned
                )
        )
    }

    private fun openLinkInWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    ProfileHubFragmentDirections.actionProfileHubFragmentToWebViewFragment(url)
            )
        }
    }

    private fun signOut() {
        context?.simpleDialog(
                body = resources.getString(R.string.LOG_OUT_CONFIRMATION_TITLE),
                positive = resources.getString(R.string.MENU_OPTION_SIGN_OUT),
                negative = resources.getString(R.string.CANCEL_BUTTON_TITLE),
                cancelable = false
        ) {
            (it as? DialogSelection.Positive)?.let {
                viewModel.storeStayPushSubscriptionStatus()
                viewModel.clearAllData()
            }
        }
    }

    /**
     * Observe the action from Message dialog and handle the result via Button Resource ID
     */
    private fun observeMessageDialogResult() =
            findNavController().getNavigationResult<MessageDialogResult?>(
                    GenericMessageDialogFragment.MESSAGE_DIALOG_RESULT
            )?.observe(viewLifecycleOwner) { dialogResult ->
                dialogResult?.let {
                    if (dialogResult.buttonPressed == true) {
                        viewModel.handleMessage(it.buttonRes)
                    }
                    findNavController().setNavigationResult(
                            GenericMessageDialogFragment.MESSAGE_DIALOG_RESULT,
                            null
                    )
                }
            }
}
