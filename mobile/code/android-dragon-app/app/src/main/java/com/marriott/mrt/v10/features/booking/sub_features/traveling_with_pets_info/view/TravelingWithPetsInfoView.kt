package com.marriott.mrt.v10.features.booking.sub_features.traveling_with_pets_info.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.booking.sub_features.traveling_with_pets_info.view_model.TravelingWithPetsInfoViewModel

@Composable
fun TravelingWithPetsInfoView(viewModel: TravelingWithPetsInfoViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    TravelingWithPetsInfoViewContent(onCloseClick = viewModel::onBackClicked,
            onVisitOurSiteClick = viewModel::onVisitOurSiteClicked
    )
}

@Composable
fun TravelingWithPetsInfoViewContent(onCloseClick: () -> Unit, onVisitOurSiteClick: () -> Unit
) {
    BottomSheet(
            title = stringResource(id = R.string.TRAVELING_WITH_PET_HEADING),
            onDismiss = onCloseClick,
            modifier = Modifier.padding(bottom = generalDimens.space_medium)
    ) {
        val context = LocalContext.current
        Text(
                text = stringResource(id = R.string.TRAVELING_WITH_PET_INFO_BODY),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                textAlign = TextAlign.Start,
                modifier = Modifier
                        .padding(top = generalDimens.space_demi_xlarge)
                        .padding(horizontal = generalDimens.space_xlarge)
                        .fillMaxWidth()
        )

        val darkMode = isSystemInDarkTheme()
        val petFooter = remember(darkMode) {
            buildAnnotatedString {
                val footerText = context.getString(R.string.TRAVELING_WITH_PET_INFO_FOOTER)
                val underlineText = context.getString(R.string.TRAVELING_WITH_PET_INFO_FOOTER_VISIT_OUR_SITE)
                val start =
                        footerText.indexOf(
                                underlineText
                        )
                val end = start + underlineText.length
                append(footerText)
                val altColor = if (darkMode) StaticBonvoyColors.alternate_text_dark else StaticBonvoyColors.alternate_text_light
                if (start != -1) {
                    addStyle(
                            style = SpanStyle(
                                    color = altColor,
                                    textDecoration = TextDecoration.Underline
                            ), start, end
                    )
                }
            }
        }
        Text(
                text = petFooter,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                textAlign = TextAlign.Start,
                modifier = Modifier
                        .padding(
                                vertical = generalDimens.space_large,
                                horizontal = generalDimens.space_xlarge
                        )
                        .clickable {
                            onVisitOurSiteClick()
                        }
                        .fillMaxWidth()
        )
    }
}

@Preview
@Composable
fun TravelingWithPetsInfoViewPreview() {
    BonvoyTheme {
        Column {
            TravelingWithPetsInfoViewContent({}, {})
        }
    }
}