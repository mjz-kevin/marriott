package com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view

import android.widget.TextView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticTextDimens
import com.marriott.mrt.v10.features.booking.adapter_model.BookingFeatureBulletTileItem
import com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view_model.PetPolicyInfoViewModel
import com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view_model.PetPolicyInfoViewState

@Composable
fun PetPolicyInfoView(viewModel: PetPolicyInfoViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())
    PetPolicyInfoViewContent(
            state = state,
            onCloseClicked = viewModel::onCloseButtonClicked,
            onServiceAnimalTextClick = viewModel::onServiceAnimalTextClick
    )
}

@Composable
fun PetPolicyInfoViewContent(
        state: PetPolicyInfoViewState,
        onCloseClicked: () -> Unit,
        onServiceAnimalTextClick: () -> Unit
) {
    BottomSheet(
            title = stringResource(id = R.string.PETS_POLICY),
            onDismiss = onCloseClicked
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(top = generalDimens.space_medium)
        ) {
            if (state.petPolicies.isEmpty()) {
                PetPolicySkeletonItemView()
            } else {
                state.petPolicies.forEach { item ->
                    BookingFeatureBulletItemView(item = item)
                }
            }
            if (state.isPetPolicyLoaded) {
                val decoPetText = buildAnnotatedString {
                    val petText = stringResource(id = R.string.PET_POLICY_VISIT_TEXT)
                    val underlineText =
                            stringResource(
                                    id = R.string.TRAVELING_WITH_PET_INFO_FOOTER_VISIT_OUR_SITE
                            )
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
                                .padding(top = 8.dp, bottom = 32.dp)
                                .clickable {
                                    onServiceAnimalTextClick()
                                }.testTag("contactInfoText")
                )
            }
            Spacer(Modifier.height(1.dp))
        }
    }
}

@Composable
fun PetPolicySkeletonItemView() {
    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = generalDimens.space_demi_xlarge),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
    ) {
        SkeletonLoader(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(generalDimens.space_medium)
                        .clip(RoundedCornerShape(generalDimens.border_radius_card_default))
        )
        SkeletonLoader(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(generalDimens.space_medium)
                        .clip(RoundedCornerShape(generalDimens.border_radius_card_default))
        )
        SkeletonLoader(
                modifier = Modifier
                        .fillMaxWidth(.5f)
                        .height(generalDimens.space_medium)
                        .clip(RoundedCornerShape(generalDimens.border_radius_card_default))
        )
        SkeletonLoader(
                modifier = Modifier
                        .padding(top = generalDimens.space_demi_xlarge)
                        .fillMaxWidth()
                        .height(generalDimens.space_medium)
                        .clip(RoundedCornerShape(generalDimens.border_radius_card_default))
        )
    }
}

@Composable
fun BookingFeatureBulletItemView(
        item: BookingFeatureBulletTileItem, modifier: Modifier = Modifier
) {
    Row(
            modifier = modifier
                    .padding(vertical = generalDimens.space_medium),
            horizontalArrangement = Arrangement.spacedBy(
                    generalDimens.space_large
            ),
            verticalAlignment = Alignment.Top
    ) {
        Text(
                text = stringResource(R.string.GENERAL_SYMBOL_BULLET),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(start = generalDimens.space_medium)
        )

        /**
         * The old xml layout used autolink for phones on these bullet items. While
         * this is not the best approach, there are only a very few locations where
         * autolink is used in the app so this seemed a better cost-benefit option
         */
        val color = colors.defaultText.toArgb()
        val typeface = ResourcesCompat.getFont(LocalContext.current, R.font.notosans_sc_regular)
        val textSize = StaticTextDimens.text_size_body_small.value
        val textSizePx = textSize * LocalDensity.current.density
        val lineHeight =
                LocalDensity.current.density * StaticTextDimens.line_height_body_small.value
        AndroidView(
                factory = { context ->
                    TextView(context).apply {
                        autoLinkMask = android.text.util.Linkify.PHONE_NUMBERS
                        linksClickable = true
                    }
                },
                update = { textView ->
                    textView.text = item.featureBulletDetailText
                    textView.textSize = textSize
                    textView.setLineSpacing(lineHeight - textSizePx, 1f)
                    textView.setTextColor(color)
                    textView.typeface = typeface
                }
        )
    }
}

@Preview
@Composable
fun PetPolicyInfoViewPreview() {
    BonvoyTheme {
        Column(
                Modifier
                        .fillMaxSize()
        ) {
            PetPolicyInfoViewContent(
                    state = PetPolicyInfoViewState(
                            listOf(
                                    BookingFeatureBulletTileItem(
                                            "Sample bullet with email: test@marriott.com"
                                    ), BookingFeatureBulletTileItem(
                                    "Sample bullet with url: http://marriott.com"
                            ), BookingFeatureBulletTileItem(
                                    "Sample bullet with phone number: +1-310-975-9347"
                            )
                            )
                    ), onCloseClicked = {},
                    onServiceAnimalTextClick = {})
            PetPolicyInfoViewContent(
                    state = PetPolicyInfoViewState(
                            emptyList()
                    ), onCloseClicked = {},
                    onServiceAnimalTextClick = {})
        }
    }
}