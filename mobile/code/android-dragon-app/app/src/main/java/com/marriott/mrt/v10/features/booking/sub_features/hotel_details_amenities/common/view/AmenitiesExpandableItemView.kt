package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.linkifyPhoneNumbers
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.AmenitiesExpandableItem

@Composable
fun AmenitiesExpandableItemView(
        item: AmenitiesExpandableItem, onUrlClicked: ((url: String) -> Unit)? = null,
        onPhoneClicked: ((url: String) -> Unit)? = null
) {
    Column {
        var expanded by remember { mutableStateOf(false) }
        Row(
                Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    item.featureTitleText, Text.Type.SUB_TITLE, Text.Size.LARGE,
                    Modifier.weight(1f).padding(end = BonvoyTheme.generalDimens.space_large)
                            .testTag("featureTitle")
            )
            Image(
                    painterResource(
                            if (expanded) R.drawable.ic_button_minus_10 else R.drawable.ic_button_plus_10
                    ), null,
                    colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
            )
        }

        if (expanded) {
            Spacer(Modifier.height(BonvoyTheme.generalDimens.space_medium))
            item.items.forEach {
                when (it) {
                    is AmenitiesExpandableItem.Item.SubHeader -> SubHeaderView(it.header)
                    is AmenitiesExpandableItem.Item.BulletItem -> BulletItemView(it.text)
                    is AmenitiesExpandableItem.Item.Text -> TextView(it.text, it.url, onUrlClicked)
                    is AmenitiesExpandableItem.Item.ContactItem -> ContactItemView(
                            it, onUrlClicked, onPhoneClicked
                    )
                }

            }
        }
    }
}

@Composable
fun SubHeaderView(header: String) {
    val context = LocalContext.current
    Text(
            header.linkifyPhoneNumbers(context), Text.Type.SUB_TITLE, Text.Size.SMALL, Modifier.padding(
            top = BonvoyTheme.generalDimens.space_demi_xlarge
    ).testTag("featureSubTitle")
    )
}

@Composable
private fun BulletItemView(text: String) {
    val context = LocalContext.current
    Row(
            Modifier
                    .padding(horizontal = BonvoyTheme.generalDimens.space_medium)
                    .padding(
                            vertical = BonvoyTheme.generalDimens.space_medium
                    )
    ) {
        Text(
                R.string.GENERAL_SYMBOL_BULLET, Text.Type.BODY,
                Text.Size.SMALL
        )
        Text(
                text.linkifyPhoneNumbers(context), Text.Type.BODY, Text.Size.SMALL,
                modifier = Modifier.padding(
                        start = BonvoyTheme.generalDimens.space_large
                ).testTag("bulletText")
        )
    }
}

@Composable
private fun TextView(header: String, url: String? = null, onUrlClicked: ((url: String) -> Unit)?) {
    Text(
            header, Text.Type.SUB_TITLE, Text.Size.SMALL, Modifier
            .padding(
                    vertical = BonvoyTheme.generalDimens.space_large
            )
            .clickable(onUrlClicked != null && url != null) {
                url?.let {
                    onUrlClicked?.invoke(url)
                }
            }.testTag("weblink")
    )
}

@Composable
private fun ContactItemView(
        item: AmenitiesExpandableItem.Item.ContactItem,
        onUrlClicked: ((url: String) -> Unit)?,
        onPhoneClicked: ((url: String) -> Unit)?
) {
    Column(Modifier.padding(vertical = BonvoyTheme.generalDimens.space_medium)) {
        item.title?.let {
            Text(
                    it, Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                    Modifier.padding(vertical = BonvoyTheme.generalDimens.space_medium)
                            .testTag("subItemTitle")
            )
        }
        if (item.phoneNumber != null && onPhoneClicked != null) {
            Row(
                    Modifier
                            .clickable { onPhoneClicked(item.phoneNumber) }
                            .padding(vertical = BonvoyTheme.generalDimens.space_medium)) {
                Image(
                        painterResource(R.drawable.ic_call_10), null,
                        Modifier
                                .padding(end = BonvoyTheme.generalDimens.space_large)
                                .size(BonvoyTheme.generalDimens.space_large),
                        colorFilter = ColorFilter.tint(item.brandCode?.let {
                            BonvoyTheme.brandColor(it).icon
                        } ?: BonvoyTheme.colors.iconAction)
                )
                Text(item.phoneNumber, Text.Type.SUB_TITLE, Text.Size.SMALL, modifier = Modifier.testTag("subItemPhone"))
            }
        }
        if (item.websiteUrl != null && onUrlClicked != null) {
            Row(
                    Modifier
                            .clickable { onUrlClicked(item.websiteUrl) }
                            .padding(vertical = BonvoyTheme.generalDimens.space_medium)) {
                Image(
                        painterResource(R.drawable.ic_globe_10), null,
                        Modifier
                                .padding(end = BonvoyTheme.generalDimens.space_large)
                                .size(BonvoyTheme.generalDimens.space_large),
                        colorFilter = ColorFilter.tint(item.brandCode?.let {
                            BonvoyTheme.brandColor(it).icon
                        } ?: BonvoyTheme.colors.iconAction)
                )
                Text(
                        stringResource(R.string.RESTAURANT_VISIT_WEBSITE), Text.Type.SUB_TITLE,
                        Text.Size.SMALL,
                        modifier = Modifier.testTag("subItemWebsite")
                )
            }
        }
    }
}

@Preview
@Composable
private fun AmenitiesExpandableItemViewPreview() {
    BonvoyTheme {
        AmenitiesExpandableItemView(
                AmenitiesExpandableItem(
                        "title 1", listOf(
                        AmenitiesExpandableItem.Item.Text("item 1"),
                        AmenitiesExpandableItem.Item.BulletItem("item 2"),
                        AmenitiesExpandableItem.Item.BulletItem("item 3"),
                        AmenitiesExpandableItem.Item.BulletItem("Phone: 1-877-599-8200")
                )
                )
        )
    }
}