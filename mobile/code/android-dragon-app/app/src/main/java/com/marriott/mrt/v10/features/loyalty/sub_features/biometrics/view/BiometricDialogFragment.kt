package com.marriott.mrt.v10.features.loyalty.sub_features.biometrics.view

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.os.PowerManager
import android.view.View
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricPrompt.PromptInfo
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import com.marriott.mrt.R
import com.marriott.mrt.databinding.FragmentBiometricDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.biometrics.view_model.BiometricDialogViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BiometricDialogFragment :
        MarriottBaseDataBindingBottomSheetDialogFragment<FragmentBiometricDialog10Binding, BiometricDialogViewModel>(),
        BiometricUiHelper.Callback {

    override val viewModel: BiometricDialogViewModel by viewModels()

    @Inject
    lateinit var biometricUtil: BiometricUtil

    private var biometricUiHelper: BiometricUiHelper? = null
    private var cancelDismiss = true

    companion object {
        const val BIOMETRIC_RESULT_KEY = "BIOMETRIC_RESULT_KEY"
        const val BIOMETRIC_BODY_KEY = "BIOMETRIC_BODY_KEY"
        const val BIOMETRIC_AUTHENTICATED = 0
        const val BIOMETRIC_ERROR = 1
        const val BIOMETRIC_CANCELLED = 2
    }

    override fun bindingInflater(): Inflater<FragmentBiometricDialog10Binding> {
        return FragmentBiometricDialog10Binding::inflate
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        biometricUiHelper = BiometricUiHelper(
                this.binding.root,
                BiometricManager.from(requireContext()),
                this
        )

        val executor = ContextCompat.getMainExecutor(requireContext())
        biometricUiHelper?.let { biometricUiHelper ->
            val isMainLandChina = LocaleUtils.isMainlandChinaLocale()
            val title = if (isMainLandChina) {
                getString(R.string.CN_BIOMETRIC_HEADER)
            } else {
                getString(R.string.BIOMETRIC_HEADER)
            }
            val description = if (isMainLandChina) {
                if (DeviceUtils.isBrandXiaomi()) {
                    getString(R.string.CN_XIAOMI_BIOMETRIC_DESCRIPTION)
                } else if (DeviceUtils.isBrandViVo()) {
                    getString(R.string.CN_VIVO_BIOMETRIC_DESCRIPTION)
                } else {
                    getString(R.string.CN_BIOMETRIC_DESCRIPTION)
                }
            } else {
                getString(R.string.BIOMETRIC_DESCRIPTION)
            }
            val biometricPrompt = BiometricPrompt(this, executor, biometricUiHelper)
            val promptInfo = PromptInfo.Builder()
                    .setTitle(title)
                    .setDescription(description)
                    .setNegativeButtonText(getString(R.string.FINGERPRINT_DIALOG_CANCEL))
                    .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                    .build()

            val cipher = biometricUtil.getCipher()
            lifecycle.addObserver(
                    BiometricDialogLifecycleEventHelper(
                            cipher?.let { BiometricPrompt.CryptoObject(it) },
                            biometricUiHelper,
                            biometricPrompt,
                            promptInfo
                    )
            )

            // If fingerprint authentication is not available, switch immediately to the backup
            // (password) screen.
            if (!biometricUiHelper.isBiometricAuthAvailable()) {
                fingerprintAuthNotAvailable()
            }
        }
    }

    private fun fingerprintAuthNotAvailable() {
        biometricUiHelper?.stopListening()
        val bundle = bundleOf(
                BIOMETRIC_BODY_KEY to BIOMETRIC_ERROR
        )
        setFragmentResult(BIOMETRIC_RESULT_KEY, bundle)
        cancelDismiss = false
        safeDismiss()
    }

    override fun onDismiss(dialog: DialogInterface) {
        if (cancelDismiss) {
            val bundle = bundleOf(
                    BIOMETRIC_BODY_KEY to BIOMETRIC_CANCELLED
            )
            setFragmentResult(BIOMETRIC_RESULT_KEY, bundle)
        }
        super.onDismiss(dialog)
    }

    override fun onAuthenticated() {
        val bundle = bundleOf(
                BIOMETRIC_BODY_KEY to BIOMETRIC_AUTHENTICATED
        )
        setFragmentResult(BIOMETRIC_RESULT_KEY, bundle)
        cancelDismiss = false
        safeDismiss()
    }

    override fun onError() {
        fingerprintAuthNotAvailable()
    }

    override fun onCancelClicked() {
        cancelDismiss = true
        safeDismiss()
    }

    private fun safeDismiss() {
        if (!isAdded) return

        if (parentFragmentManager.isStateSaved) {
            dismissAllowingStateLoss()
        } else {
            dismiss()
        }
    }

    // This function checks whether the device is awake and ready to interact with the user
    override fun isScreenInteractive(): Boolean {
        if (activity != null) {
            val pm = activity?.getSystemService(Context.POWER_SERVICE) as PowerManager
            return pm.isInteractive
        }
        return false
    }
}
