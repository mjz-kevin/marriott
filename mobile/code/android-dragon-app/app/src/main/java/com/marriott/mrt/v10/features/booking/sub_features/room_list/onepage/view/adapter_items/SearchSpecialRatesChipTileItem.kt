package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ChipFilter
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListChipsDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListOnePageViewModel
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch

/**
 * SearchSpecialRatesChipTileItem uses the MChipFilter custom view
 * under hood.
 *
 * @property action - click event
 *
 */
class SearchSpecialRatesChipTileItem : RoomListComposeItem {

    private lateinit var dependencies: RoomListChipsDependencyProvider

    var viewState by mutableStateOf(SearchSpecialRatesChipTileItemState())

    private var lifecycleScope: LifecycleCoroutineScope? = null

    @Composable
    override fun Content(processIntent: (RoomListIntent) -> Unit) {
        ContentInternal(processIntent)
    }

    @Composable
    private fun ContentInternal(
        processIntent: (RoomListIntent) -> Unit,
        viewModel: RoomListOnePageViewModel = viewModel(),
    ) {
        dependencies = viewModel.roomListChipsHelper
        lifecycleScope = LocalLifecycleOwner.current.lifecycleScope

        LaunchedEffect(Unit) {
            onItemCreated()
        }
        ChipFilter(
            label = stringResource(R.string.SPECIAL_RATES_LABEL),
            activatedText = viewState.activeStateLabel,
            applied = viewState.activeStateLabel != null,
            dropdownType = true,
            onClick = {
                processIntent(RoomListIntent.OnSpecialRatesChipClicked)
            },
        )

        DisposableEffect(Unit) {
            onDispose {
                lifecycleScope = null
            }
        }
    }

    private fun onItemCreated() {
        lifecycleScope?.launch {
            dependencies.bookingRepository.booking().distinctUntilChangedBy {
                it.search.getSpecialRates(includePoints = false)
            }.collect {
                val activeStateText =
                    if (it.search.getSpecialRates(includePoints = false).isNotEmpty()) {
                        dependencies.contentResolver.getString(R.string.SPECIAL_RATES_LABEL)
                    } else {
                        null
                    }

                viewState = viewState.copy(activeStateLabel = activeStateText)
            }
        }
    }
}

data class SearchSpecialRatesChipTileItemState(
    val activeStateLabel: String? = null
)
