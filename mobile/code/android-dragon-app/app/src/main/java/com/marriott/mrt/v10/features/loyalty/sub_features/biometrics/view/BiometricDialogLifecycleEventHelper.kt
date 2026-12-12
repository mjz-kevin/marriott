package com.marriott.mrt.v10.features.loyalty.sub_features.biometrics.view

import androidx.biometric.BiometricPrompt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

/**
 * This is a helper class to support lifecycle event of Biometric Dialog Fragment
 *
 * @param cryptoObject - the Crypto Object
 * @param biometricUiHelper - the BiometricUiHelper to start and stop biometric authentication
 * @param biometricPrompt - the BiometricPrompt
 * @param promptInfo - the PromptInfo to be shown on the BiometricPrompt
 */
class BiometricDialogLifecycleEventHelper(
        private val cryptoObject: BiometricPrompt.CryptoObject?,
        private val biometricUiHelper: BiometricUiHelper,
        private val biometricPrompt: BiometricPrompt,
        private val promptInfo: BiometricPrompt.PromptInfo
) : LifecycleEventObserver {

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_RESUME -> {
                cryptoObject?.let { cryptoObject ->
                    biometricUiHelper.startListening(
                            cryptoObject,
                            biometricPrompt,
                            promptInfo
                    )
                }
            }

            Lifecycle.Event.ON_PAUSE -> {
                biometricUiHelper.stopListening()
            }

            else -> {
            }
        }
    }
}
