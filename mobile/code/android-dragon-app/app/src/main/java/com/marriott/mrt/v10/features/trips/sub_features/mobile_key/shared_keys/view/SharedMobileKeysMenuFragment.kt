package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentSharedMobileKeyMenu10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.SharedMobileKeysMenuEvents
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.SharedMobileKeysMenuViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SharedMobileKeysMenuFragment :
        MarriottBaseDataBindingBottomSheetDialogFragment<
                NomadFragmentSharedMobileKeyMenu10Binding,
                SharedMobileKeysMenuViewModel
                >() {

    private val args: SharedMobileKeysMenuFragmentArgs by navArgs()

    companion object {
        const val SHARED_KEY_MENU_SELECTED_TITLE_RES = "SHARED_KEY_MENU_SELECTED_TITLE_RES"
        const val SHARED_KEY_MENU_TOKEN = "SHARED_KEY_MENU_TOKEN"
    }

    override val viewModel: SharedMobileKeysMenuViewModel by viewModels()

    override fun bindingInflater(): Inflater<NomadFragmentSharedMobileKeyMenu10Binding> =
            NomadFragmentSharedMobileKeyMenu10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setSharedMobileKeyMenuItems(args.sharedKeyStatus)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is SharedMobileKeysMenuEvents.NavigateBack -> navigateBack(it.selectedTitleRes)
            }
        }
    }

    private fun navigateBack(@StringRes selectedTitleRes: Int) {
        findNavController().previousBackStackEntry?.savedStateHandle?.apply {
            set(SHARED_KEY_MENU_SELECTED_TITLE_RES, selectedTitleRes)
            set(SHARED_KEY_MENU_TOKEN, args.sharedKeyToken)
        }
        navigateUp()
    }

}
