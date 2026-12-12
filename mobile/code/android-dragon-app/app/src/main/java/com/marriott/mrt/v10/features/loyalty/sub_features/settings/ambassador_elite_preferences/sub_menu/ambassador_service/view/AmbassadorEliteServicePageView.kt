package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Checkbox
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Dialog
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.RadioButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Tabs
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.v10.core.persistence.models.ambassador.HotelBrand
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServiceContactMethodItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServiceContactTimeItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServicePageState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServicePageViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServicePageViewModel.Companion.MAXIMUM_SELECTION_LIMIT
import kotlin.math.ceil

private const val BRAND_COLUMNS = 4

@Composable
fun AmbassadorEliteServicePageView(
        viewModel: AmbassadorEliteServicePageViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    AmbassadorEliteServicePageViewContent(
            state,
            viewModel::onContactMethodItemClicked,
            viewModel::onContactTimeItemClicked,
            viewModel::onHotelBrandSelected,
            viewModel::onSaveButtonItemClick,
            viewModel::onBackClicked
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmbassadorEliteServicePageViewContent(
        state: AmbassadorEliteServicePageState,
        onContactMethodSelected: (AmbassadorEliteServiceContactMethodItem) -> Unit,
        onContactTimeSelected: (AmbassadorEliteServiceContactTimeItem) -> Unit,
        onHotelBrandSelected: (item: HotelBrand, isLeisure: Boolean) -> Unit,
        onSaveClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val brandRows =
            remember(state.hotelBrandList.size) { ceil(state.hotelBrandList.size / 4f).toInt() }

    Box(Modifier.fillMaxSize()) {
        CollapsibleHeaderLayout(
                stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_AMBASSADOR_SERVICES_HEADER),
                onLeftIconClicked = onUpClicked
        ) {
            Column(
                    Modifier
                            .fillMaxSize()
                            .background(BonvoyTheme.colors.contentBackground)
            ) {
                LazyColumn(
                        Modifier.weight(1f).testTag("pageScroll"),
                        contentPadding = PaddingValues(
                                horizontal = BonvoyTheme.generalDimens.space_xlarge,
                                vertical = BonvoyTheme.generalDimens.space_large
                        )
                ) {
                    item {
                        Header(R.string.AMBASSADOR_ELITE_SERVICE_TEAM_TO_CONTACT_YOU_SUBTITLE)
                    }
                    if (state.contactMethodList.isEmpty()) {
                        items(4) {
                            SkeletonLoaderRow()
                        }
                    }
                    itemsIndexed(state.contactMethodList) { index, item ->
                        Column {
                            RadioButton(
                                    checked = item.selected, label = item.label,
                                    textStyle = BonvoyTheme.textStyles.textButtonLarge,
                                    modifier = Modifier
                                            .padding(vertical = 16.dp)
                                            .defaultMinSize(minHeight = 24.dp)
                                            .testTag("radioButton")
                            ) {
                                onContactMethodSelected(item)
                            }
                            Divider()
                        }
                    }
                    if ((state.showContactTimes && state.contactTimeList.isNotEmpty()) || state.contactMethodList.isEmpty()) {
                        item {
                            Header(
                                    R.string.AMBASSADOR_ELITE_SERVICE_TEAM_BEST_TIME_TO_CONTACT_YOU_SUBTITLE,
                                    Modifier.padding(top = BonvoyTheme.generalDimens.space_xlarge)
                            )
                        }
                        if (state.contactTimeList.isEmpty()) {
                            items(3) {
                                SkeletonLoaderRow()
                            }
                        }
                        itemsIndexed(state.contactTimeList) { index, item ->
                            Checkbox(
                                    checked = item.isChecked, label = item.label,
                                    onCheckedChanged = { onContactTimeSelected(item) },
                                    textStyle = BonvoyTheme.textStyles.textSubTitleLarge,
                                    modifier = Modifier.padding(
                                            vertical = BonvoyTheme.generalDimens.space_large
                                    ).testTag("checkBox")
                            )
                            Divider()
                        }
                    }
                    item {
                        Header(
                                R.string.AMBASSADOR_ELITE_SERVICE_BOOKMARK_YOUR_3_FAVORITE_HOTEL_BRANDS,
                                Modifier.padding(top = BonvoyTheme.generalDimens.space_xlarge)
                        )
                        Tabs(
                                tabs = listOf(
                                        stringResource(
                                                R.string.AMBASSADOR_ELITE_SERVICE_BUSINESS_TRAVEL_TAB_TITLE
                                        ),
                                        stringResource(
                                                R.string.AMBASSADOR_ELITE_SERVICE_LEISURE_TRAVEL_TAB_TITLE
                                        )
                                ),
                                selectedTab = selectedTab,
                                onTabSelected = {
                                    selectedTab = it
                                },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                contentPadding = PaddingValues(
                                        horizontal = BonvoyTheme.generalDimens.space_demi_xlarge
                                ),
                                modifier = Modifier.padding(
                                        bottom = BonvoyTheme.generalDimens.space_large
                                )
                        )
                        if (state.hotelBrandList.isEmpty()) {
                            (0 until 8).forEach { row ->
                                Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(
                                                10.dp, Alignment.CenterHorizontally
                                        )
                                ) {
                                    (0 until 4).forEach { col ->
                                        SkeletonLoader(
                                                Modifier
                                                        .padding(bottom = 10.dp)
                                                        .size(68.dp)
                                                        .clip(
                                                                RoundedCornerShape(
                                                                        BonvoyTheme.generalDimens.space_large
                                                                )
                                                        )
                                        )
                                    }
                                }
                            }
                        }
                        (0 until brandRows).forEach { row ->
                            Row(Modifier.fillMaxWidth()) {
                                (0 until BRAND_COLUMNS).forEach { col ->
                                    state.hotelBrandList.getOrNull(
                                            row * BRAND_COLUMNS + col
                                    )?.let { item ->
                                        HotelBrandItem(
                                                item, selectedTab,
                                                state.selectedBusinessHotelBrandCodeList,
                                                state.selectedLeisureHotelBrandCodeList,
                                                onHotelBrandSelected, Modifier.weight(1f)
                                        )
                                    } ?: Box(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                Divider()
                PrimaryButton(
                        label = stringResource(R.string.GENERAL_SAVE_BUTTON),
                        isLoading = state.isSaveButtonLoading,
                        loadingText = stringResource(
                                R.string.GENERAL_SAVING_BUTTON
                        ),
                        modifier = Modifier
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                .padding(
                                        top = BonvoyTheme.generalDimens.space_large,
                                        bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                                ).testTag("primaryCTA")
                ) {
                    onSaveClicked()
                }
            }
        }
        if (state.showExitConfirmationDialog) {
            Dialog(
                    title = stringResource(R.string.SAVE_PREFERENCES_CONFIRMATION_TITLE),
                    message = stringResource(R.string.SAVE_PREFERENCES_CONFIRMATION_BODY),
                    positiveAction = stringResource(R.string.GENERAL_SAVE_BUTTON),
                    negativeAction = stringResource(R.string.BUTTON_ACCESSIBILITY_LABEL_EXIT),
                    cancelable = false
            ) { dialogSelection ->
                when (dialogSelection) {
                    DialogSelection.Positive -> {
                        onSaveClicked()
                    }

                    DialogSelection.Negative -> {
                        onUpClicked()
                    }

                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun HotelBrandItem(
        item: HotelBrand,
        selectedTab: Int,
        selectedBusinessHotelBrandCodeList: Set<String>,
        selectedLeisureHotelBrandCodeList: Set<String>,
        onHotelBrandSelected: (item: HotelBrand, isLeisure: Boolean) -> Unit,
        modifier: Modifier = Modifier
) {
    val checked =
            (selectedTab == 0 && item.name in selectedBusinessHotelBrandCodeList)
                    || (selectedTab == 1 && item.name in selectedLeisureHotelBrandCodeList)
    val enabled =
            (selectedTab == 0 && selectedBusinessHotelBrandCodeList.size <= MAXIMUM_SELECTION_LIMIT - 1)
                    || (selectedTab == 1 && selectedLeisureHotelBrandCodeList.size <= MAXIMUM_SELECTION_LIMIT - 1)
    val contentDescription = stringResource(
            if (checked) {
                R.string.CHECKED_STATE_ADA
            } else {
                R.string.UNCHECKED_STATE_ADA
            }
    )
    Box(
            modifier
                    .aspectRatio(1f)
                    .border(
                            1.dp, BonvoyTheme.colors.divider
                    )
                    .clickable {
                        onHotelBrandSelected(
                                item, selectedTab == 1
                        )
                    }
                    .background(
                            if (checked) {
                                BonvoyTheme.colors.brandAction
                            } else {
                                BonvoyTheme.colors.brandActionReverse
                            }
                    )
                    .padding(16.dp)
    ) {
        item.logoResId?.let {
            Image(
                    painterResource(it),
                    "$contentDescription, ${item.brandName}",
                    modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .align(Alignment.Center)
                            .testTag("hotelLogo"),
                    colorFilter = ColorFilter.tint(
                            if (checked) {
                                BonvoyTheme.colors.brandActionReverse
                            } else if (enabled) {
                                BonvoyTheme.colors.brandAction
                            } else {
                                BonvoyTheme.colors.iconAltInverse
                            }
                    )
            )
        }
    }
}

@Composable
private fun SkeletonLoaderRow() {
    Column {
        SkeletonLoaderText(
                Modifier.padding(vertical = 16.dp), size = SkeletonSize.LARGE,
                length = SkeletonLength.HALF
        )
        Divider()
    }
}

@Composable
private fun Header(@StringRes title: Int, modifier: Modifier = Modifier) {
    Text(
            stringResource(title),
            Text.Type.BODY,
            Text.Size.MEDIUM,
            modifier = modifier.padding(
                    bottom = BonvoyTheme.generalDimens.space_large
            )
    )
}

@Preview
@Composable
private fun AmbassadorEliteServicePageViewPreview() {
    BonvoyTheme {
        AmbassadorEliteServicePageViewContent(
                AmbassadorEliteServicePageState(), {}, {}, { _, _ -> }, {}, {})
    }
}