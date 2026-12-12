package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility.view

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility.view_model.HotelAccessibilityState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility.view_model.HotelAccessibilityViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.AmenitiesExpandableItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesExpandableItemView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesView

@Composable
fun HotelAccessibilityView(viewModel: HotelAccessibilityViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    HotelAccessibilityViewContent(state, viewModel::onBackClicked)
}

@Composable
fun HotelAccessibilityViewContent(state: HotelAccessibilityState, onUp: () -> Unit) {
    AmenitiesView(
            R.string.PROPERTY_DETAILS_ACCESSIBILITY_TITLE,
            isLoading = state.expandableItems == null, onUp = onUp
    ) {
        LazyColumn {
            state.expandableItems?.let { items ->
                itemsIndexed(items) { index, item ->
                    AmenitiesExpandableItemView(item)
                    if (index != items.lastIndex) {
                        Divider(
                                Modifier.padding(
                                        vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                                )
                        )
                    }
                }
            }

            state.disclaimer?.let {
                item {
                    Divider(
                            Modifier.padding(
                                    vertical = BonvoyTheme.generalDimens.space_demi_xlarge,
                            )
                    )
                    Text(
                            stringResource(R.string.AMENITIES_ACCESSIBILITY_NOTE, it),
                            Text.Type.BODY, Text.Size.X_SMALL,
                            colorType = Text.ColorType.ALTERNATE, modifier = Modifier.padding(
                            bottom = BonvoyTheme.generalDimens.space_xlarge
                    ).testTag("accessibilityMoreInfo")
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun HotelAccessibilityViewContentPreview() {
    BonvoyTheme {
        HotelAccessibilityViewContent(
                HotelAccessibilityState(
                        listOf(
                                AmenitiesExpandableItem(
                                        "title 1", listOf(
                                        AmenitiesExpandableItem.Item.BulletItem("item 1"),
                                        AmenitiesExpandableItem.Item.BulletItem("item 2"),
                                        AmenitiesExpandableItem.Item.BulletItem("item 3")
                                )
                                ),
                                AmenitiesExpandableItem(
                                        "title 2", listOf(
                                        AmenitiesExpandableItem.Item.BulletItem("item 1"),
                                        AmenitiesExpandableItem.Item.BulletItem("item 2"),
                                        AmenitiesExpandableItem.Item.BulletItem("item 3")
                                )
                                ),
                                AmenitiesExpandableItem(
                                        "title 3", listOf(
                                        AmenitiesExpandableItem.Item.BulletItem("item 1"),
                                        AmenitiesExpandableItem.Item.BulletItem("item 2"),
                                        AmenitiesExpandableItem.Item.BulletItem("item 3")
                                )
                                )
                        )
                )
        ) {}
    }
}