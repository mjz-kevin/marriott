package com.marriott.components.view_extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BindingAdapter

@BindingAdapter("content")
fun ComposeView.content(
        content: ComposableContent?,
) {
    this.setContent(content?.content ?: return)
}

data class ComposableContent(
        val width: LayoutSize = LayoutSize.WrapContent,
        val height: LayoutSize = LayoutSize.WrapContent,
        val content: @Composable () -> Unit,
)