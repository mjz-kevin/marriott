package com.marriott.mrt.v10.ui.common.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope

abstract class LifeCycleComposeItem<ProcessIntent> : GenericComposeItem<ProcessIntent> {

    protected var lifecycleScope: LifecycleCoroutineScope? = null
        private set

    @Composable
    final override fun Content(processIntent: (ProcessIntent) -> Unit) {
        lifecycleScope = LocalLifecycleOwner.current.lifecycleScope

        LaunchedEffect(Unit) {
            onItemCreated()
        }

        ContentWithLifecycle(processIntent)

        DisposableEffect(Unit) {
            onDispose {
                lifecycleScope = null
            }
        }
    }

    @Composable
    abstract fun ContentWithLifecycle(processIntent: (ProcessIntent) -> Unit)

    open fun onItemCreated() {}
}
