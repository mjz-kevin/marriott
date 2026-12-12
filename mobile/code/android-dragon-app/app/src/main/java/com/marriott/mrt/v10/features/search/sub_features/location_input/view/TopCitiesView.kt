package com.marriott.mrt.v10.features.search.sub_features.location_input.view

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.UiTopCityItem

private const val MAX_NUMBER_IN_ROW = 4
private const val TOP_CITIES_SKELETON_NUMBER_3 = 3
private const val TOP_CITIES_SKELETON_NUMBER_2 = 2

@Composable
fun TopTextCityItemsView(
        topTextCityItems: List<UiTopCityItem>,
        onCityItemClick: (UiTopCityItem) -> Unit,
) {
    Row(
            modifier = Modifier
                    .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                    generalDimens.space_medium
            )
    ) {
        repeat(MAX_NUMBER_IN_ROW) { index ->
            val cityItem = topTextCityItems.getOrNull(index)
            val key = cityItem?.key ?: "PlaceholderKey$index"
            cityItem?.let { city ->
                key(key) {
                    Box(
                            modifier = Modifier
                                    .weight(1f)
                                    .height(generalDimens.space_xlarge)
                                    .background(
                                            color = colors.actionTertiary,
                                            shape = RoundedCornerShape(
                                                    generalDimens.border_radius_m
                                            )
                                    )
                                    .clickable {
                                        onCityItemClick(city)
                                    },
                            contentAlignment = Alignment.Center
                    ) {
                        Text(
                                text = city.cityName,
                                type = Text.Type.BUTTON,
                                textSize = Text.Size.SMALL
                        )
                    }
                }
            } ?: Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun TopImageCityItemsView(
        topImageCityItems: List<UiTopCityItem>,
        onCityItemClick: (UiTopCityItem) -> Unit,
) {
    Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                    generalDimens.space_medium
            )
    ) {
        topImageCityItems.forEachIndexed { index, city ->
            city.imageUrl?.let {
                key(city.key) {
                    Box(
                            modifier = Modifier
                                    .weight(1f)
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(generalDimens.border_radius_m))
                                    .clickable {
                                        onCityItemClick(city)
                                    },
                    ) {
                        DynamicImage(
                                url = it,
                                modifier = Modifier.fillMaxSize(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                errorDrawable = R.drawable.ic_gray_loading,
                                loadingDrawable = R.drawable.ic_gray_loading,
                        )
                        Box(
                                modifier = Modifier
                                        .height(60.dp)
                                        .fillMaxWidth()
                                        .align(Alignment.BottomStart)
                                        .background(
                                                brush = Brush.verticalGradient(
                                                        colors = listOf(
                                                                StaticBonvoyColors.gradient_0,
                                                                StaticBonvoyColors.gradient_54
                                                        )
                                                )
                                        )
                        )
                        Text(
                                text = city.cityName,
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.MEDIUM,
                                colorType = Text.ColorType.CUSTOM(
                                        StaticBonvoyColors.default_text_inverse
                                ),
                                modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(
                                                start = generalDimens.space_demi_large,
                                                bottom = generalDimens.space_demi_large
                                        )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BoxScope.AlphabeticScrollbar(
        lettersList: List<String>,
        onLetterSelect: (String) -> Unit
) {
    Column(
            Modifier
                    .width(generalDimens.space_demi_xlarge)
                    .align(Alignment.CenterEnd)
                    .verticalScroll(rememberScrollState())
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { change, _ ->
                            val position = change.position.y
                            val itemHeight = size.height / lettersList.size
                            val index = (position / itemHeight).toInt()
                                    .coerceIn(0, lettersList.lastIndex)

                            val letter = lettersList[index]
                            onLetterSelect(letter)
                        }
                    },
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        lettersList.forEachIndexed { index, letter ->
            Text(
                    text = letter,
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier
                            .clickable {
                                onLetterSelect(letter)
                            }
            )
        }
    }
}

@Composable
fun CityListSkeletonView() {
    Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    ) {
        TopCitiesSkeletonLoaderView()
        CityListSkeletonLoaderItem()
        CitiesDivider()
        CityListSkeletonLoaderItem()
    }
}

@Composable
private fun TopCitiesSkeletonLoaderView() {
    Column(
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
    ) {
        repeat(TOP_CITIES_SKELETON_NUMBER_2) {
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
            ) {
                repeat(TOP_CITIES_SKELETON_NUMBER_2) {
                    SkeletonLoader(
                            modifier = Modifier
                                    .height(100.dp)
                                    .weight(1f),
                            cornerRadius = generalDimens.border_radius_m
                    )
                }
            }
        }
        repeat(TOP_CITIES_SKELETON_NUMBER_3) {
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
            ) {
                repeat(4) {
                    SkeletonLoader(
                            modifier = Modifier
                                    .height(32.dp)
                                    .weight(1f),
                            cornerRadius = generalDimens.border_radius_m
                    )
                }
            }
        }
    }
}

@Composable
private fun CityListSkeletonLoaderItem() {
    SkeletonLoader(
            modifier = Modifier
                    .size(12.dp),
            cornerRadius = 100.dp
    )
    repeat(TOP_CITIES_SKELETON_NUMBER_3) {
        SkeletonLoader(
                modifier = Modifier
                        .size(78.dp, 12.dp),
                cornerRadius = 100.dp
        )
    }
}

@Composable
fun CitiesDivider(
        modifier: Modifier = Modifier
) {
    val separatorColor = colors.separator
    val dividerHeight = generalDimens.border_width_thin
    val gapWidth = 6.dp

    Canvas(
            modifier = modifier.fillMaxWidth()
    ) {
        drawLine(
                color = separatorColor,
                start = Offset(x = 0f, y = 0f),
                end = Offset(x = 276.dp.toPx(), y = 0f),
                strokeWidth = dividerHeight.toPx(),
                pathEffect = PathEffect.dashPathEffect(
                        intervals = floatArrayOf(dividerHeight.toPx(), gapWidth.toPx()),
                )
        )
    }
}

@Preview
@Composable
private fun CityListSkeletonViewPreview() {
    BonvoyTheme {
        CityListSkeletonView()
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TopCityItemsViewNightModePreview() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                        .fillMaxSize()
                        .padding(
                                horizontal = generalDimens.space_xlarge
                        )
        ) {
            TopImageCityItemsView(
                    topImageCityItems = listOf(
                            UiTopCityItem(
                                    cityName = "北京",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-SH-465884106014733:Wide-Hor"
                            ),
                            UiTopCityItem(
                                    cityName = "上海",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-HN-410955279092974:Wide-Hor"
                            ),
                    ),
                    onCityItemClick = {},
            )

            Spacer(modifier = Modifier.height(100.dp))

            TopImageCityItemsView(
                    topImageCityItems = listOf(
                            UiTopCityItem(
                                    cityName = "北京",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-HN-410955279092974:Wide-Hor"
                            ),
                            UiTopCityItem(
                                    cityName = "上海",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-HN-410955279092974:Wide-Hor"
                            ),
                            UiTopCityItem(
                                    cityName = "东京",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-HN-410955279092974:Wide-Hor"
                            )
                    ),
                    onCityItemClick = {},
            )

            Spacer(modifier = Modifier.height(100.dp))

            TopTextCityItemsView(
                    topTextCityItems = listOf(
                            UiTopCityItem(
                                    cityName = "北京"
                            ),
                            UiTopCityItem(
                                    cityName = "上海"
                            ),
                            UiTopCityItem(
                                    cityName = "香港"
                            ),
                            UiTopCityItem(
                                    cityName = "东京"
                            )
                    ),
                    onCityItemClick = {},
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun TopCityItemsViewLightModePreview() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                        .fillMaxSize()
                        .padding(
                                horizontal = generalDimens.space_xlarge
                        )
        ) {
            TopImageCityItemsView(
                    topImageCityItems = listOf(
                            UiTopCityItem(
                                    cityName = "北京",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-HN-410955279092974:Wide-Hor"
                            ),
                            UiTopCityItem(
                                    cityName = "上海",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-HN-410955279092974:Wide-Hor"
                            ),
                    ),
                    onCityItemClick = {},
            )

            Spacer(modifier = Modifier.height(100.dp))

            TopImageCityItemsView(
                    topImageCityItems = listOf(
                            UiTopCityItem(
                                    cityName = "北京",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-HN-410955279092974:Wide-Hor"
                            ),
                            UiTopCityItem(
                                    cityName = "上海",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-HN-410955279092974:Wide-Hor"
                            ),
                            UiTopCityItem(
                                    cityName = "东京",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-HN-410955279092974:Wide-Hor"
                            )
                    ),
                    onCityItemClick = {},
            )

            Spacer(modifier = Modifier.height(100.dp))

            TopImageCityItemsView(
                    topImageCityItems = listOf(
                            UiTopCityItem(
                                    cityName = "北京",
                                    imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Destination-Marketing-HN-410955279092974:Wide-Hor"
                            )
                    ),
                    onCityItemClick = {},
            )

            Spacer(modifier = Modifier.height(100.dp))

            TopTextCityItemsView(
                    topTextCityItems = listOf(
                            UiTopCityItem(
                                    cityName = "北京"
                            ),
                            UiTopCityItem(
                                    cityName = "上海"
                            ),
                            UiTopCityItem(
                                    cityName = "香港"
                            ),
                            UiTopCityItem(
                                    cityName = "东京"
                            )
                    ),
                    onCityItemClick = {},
            )

            Spacer(modifier = Modifier.height(100.dp))

            TopTextCityItemsView(
                    topTextCityItems = listOf(
                            UiTopCityItem(
                                    cityName = "北京"
                            ),
                            UiTopCityItem(
                                    cityName = "上海"
                            ),
                            UiTopCityItem(
                                    cityName = "香港"
                            )
                    ),
                    onCityItemClick = {},
            )
        }
    }
}