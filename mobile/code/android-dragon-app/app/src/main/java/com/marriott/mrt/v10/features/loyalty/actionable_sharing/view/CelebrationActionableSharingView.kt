package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.CelebrationActionableSharingState
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.CelebrationActionableSharingViewModel
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.CelebrationType
import kotlinx.coroutines.launch

@Composable
fun CelebrationActionableSharingView(viewModel: CelebrationActionableSharingViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    CelebrationActionableSharingViewContent(
            state = state,
            onCloseClick = viewModel::onCloseClicked,
            onShareClick = viewModel::onShareClicked
    )
}

@Composable
fun CelebrationActionableSharingViewContent(
        state: CelebrationActionableSharingState,
        onCloseClick: () -> Unit,
        onShareClick: (Bitmap) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()

    BottomSheet(onDismiss = onCloseClick, modifier = Modifier.fillMaxSize()) {
        Text(
                text = stringResource(id = R.string.SHARE_EXCITEMENT_TITLE),
                type = Text.Type.TITLE,
                maxLines = 2,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(top = generalDimens.space_demi_large)
                        .align(Alignment.Start)
        )
        Column(
                Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(bottom = generalDimens.space_large)
                        .weight(1f)
                        .verticalScroll(
                                rememberScrollState()
                        )
        ) {
            state.bodyTitle?.let {
                Text(
                        text = state.bodyTitle,
                        type = Text.Type.BODY,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier.padding(top = generalDimens.space_large)
                )
            }
            if (state.type == CelebrationType.BIRTHDAY) {
                Column(
                        Modifier
                                .fillMaxSize()
                                .background(colors.contentBackground)
                ) {
                    Text(
                            text = stringResource(
                                    id = R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_BIRTHDAY_BODY_TITLE
                            ),
                            type = Text.Type.BODY,
                            textSize = Text.Size.SMALL,
                            modifier = Modifier
                                    .padding(top = generalDimens.space_large)
                                    .fillMaxWidth()
                    )
                    Box(
                            Modifier
                                    .padding(
                                            top = generalDimens.space_xlarge,
                                            bottom = generalDimens.space_medium
                                    )
                                    .fillMaxSize()
                                    .drawWithContent {
                                        graphicsLayer.record { this@drawWithContent.drawContent() }
                                        drawLayer(graphicsLayer)
                                    }
                                    .background(colors.baseBackground)
                    ) {
                        androidx.compose.material3.Card(
                                shape = RoundedCornerShape(
                                        generalDimens.border_radius_card_default
                                ),
                                modifier = Modifier
                                        .padding(top = 90.dp, bottom = generalDimens.space_large)
                                        .padding(horizontal = generalDimens.space_large)
                                        .fillMaxWidth()
                        ) {
                            Box(
                                    Modifier
                                            .background(colors.contentBackground)
                                            .padding(bottom = generalDimens.space_xlarge)
                                            .fillMaxSize()
                            ) {
                                Image(
                                        painter = painterResource(
                                                id = R.drawable.bg_actionable_sharing_birthday_10
                                        ),
                                        contentDescription = stringResource(
                                                id = R.string.MEMBER_CARD_IMAGE_DESCRIPTION
                                        ),
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier.fillMaxWidth()
                                )
                                Column(
                                        Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    state.subHeader?.let {
                                        Text(
                                                text = state.subHeader,
                                                type = Text.Type.TITLE,
                                                textSize = Text.Size.SMALL,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                        .padding(top = 140.dp)
                                        )
                                    }
                                    Text(
                                            text = stringResource(
                                                    id = R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_BIRTHDAY_SUBTITLE
                                            ),
                                            type = Text.Type.BODY,
                                            textSize = Text.Size.LARGE,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                    .padding(top = generalDimens.space_large)
                                    )
                                    Image(
                                            painter = painterResource(
                                                    id = R.drawable.ic_marriott_bonvoy_logo_10
                                            ),
                                            contentDescription = null,
                                            modifier = Modifier
                                                    .padding(top = 56.dp)
                                                    .height(34.dp)
                                                    .fillMaxWidth()
                                                    .background(colors.contentBackground),
                                            contentScale = ContentScale.Fit
                                    )
                                }
                            }
                        }
                        state.imageBackground?.let {
                            Image(
                                    painter = painterResource(id = state.imageBackground),
                                    contentDescription = null,
                                    contentScale = ContentScale.Inside,
                                    modifier = Modifier
                                            .padding(top = generalDimens.space_large)
                                            .padding(horizontal = 80.dp)
                                            .heightIn(max = 200.dp)
                                            .align(Alignment.TopCenter)
                            )
                        }
                    }
                }
            } else {
                Card(
                        type = Card.Type.TYPE_4,
                        modifier = Modifier
                                .padding(top = generalDimens.space_xlarge)
                                .fillMaxWidth()
                                .drawWithContent {
                                    graphicsLayer.record { this@drawWithContent.drawContent() }
                                    drawLayer(graphicsLayer)
                                }
                ) {
                    Box(Modifier.fillMaxSize()) {
                        state.cardBackground?.let {
                            Image(
                                    painter = painterResource(id = state.cardBackground),
                                    contentDescription = stringResource(
                                            id = R.string.MEMBER_CARD_IMAGE_DESCRIPTION
                                    ),
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier.fillMaxWidth()
                            )
                        }
                        ConstraintLayout(Modifier.fillMaxSize()) {
                            val (subHeaderRef, subTitleRef, imageRef) = createRefs()
                            state.subHeader?.let {
                                Text(
                                        text = state.subHeader,
                                        type = Text.Type.SUB_TITLE,
                                        textSize = Text.Size.LARGE,
                                        colorType = Text.ColorType.CUSTOM(
                                                StaticBonvoyColors.default_text_dark
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                                .constrainAs(subHeaderRef) {
                                                    top.linkTo(parent.top, 64.dp)
                                                    start.linkTo(parent.start)
                                                    end.linkTo(parent.end)
                                                }
                                                .padding(
                                                        horizontal = generalDimens.space_demi_xlarge
                                                )
                                                .padding(top = generalDimens.space_large)
                                )
                            }
                            state.subTitle?.let {
                                Text(
                                        text = state.subTitle,
                                        type = Text.Type.BODY,
                                        textSize = Text.Size.X_SMALL,
                                        colorType = Text.ColorType.CUSTOM(
                                                StaticBonvoyColors.default_text_dark
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                                .constrainAs(subTitleRef) {
                                                    top.linkTo(subHeaderRef.bottom)
                                                }
                                                .padding(
                                                        horizontal = generalDimens.space_demi_xlarge
                                                )
                                                .padding(top = generalDimens.space_large)
                                )
                            }
                            if (state.imageBackground != null && state.imageBackgroundColor != null) {
                                Image(
                                        painter = painterResource(id = state.imageBackground),
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(
                                                colorResource(id = state.imageBackgroundColor)
                                        ),
                                        modifier = Modifier
                                                .constrainAs(imageRef) {
                                                    top.linkTo(subTitleRef.bottom)
                                                    bottom.linkTo(parent.bottom)
                                                    start.linkTo(parent.start)
                                                    end.linkTo(parent.end)
                                                }
                                                .padding(top = generalDimens.space_large)
                                )
                            }
                        }
                    }
                }
            }
        }
        Divider(Modifier.padding(bottom = generalDimens.space_large))
        PrimaryButton(
                label = stringResource(id = R.string.SHARE_SHEET_SHARE),
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(bottom = generalDimens.space_demi_xlarge)
        ) {
            coroutineScope.launch {
                val bitmap = graphicsLayer.toImageBitmap()
                onShareClick(bitmap.asAndroidBitmap())
            }
        }
    }
}

@Preview
@Composable
fun CelebrationActionableSharingViewPreview() {
    BonvoyTheme {
        Column {
            CelebrationActionableSharingViewContent(CelebrationActionableSharingState(
                    subHeader = "Happy Birthday, John!",
                    subTitle = "Here's to another year of exploring. Where can we take you next?",
                    cardBackground = R.drawable.ic_card_basic_celebration_10,
                    imageBackground = R.drawable.bg_birthday_celebration_member_10,
                    imageBackgroundColor = R.color.icon_platinum_light,
                    type = CelebrationType.BIRTHDAY
            ), {}, {})
        }
    }
}

@Preview
@Composable
fun CelebrationActionableSharingViewPreviewSmall() {
    BonvoyTheme {
        Column {
            CelebrationActionableSharingViewContent(CelebrationActionableSharingState(
                    subHeader = "Happy Birthday, John!",
                    subTitle = "Here's to another year of exploring. Where can we take you next?",
                    cardBackground = R.drawable.ic_card_basic_celebration_10,
                    imageBackground = R.drawable.bg_birthday_celebration_member_10,
                    imageBackgroundColor = R.color.icon_platinum_light,
                    type = CelebrationType.BIRTHDAY
            ), {}, {})
        }
    }
}