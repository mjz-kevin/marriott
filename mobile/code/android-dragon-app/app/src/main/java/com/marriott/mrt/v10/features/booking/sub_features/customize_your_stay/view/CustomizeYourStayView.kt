package com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductRate
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.CustomizeYourStayState
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.CustomizeYourStayViewModel
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model.NRPCardItem
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model.NRPCardSelectionCallback
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model.NRPDetailedCardItem
import java.util.Locale

@Composable
fun CustomizeYourStayView(viewModel: CustomizeYourStayViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    CustomizeYourStayViewContent(
            state = state, onCloseClick = viewModel::onBackClicked,
            onContinueClick = viewModel::goToReviewReservation
    )
}

@Composable
fun CustomizeYourStayViewContent(
        state: CustomizeYourStayState, onCloseClick: () -> Unit, onContinueClick: () -> Unit
) {
    BottomSheet(
            title = stringResource(id = R.string.NON_ROOM_PRODUCTS_TITLE),
            onDismiss = onCloseClick
    ) {
        Column(
                Modifier
                        .fillMaxWidth()
                        .padding(vertical = generalDimens.space_large),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.nrpCardList.isEmpty()) {
                NRPSkeletonView()
                NRPSkeletonView()
                NRPSkeletonView()
            } else {
                state.nrpCardList.forEachIndexed { index, item ->
                    item.section?.takeIf { index == 0 }?.let {
                        Text(
                                text = it,
                                type = Text.Type.OVERLINE,
                                textSize = Text.Size.SMALL,
                                modifier = Modifier.background(color = colors.contentBackground)
                        )
                    }
                    NRPCardItemView(item = item)
                }
            }
            Divider(Modifier.padding(top = generalDimens.space_large))
            if (state.isAnyProductSelected) {
                state.messageDisplay?.let {
                    Text(
                            text = state.messageDisplay,
                            type = Text.Type.BODY,
                            textSize = Text.Size.X_SMALL,
                            colorType = Text.ColorType.ALTERNATE,
                            modifier = Modifier
                                    .padding(horizontal = generalDimens.space_xlarge)
                                    .padding(
                                            top = generalDimens.space_large
                                    ),
                            textAlign = TextAlign.Center
                    )
                }
                Button(
                        modifier = Modifier
                                .padding(
                                        vertical = generalDimens.space_large,
                                        horizontal = generalDimens.space_xlarge
                                )
                                .fillMaxWidth(),
                        enabled = state.shouldEnableButton,
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors().copy(
                                containerColor = colors.actionBackground
                        ),
                        onClick = { onContinueClick() }) {
                    Row(
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                            horizontal = generalDimens.space_xlarge,
                                            vertical = generalDimens.space_medium
                                    ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                                text = stringResource(
                                        id = R.string.NON_ROOM_PRODUCTS_ADD_TO_STAY_BUTTON
                                ),
                                type = Text.Type.BUTTON,
                                textSize = Text.Size.LARGE,
                                colorType = Text.ColorType.INVERSE,
                                modifier = Modifier.padding(end = generalDimens.space_medium)
                        )
                        Text(
                                text = state.productCosts,
                                type = Text.Type.BUTTON,
                                textSize = Text.Size.LARGE,
                                colorType = Text.ColorType.INVERSE
                        )
                    }
                }
            } else {
                SecondaryButton(
                        label = stringResource(id = R.string.NON_ROOM_PRODUCTS_NOT_NOW_BUTTON),
                        modifier = Modifier
                                .padding(
                                        vertical = 20.dp,
                                        horizontal = generalDimens.space_xlarge
                                )
                                .fillMaxWidth()
                ) {
                    onContinueClick()
                }
            }
        }
    }
}

@Composable
fun NRPSkeletonView() {
    Card(
            type = Card.Type.TYPE_4,
            modifier = Modifier.padding(bottom = generalDimens.space_large),
            onClick = {}
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SkeletonLoader(modifier = Modifier.size(72.dp, 92.dp))
            Row(
                    Modifier
                            .fillMaxWidth()
                            .padding(horizontal = generalDimens.space_xlarge),
                    horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    SkeletonLoader(
                            modifier = Modifier
                                    .size(96.dp, 12.dp)
                                    .clip(RoundedCornerShape(generalDimens.border_radius_sm))
                    )
                    SkeletonLoader(
                            modifier = Modifier
                                    .size(64.dp, 12.dp)
                                    .padding(top = generalDimens.space_medium)
                                    .clip(RoundedCornerShape(generalDimens.border_radius_sm))
                    )
                }
                SkeletonLoader(
                        modifier = Modifier
                                .size(40.dp, 12.dp)
                                .clip(RoundedCornerShape(generalDimens.border_radius_sm))
                )

            }
        }
    }
}

@Composable
fun NRPCardItemView(item: NRPCardItem) {
    Card(
            type = Card.Type.TYPE_1,
            modifier = Modifier.padding(
                    vertical = generalDimens.space_medium,
                    horizontal = generalDimens.space_xlarge
            ),
            customBorder = BorderStroke(
                    dimensionResource(id = item.borderWidthRes),
                    colorResource(id = item.strokeColorRes)
            ),
            customElevation = dimensionResource(item.cardElevationRes),
            onClick = { item.onNrpClicked() }
    ) {
        Column {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Image(
                        painter = painterResource(id = item.getCardImage()), contentDescription = null,
                        modifier = Modifier
                                .background(StaticBonvoyColors.nrp_icon_background)
                                .size(72.dp, 92.dp),
                        contentScale = ContentScale.Inside
                )
                Column(Modifier.weight(1f)) {
                    Text(
                            text = item.getTitle(),
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.SMALL,
                            maxLines = 3,
                            modifier = Modifier
                                    .padding(
                                            top = generalDimens.space_large,
                                            start = generalDimens.space_large
                                    )
                    )
                    Row(
                            modifier = Modifier.padding(horizontal = generalDimens.space_large)
                                    .padding(bottom = generalDimens.space_large),
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                                text = item.getFormattedCostText(),
                                type = Text.Type.PRICE,
                                textSize = Text.Size.SMALL,
                                modifier = Modifier
                                        .padding(end = generalDimens.space_small)
                        )
                        Text(
                                text = item.getFormattedCurrencyText(),
                                type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL
                        )
                    }
                }
                Box(
                        Modifier
                                .padding(end = generalDimens.space_large)
                                .size(96.dp, 46.dp)

                ) {
                    TextButton(
                            label = stringResource(id = item.buttonTextRes),
                            modifier = Modifier.align(Alignment.Center)

                    ) {
                        item.onNrpClicked()
                    }
                }
            }
            if ((item as? NRPDetailedCardItem)?.shouldExpandPet == true) {
                Divider()
                Text(
                        text = item.description,
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        modifier = Modifier
                                .padding(top = generalDimens.space_large)
                                .padding(horizontal = generalDimens.space_large)
                )
                item.nrpFeeCharges.forEach { charge ->
                    Row(
                            modifier = Modifier.padding(top = generalDimens.space_medium)
                                    .fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                    ) {
                        Text(
                                text = charge.label,
                                type = Text.Type.LABEL,
                                textSize = Text.Size.SMALL,
                                colorType = Text.ColorType.ALTERNATE,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Start,
                                maxLines = 2,
                                modifier = Modifier.padding(end = generalDimens.space_large)
                                        .fillMaxWidth()
                        )
                        Text(
                                text = charge.rate,
                                type = Text.Type.LABEL,
                                textSize = Text.Size.SMALL,
                                colorType = Text.ColorType.ALTERNATE,
                                textAlign = TextAlign.End
                        )
                    }
                }
                item.notableText?.let {
                    androidx.compose.material3.Text(
                            text = item.notableText,
                            style = textStyles.textLabelXSmall.copy(
                                    color = colors.alternateText,
                                    fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                    .padding(top = generalDimens.space_large)
                                    .padding(horizontal = generalDimens.space_large),

                            )
                }
                val decoPetText = buildAnnotatedString {
                    val petText = stringResource(id = R.string.SERVICE_ANIMAL_POLICY_LINK_TEXT)
                    val underlineText =
                            stringResource(id = R.string.SERVICE_ANIMAL_POLICY_LINK_TEXT)
                    val start =
                            petText.indexOf(
                                    underlineText
                            )
                    val end = start + underlineText.length
                    append(petText)
                    val altColor = colors.alternateText
                    if (start != -1) {
                        addStyle(
                                style = SpanStyle(
                                        color = altColor,
                                        textDecoration = TextDecoration.Underline
                                ), start, end
                        )
                    }
                }
                Text(
                        text = decoPetText,
                        type = Text.Type.BODY,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        modifier = Modifier
                                .fillMaxWidth()
                                .padding(generalDimens.space_large)
                                .clickable {
                                    item.actionCallback.onPetLinkClicked()
                                }
                )
            }
        }
    }
}

@Preview
@Composable
fun CustomizeYourStayViewPreview() {
    BonvoyTheme {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CustomizeYourStayViewContent(
                    state = CustomizeYourStayState(
                            nrpCardList = listOf(
                                    NRPCardItem(
                                            isSelected = true,
                                            nonRoomProduct = NonRoomProduct(
                                                    id = "1",
                                                    ordinal = 1,
                                                    descriptions = listOf("Crib"),
                                                    minimumQuantityAvailable = 1,
                                                    name = "Crib / Pack n` Play",
                                                    nonRoomProductType = "CRIB",
                                                    nonRoomProductRate = NonRoomProductRate(
                                                            null, null, null, null, null, null
                                                    ),
                                                    endDate = null,
                                                    startDate = null,
                                                    ratePlanCode = null,
                                                    inventoryTypeCode = "PETFEE1"
                                            ),
                                            actionCallback = object : NRPCardSelectionCallback {
                                                override fun onNRPCardSelectionItemClick(
                                                        nonRoomProduct: NonRoomProduct
                                                ) {
                                                    //
                                                }

                                                override fun onPetLinkClicked() {
                                                    //
                                                }
                                            },
                                            nonRoomProductType = NonRoomProductTypeEnum.CRIB,
                                            contentResolver = object : MRTContentResolver {
                                                override fun getString(id: Int): String {
                                                    return "Test 1"
                                                }

                                                override fun getString(
                                                        id: Int, locale: Locale
                                                ): String {
                                                    return "Test 2"
                                                }

                                                override fun getString(
                                                        id: Int, vararg formatArgs: Any
                                                ): String {
                                                    return "Test 3"
                                                }

                                                override fun getQuantityString(
                                                        id: Int, quantity: Int
                                                ): String {
                                                    return "Test 4"
                                                }

                                                override fun getQuantityString(
                                                        id: Int, quantity: Int,
                                                        vararg formatArgs: Any
                                                ): String {
                                                    return "Test 5"
                                                }

                                                override fun getStringArray(
                                                        resourceId: Int
                                                ): Array<String> {
                                                    return arrayOf("Test 6")
                                                }
                                            },
                                            brandCode = "CA",
                                            section = null,
                                    ),
                                    NRPCardItem(
                                            isSelected = true,
                                            nonRoomProduct = NonRoomProduct(
                                                    id = "1",
                                                    ordinal = 1,
                                                    descriptions = listOf("Pet"),
                                                    minimumQuantityAvailable = 1,
                                                    name = "Pet Stuff",
                                                    nonRoomProductType = "PETFEE1",
                                                    nonRoomProductRate = NonRoomProductRate(
                                                            null, null, null, null, null, null
                                                    ),
                                                    endDate = null,
                                                    startDate = null,
                                                    ratePlanCode = null,
                                                    inventoryTypeCode = "PETFEE1"
                                            ),
                                            actionCallback = object : NRPCardSelectionCallback {
                                                override fun onNRPCardSelectionItemClick(
                                                        nonRoomProduct: NonRoomProduct
                                                ) {
                                                    //
                                                }

                                                override fun onPetLinkClicked() {
                                                    //
                                                }
                                            },
                                            nonRoomProductType = NonRoomProductTypeEnum.CRIB,
                                            contentResolver = object : MRTContentResolver {
                                                override fun getString(id: Int): String {
                                                    return "Test 1"
                                                }

                                                override fun getString(
                                                        id: Int, locale: Locale
                                                ): String {
                                                    return "Test 2"
                                                }

                                                override fun getString(
                                                        id: Int, vararg formatArgs: Any
                                                ): String {
                                                    return "Test 3"
                                                }

                                                override fun getQuantityString(
                                                        id: Int, quantity: Int
                                                ): String {
                                                    return "Test 4"
                                                }

                                                override fun getQuantityString(
                                                        id: Int, quantity: Int,
                                                        vararg formatArgs: Any
                                                ): String {
                                                    return "Test 5"
                                                }

                                                override fun getStringArray(
                                                        resourceId: Int
                                                ): Array<String> {
                                                    return arrayOf("Test 6")
                                                }
                                            },
                                            brandCode = "CA"
                                    )
                            ),
                            isAnyProductSelected = true,
                            productCosts = "50 USD",
                            messageDisplay = "Excludes taxes and any additional fees"
                    ), {}, {})
            CustomizeYourStayViewContent(
                    state = CustomizeYourStayState(
                            isAnyProductSelected = false,
                            productCosts = "50 USD",
                            messageDisplay = "Excludes taxes and any additional fees"
                    ), {}, {})
        }
    }
}