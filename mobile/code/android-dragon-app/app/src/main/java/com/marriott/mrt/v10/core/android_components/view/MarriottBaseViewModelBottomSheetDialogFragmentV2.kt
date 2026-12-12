package com.marriott.mrt.v10.core.android_components.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.createViewModelLazy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.marriott.mrt.core.vm.MarriottBaseViewModelV2

/**
 * Base class for all new [BottomSheetDialogFragment]s that use [ViewModel]s.
 *
 * Automatically provides `viewModel` instance for subclasses to use.
 * [ViewModelProvider.Factory] and [createViewModelLazy] are used to handle that.
 *
 * Remember to add your [ViewModel] subclass to [ViewModelModule].
 */
abstract class MarriottBaseViewModelBottomSheetDialogFragmentV2<T : MarriottBaseViewModelV2<*, *, *>> :
    MarriottBaseBottomSheetDialogFragment() {

    protected abstract val viewModel: T

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.baseAnalytics?.onViewCreated()
    }
}
