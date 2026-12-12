package com.marriott.mrt.v10.features.trips.sub_features.nua.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentNuaModifyMenu10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.nua.view_model.NUAModifyEvent
import com.marriott.mrt.v10.features.trips.sub_features.nua.view_model.NUAModifyViewModel
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

/**
 * A bottom sheet dialog menu with actions for modification of NUA
 */
@AndroidEntryPoint
class NUAModifyMenuFragment :
        MarriottBaseDataBindingBottomSheetDialogFragment<FragmentNuaModifyMenu10Binding, NUAModifyViewModel>() {

    companion object {
        const val NUA_MODIFY_MENU_SELECTED = "NUA_MODIFY_MENU_SELECTED"
        const val NUA_MODIFY_MENU_CANCEL = "NUA_MODIFY_MENU_CANCEL"
        const val NUA_MODIFY_MENU_EDIT = "NUA_MODIFY_MENU_EDIT"
    }

    override val viewModel: NUAModifyViewModel by viewModels()

    private val args by navArgs<NUAModifyMenuFragmentArgs>()

    override fun bindingInflater(): Inflater<FragmentNuaModifyMenu10Binding> = FragmentNuaModifyMenu10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setBrandCode(args.brandCode)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                NUAModifyEvent.Cancel -> {
                    findNavController().setNavigationResult(NUA_MODIFY_MENU_SELECTED, NUA_MODIFY_MENU_CANCEL)
                    navigateUp()
                }

                NUAModifyEvent.Modify -> {
                    findNavController().setNavigationResult(NUA_MODIFY_MENU_SELECTED, NUA_MODIFY_MENU_EDIT)
                    navigateUp()
                }
            }
        }
    }
}
