package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.extension.negativeHorizontalPadding
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.adapter_model.CardTileActions
import com.marriott.mrt.v10.features.booking.adapter_model.CardTileItem

@Composable
fun HotelDetailsMainGalleryView(
        items: List<CardTileItem>,
        modifier: Modifier = Modifier,
        onViewAllClicked: () -> Unit,
        onImageClicked: (id: String) -> Unit
) {
    val density = LocalDensity.current
    var width by remember { mutableStateOf(0.dp) }

    Column(
            modifier
                    .fillMaxWidth()
                    .negativeHorizontalPadding(BonvoyTheme.generalDimens.space_xlarge)
    ) {
        HotelDetailsSectionHeader(
                stringResource(R.string.HOTELS_DETAILS_GALLERY), Modifier.onSizeChanged {
            width = with(density) { it.width.toDp() }
        }.padding(
                horizontal = BonvoyTheme.generalDimens.space_xlarge
        ), onViewAllClicked
        )
        LazyRow(
                Modifier.fillMaxWidth().aspectRatio(3.33f),
                contentPadding = PaddingValues(
                        horizontal = BonvoyTheme.generalDimens.space_xlarge
                ),
                horizontalArrangement = Arrangement.spacedBy(
                        BonvoyTheme.generalDimens.space_large
                )
        ) {
            items(items, key = { it.id }) {
                Column(
                        Modifier
                                .fillMaxHeight()
                                .width(width * 0.2f)
                                .clickable { onImageClicked(it.id) }
                ) {
                    Card(
                            Card.Type.TYPE_7, Modifier
                            .fillMaxWidth()
                            .weight(1f),
                            onClick = { onImageClicked(it.id) }
                    ) {
                        DynamicImage(
                                it.imageURL,
                                it.title,
                                modifier = Modifier.fillMaxSize().testTag("galleryDynamicImage"),
                                errorDrawable = R.drawable.default_image_blank_10,
                                loadingPainter = ColorPainter(
                                        BonvoyTheme.colors.cardBorderDefault
                                ),
                                contentScale = ContentScale.Crop
                        )
                    }
                    Text(
                            it.title, Text.Type.LABEL, Text.Size.X_SMALL,
                            colorType = Text.ColorType.ALTERNATE,
                            maxLines = 2,
                            modifier = Modifier
                                    .height(
                                            with(density) {
                                                40.sp.toDp()
                                            }
                                    )
                                    .padding(top = BonvoyTheme.generalDimens.space_small)
                                    .testTag("imageTypeText")
                    )
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun HotelDetailsMainGalleryViewPreview() {
    val mockAction = object : CardTileActions {
        override fun onCardTileClicked(id: String) {}
    }
    BonvoyTheme {
        HotelDetailsMainGalleryView(
                items = listOf(
                        CardTileItem("", "image1", "1", mockAction),
                        CardTileItem("", "image2", "2", mockAction),
                        CardTileItem("", "image3", "3", mockAction)
                ), Modifier, {}, {}
        )
    }
}