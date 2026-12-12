package com.marriott.mrt.bonvoy_components.core

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

/**
 * Base Composable view to enforce a consistent pattern and set up a path for other
 * extensible defaults to be added. This should be used in most cases, unless support for
 * nested VMs is needed (in which case use the [BaseComposeNestableUI].)
 */
abstract class BaseComposeUI<State, Intent> {

    /**
     * Called from the UI associated with your Fragment/Activity.
     *
     * @param state - The State from the ViewModel.
     * @param processIntent - a callback to be used to interact with the VM from the UI. This should be a
     * function reference to the processIntent function found in [MarriottBaseComposeViewModel]
     */
    @Composable
    abstract fun BuildUI(state: State, processIntent: (Intent) -> Unit)
}

/**
 * Base Composable view to used for UIs that will have a parent ViewModel and several child Nested VMs.
 * Should only be used if the VM associated with this View will have nested VMs.
 */
abstract class BaseComposeNestableUI<ViewModel> {

    /**
     * Called from the UI associated with your Fragment/Activity.
     *
     * @param parent - The parent ViewModel associated with your Fragment that will hold public
     *      reference to any Nested VMs. This allows the processIntent for each nested VM to be
     *      passed into any associated child UIs and managed directly by their nested VM.
     */
    @Composable
    abstract fun BuildUI(parent: ViewModel)
}

/**
 * Base annotation to add a day and night Preview for various Composables.
 */
@Deprecated("Use @MrtPreview")
@Preview(showBackground = true, backgroundColor = 0xFFF8F8F8) // baseBackground for day mode
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF1E1E1E)
annotation class AppPreview
