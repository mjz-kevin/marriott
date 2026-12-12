package com.marriott.mrt.v10.core.android_components.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.marriott.mrt.bonvoy_components.composables.SnackbarDelegate
import kotlinx.coroutines.launch

@Composable
fun rememberMarriottSnackbarDelegate(
    onDelegateReady: (SnackbarDelegate) -> Unit,
): SnackbarDelegate {
    val snackbarHostState = remember(::SnackbarHostState)
    val coroutineScope = rememberCoroutineScope()
    val delegate = remember {
        SnackbarDelegate(
            snackbarHostState = snackbarHostState,
            coroutineScope = coroutineScope,
        )
    }

    SideEffect {
        onDelegateReady(delegate)
    }

    return delegate
}

@Composable
fun MarriottSnackbarHost(
    delegate: SnackbarDelegate,
    snackbarHostState: SnackbarHostState = delegate.snackbarHostState
        ?: error("SnackbarHostState must be set on SnackbarDelegate"),
) {
    SnackbarHost(
        hostState = snackbarHostState,
        snackbar = { delegate.ShowSnackbar() },
    )
}

@Composable
fun ActivityComposeSnackbarHost(
    bottomPadding: Dp,
    onDelegateReady: (SnackbarDelegate) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = bottomPadding),
        contentAlignment = Alignment.BottomCenter,
    ) {
        MarriottSnackbarHost(
            delegate = rememberMarriottSnackbarDelegate(onDelegateReady),
        )
    }
}

fun SnackbarDelegate.dismissCurrentSnackbar() {
    coroutineScope?.launch {
        snackbarHostState?.currentSnackbarData?.dismiss()
    }
}
