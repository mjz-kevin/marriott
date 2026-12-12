package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.negativeHorizontalPadding
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesCardTileItem

@Composable
fun HotelAmenitiesCardTileItemView(
        item: HotelAmenitiesCardTileItem,
        onActionClicked: (title: Int, name: String) -> Unit
) {
    Card(Card.Type.TYPE_1) {
        Column(
                Modifier
                        .fillMaxWidth()
                        .background(BonvoyTheme.colors.contentBackground)
                        .padding(horizontal = BonvoyTheme.generalDimens.space_demi_xlarge)
                        .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
        ) {
            Text(
                    item.title, Text.Type.SUB_TITLE, Text.Size.MEDIUM, modifier = Modifier.padding(
                    top = BonvoyTheme.generalDimens.space_medium
            ).testTag("tileTitle")
            )
            item.subtitle?.let {
                Text(
                        it, Text.Type.LABEL, Text.Size.X_SMALL, modifier = Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_small
                ).testTag("subTileTitle")
                )
            }
            item.description?.let {
                Text(
                        it, Text.Type.BODY, Text.Size.SMALL, modifier = Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_medium
                ).testTag("description")
                )
            }
            item.info?.let { info ->
                item.infoHeader?.let { infoHeader ->
                    Text(
                            stringResource(infoHeader), Text.Type.LABEL, Text.Size.X_SMALL,
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_medium
                            ).testTag("tileInfoHeader")
                    )
                }
                Text(
                        info, Text.Type.BODY, Text.Size.SMALL,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_medium
                        ).testTag("featuresList")
                )
            }
            item.secondaryInfo?.let { info ->
                item.secondaryInfoHeader?.let { infoHeader ->
                    Text(
                            stringResource(infoHeader), Text.Type.LABEL, Text.Size.X_SMALL,
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_large
                            )
                    )
                }
                Text(
                        info, Text.Type.BODY, Text.Size.SMALL,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_medium
                        )
                )
            }
            item.hours?.let {
                Text(
                        stringResource(R.string.SPA_LANDING_OPERATING_HOURS_TITLE), Text.Type.LABEL,
                        Text.Size.X_SMALL,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_large
                        ).testTag("hours")
                )
                Text(
                        it, Text.Type.BODY, Text.Size.SMALL,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_medium
                        ).testTag("hourDetails")
                )
            }
            Spacer(Modifier.height(BonvoyTheme.generalDimens.space_demi_xlarge))
            item.phoneTextRes?.let {
                Divider(
                        Modifier.negativeHorizontalPadding(
                                BonvoyTheme.generalDimens.space_demi_xlarge
                        )
                )
                CTA(R.drawable.ic_call_10, item.brandCode, it) {
                    onActionClicked(it, item.title)
                }
            }
            item.websiteTextRes?.let {
                Divider(
                        Modifier.negativeHorizontalPadding(
                                BonvoyTheme.generalDimens.space_demi_xlarge
                        )
                )
                CTA(R.drawable.ic_globe_10, item.brandCode, it) {
                    onActionClicked(it, item.title)
                }
            }
            item.reservationTextRes?.let {
                Divider(
                        Modifier.negativeHorizontalPadding(
                                BonvoyTheme.generalDimens.space_demi_xlarge
                        )
                )
                CTA(R.drawable.ic_dining_10, item.brandCode, it) {
                    onActionClicked(it, item.title)
                }
            }
        }
    }
}

@Composable
fun HotelAmenitiesCardHeaderView(@StringRes headerRes: Int) {
    Text(
            headerRes, Text.Type.OVERLINE, Text.Size.MEDIUM,
            Modifier.padding(vertical = BonvoyTheme.generalDimens.space_large)
                    .testTag("sectionHeader")
    )
}

@Composable
private fun CTA(
        @DrawableRes icon: Int, brandCode: String?, @StringRes titleRes: Int, onClick: () -> Unit
) {
    Row(
            Modifier
                    .negativeHorizontalPadding(
                            BonvoyTheme.generalDimens.space_demi_xlarge
                    )
                    .clickable { onClick() }
                    .padding(horizontal = BonvoyTheme.generalDimens.space_demi_xlarge),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
                painterResource(icon), null, Modifier
                .padding(vertical = 19.dp)
                .padding(end = BonvoyTheme.generalDimens.space_large)
                .size(18.dp),
                colorFilter = ColorFilter.tint(brandCode?.let {
                    BonvoyTheme.brandColor(it).icon
                } ?: BonvoyTheme.colors.iconAction)
        )
        Text(stringResource(titleRes), Text.Type.SUB_TITLE, Text.Size.SMALL, Modifier.weight(1f).testTag("linkText"))
        Image(
                painterResource(R.drawable.ic_arrow_right_10), null,
                colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAction)
        )
    }
}

@Preview
@Composable
private fun HotelAmenitiesCardTileItemViewPreview() {
    BonvoyTheme {
        HotelAmenitiesCardTileItemView(
                HotelAmenitiesCardTileItem(
                        "Bar Moxy",
                        "International • Casual • On Property",
                        "OX",
                        "Plug in and get to work or unplug and start socializing at Bar Moxy, a meeting place for all in NYC—am to pm. Part bar, part lounge, and part office space, this bar sits at the center of our modern Times Square hotel.",
                        R.string.DRESS_CODE,
                        "Casual",
                        R.string.HOTEL_INFO_SPA_TREATMENT_AND_AMENITIES,
                        "State-of-the-art equipment by Technogym",
                        "Open for breakfast, lunch and dinner",
                        R.string.CALL_RESTAURANT_LABEL,
                        R.string.RESTAURANT_VISIT_WEBSITE,
                        R.string.STAY_MOBILE_DINING_MAKE_RESERVATION
                )
        ) { _, _ -> }
    }
}