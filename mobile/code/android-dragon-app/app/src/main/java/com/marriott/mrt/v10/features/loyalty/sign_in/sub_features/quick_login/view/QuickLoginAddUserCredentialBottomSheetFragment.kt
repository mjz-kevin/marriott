package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentAddUserDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login.view_model.QuickLoginAddUserEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login.view_model.QuickLoginAddUserViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class QuickLoginAddUserCredentialBottomSheetFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentAddUserDialog10Binding, QuickLoginAddUserViewModel>() {

    override val viewModel: QuickLoginAddUserViewModel by viewModels()

    override fun bindingInflater(): Inflater<LoyaltyFragmentAddUserDialog10Binding> =
            LoyaltyFragmentAddUserDialog10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is QuickLoginAddUserEvent.DisplayError -> {
                    MRTSnackbar.makeMessageWithUserDismiss(
                            binding.root,
                        R.string.QUICK_LOGIN_ADD_USER_LEVEL
                    ).show()
                }

                is QuickLoginAddUserEvent.CloseDialog -> navigateUp()
            }
        }
    }

}
