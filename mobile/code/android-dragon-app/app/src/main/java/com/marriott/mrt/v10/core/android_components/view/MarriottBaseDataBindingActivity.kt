package com.marriott.mrt.v10.core.android_components.view

import android.os.Bundle
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.marriott.mrt.BR
import com.marriott.mrt.core.vm.MarriottBaseViewModel

/**
 * Base activity for all activities in the Marriott app that use data binding.
 */
abstract class MarriottBaseDataBindingActivity<T : ViewDataBinding, U : MarriottBaseViewModel<*, *>> :
        MarriottBaseViewModelActivity<U>() {

    private var _binding: T? = null

    /**
     * The [ViewDataBinding] for use by subclasses.
     * This property is only valid between [onCreateView] and [onDestroy], because view exists
     * only between those methods.
     */
    protected val binding: T
        get() = _binding as T

    @LayoutRes
    protected abstract fun layoutResId(): Int?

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        layoutResId()?.let {
            _binding = DataBindingUtil.setContentView(this, it)
            binding.lifecycleOwner = this
            bindViewModel()
        }
    }
}
