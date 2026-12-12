package com.marriott.mrt.v10.ui.common.compose

import androidx.compose.runtime.Composable

interface GenericComposeItem<ProcessIntent> {

    @Composable
    fun Content(processIntent: (ProcessIntent) -> Unit)

    @Composable
    fun Content() = Content {}

    val contentType: Any
        get() = this::class

    fun key(index: Int): Any = index
}
