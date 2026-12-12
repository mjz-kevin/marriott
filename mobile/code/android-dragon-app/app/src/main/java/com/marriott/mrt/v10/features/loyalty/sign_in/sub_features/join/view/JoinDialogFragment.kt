package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.view.accessibility.AccessibilityManager
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentJoinDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.JoinScreen.TRANSACTION
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.core.util.announceAndFocusError
import com.marriott.mrt.v10.core.util.requestFocusAndAnnounceAccessibilityForMessageRes
import com.marriott.mrt.v10.features.common.country_state.common.CountryOrStateListUtils.KEY_COUNTRY_SELECT_RESULT
import com.marriott.mrt.v10.features.common.country_state.common.CountryOrStateSelectionData
import com.marriott.mrt.v10.features.common.country_state.view.CountryOrStateListFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view.JoinVerifyCodeDialogFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel
import com.marriott.mrt.v10.features.loyalty.sign_in.view.SignInDialogFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sub_features.biometrics.view.BiometricDialogFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view.ViewTermsWebViewDialogFragment
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class JoinDialogFragment : MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentJoinDialog10Binding, JoinDialogViewModel>() {

    override val viewModel: JoinDialogViewModel by viewModels()

    @Inject
    lateinit var authManager: AuthManager

    @Inject
    lateinit var webController: WebController

    private var signInStatus: AuthStatus = AuthStatus.UserNotSignedIn

    private val args: JoinDialogFragmentArgs? by navArgs()

    companion object {
        const val KEY_TOUCH_ID_RESULT = "touchIdResult"
    }

    private val accessibilityManager by lazy {
        ContextCompat.getSystemService(requireContext(), AccessibilityManager::class.java)
    }

    override fun bindingInflater(): Inflater<LoyaltyFragmentJoinDialog10Binding> {
        return LoyaltyFragmentJoinDialog10Binding::inflate
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashReporter.startTransaction(TRANSACTION)
        if (arguments?.isEmpty == false) {
            args?.prefillJoinUserInfo?.let {
                viewModel.prefillUserInfo(it)
            }
        }
        viewModel.isTalkBackTurnedOn = accessibilityManager?.isEnabled == true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Remove RecyclerView's default animation effect
        binding.joinScreenComplianceRecyclerView.itemAnimator = null
        setFragmentResultListener(BiometricDialogFragment.BIOMETRIC_RESULT_KEY) { _, bundle ->
            when (bundle.getInt(BiometricDialogFragment.BIOMETRIC_BODY_KEY, -1)) {
                BiometricDialogFragment.BIOMETRIC_AUTHENTICATED -> {
                    viewModel.onBiometricAuthenticated()
                }

                BiometricDialogFragment.BIOMETRIC_ERROR -> {
                    viewModel.onBiometricError()
                }

                BiometricDialogFragment.BIOMETRIC_CANCELLED -> {
                    viewModel.onBiometricCancelled()
                }
            }
        }

        findNavController().getNavigationResult<CountryOrStateSelectionData>(KEY_COUNTRY_SELECT_RESULT)
                ?.observe(viewLifecycleOwner) { selectedCountryOrState ->
                    viewModel.setCountrySelection(
                            selectedCountryOrState.countryOrStateCode,
                            selectedCountryOrState.countryOrStateName,
                            selectedCountryOrState.regionCode
                    )
                    findNavController().removeNavigationResult<CountryOrStateSelectionData>(KEY_COUNTRY_SELECT_RESULT)
                }

        findNavController().getNavigationResult<Boolean>(ViewTermsWebViewDialogFragment.KEY_AGREE_RESULT)
                ?.observe(viewLifecycleOwner) { isAgreed ->
                    if (isAgreed) {
                        viewModel.onTermsAgreed()
                    }
                }

        viewModel.setBiometricOptions()

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                JoinDialogEvent.NavigateCloseEvent -> navigateUp()
                JoinDialogEvent.NavigateToApp ->
                    // navigating back to the app after successfully joining
                    // if join was launched from sign in dialog, navigate back to close both,
                    // otherwise just close this join dialog
                    if (!findNavController().popBackStack(R.id.signInDialogFragment, true)) {
                        navigateUp()
                    }

                is JoinDialogEvent.NavigateToCountryList -> navigateToCountryList(
                        it.selectedCountryCode,
                        it.isRegionCodeSelect
                )

                is JoinDialogEvent.NavigateToJoinVerifyCodeDialogFragment -> navigateToJoinVerifyCodeDialogFragment(
                        it.phone,
                        it.transactionId
                )

                JoinDialogEvent.NavigateToBiometricDialog -> navigateToBiometricDialogFragment()
                JoinDialogEvent.AccessibilityErrorAnnouncement -> accessibilityFocusOnError()
                is JoinDialogEvent.UpdateSignInStatus -> signInStatus = AuthStatus.UserSignedInSuccess
                is JoinDialogEvent.HandleNamePositionEvent -> interChangeFirstAndLastName(it.isSpecialConsent)
                is JoinDialogEvent.ShowErrorEvent -> showErrorMsg(it.errorMessage)
                is JoinDialogEvent.OpenWebViewEvent -> openDestinationUrlInWebView(it.destinationUrl)
                is JoinDialogEvent.ViewTermsEvent -> openViewTermsWebView(it.termsUrl)
                is JoinDialogEvent.UpdateTouchId -> updateTouchId(it.isEnabled)
                //Added an event on First name watcher to handle first launch focus error user-case.
                is JoinDialogEvent.FirstNameOnFocusEvent -> {
                    binding.joinFirstNameTextInputLayout.requestFocusAndAnnounceAccessibilityForMessageRes(
                            messageRes = it.messageRes
                    )
                }
                is JoinDialogEvent.DuplicatePhoneAndEmailAddressErrorEvent -> showDuplicatePhoneAndEmailErrorDialog(
                    it.username,
                    it.errorMessage
                )
                is JoinDialogEvent.NavigateToDialer -> safeNavigateToDialer(it.phoneNumber)
                JoinDialogEvent.NavigateToSignIn -> {
                    navigateUp()
                    findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.signInDialogFragment)
                }
            }
        }

        viewModel.viewState.observe(viewLifecycleOwner) {
            viewModel.checkIsSubmitReady()
        }

        view.doOnLayout {
            // to adjust same height for country code drop down and phone number edit text
            binding.joinMobileEditText.minHeight = binding.joinCountryCodeSelectionTextView.height
        }
    }

    private fun showDuplicatePhoneAndEmailErrorDialog(userName: String, errorMessage: String) {
        dismissKeyboard()
        MRTSnackbar.makeMessageWithUserDismiss(binding.root, errorMessage)
                .addAction(R.string.LOGIN_PAGE_SIGNIN_BUTTON_TITLE, listener = {
                    navigateUp()
                    findNavController().navigateSafeNestedGraph(
                            R.id.sign_in,
                            R.id.signInDialogFragment,
                            args = SignInDialogFragmentArgs(userName = userName).toBundle()
                    )
                })
                .show()
    }

    // Update Touch ID switch status in Sign In screen
    private fun updateTouchId(enabled: Boolean) {
        findNavController().setNavigationResult(KEY_TOUCH_ID_RESULT, enabled)
    }

    private fun openDestinationUrlInWebView(destinationUrl: String) {
        webController.openWeb(destinationUrl, activity) { url ->
            val action = JoinDialogFragmentDirections.actionJoinDialogFragmentToViewTermsWebViewFragment(
                    destinationUrl
            )
            findNavController().navigateSafe(directions = action)
        }
    }

    private fun openViewTermsWebView(termsUrl: String) {
        //  this fun explicitly for korea where we need to show I agree button, So not using webController.
        val action = JoinDialogFragmentDirections
                .actionJoinDialogFragmentToViewTermsWebViewFragment(termsUrl, termsUrl, true)
        findNavController().navigateSafe(directions = action)
    }

    private fun showErrorMsg(errorMessage: String?) {
        dismissKeyboard()
        errorMessage?.let {
            MRTSnackbar.makeAlertWithUserDismiss(binding.root, it).show()
        }
    }

    private fun navigateToCountryList(selectedCountryCode: String, isRegionCodeSelect: Boolean) {
        findNavController().navigateSafeNestedGraph(
                R.id.sign_in,
                R.id.countryListFragment,
                args = CountryOrStateListFragmentArgs(
                        countryCode = selectedCountryCode,
                        isRegionCodeSelect = isRegionCodeSelect
                ).toBundle()
        )
    }

    private fun navigateToBiometricDialogFragment() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.biometricDialogFragment)
    }

    private fun navigateToJoinVerifyCodeDialogFragment(
            phone: String,
            transactionId: String
    ) {
        findNavController().navigateSafeNestedGraph(
                R.id.sign_in,
                R.id.joinVerifyCodeDialogFragment,
                args = JoinVerifyCodeDialogFragmentArgs(
                        phone = phone,
                        transactionId = transactionId
                ).toBundle()
        )
    }

    private fun interChangeFirstAndLastName(isSpecialConsent: Boolean) {
        // when user's country is China or South Korea, First Name and Last Name position has to be interchanged.
        val set = ConstraintSet()
        set.clone(binding.joinScreenConstraintLayout)
        if (isSpecialConsent) {
            set.connect(
                    binding.joinLastNameTextInputLayout.id,
                    ConstraintSet.TOP,
                    binding.joinRomanCharactersTextView.id,
                    ConstraintSet.BOTTOM,
                    returnMargin(R.dimen.space_large)
            )
            set.connect(
                    binding.joinFirstNameTextInputLayout.id,
                    ConstraintSet.TOP,
                    binding.joinLastNameTextInputLayout.id,
                    ConstraintSet.BOTTOM,
                    returnMargin(R.dimen.space_large)
            )
            set.connect(
                    binding.joinCountryLabelTextView.id,
                    ConstraintSet.TOP,
                    binding.joinFirstNameTextInputLayout.id,
                    ConstraintSet.BOTTOM,
                    returnMargin(R.dimen.space_large)
            )
        } else {
            set.connect(
                    binding.joinFirstNameTextInputLayout.id,
                    ConstraintSet.TOP,
                    binding.joinRomanCharactersTextView.id,
                    ConstraintSet.BOTTOM,
                    returnMargin(R.dimen.space_large)
            )
            set.connect(
                    binding.joinLastNameTextInputLayout.id,
                    ConstraintSet.TOP,
                    binding.joinFirstNameTextInputLayout.id,
                    ConstraintSet.BOTTOM,
                    returnMargin(R.dimen.space_large)
            )
            set.connect(
                    binding.joinCountryLabelTextView.id,
                    ConstraintSet.TOP,
                    binding.joinLastNameTextInputLayout.id,
                    ConstraintSet.BOTTOM,
                    returnMargin(R.dimen.space_large)
            )
        }
        set.applyTo(binding.joinScreenConstraintLayout)
    }

    private fun returnMargin(marginInDp: Int): Int {
        return if (marginInDp != 0) {
            context?.resources?.getDimension(marginInDp)?.toInt()
                    ?: 0
        } else {
            0
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        viewModel.onDismiss()
        TLogger.d("AUTH_TEST", "JoinDialogFrag.onDismiss() - Posting sign in Status: $signInStatus")
        authManager.postSignInStatus(signInStatus)
        super.onDismiss(dialog)
    }

    /**
     * Method for announcing all the errors and focusing on the first error view.
     */
    private fun accessibilityFocusOnError() = getPossibleErrorViews().announceAndFocusError()

    private fun getPossibleErrorViews() = listOf(
            binding.joinFirstNameTextInputLayout,
            binding.joinLastNameTextInputLayout,
            binding.joinZipCodeTextInputLayout,
            binding.joinMobileInputLayout,
            binding.joinEmailTextInputLayout,
            binding.joinPasswordTextInputLayout,
            binding.joinConfirmPasswordTextInputLayout
    )

}
