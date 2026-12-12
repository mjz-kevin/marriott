package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items

import androidx.annotation.StringRes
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
 * Room List Filter Chip Tile with onclick -- simple selected ON / OFF state
 * When selected, a checkmark icon is displayed and the chip switches to a selected apperance.
 */
data class RoomFilterChipTileItem(val chipType: RoomFilterChipType) : RoomListComposeItem {

    private lateinit var dependencies: RoomListChipsDependencyProvider

    private var lifecycleScope: LifecycleCoroutineScope? = null

    var viewState by mutableStateOf(SearchPointsChipTileItemState(textResId = chipType.textResId))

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
            label = stringResource(chipType.textResId),
            applied = viewState.isSelected,
            onClick = {
                when (chipType) {
                    RoomFilterChipType.SEARCH_WITH_POINTS -> {
                        processIntent(RoomListIntent.OnPointsChipToggled(!viewState.isSelected))
                    }

                    RoomFilterChipType.STANDARD_CASH_RATES_ONLY -> {
                        processIntent(RoomListIntent.OnStandardRatesChipToggled(!viewState.isSelected))
                    }

                    RoomFilterChipType.INCLUDE_TAXES_AND_FEES -> {
                        processIntent(RoomListIntent.OnIncludeTaxesAndFeesChipClicked(!viewState.isSelected))
                    }
                }
            },
        )

        DisposableEffect(Unit) {
            onDispose {
                lifecycleScope = null
            }
        }
    }

    private fun onItemCreated() {
        when (chipType) {
            RoomFilterChipType.SEARCH_WITH_POINTS -> {
                lifecycleScope?.launch {
                    // "Use Points" chip should update itself based on BookingModel
                    dependencies.bookingRepository.booking().distinctUntilChangedBy {
                        it.search.isSearchingWithPoints()
                    }.collect {
                        viewState = viewState.copy(isSelected = it.search.isSearchingWithPoints())
                    }
                }
            }

            RoomFilterChipType.STANDARD_CASH_RATES_ONLY -> {
                lifecycleScope?.launch {
                    // "Standard Rates" chip should update itself based on BookingModel
                    dependencies.bookingRepository.booking().distinctUntilChangedBy {
                        it.roomRate.highlightStandardRates
                    }.collect {
                        viewState = viewState.copy(isSelected = it.roomRate.highlightStandardRates)
                    }
                }
            }

            RoomFilterChipType.INCLUDE_TAXES_AND_FEES -> {
                lifecycleScope?.launch {
                    // "Include Taxes & Fees" chip should update itself based on BookingModel
                    dependencies.bookingRepository.booking().distinctUntilChangedBy {
                        it.search.includeTaxesAndFees
                    }.collect {
                        viewState = viewState.copy(isSelected = it.search.includeTaxesAndFees)
                    }
                }
            }
        }
    }
}

/**
 * The available types of Room Filter chips.
 */
enum class RoomFilterChipType(@StringRes val textResId: Int) {
    /**
     * Includes redemption rate codes in the search
     */
    SEARCH_WITH_POINTS(textResId = R.string.ROOM_LIST_USE_POINTS_TITLE),

    /**
     * When ON, all cash rates displayed are ONLY standard rates
     */
    STANDARD_CASH_RATES_ONLY(textResId = R.string.ROOM_LIST_STANDARD_RATES_FILTER_TITLE),

    /**
     * Includes taxes and fees in the search
     */
    INCLUDE_TAXES_AND_FEES(textResId = R.string.FULL_PRICE_DISPLAY_LABEL)
}

/**
 * ViewState associated with this Chip tile item.
 */
data class SearchPointsChipTileItemState(
    val isSelected: Boolean = false,
    @StringRes val textResId: Int? = null
)
