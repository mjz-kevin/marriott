package com.marriott.mrt.v10.core.android_components.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.CallSuper
import androidx.annotation.StringRes
import androidx.databinding.ViewDataBinding
import com.marriott.mrt.BR
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.ui.common.views.ProgressDialogFragment

/**
 * Base class for [MarriottBaseBottomSheetDialogFragment]s that use Data Binding and a View Model.
 * Automatically inflates data binding, sets up lifecycle owner and also tries to set `viewModel`
 * property of the data binding (but this may fail if subclass' data binding uses different name).
 * View model is handled by superclass.
 */
abstract class MarriottBaseDataBindingBottomSheetDialogFragment<T : ViewDataBinding, U : MarriottBaseViewModel<*, *>> : MarriottBaseViewModelBottomSheetDialogFragment<U>() {
    private var _binding: T? = null

    /**
     * The [ViewDataBinding] for use by subclasses.
     * This property is only valid between [onCreateView] and [onDestroyView], because view exists
     * only between those methods.
     */
    protected val binding: T
        get() = _binding as T

    /**
     * Inflater for inflating view and data binding.
     * Needs to be implemented by concrete subclasses.
     */
    protected abstract fun bindingInflater(): Inflater<T>

    /**
     * Automatically tries to set view model of view biding.
     * If the view model doesn't use `viewModel` as the name, you will need to override this method
     * and do this manually in your subclass.
     */
    protected open fun bindViewModel() {
        // To use the View Model with data binding, you have to explicitly
        // give the binding object a reference to it.
        binding.setVariable(BR.viewModel, viewModel)
    }

    @CallSuper
    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        _binding = bindingInflater()(inflater, container, false)

        // Current activity is the lifecycle owner of the binding.
        // So that the binding can observe LiveData updates.
        binding.lifecycleOwner = this

        bindViewModel()

        return binding.root
    }

    @CallSuper
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * Show or hides a fullscreen progress indicator with text [progressTextRes].
     *
     * @param isVisible whether or not to show or hide the fullscreen progress indicator
     */
    protected fun toggleFullScreenLoaderVisibility(
            isVisible: Boolean,
            @StringRes progressTextRes: Int = R.string.GENERAL_LOADING_BUTTON
    ) {
        if (isVisible) {
            ProgressDialogFragment.show(progressTextRes = progressTextRes, fragmentManager = childFragmentManager)
        } else {
            ProgressDialogFragment.dismiss(childFragmentManager)
        }
    }
}
