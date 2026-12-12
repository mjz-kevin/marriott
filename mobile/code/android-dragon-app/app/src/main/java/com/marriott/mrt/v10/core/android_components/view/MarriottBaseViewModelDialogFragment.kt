package com.marriott.mrt.v10.core.android_components.view

import androidx.lifecycle.ViewModel

/**
 * Base class for all new [androidx.fragment.app.DialogFragment]s that use [ViewModel]s.
 *\
 */
abstract class MarriottBaseViewModelDialogFragment<T : ViewModel> : MarriottBaseDialogFragment() {

    protected abstract val viewModel: T

}
