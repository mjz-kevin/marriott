package com.marriott.mrt.v10.features.loyalty.sub_features.biometrics.view

import android.view.View
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricPrompt.PromptInfo

/**
 * Small helper class to manage text/icon around fingerprint authentication UI.
 */
class BiometricUiHelper(
        private val view: View,
        private val biometricManager: BiometricManager,
        private val callback: Callback
) : BiometricPrompt.AuthenticationCallback() {

    companion object {
        private const val MAX_FINGERPRINT_ATTEMPTS = 3
    }

    private var fingerprintAttemptCount: Int = 0
    private var biometricPrompt: BiometricPrompt? = null

    fun isBiometricAuthAvailable() =
            (biometricManager.canAuthenticate(BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS)

    fun startListening(
            cryptoObject: BiometricPrompt.CryptoObject,
            biometricPrompts: BiometricPrompt,
            promptInfo: PromptInfo?
    ) {
        if (!isBiometricAuthAvailable()) {
            return
        }
        biometricPrompt = biometricPrompts
        if (promptInfo != null) {
            biometricPrompt?.authenticate(promptInfo, cryptoObject)
        }
    }

    fun stopListening() {
        biometricPrompt?.cancelAuthentication()
    }

    override fun onAuthenticationError(errMsgId: Int, errString: CharSequence) {
        if (callback.isScreenInteractive()) {
            view.post {
                when (errMsgId) {
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> callback.onCancelClicked()
                    // This error is thrown when back button is clicked and Biometric pop-up is closed
                    BiometricPrompt.ERROR_USER_CANCELED -> callback.onCancelClicked()
                    // Don't close the biometric pop-up or show error message when home button is clicked
                    BiometricPrompt.ERROR_CANCELED -> {
                    }

                    else -> callback.onError()
                }
            }
        }
    }

    override fun onAuthenticationFailed() {
        fingerprintAttemptCount += 1
        if (fingerprintAttemptCount == MAX_FINGERPRINT_ATTEMPTS) {
            view.post {
                callback.onError()
            }
        }
    }

    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
        view.post(
                if (result.cryptoObject?.cipher != null) {
                    callback::onAuthenticated
                } else {
                    callback::onError
                }
        )
    }

    interface Callback {
        fun onAuthenticated()
        fun onError()
        fun onCancelClicked()
        fun isScreenInteractive(): Boolean
    }
}
