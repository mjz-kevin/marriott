package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.member_number_tooltip.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.member_number_tooltip.view_model.MemberNumberTooltipViewModel

@Composable
fun MemberNumberTooltipView(viewModel: MemberNumberTooltipViewModel) {
    MemberNumberTooltipViewContent(
            viewModel::onBackClicked, viewModel::onLookUpMemberNumberFragmentClicked
    )
}

@Composable
fun MemberNumberTooltipViewContent(
        onCloseClick: () -> Unit,
        onLookUpMemberNumberFragmentClicked: () -> Unit
) {
    BottomSheet(
            title = stringResource(R.string.NEED_HELP_PAGE_FORGOT_MEMBER_NUMBER_TITLE),
            onDismiss = onCloseClick
    ) {
        Box(
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = generalDimens.space_demi_xlarge)
                        .padding(
                                top = generalDimens.space_xlarge,
                                bottom = generalDimens.space_demi_xlarge
                        )
        ) {
            Text(
                    text = buildAnnotatedString {
                        val matchString = stringResource(R.string.MEMBER_NUMBER_TOOLTIP_TEXT)
                        val splits = stringResource(R.string.MEMBER_NUMBER_TOOLTIP_BODY_TEXT)
                                .split(matchString)

                        splits.forEachIndexed { index, split ->
                            append(split)
                            if (index < splits.lastIndex) {
                                withStyle(
                                        style = SpanStyle(textDecoration = TextDecoration.Underline)
                                ) {
                                    append(matchString)
                                }
                            }
                        }
                    },
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                            ) {
                                onLookUpMemberNumberFragmentClicked()
                            }.testTag("toolTipSubtitle")
            )
        }
    }
}

@Preview
@Composable
fun MemberNumberTooltipViewPreview() {
    BonvoyTheme {
        MemberNumberTooltipViewContent({}) { }
    }
}