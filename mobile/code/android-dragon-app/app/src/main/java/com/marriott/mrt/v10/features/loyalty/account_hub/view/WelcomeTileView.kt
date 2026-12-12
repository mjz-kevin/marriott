package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.view.WelcomeToTheProgramTileItem

@Composable
fun WelcomeTileView(items: List<WelcomeToTheProgramTileItem>) {
    WelcomeTileViewContent(
            items.map { ReducedTileItem(it.imageUrl, it::onItemClicked, it.headlineText) })
}

@Composable
private fun WelcomeTileViewContent(items: List<ReducedTileItem>) {
    Column(
            Modifier
                    .background(BonvoyTheme.colors.contentBackground)
                    .padding(
                            vertical = generalDimens.space_demi_xlarge,
                            horizontal = generalDimens.space_xlarge
                    ),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    ) {
        Row {
            Text(
                    R.string.WELCOME_TO_THE_PROGRAM_TITLE, Text.Type.SUB_TITLE,
                    Text.Size.LARGE, maxLines = 2
            )
        }
        items.forEach {
            Card(
                    Card.Type.TYPE_1, Modifier
                    .fillMaxWidth()
                    .height(184.dp),
                    onClick = { it.onItemClicked() }) {
                Box {
                    DynamicImage(
                            it.imageUrl, modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            loadingDrawable = R.drawable.ic_error_promotion_landing_10,
                            errorDrawable = R.drawable.ic_error_promotion_landing_10
                    )
                    Box(
                            Modifier
                                    .fillMaxSize()
                                    .background(
                                            Brush.verticalGradient(
                                                    colors = listOf(
                                                            Color(0x001C1C1C),
                                                            Color(0x8C1C1C1C),
                                                            Color(0x8C1C1C1C)
                                                    )
                                            )
                                    )
                    )
                    Image(
                            painterResource(R.drawable.ic_play_button), null,
                            Modifier.align(Alignment.Center)
                    )
                    it.headlineText?.let {
                        Text(
                                it,
                                Text.Type.SUB_TITLE, Text.Size.X_LARGE,
                                colorType = Text.ColorType.INVERSE, modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(generalDimens.space_large)
                        )
                    }
                }
            }
        }
    }
}

private data class ReducedTileItem(
        val imageUrl: String,
        val onItemClicked: () -> Unit,
        val headlineText: String?
)

@Preview
@Composable
private fun WelcomeTileViewContentPreview() {
    BonvoyTheme {
        WelcomeTileViewContent(
                listOf(ReducedTileItem("", {}, "Stay twice.Get 2,000 bonus points."))
        )
    }
}