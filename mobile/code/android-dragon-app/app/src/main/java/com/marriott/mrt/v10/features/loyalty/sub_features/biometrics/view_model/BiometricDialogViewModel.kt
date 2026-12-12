package com.marriott.mrt.v10.features.loyalty.sub_features.biometrics.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BiometricDialogViewModel @Inject constructor() :
        MarriottBaseViewModel<BiometricState, BiometricEvent>() {
    override fun buildInitialState(): BiometricState = BiometricState()
}
