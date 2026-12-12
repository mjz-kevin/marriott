package com.marriott.mrt.v10.ui.common.compose

import android.view.LayoutInflater
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.components.generic_adapter.updateLifecycle

/**
 * Renders a legacy [GenericItem] inside Compose while mirroring [GenericAdapter] lifecycle events
 * so [GenericItem.onItemCreated] and `lifecycleScope.launchWhenCreated` behave as expected.
 */
@Composable
fun LegacyGenericItemView(
    item: GenericItem,
    modifier: Modifier = Modifier,
) {
    val parentLifecycleOwner = LocalLifecycleOwner.current
    val holderState = remember(item) { mutableStateOf<GenericItemViewHolder?>(null) }

    DisposableEffect(item, parentLifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE ->
                    item.updateLifecycle(Lifecycle.Event.ON_PAUSE, Lifecycle.State.RESUMED)

                Lifecycle.Event.ON_RESUME ->
                    item.updateLifecycle(Lifecycle.Event.ON_RESUME, Lifecycle.State.STARTED)

                else -> Unit
            }
        }
        parentLifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            parentLifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        factory = { context ->
            val binding = DataBindingUtil.inflate<ViewDataBinding>(
                LayoutInflater.from(context),
                item.getLayoutId(),
                null,
                false,
            )
            val holder = GenericItemViewHolder(binding.root)
            holderState.value = holder
            item.attachGenericItemLifecycle(binding, holder)
            binding.executePendingBindings()
            binding.root
        },
        update = { view ->
            holderState.value?.let { holder ->
                DataBindingUtil.getBinding<ViewDataBinding>(view)?.let { binding ->
                    item.bindVariables(binding, holder)
                    binding.executePendingBindings()
                }
            }
        },
        onRelease = {
            item.detachGenericItemLifecycle()
            holderState.value = null
        },
    )
}

private fun GenericItem.attachGenericItemLifecycle(
    binding: ViewDataBinding,
    holder: GenericItemViewHolder,
) {
    updateLifecycle(Lifecycle.Event.ON_CREATE)
    updateLifecycle(Lifecycle.Event.ON_START, Lifecycle.State.INITIALIZED)
    bindVariables(binding, holder)
    updateLifecycle(Lifecycle.Event.ON_RESUME, Lifecycle.State.INITIALIZED)
}

private fun GenericItem.detachGenericItemLifecycle() {
    updateLifecycle(Lifecycle.Event.ON_PAUSE, Lifecycle.State.RESUMED)
    updateLifecycle(Lifecycle.Event.ON_STOP, Lifecycle.State.STARTED)
    updateLifecycle(Lifecycle.Event.ON_DESTROY, Lifecycle.State.CREATED)
}
