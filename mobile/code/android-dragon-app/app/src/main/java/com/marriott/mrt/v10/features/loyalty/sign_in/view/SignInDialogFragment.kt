package com.marriott.mrt.v10.features.loyalty.sign_in.view

import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.LabeledIntent
import android.content.pm.PackageManager
import android.content.pm.PackageManager.MATCH_DEFAULT_ONLY
import android.content.pm.ResolveInfo
import android.net.MailTo.MAILTO_SCHEME
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.common.mfa.view.MFAFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.change_password.view.LoggedOutChangePasswordDialogFragment
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view.EAAMFAFragment
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.JoinDialogFragment
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view.LookUpMemberNumberDialogFragment
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view.ResetPasswordDialogFragment
import com.marriott.mrt.v10.features.loyalty.sign_in.view_model.QuickLoginUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.view_model.SignInDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.view_model.SignInDialogViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.biometrics.view.BiometricDialogFragment
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.FileOutputStream
import javax.inject.Inject

/*
* Confluence: https://confluence.marriott.com/pages/viewpage.action?pageId=184875131
* */
@AndroidEntryPoint
class SignInDialogFragment :
    MarriottBaseComposeBottomSheetDialogFragment<SignInDialogViewModel>() {

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        SignInDialogView(viewModel = viewModel)
    }

    private val args: SignInDialogFragmentArgs by navArgs()

    override val viewModel: SignInDialogViewModel by viewModels()

    private val requestReadFileLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.data?.let { uri ->
                        val jsonSelectedFile = requireContext().contentResolver.openInputStream(uri)
                        val inputAsString =
                                jsonSelectedFile?.bufferedReader().use { it?.readText() }
                        inputAsString?.let {
                            viewModel.addImportedData(it)
                        }
                    }
                }
            }

    private val requestWriteFileLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.data?.let { uri ->
                        requireContext().contentResolver.openFileDescriptor(uri, "w")?.use {
                            FileOutputStream(it.fileDescriptor).use {
                                it.write(getQuickLoginJson().toByteArray())
                            }
                        }
                    }
                }

            }

    companion object {
        val TAG = SignInDialogFragment::class.simpleName
        const val DROP_FIRST_THREE_QUICK_LOGIN_ITEMS = 3
        private const val DELAY = 1000L
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.initUserName(args.userName)
        setFragmentResultListener(
                LookUpMemberNumberDialogFragment.LOOK_UP_MEMBER_NUMBER_SUCCESS_MESSAGE_RESULT_KEY
        ) { _, bundle ->
            displaySuccessMessage(
                    bundle.getString(
                            LookUpMemberNumberDialogFragment.LOOK_UP_MEMBER_NUMBER_SUCCESS_MESSAGE_BODY_KEY
                    )
            )
        }
        setFragmentResultListener(ResetPasswordDialogFragment.SUCCESS_MESSAGE_RESULT_KEY) { _, _ ->
            displayResetPasswordSuccessMessage(view)
        }

        setFragmentResultListener(BiometricDialogFragment.BIOMETRIC_RESULT_KEY) { _, bundle ->
            when (bundle.getInt(BiometricDialogFragment.BIOMETRIC_BODY_KEY, -1)) {
                BiometricDialogFragment.BIOMETRIC_AUTHENTICATED -> {
                    onBiometricAuthenticated()
                }

                BiometricDialogFragment.BIOMETRIC_ERROR -> {
                    viewModel.onBiometricError()
                }

                BiometricDialogFragment.BIOMETRIC_CANCELLED -> {
                    viewModel.onBiometricCancelled()
                }
            }
        }

        setFragmentResultListener(
                LoggedOutChangePasswordDialogFragment.RESET_PASSWORD_SUCCESS_RESULT
        ) { _, _ ->
            viewModel.updateAutoSignIn(true)
            viewLifecycleOwner.lifecycleScope.launch {
                showChangePasswordSuccessMessage()
                delay(DELAY)
                viewModel.performAutoSignIn()

                findNavController().removeNavigationResult<Boolean>(
                        LoggedOutChangePasswordDialogFragment.RESET_PASSWORD_SUCCESS_RESULT
                )
            }
        }

        findNavController().getNavigationResult<Boolean>(JoinDialogFragment.KEY_TOUCH_ID_RESULT)
                ?.observe(viewLifecycleOwner) { isEnabled ->
                    viewModel.updateTouchId(isEnabled)
                }

        findNavController().getNavigationResult<String>(EAAMFAFragment.EAA_MFA_RESULT)?.observe(
                viewLifecycleOwner
        ) { displayMessage ->
            MRTSnackbar.makeMessageWithUserDismiss(view, displayMessage).show()
        }

        findNavController().getNavigationResult<Boolean>(EAAMFAFragment.EAA_FIRST_SIGN_IN_RESULT)
                ?.observe(
                        viewLifecycleOwner
                ) { isFirstSignIn ->
                    findNavController().removeNavigationResult<Boolean>(
                            EAAMFAFragment.EAA_FIRST_SIGN_IN_RESULT
                    )
                    if (isFirstSignIn.not()) {
                        viewModel.setBiometricOptions()
                    }
                }

        viewModel.setBiometricOptions()

        observeEvents()
    }

    override fun show(manager: FragmentManager, tag: String?) {
        if (isVisible) {
            return
        }
        super.show(manager, tag)
    }

    override fun onDismiss(dialog: DialogInterface) {
        viewModel.onDialogDismiss()
        super.onDismiss(dialog)
    }

    @Suppress("LongMethod")
    private fun observeEvents() {
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is SignInDialogEvent.NavigateBackEvent -> navigateUpSafe()
                is SignInDialogEvent.NavigateNeedHelpEvent -> navigateToNeedHelpFragment(
                        it.userName
                )

                SignInDialogEvent.NavigateJoinEvent -> navigateJoinBonvoyDialogFragment()
                is SignInDialogEvent.NavigateDataPrivacyCenter -> showUrlInWebView(
                        it.destinationUrl
                )

                SignInDialogEvent.NavigateToBiometricDialog -> navigateToBiometricDialogFragment()
                SignInDialogEvent.DismissKeyboard -> dismissKeyboard()
                is SignInDialogEvent.NavigateToMFAFragment -> {
                    findNavController().navigateSafeNestedGraph(
                            nestedGraphId = R.id.mfa_10,
                            resId = R.id.mfaFragment,
                            args = MFAFragmentArgs(navigateTo = it.navigateTo.orEmpty()).toBundle()
                    )
                }

                is SignInDialogEvent.EAASignInDialogFragment -> {
                    findNavController().navigateSafe(
                            SignInDialogFragmentDirections.actionSignInDialogFragmentToEaaMFAFragment(
                                    eaaModel = it.eaaModel,
                                    hasUserTapped = it.hasUserTapped
                            )
                    )
                }

                is SignInDialogEvent.NavigateToChangePasswordWebView -> {
                    showUrlInWebView(it.changePasswordUrl)
                }

                is SignInDialogEvent.NavigateToAddCustomerEvent -> {
                    findNavController().navigateSafe(
                            SignInDialogFragmentDirections.actionSignInDialogFragmentToQuickLoginAddUserCredentialBottomSheetFragment()
                    )
                }

                is SignInDialogEvent.NavigateToImportQuickLoginList -> {
                    QuickLoginUtils.openSpecificFolder(
                            requestReadFileLauncher,
                            "Downloads"
                    )
                }
                is SignInDialogEvent.NavigateToExportQuickLoginList -> {
                    QuickLoginUtils.writeToSpecificFolder(requestWriteFileLauncher)
                }
                is SignInDialogEvent.QuickLoginImportSuccess -> {
                    MRTSnackbar.makeMessageAutoDismiss(requireView(), "Import Successful").show()
                }
                is SignInDialogEvent.QuickLoginImportFailure -> {
                    MRTSnackbar.makeAlertWithUserDismiss(requireView(), "Failed to import quick login list").show()
                }
                is SignInDialogEvent.NavigateActivateAccountEvent -> navigateToActivateAccountFragment()
                else -> {}
            }
        }
    }

    // in case SignInDialog has been popuped by other fragment
    // check currentDestination before calling navigateUp()
    private fun navigateUpSafe() {
        val controller = findNavController()
        if (R.id.signInDialogFragment == controller.currentDestination?.id) {
            navigateUp()
        }
    }

    private fun displayResetPasswordSuccessMessage(view: View) {
        val mrtSnackbar = MRTSnackbar.makeMessageAutoDismiss(
                view,
                R.string.FORM_PASSWORD_RESET_CONFIRMATION_ALERT_MESSAGE,
                Snackbar.LENGTH_LONG
        )

        val supportedEmailClientIntent = Intent(Intent.ACTION_VIEW, Uri.parse(MAILTO_SCHEME))
        val defaultEmailClientIntent = Intent.makeMainSelectorActivity(
                Intent.ACTION_MAIN,
                Intent.CATEGORY_APP_EMAIL
        )
        val defaultEmailClientInfo = requireContext().packageManager.queryIntentActivities(
                defaultEmailClientIntent,
                MATCH_DEFAULT_ONLY
        )
        val supportedEmailClientInfo = requireContext().packageManager.queryIntentActivities(
                supportedEmailClientIntent,
                MATCH_DEFAULT_ONLY
        )
        if (supportedEmailClientInfo.isNotEmpty()) {
            mrtSnackbar.addAction(getString(R.string.GENERAL_OPEN_BUTTON)) {
                handleOpenButtonClick(
                        requireContext().packageManager,
                        defaultEmailClientInfo,
                        supportedEmailClientInfo
                )
            }
        } else {
            mrtSnackbar.addAction(getString(R.string.GENERAL_DISMISS_BUTTON))
        }
        mrtSnackbar.show()
    }

    private fun handleOpenButtonClick(
            packageManager: PackageManager,
            defaultEmailClientInfo: List<ResolveInfo>,
            resInfo: List<ResolveInfo>
    ) {
        if (defaultEmailClientInfo.isNotEmpty()) {
            val intent = Intent.makeMainSelectorActivity(
                    Intent.ACTION_MAIN,
                    Intent.CATEGORY_APP_EMAIL
            )
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(
                    Intent.createChooser(
                            intent,
                            getString(R.string.NEED_HELP_RESET_PASSWORD_EMAIL_CHOOSER_TITLE)
                    )
            )
        } else {
            val intentChooser = packageManager.getLaunchIntentForPackage(
                    resInfo.first().activityInfo.packageName
            )
            intentChooser?.let {
                val openInChooser = Intent.createChooser(
                        intentChooser,
                        getString(R.string.NEED_HELP_RESET_PASSWORD_EMAIL_CHOOSER_TITLE)
                )
                openInChooser.putExtra(
                        Intent.EXTRA_INITIAL_INTENTS,
                        resInfo.toLabeledIntentArray(packageManager)
                )
                openInChooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(openInChooser)
            }
        }
    }

    private fun List<ResolveInfo>.toLabeledIntentArray(
            packageManager: PackageManager
    ): Array<LabeledIntent> =
            map {
                val packageName = it.activityInfo.packageName
                val intent = packageManager.getLaunchIntentForPackage(packageName)
                LabeledIntent(intent, packageName, it.loadLabel(packageManager), it.icon)
            }.toTypedArray()

    private fun onBiometricAuthenticated() {
        viewModel.onBiometricAuthenticated()
    }

    private fun navigateToNeedHelpFragment(userName: String) {
        findNavController().navigateSafe(
                SignInDialogFragmentDirections.actionSignInDialogFragmentToNeedHelpDialogFragment(
                        userName = userName
                )
        )
    }

    private fun navigateJoinBonvoyDialogFragment() {
        findNavController().navigateSafe(R.id.action_signInDialogFragment_to_joinDialogFragment)
    }

    private fun showUrlInWebView(destinationUrl: String) {
        webController.openWeb(destinationUrl, activity) { url ->
            val action = SignInDialogFragmentDirections.actionSignInDialogFragmentToWebViewFragment(
                    destinationUrl
            )
            findNavController().navigateSafe(directions = action)
        }
    }

    private fun navigateToBiometricDialogFragment() {
        // Added to this check to avoid showing biometric prompt in auto sign in flow during resetting password
        if (!viewModel.viewState.value?.isAutoSignIn.getOrFalse()) {
            findNavController().navigateSafe(
                    R.id.action_signInDialogFragment_to_biometricDialogFragment
            )
        }
    }

    private fun displaySuccessMessage(msg: String?) {
        msg?.let { MRTSnackbar.makeMessageWithUserDismiss(requireView(), msg).show() }
    }

    private fun showChangePasswordSuccessMessage() {
            MRTSnackbar.makeMessageWithUserDismiss(
                    requireView(),
                    getString(R.string.FORGOT_PASSWORD_PASSWORD_UPDATED_MESSAGE)
            ).show()
    }

    private fun getQuickLoginJson(): String {
        val credentialList = viewModel.viewState.value?.quickLogins
        return Gson().toJson(credentialList?.drop(DROP_FIRST_THREE_QUICK_LOGIN_ITEMS))
    }

    private fun navigateToActivateAccountFragment() {
        findNavController().navigateSafe(R.id.action_signInDialogFragment_to_activateMyAccountDialogFragment)
    }
}
