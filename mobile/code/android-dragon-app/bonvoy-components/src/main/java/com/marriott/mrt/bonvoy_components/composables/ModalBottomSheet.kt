package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import kotlinx.coroutines.launch

@ExperimentalMaterial3Api
@Composable
fun ModalBottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    title: String? = null,
    titleRowLeftView: @Composable (() -> Unit)? = null,
    showTitleDivider: Boolean = true,
    scrimColor: Color = Color.Black.copy(alpha = 0.4f),
    background: (@Composable Modifier.() -> Modifier)? = null,
    backgroundLayer: (@Composable () -> Unit)? = null,
    shape: Shape = RectangleShape,
    onDismiss: () -> Unit = { },
    footerContent: (@Composable ColumnScope.(onDismiss: () -> Unit) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        contentWindowInsets = { WindowInsets.statusBars },
        containerColor = Color.Transparent,
        shape = shape,
        scrimColor = scrimColor,
    ) {
        val coroutineScope = rememberCoroutineScope()

        val internalOnDismiss: (() -> Unit) = {
            coroutineScope.launch {
                sheetState.hide()
            }.invokeOnCompletion {
                onDismiss()
            }
        }

        BottomSheet(
            modifier = modifier,
            title = title,
            titleRowLeftView = titleRowLeftView,
            showTitleDivider = showTitleDivider,
            background = background,
            backgroundLayer = backgroundLayer,
            onDismiss = internalOnDismiss,
            content = content,
        )

        if (footerContent != null) footerContent(internalOnDismiss)
    }
}
