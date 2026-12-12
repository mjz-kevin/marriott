package com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.AutoSizeTextConstraint
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model.ScanPaymentCardIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model.ScanPaymentCardIntentLambda
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model.ScanPaymentCardState

private const val SubHeaderGuidelinePercent = 0.28f
private val SubHeaderBottomMargin = 48.dp
private val CancelButtonMinHeight = 48.dp
private val ScanFrameCornerRadius = 25.dp
private val ScanFrameStrokeWidth = 2.dp
private val PreviewBackgroundColor = Color(0xFF4A4039)
private val PreviewScrimColor = Color.Black.copy(alpha = 0.55f)
private const val PreviewFrameTopRatio = 0.28f
private const val PreviewFrameBottomRatio = 0.58f
private const val PreviewHorizontalInsetRatio = 0.1f

internal class ScanPaymentCardUi : BaseComposeUI<ScanPaymentCardState, ScanPaymentCardIntent>() {

    @Composable
    override fun BuildUI(
        state: ScanPaymentCardState,
        processIntent: (ScanPaymentCardIntent) -> Unit,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            ScanPaymentCardCameraPreview(
                resultFlow = state.resultFlow,
                modifier = Modifier.fillMaxSize(),
            )
            ScanPaymentCardTextOverlay(processIntent = processIntent)
        }
    }
}

@Composable
private fun ScanPaymentCardTextOverlay(
    processIntent: ScanPaymentCardIntentLambda,
) {
    val overlayTextColor = Text.ColorType.CUSTOM(colors.defaultTextInverse)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val headerAreaHeight = this.maxHeight * SubHeaderGuidelinePercent - SubHeaderBottomMargin

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerAreaHeight)
                .align(Alignment.TopCenter)
                .padding(horizontal = generalDimens.space_xlarge)
                .padding(top = generalDimens.space_large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
        ) {
            Text(
                text = R.string.SCAN_CARD_PAGE_HEADER_TEXT,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                colorType = overlayTextColor,
                textAlign = TextAlign.Center,
                autoSizeTextConstraint = AutoSizeTextConstraint.Width(),
                modifier = Modifier.padding(bottom = generalDimens.space_medium),
            )

            Text(
                text = R.string.SCAN_CARD_PAGE_SUB_HEADER_TEXT,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = overlayTextColor,
                textAlign = TextAlign.Center,
                autoSizeTextConstraint = AutoSizeTextConstraint.Width(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = generalDimens.space_xlarge)
                .padding(bottom = generalDimens.space_xxlarge)
                .heightIn(min = CancelButtonMinHeight)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = { processIntent(ScanPaymentCardIntent.OnCancelClick) },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = R.string.SCAN_CARD_PAGE_CANCEL_TEXT,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                colorType = overlayTextColor,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ScanPaymentCardPreviewBackground(
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier.background(PreviewBackgroundColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PreviewScrimColor),
        )

        val frameHeight = this.maxHeight * (PreviewFrameBottomRatio - PreviewFrameTopRatio)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(
                    top = maxHeight * PreviewFrameTopRatio,
                    start = maxWidth * PreviewHorizontalInsetRatio,
                    end = maxWidth * PreviewHorizontalInsetRatio,
                )
                .fillMaxWidth()
                .height(frameHeight)
                .border(
                    width = ScanFrameStrokeWidth,
                    color = Color.White,
                    shape = RoundedCornerShape(ScanFrameCornerRadius),
                ),
        )
    }
}

@MrtPreview
@Composable
private fun ScanPaymentCardUiPreview() {
    BonvoyTheme {
        Box(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            ScanPaymentCardPreviewBackground(modifier = Modifier.fillMaxSize())
            ScanPaymentCardTextOverlay(processIntent = {})
        }
    }
}
