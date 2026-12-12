package com.marriott.mrt.bonvoy_components.core

import kotlinx.coroutines.CoroutineScope

/**
 * Base interface that is required to use this pattern. Makes it so that we can easily manage
 * the scope and provide a pattern around sending events to the UI(fragment/activity).
 *
 * Nested VM instances will need to be lazily constructed in order to avoid Exceptions on
 * initialization from usages of the parent VM's [CoroutineScope] in the NestedVM init block.
 */
interface ComposeNestedVMProvider<E : Any> {
    fun sendEvent(event: E)
    val nestedScope: CoroutineScope
}

abstract class BaseComposeNestedViewModel<VS : Any, E : Any, I : Any>(
    vmProvider: ComposeNestedVMProvider<*>
) : MarriottBaseComposeViewModel<VS, E, I>() {

    /**
     * Pull the scope from the VM to run operations here.
     */
    protected val scope: CoroutineScope = vmProvider.nestedScope
}
