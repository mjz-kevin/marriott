package com.marriott.mrt.v10.core.android_components.view

import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.CallSuper
import androidx.core.view.doOnNextLayout
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.marriott.mrt.BR
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.tracker.PageTracker

typealias Inflater<T> = (LayoutInflater, ViewGroup?, Boolean) -> T

/**
 * Base class for [Fragment]s that use Data Binding and a View Model.
 * Automatically inflates data binding, sets up lifecycle owner and also tries to set `viewModel`
 * property of the data binding (but this may fail if subclass' data binding uses different name).
 * View model is handled by superclass.
 */
abstract class MarriottBaseViewDataBindingFragment<T : ViewDataBinding, U : MarriottBaseViewModel<*, *>> :
        MarriottBaseViewModelFragment<U>(), PageTracker {

    protected var _binding: T? = null

    /**
     * If your fragment requires extra support to restore the scrolling position, provide your
     * RV ID here and this will be managed for you. By default, this is null as most scrolls
     * are handled automatically. However, at times some views with nested scrolling containers
     * have issues restoring. In these scenarios, this should be used.
     */
    protected open val rvRestorationId: Int? = null
    private var rvState: Parcelable? = null

    /**
     * Variable that allows extending fragments to choose
     * whether they want their view to clean up on fragment backgrounding or not. By default,
     * they will follow default Android patterns and have the View Cleaned up.
     *
     * THIS VARIABLE SHOULD BE USED CAREFULLY AND REQUIRES SPECIFIC PLATFORM APPROVAL BEFORE USE.
     * TOO GREAT OF USE IS WASTEFUL ON USER DEVICE RESOURCES.
     */
    protected open val preventUIDestroy: Boolean = false

    /**
     * The [ViewDataBinding] for use by subclasses.
     * This property is only valid between [onCreateView] and [onDestroyView], because view exists
     * only between those methods.
     */

    protected val binding: T
        get() = _binding as T

    /**
     * Checks if the binding is initialized.
     */
    protected fun isBindingInitialized(): Boolean = _binding != null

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

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        if (_binding == null) {
            _binding = bindingInflater()(inflater, container, false)
        }

        // Current activity is the lifecycle owner of the binding.
        // So that the binding can observe LiveData updates.
        binding.lifecycleOwner = viewLifecycleOwner

        bindViewModel()

        return binding.root
    }

    @CallSuper
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        rvRestorationId?.let { rvRestorationId ->
            (view.findViewById<View>(rvRestorationId) as? RecyclerView)?.let { rv ->
                if (rvState != null) {
                    rv.doOnNextLayout {
                        rv.layoutManager?.onRestoreInstanceState(rvState)
                        rvState = null
                    }
                }
            }
        }

        super.onViewCreated(view, savedInstanceState)
    }

    @CallSuper
    override fun onDestroyView() {
        rvRestorationId?.let { rvRestorationId ->
            (view?.findViewById<View>(rvRestorationId) as? RecyclerView)?.let { rv ->
                rvState = rv.layoutManager?.onSaveInstanceState()
            }
        }
        super.onDestroyView()
        if (!preventUIDestroy) {
            _binding = null
        }
    }
}
