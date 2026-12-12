package com.marriott.mrt.v10.features.home.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.home.view_model.HomeUISection
import com.marriott.mrt.v10.features.home.view_model.HomeTripType

@Composable
fun HomeTripView(
        tripInfo: HomeUISection.Trip,
        onClick: () -> Unit
) {
    Box(
            Modifier.padding(
                    horizontal = BonvoyTheme.generalDimens.space_xlarge,
                    vertical = BonvoyTheme.generalDimens.space_large
            )
    ) {
        Card(
                type = Card.Type.TYPE_1, Modifier
                .semantics {
                    contentDescription = "${tripInfo.title} ${tripInfo.subtitle}".trim()
                    role = Role.Button
                },
                onClick = onClick
        ) {
            Row(
                    Modifier
                            .fillMaxWidth()
                            .padding(
                                    start = BonvoyTheme.generalDimens.space_demi_xlarge,
                                    end = BonvoyTheme.generalDimens.space_large
                            )
                            .padding(vertical = BonvoyTheme.generalDimens.space_large),
                    horizontalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_medium
                    ), verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(
                                BonvoyTheme.generalDimens.space_medium
                        )
                ) {
                    Text(
                            tripInfo.title, Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                            overflow = TextOverflow.Ellipsis, maxLines = 2,
                    )
                    tripInfo.subtitle?.let {
                        Text(
                                it, Text.Type.BODY, Text.Size.X_SMALL,
                                overflow = TextOverflow.Ellipsis, maxLines = 1,
                                modifier = Modifier.padding(
                                        end = BonvoyTheme.generalDimens.space_medium
                                )
                        )
                    }
                }
                Box(
                        Modifier
                                .size(60.dp)
                                .background(
                                        tripInfo.brandCode?.let {
                                            BonvoyTheme.brandColor(it).primaryButton
                                        } ?: BonvoyTheme.colors.actionBackground,
                                        RoundedCornerShape(50)
                                )
                                .padding(BonvoyTheme.generalDimens.space_large)
                ) {
                    Image(
                            painterResource(tripInfo.type.stayIconResId),
                            null,
                            Modifier,
                            colorFilter = ColorFilter.tint(
                                    tripInfo.brandCode?.let {
                                        BonvoyTheme.brandColor(it).action
                                    } ?: BonvoyTheme.colors.brandActionReverse
                            )
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeTripViewPreview() {
    BonvoyTheme {
        HomeTripView(
                HomeUISection.Trip(
                        "MC",
                        HomeTripType.MOBILE_KEY,
                        "Hotel Directions",
                        "Tap to find your hotel"
                )
        ) {}
    }
}