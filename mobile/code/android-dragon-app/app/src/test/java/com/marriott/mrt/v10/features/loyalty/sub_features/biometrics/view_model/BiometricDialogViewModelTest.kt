package com.marriott.mrt.v10.features.loyalty.sub_features.biometrics.view_model

import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isNotNull
import org.junit.Test

class BiometricDialogViewModelTest : MarriottBaseViewModelTest<BiometricState, BiometricEvent, BiometricDialogViewModel>() {
    override fun viewModelProvider() = BiometricDialogViewModel()

    @Test
    fun `given viewmodel is initialized then initial state is not null`() {
        //given
        setupViewModel()

        //when
        val biometricState = viewModel.buildInitialState()

        //then
        biometricState.isNotNull()
    }

}
