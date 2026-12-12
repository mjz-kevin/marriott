package com.marriott.mrt.v10.core.android_components.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.vm.MarriottBaseViewModel

/**
 * Base fragment class for building UI with Jetpack Compose, extending [MarriottBaseViewModelFragment].
 *
 * This class provides a foundation for Fragments that use Jetpack Compose for their UI and
 * require a [MarriottBaseViewModel] for managing data and business logic.  It handles the
 * basic setup of a `ComposeView`.
 *
 * @param T The type of the [MarriottBaseViewModel] used by this fragment. The ViewModel must be a
 *          subclass of [MarriottBaseViewModel].
 *
 * @author Tim Osborn
 */
@Deprecated(
    "use MarriottBaseViewModelComposableFragmentV2",
)
abstract class MarriottBaseViewModelComposableFragment<T : MarriottBaseViewModel<*, *>> :
    MarriottBaseViewModelFragment<T>() {

    /**
     * Defines the composable UI content for this fragment.
     *
     * Subclasses must override this function and provide the Compose UI content.
     * This is where you define the layout, handle user interactions, and display data
     * from the ViewModel.
     */
    @Composable
    abstract fun Content()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                BonvoyTheme {
                    this@MarriottBaseViewModelComposableFragment.Content()
                }
            }
        }
    }
}
