package com.marriott.mrt.v10.core.android_components.view

import androidx.compose.ui.unit.Dp
import com.marriott.mrt.bonvoy_components.composables.SnackbarDelegate

/**
 * Provides an Activity-scoped Compose [SnackbarDelegate] that survives Fragment navigation
 * when [surviveNavigation] is used on V2 Compose snackbar helpers.
 */
interface ComposeSnackbarHostProvider {

    fun getActivitySnackbarDelegate(): SnackbarDelegate?

    fun setSnackbarBottomPadding(padding: Dp)
}
