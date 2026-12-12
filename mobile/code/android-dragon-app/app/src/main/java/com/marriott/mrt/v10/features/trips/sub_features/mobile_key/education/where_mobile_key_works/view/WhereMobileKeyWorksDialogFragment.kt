package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.where_mobile_key_works.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentWhereMobileKeyWorks10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.where_mobile_key_works.view_model.WhereMobileKeyWorksEvents
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.where_mobile_key_works.view_model.WhereMobileKeyWorksViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * This dialog displays a list of rooms that the user can use with their mobile key.
 */
@AndroidEntryPoint
class WhereMobileKeyWorksDialogFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<NomadFragmentWhereMobileKeyWorks10Binding, WhereMobileKeyWorksViewModel>() {

    val args: WhereMobileKeyWorksDialogFragmentArgs by navArgs()

    override val viewModel: WhereMobileKeyWorksViewModel by viewModels()

    override fun bindingInflater(): Inflater<NomadFragmentWhereMobileKeyWorks10Binding> =
            NomadFragmentWhereMobileKeyWorks10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initWhereMobileKeyWorks(args.tripId, args.sharedKeyToken)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                WhereMobileKeyWorksEvents.NavigateBack -> navigateUp()
            }
        }
    }
}
